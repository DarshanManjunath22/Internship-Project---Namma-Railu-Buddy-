package com.nammarailu.buddy.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammarailu.buddy.R
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.databinding.FragmentListStepBinding
import kotlinx.coroutines.launch

class StationSelectionFragment : Fragment() {

    private var _b: FragmentListStepBinding? = null
    private val b get() = _b!!
    private val vm: OnboardingViewModel by activityViewModels { OnboardingViewModel.Factory() }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentListStepBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.tvStepTitle.text = getString(R.string.select_station)
        val adapter = SimpleTextAdapter<Station>(
            title = { "${it.name} (${it.code})" },
            onClick = {
                vm.pickStation(it)
                findNavController().navigate(R.id.action_station_to_train)
            }
        )
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            vm.stations.collect { adapter.submitList(it) }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
