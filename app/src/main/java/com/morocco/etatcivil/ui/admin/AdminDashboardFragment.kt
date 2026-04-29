package com.morocco.etatcivil.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.morocco.etatcivil.R
import com.morocco.etatcivil.adapters.DemandeAdapter
import com.morocco.etatcivil.databinding.FragmentAdminDashboardBinding
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.utils.hide
import com.morocco.etatcivil.utils.show
import com.morocco.etatcivil.utils.snackbar
import com.morocco.etatcivil.viewmodel.AdminViewModel
import com.morocco.etatcivil.viewmodel.DemandeViewModel

/**
 * Admin dashboard showing all citizen requests with statistics overview.
 */
class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!
    private val adminViewModel: AdminViewModel by activityViewModels()
    private val demandeViewModel: DemandeViewModel by activityViewModels()
    private lateinit var adapter: DemandeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adminViewModel.loadStats()
        setupRecyclerView()
        setupObservers()

        binding.btnLogout.setOnClickListener {
            com.morocco.etatcivil.repository.AuthRepository().logout()
            (requireActivity() as AdminActivity).logout()
        }
    }

    private fun setupRecyclerView() {
        adapter = DemandeAdapter(
            onItemClick = { demande ->
                demandeViewModel.setSelectedDemande(demande)
                findNavController().navigate(R.id.action_adminDashboardFragment_to_adminDetailFragment)
            },
            isAdmin = true
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = this@AdminDashboardFragment.adapter
        }
    }

    private fun setupObservers() {
        adminViewModel.stats.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val stats = resource.data
                binding.tvTotal.text = stats["total"].toString()
                binding.tvEnAttente.text = stats["en_attente"].toString()
                binding.tvEnCours.text = stats["en_cours"].toString()
                binding.tvValidees.text = stats["validee"].toString()
                binding.tvRejetees.text = stats["rejetee"].toString()
            }
        }

        adminViewModel.allDemandes.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.progressBar.show()
                is Resource.Success -> {
                    binding.progressBar.hide()
                    adapter.submitList(resource.data)
                    if (resource.data.isEmpty()) binding.tvEmpty.show()
                    else binding.tvEmpty.hide()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.root.snackbar(resource.message)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
