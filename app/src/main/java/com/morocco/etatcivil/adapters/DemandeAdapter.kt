package com.morocco.etatcivil.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.morocco.etatcivil.R
import com.morocco.etatcivil.databinding.ItemDemandeBinding
import com.morocco.etatcivil.model.Demande
import com.morocco.etatcivil.model.StatutDemande
import com.morocco.etatcivil.utils.DateUtils

/**
 * RecyclerView ListAdapter for displaying demandes with DiffUtil for efficient updates.
 * Supports click callbacks for citizen and admin views.
 */
class DemandeAdapter(
    private val onItemClick: (Demande) -> Unit,
    private val isAdmin: Boolean = false
) : ListAdapter<Demande, DemandeAdapter.DemandeViewHolder>(DemandeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DemandeViewHolder {
        val binding = ItemDemandeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DemandeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DemandeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DemandeViewHolder(
        private val binding: ItemDemandeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(demande: Demande) {
            with(binding) {
                tvNomComplet.text = "${demande.prenom} ${demande.nom}"
                tvDateNaissance.text = "Né(e) le: ${demande.dateNaissance}"
                tvCopies.text = "${demande.copies} copie(s)"
                tvDateDemande.text = demande.dateDemande?.let {
                    DateUtils.formatTimestamp(it)
                } ?: "Date inconnue"

                val statutLabel = StatutDemande.getLabel(demande.statut)
                chipStatut.text = statutLabel

                val color = when (demande.statut) {
                    StatutDemande.EN_ATTENTE -> R.color.status_pending
                    StatutDemande.EN_COURS -> R.color.status_processing
                    StatutDemande.VALIDEE -> R.color.status_validated
                    StatutDemande.REJETEE -> R.color.status_rejected
                    else -> R.color.status_pending
                }
                chipStatut.setChipBackgroundColorResource(color)

                if (isAdmin) {
                    tvUserEmail.text = demande.userEmail
                    tvUserEmail.visibility = android.view.View.VISIBLE
                }

                root.setOnClickListener { onItemClick(demande) }
            }
        }
    }

    class DemandeDiffCallback : DiffUtil.ItemCallback<Demande>() {
        override fun areItemsTheSame(oldItem: Demande, newItem: Demande) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Demande, newItem: Demande) =
            oldItem == newItem
    }
}
