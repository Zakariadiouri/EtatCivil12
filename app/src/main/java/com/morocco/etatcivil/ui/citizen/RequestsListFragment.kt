package com.morocco.etatcivil.ui.citizen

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
import com.morocco.etatcivil.databinding.FragmentRequestsListBinding
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.utils.hide
import com.morocco.etatcivil.utils.show
import com.morocco.etatcivil.viewmodel.DemandeViewModel

/**
 * Fragment displaying citizen's own demandes in a RecyclerView with real-time updates.
 */
class RequestsListFragment : Fragment() {

    private var _binding: FragmentRequestsListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DemandeViewModel by activityViewModels()
    private lateinit var adapter: DemandeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRequestsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()

        binding.fabNewDemande.setOnClickListener {
            findNavController().navigate(R.id.action_requestsListFragment_to_newDemandeFragment)
        }

        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun setupRecyclerView() {
        adapter = DemandeAdapter(
            onItemClick = { demande ->
                viewModel.setSelectedDemande(demande)
                findNavController().navigate(R.id.action_requestsListFragment_to_requestDetailFragment)
            }
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = this@RequestsListFragment.adapter
        }
    }

    private fun setupObservers() {
        viewModel.myDemandes.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.tvEmpty.hide()
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    if (resource.data.isEmpty()) {
                        binding.tvEmpty.show()
                        binding.recyclerView.hide()
                    } else {
                        binding.tvEmpty.hide()
                        binding.recyclerView.show()
                        adapter.submitList(resource.data)
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.tvEmpty.text = resource.message
                    binding.tvEmpty.show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
