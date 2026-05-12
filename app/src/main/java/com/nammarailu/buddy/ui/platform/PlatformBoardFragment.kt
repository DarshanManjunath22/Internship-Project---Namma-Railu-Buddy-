package com.nammarailu.buddy.ui.platform

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.data.model.CrowdLevel
import com.nammarailu.buddy.data.prefs.SubmissionPrefs
import com.nammarailu.buddy.databinding.FragmentPlatformBoardBinding
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class PlatformBoardFragment : Fragment() {

    private var _b: FragmentPlatformBoardBinding? = null
    private val b get() = _b!!
    private lateinit var submissionPrefs: SubmissionPrefs

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentPlatformBoardBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val app = NammaRailuApp.instance
        submissionPrefs = SubmissionPrefs(requireContext().applicationContext)

        // Toolbar back arrow -> nav up
        b.toolbar.setNavigationOnClickListener {
            if (!findNavController().navigateUp()) requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        // System back button -> same behavior (explicit, in case host swallows it)
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!findNavController().navigateUp()) {
                        isEnabled = false
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )

        val adapter = PlatformAdapter(
            onReport = ::onCrowdReport,
            onConfirmPlatform = ::onConfirmPlatform
        )
        b.rvTrains.layoutManager = LinearLayoutManager(requireContext())
        b.rvTrains.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = app.userPrefs.snapshot.first()
            val stationCode = prefs.homeStation
            val activeTrain = prefs.activeTrain?.trim().orEmpty()
            Log.d(TAG, "onViewCreated: homeStation=$stationCode activeTrain=$activeTrain")
            if (stationCode.isNullOrBlank()) {
                Log.w(TAG, "No home station selected; showing empty board")
                adapter.submitList(emptyList())
                return@launch
            }

            // Combine static platform_info with live crowd_reports AND platform_pings
            // so each card re-renders the moment any aggregate changes.
            val platformFlow = app.platformSource.observePlatformInfo(stationCode)
                .catch { e -> Log.e(TAG, "platform_info stream error for $stationCode", e) }
            val crowdFlow = app.platformSource.observeAllCrowdReports()
                .onStart { emit(emptyMap()) }
                .catch { e -> Log.e(TAG, "crowd_reports stream error", e); emit(emptyMap()) }
            val pingFlow = app.platformSource.observeAllPings()
                .onStart { emit(emptyMap()) }
                .catch { e -> Log.e(TAG, "platform_pings stream error", e); emit(emptyMap()) }
            val pingedSetFlow = submissionPrefs.pingedTrains.onStart { emit(emptySet()) }
            val myCrowdFlow = submissionPrefs.crowdReports.onStart { emit(emptyMap()) }

            combine(
                platformFlow, crowdFlow, pingFlow, pingedSetFlow, myCrowdFlow
            ) { list, crowdMap, pingMap, pingedSet, myCrowdMap ->
                Quint(list, crowdMap, pingMap, pingedSet, myCrowdMap)
            }.collect { (list, crowdMap, pingMap, pingedSet, myCrowdMap) ->
                Log.d(TAG, "combine: ${list.size} platform / ${crowdMap.size} crowd / ${pingMap.size} ping / " +
                    "${pingedSet.size} mine-pinged / ${myCrowdMap.size} mine-reported")
                val filtered = if (activeTrain.isNotEmpty())
                    list.filter { it.trainNumber == activeTrain } else emptyList()

                val (visibleInfos, subtitle) = when {
                    filtered.isNotEmpty() ->
                        filtered to "Your train at $stationCode"
                    activeTrain.isNotEmpty() ->
                        list to "Train $activeTrain not currently listed \u2014 showing all"
                    else ->
                        list to "All trains at $stationCode"
                }
                b.toolbar.subtitle = subtitle
                val cards = visibleInfos.map { info ->
                    PlatformCard(
                        info = info,
                        crowd = crowdMap[info.trainNumber],
                        ping = pingMap[info.trainNumber],
                        alreadyPinged = info.trainNumber in pingedSet,
                        myCrowdLevel = myCrowdMap[info.trainNumber]
                    )
                }
                adapter.submitList(cards)
            }
        }

        b.swipeRefresh.setOnRefreshListener {
            b.swipeRefresh.isRefreshing = false // live stream auto-refreshes
        }
    }

    /** Persist a user's platform confirmation to Firebase, then record locally. */
    private fun onConfirmPlatform(trainNumber: String, platformNumber: Int) {
        val app = NammaRailuApp.instance
        Log.d(TAG, "onConfirmPlatform: train=$trainNumber platform=$platformNumber")
        viewLifecycleOwner.lifecycleScope.launch {
            // Defensive gate: even if the adapter button wasn't disabled in time, refuse a double-submit.
            if (trainNumber in submissionPrefs.pingedTrains.first()) {
                Log.d(TAG, "onConfirmPlatform: already pinged $trainNumber on this device, ignoring")
                return@launch
            }
            try {
                app.platformSource.submitPing(trainNumber, platformNumber)
                submissionPrefs.markPinged(trainNumber)
                Toast.makeText(requireContext(),
                    "Platform $platformNumber confirmed for $trainNumber", Toast.LENGTH_SHORT).show()
            } catch (t: Throwable) {
                Log.e(TAG, "submitPing failed", t)
                Toast.makeText(requireContext(),
                    "Couldn't confirm: ${t.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Persist a user's crowd report to Firebase, then record locally. */
    private fun onCrowdReport(trainNumber: String, level: CrowdLevel) {
        val app = NammaRailuApp.instance
        Log.d(TAG, "onCrowdReport: train=$trainNumber level=$level")
        viewLifecycleOwner.lifecycleScope.launch {
            // Defensive gate: one crowd report per train per device.
            if (submissionPrefs.crowdReports.first().containsKey(trainNumber)) {
                Log.d(TAG, "onCrowdReport: already reported $trainNumber on this device, ignoring")
                return@launch
            }
            try {
                app.platformSource.submitCrowdReport(trainNumber, level)
                submissionPrefs.markCrowdReported(trainNumber, level)
                Toast.makeText(requireContext(),
                    "Reported ${level.label} for $trainNumber", Toast.LENGTH_SHORT).show()
            } catch (t: Throwable) {
                Log.e(TAG, "submitCrowdReport failed", t)
                Toast.makeText(requireContext(),
                    "Couldn't submit report: ${t.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Tiny 5-tuple helper for combine(). */
    private data class Quint<A, B, C, D, E>(
        val a: A, val b: B, val c: C, val d: D, val e: E
    )

    override fun onDestroyView() { super.onDestroyView(); _b = null }

    private companion object { const val TAG = "PlatformBoardFrag" }
}
