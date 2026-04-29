package com.morocco.etatcivil.ui.citizen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.morocco.etatcivil.databinding.FragmentRequestDetailBinding
import com.morocco.etatcivil.model.StatutDemande
import com.morocco.etatcivil.utils.DateUtils
import com.morocco.etatcivil.utils.GlideHelper
import com.morocco.etatcivil.utils.hide
import com.morocco.etatcivil.utils.show
import com.morocco.etatcivil.viewmodel.DemandeViewModel

/**
 * Read-only view of a citizen's demande details including status and CIN image.
 */
class RequestDetailFragment : Fragment() {

    private var _binding: FragmentRequestDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DemandeViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRequestDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.selectedDemande.observe(viewLifecycleOwner) { demande ->
            demande ?: return@observe
            with(binding) {
                tvNom.text = "${demande.prenom} ${demande.nom}"
                tvDateNaissance.text = demande.dateNaissance
                tvLieuNaissance.text = demande.lieuNaissance.ifBlank { "Non renseigné" }
                tvNomPere.text = demande.nomPere
                tvNomMere.text = demande.nomMere
                tvCopies.text = "${demande.copies} copie(s)"
                tvCinNumber.text = demande.cinNumber.ifBlank { "Non renseigné" }

                val label = StatutDemande.getLabel(demande.statut)
                chipStatut.text = label
                val color = when (demande.statut) {
                    StatutDemande.EN_ATTENTE -> com.morocco.etatcivil.R.color.status_pending
                    StatutDemande.EN_COURS -> com.morocco.etatcivil.R.color.status_processing
                    StatutDemande.VALIDEE -> com.morocco.etatcivil.R.color.status_validated
                    StatutDemande.REJETEE -> com.morocco.etatcivil.R.color.status_rejected
                    else -> com.morocco.etatcivil.R.color.status_pending
                }
                chipStatut.setChipBackgroundColorResource(color)

                demande.dateDemande?.let {
                    tvDateDemande.text = DateUtils.formatTimestamp(it)
                }

                if (demande.commentaireAdmin.isNotBlank()) {
                    tvCommentaire.text = demande.commentaireAdmin
                    cardCommentaire.show()
                } else {
                    cardCommentaire.hide()
                }

                if (demande.cinImage.isNotBlank()) {
                    GlideHelper.loadCinImage(requireContext(), demande.cinImage, ivCin)
                    ivCin.show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
