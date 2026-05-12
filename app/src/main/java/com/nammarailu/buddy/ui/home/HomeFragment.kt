package com.nammarailu.buddy.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.R
import com.nammarailu.buddy.databinding.FragmentHomeBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentHomeBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val app = NammaRailuApp.instance
        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = app.userPrefs.snapshot.first()
            val station = prefs.homeStation?.let { app.trainRepository.station(it) }
            val train = prefs.activeTrain?.let { app.trainRepository.train(it) }
            val dest = prefs.destination?.let { app.trainRepository.station(it) }

            b.tvHomeStation.text = station?.let { "${it.name} (${it.code})" } ?: "—"
            b.tvActiveTrain.text = train?.let { "${it.name} (${it.number})" } ?: "—"
            b.tvDestination.text = dest?.let { "${it.name} (${it.code})" } ?: "—"
        }

        b.btnPlatformBoard.setOnClickListener { navigateToTab(R.id.platformBoardFragment) }
        b.btnCoachGuide.setOnClickListener   { navigateToTab(R.id.coachPositionFragment) }
        b.btnSetAlarm.setOnClickListener {
            // setAlarm is NOT a bottom-nav tab — plain push (with singleTop guard).
            val opts = NavOptions.Builder().setLaunchSingleTop(true).build()
            findNavController().navigate(R.id.setAlarmFragment, null, opts)
        }
    }

    /**
     * Navigate to a destination that is ALSO a bottom-nav tab using the exact same NavOptions
     * that NavigationUI.setupWithNavController applies. This keeps the back stack and saved-state
     * map consistent with bottom-nav taps, preventing tab-switch corruption.
     */
    private fun navigateToTab(destId: Int) {
        val nav = findNavController()
        val startDest = nav.graph.startDestinationId
        val opts = NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setRestoreState(true)
            .setPopUpTo(startDest, /* inclusive= */ false, /* saveState= */ true)
            .build()
        nav.navigate(destId, null, opts)
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
