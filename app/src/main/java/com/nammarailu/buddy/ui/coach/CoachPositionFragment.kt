package com.nammarailu.buddy.ui.coach

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.data.model.CoachLayout
import com.nammarailu.buddy.databinding.FragmentCoachPositionBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class CoachPositionFragment : Fragment() {

    private var _b: FragmentCoachPositionBinding? = null
    private val b get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentCoachPositionBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val app = NammaRailuApp.instance
        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = app.userPrefs.snapshot.first()
            val train = prefs.activeTrain?.let { app.trainRepository.train(it) } ?: return@launch
            val source = app.trainRepository.station(train.sourceStation)
            val dest = app.trainRepository.station(train.destinationStation)

            b.tvTrainHeader.text = "🚂 ${train.name}"
            b.tvRoute.text = "${source?.name ?: train.sourceStation} → ${dest?.name ?: train.destinationStation}"

            val layout = CoachLayout.forLayoutId(train.coachLayout)
            b.tvLayoutName.text = "Layout: ${layout.layoutId.replace('_', ' ')}"

            // Visual train diagram (text-based, scrollable)
            b.tvDiagram.text = when (layout.layoutId) {
                "STANDARD_EXPRESS" ->
                    "[ENGINE] → [GEN] - [GEN] - [SLPR] - [SLPR] - [AC] - [PANTRY] - [SLPR] - [LADIES+DIVYANG] - [GEN] - [SLR]\n" +
                            "   ↑ FRONT                                                                                  REAR ↑"
                else ->
                    "[ENGINE] → [SLR] - [GEN] - [GEN] - [LADIES+DIVYANG] - [GEN] - [GEN] - [SLR]\n" +
                            "   ↑ FRONT                                                       REAR ↑"
            }

            b.tvGeneral.text = "🪑 General Coach: ${layout.instructions["general"]}"
            b.tvLadies.text = "👩 Ladies Coach: ${layout.instructions["ladies"]}"
            b.tvHandicapped.text = "♿ Handicapped Coach: ${layout.instructions["handicapped"]}"
            b.tvLuggage.text = "📦 Luggage: ${layout.instructions["luggage"]}"
            val reserved = layout.instructions["reserved"]
            if (reserved != null) {
                b.tvReserved.visibility = View.VISIBLE
                b.tvReserved.text = "💺 Reserved: $reserved"
            } else {
                b.tvReserved.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
