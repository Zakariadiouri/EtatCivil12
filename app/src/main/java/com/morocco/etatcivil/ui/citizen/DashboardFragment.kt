package com.morocco.etatcivil.ui.citizen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.morocco.etatcivil.R
import com.morocco.etatcivil.databinding.FragmentDashboardBinding
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.model.StatutDemande
import com.morocco.etatcivil.viewmodel.AuthViewModel
import com.morocco.etatcivil.viewmodel.DemandeViewModel

/**
 * Citizen dashboard showing summary statistics and quick actions.
 */
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val demandeViewModel: DemandeViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authViewModel.loadUserProfile()
        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnNewDemande.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_newDemandeFragment)
        }
        binding.btnMyDemandes.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_requestsListFragment)
        }
        binding.btnLogout.setOnClickListener {
            authViewModel.logout()
            (requireActivity() as MainActivity).logout()
        }
    }

    private fun setupObservers() {
        authViewModel.userProfile.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                binding.tvWelcome.text = "Bienvenue, ${resource.data.displayName}"
            }
        }

        demandeViewModel.myDemandes.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val list = resource.data
                binding.tvTotalDemandes.text = list.size.toString()
                binding.tvEnAttente.text = list.count { it.statut == StatutDemande.EN_ATTENTE }.toString()
                binding.tvValidees.text = list.count { it.statut == StatutDemande.VALIDEE }.toString()
                binding.tvRejetees.text = list.count { it.statut == StatutDemande.REJETEE }.toString()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
