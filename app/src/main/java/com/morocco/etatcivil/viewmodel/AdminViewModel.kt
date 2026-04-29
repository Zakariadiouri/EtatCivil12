package com.morocco.etatcivil.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.repository.DemandeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the admin panel.
 * Provides real-time list of all demandes and status management.
 */
class AdminViewModel : ViewModel() {

    private val repository = DemandeRepository()

    val allDemandes = repository.getAllDemandes().asLiveData()

    private val _updateState = MutableLiveData<Resource<Unit>>()
    val updateState: LiveData<Resource<Unit>> = _updateState

    private val _stats = MutableLiveData<Resource<Map<String, Int>>>()
    val stats: LiveData<Resource<Map<String, Int>>> = _stats

    fun updateStatut(id: String, statut: String, commentaire: String = "") {
        _updateState.value = Resource.Loading
        viewModelScope.launch {
            _updateState.value = repository.updateStatut(id, statut, commentaire)
        }
    }

    fun loadStats() {
        _stats.value = Resource.Loading
        viewModelScope.launch {
            _stats.value = repository.getAdminStats()
        }
    }
}
