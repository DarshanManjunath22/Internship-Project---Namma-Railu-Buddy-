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
import com.nammarailu.buddy.data.model.Train
import com.nammarailu.buddy.databinding.FragmentListStepBinding
import kotlinx.coroutines.launch

class TrainSelectionFragment : Fragment() {

    private var _b: FragmentListStepBinding? = null
    private val b get() = _b!!
    private val vm: OnboardingViewModel by activityViewModels { OnboardingViewModel.Factory() }

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentListStepBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.tvStepTitle.text = getString(R.string.select_train)
        val adapter = SimpleTextAdapter<Train>(
            title = { "${it.name} (${it.number})" },
            subtitle = { "${it.sourceStation} → ${it.destinationStation} • ${it.type.replace('_', ' ')}" },
            onClick = {
                vm.pickTrain(it)
                findNavController().navigate(R.id.action_train_to_destination)
            }
        )
        b.rv.layoutManager = LinearLayoutManager(requireContext())
        b.rv.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            vm.trains.collect { adapter.submitList(it) }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
