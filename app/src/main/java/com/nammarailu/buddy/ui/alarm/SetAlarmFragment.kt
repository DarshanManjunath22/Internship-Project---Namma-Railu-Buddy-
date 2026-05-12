package com.nammarailu.buddy.ui.alarm

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.databinding.FragmentSetAlarmBinding
import com.nammarailu.buddy.service.GeofenceHelper
import com.nammarailu.buddy.util.Constants
import com.nammarailu.buddy.util.PermissionHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SetAlarmFragment : Fragment() {

    private var _b: FragmentSetAlarmBinding? = null
    private val b get() = _b!!
    private var radius: Float = Constants.DEFAULT_GEOFENCE_RADIUS_METERS

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentSetAlarmBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val app = NammaRailuApp.instance

        // Toolbar back arrow -> nav up
        b.toolbar.setNavigationOnClickListener {
            if (!findNavController().navigateUp()) requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        // System back button -> same behavior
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

        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = app.userPrefs.snapshot.first()
            val dest = prefs.destination?.let { app.trainRepository.station(it) }
            val train = prefs.activeTrain?.let { app.trainRepository.train(it) }
            b.tvSummary.text = buildString {
                append("Train: ${train?.name ?: "—"}\n")
                append("Destination: ${dest?.name ?: "—"} (${dest?.code ?: "—"})\n")
                append("Coordinates: ${dest?.latitude}, ${dest?.longitude}")
            }
        }

        b.seekRadius.max = 1700 // 300m..2000m via offset
        b.seekRadius.progress = (radius - 300).toInt().coerceAtLeast(0)
        updateRadiusLabel()
        b.seekRadius.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                radius = 300f + progress
                updateRadiusLabel()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        b.btnStart.setOnClickListener { startAlarm() }
    }

    private fun updateRadiusLabel() {
        b.tvRadius.text = "Trigger radius: ${radius.toInt()} m"
    }

    private fun startAlarm() {
        val ctx = requireContext()
        if (!PermissionHelper.hasFineLocation(ctx) || !PermissionHelper.hasBackgroundLocation(ctx)) {
            Toast.makeText(ctx, "Grant location (incl. background) permissions first.", Toast.LENGTH_LONG).show()
            return
        }
        val app = NammaRailuApp.instance
        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = app.userPrefs.snapshot.first()
            val dest = prefs.destination?.let { app.trainRepository.station(it) } ?: run {
                Toast.makeText(ctx, "No destination configured.", Toast.LENGTH_SHORT).show(); return@launch
            }
            val train = prefs.activeTrain.orEmpty()
            GeofenceHelper(ctx).registerDestination(
                latitude = dest.latitude,
                longitude = dest.longitude,
                radiusMeters = radius,
                trainNumber = train,
                destinationCode = dest.code,
                onRegistered = {
                    Toast.makeText(ctx, "Alarm armed for ${dest.name}.", Toast.LENGTH_LONG).show()
                },
                onError = {
                    Toast.makeText(ctx, "Failed to arm alarm: ${it.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
