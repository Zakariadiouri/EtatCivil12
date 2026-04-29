package com.morocco.etatcivil.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.morocco.etatcivil.databinding.FragmentAdminDetailBinding
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.model.StatutDemande
import com.morocco.etatcivil.utils.DateUtils
import com.morocco.etatcivil.utils.GlideHelper
import com.morocco.etatcivil.utils.hide
import com.morocco.etatcivil.utils.show
import com.morocco.etatcivil.utils.snackbar
import com.morocco.etatcivil.utils.toast
import com.morocco.etatcivil.viewmodel.AdminViewModel
import com.morocco.etatcivil.viewmodel.DemandeViewModel

/**
 * Admin detail view with actions to validate, process, or reject a demande.
 */
class AdminDetailFragment : Fragment() {

    private var _binding: FragmentAdminDetailBinding? = null
    private val binding get() = _binding!!
    private val demandeViewModel: DemandeViewModel by activityViewModels()
    private val adminViewModel: AdminViewModel by activityViewModels()
    private var currentDemandeId: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
    }

    private fun setupObservers() {
        demandeViewModel.selectedDemande.observe(viewLifecycleOwner) { demande ->
            demande ?: return@observe
            currentDemandeId = demande.id

            with(binding) {
                tvNomComplet.text = "${demande.prenom} ${demande.nom}"
                tvEmail.text = demande.userEmail
                tvDateNaissance.text = demande.dateNaissance
                tvLieuNaissance.text = demande.lieuNaissance.ifBlank { "—" }
                tvNomPere.text = demande.nomPere
                tvNomMere.text = demande.nomMere
                tvCopies.text = "${demande.copies} copie(s)"
                tvCin.text = demande.cinNumber.ifBlank { "—" }

                demande.dateDemande?.let { tvDateDemande.text = DateUtils.formatTimestamp(it) }

                chipStatut.text = StatutDemande.getLabel(demande.statut)
                val color = when (demande.statut) {
                    StatutDemande.EN_ATTENTE -> com.morocco.etatcivil.R.color.status_pending
                    StatutDemande.EN_COURS -> com.morocco.etatcivil.R.color.status_processing
                    StatutDemande.VALIDEE -> com.morocco.etatcivil.R.color.status_validated
                    StatutDemande.REJETEE -> com.morocco.etatcivil.R.color.status_rejected
                    else -> com.morocco.etatcivil.R.color.status_pending
                }
                chipStatut.setChipBackgroundColorResource(color)

                if (demande.cinImage.isNotBlank()) {
                    GlideHelper.loadCinImage(requireContext(), demande.cinImage, ivCin)
                    ivCin.show()
                }

                // Show action buttons based on current status
                val canProcess = demande.statut == StatutDemande.EN_ATTENTE ||
                                 demande.statut == StatutDemande.EN_COURS
                btnValider.isEnabled = canProcess
                btnRejeter.isEnabled = canProcess
                btnEnCours.isEnabled = demande.statut == StatutDemande.EN_ATTENTE

                btnValider.setOnClickListener { confirmAction(StatutDemande.VALIDEE) }
                btnRejeter.setOnClickListener { confirmAction(StatutDemande.REJETEE) }
                btnEnCours.setOnClickListener {
                    adminViewModel.updateStatut(currentDemandeId, StatutDemande.EN_COURS)
                }
            }
        }

        adminViewModel.updateState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.progressBar.show()
                is Resource.Success -> {
                    binding.progressBar.hide()
                    toast("Statut mis à jour!")
                    adminViewModel.loadStats()
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.root.snackbar(resource.message)
                }
            }
        }
    }

    private fun confirmAction(statut: String) {
        val label = StatutDemande.getLabel(statut)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Confirmer l'action")
            .setMessage("Voulez-vous marquer cette demande comme \"$label\" ?")
            .setPositiveButton("Confirmer") { _, _ ->
                val commentaire = binding.etCommentaire.text.toString().trim()
                adminViewModel.updateStatut(currentDemandeId, statut, commentaire)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
