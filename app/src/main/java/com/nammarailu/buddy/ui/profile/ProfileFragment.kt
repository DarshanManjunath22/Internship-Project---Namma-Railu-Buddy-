package com.nammarailu.buddy.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.databinding.FragmentProfileBinding
import com.nammarailu.buddy.ui.login.LoginActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentProfileBinding.inflate(i, c, false); return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val app = NammaRailuApp.instance
        viewLifecycleOwner.lifecycleScope.launch {
            val prefs = app.userPrefs.snapshot.first()
            val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
            b.tvUid.text = "User ID: ${uid ?: "anonymous"}"
            b.tvDistrict.text = "District: ${prefs.districtCode ?: "—"}"
            b.tvHomeStation.text = "Home Station: ${prefs.homeStation ?: "—"}"
            b.tvFrequentTrain.text = "Frequent Train: ${prefs.activeTrain ?: "—"}"
        }

        b.btnResetOnboarding.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                app.userPrefs.clearAll()
                runCatching { FirebaseAuth.getInstance().signOut() }
                Toast.makeText(requireContext(), "Onboarding reset", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                requireActivity().finish()
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
