package com.morocco.etatcivil.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.morocco.etatcivil.model.Demande
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.repository.DemandeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for citizen demande screens.
 * Manages form state, upload progress, and real-time status updates.
 */
class DemandeViewModel : ViewModel() {

    private val repository = DemandeRepository()

    val myDemandes = repository.getMyDemandes().asLiveData()

    private val _createState = MutableLiveData<Resource<String>>()
    val createState: LiveData<Resource<String>> = _createState

    private val _uploadState = MutableLiveData<Resource<String>>()
    val uploadState: LiveData<Resource<String>> = _uploadState

    private val _selectedDemande = MutableLiveData<Demande?>()
    val selectedDemande: LiveData<Demande?> = _selectedDemande

    // OCR extracted data
    private val _ocrData = MutableLiveData<Map<String, String>>()
    val ocrData: LiveData<Map<String, String>> = _ocrData

    // Uploaded CIN image URL
    var cinImageUrl: String = ""

    fun createDemande(demande: Demande) {
        _createState.value = Resource.Loading
        viewModelScope.launch {
            _createState.value = repository.createDemande(demande.copy(cinImage = cinImageUrl))
        }
    }

    fun uploadCinImage(uri: Uri) {
        _uploadState.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.uploadCinImage(uri)
            _uploadState.value = result
            if (result is Resource.Success) {
                cinImageUrl = result.data
            }
        }
    }

    fun setSelectedDemande(demande: Demande) {
        _selectedDemande.value = demande
    }

    fun setOcrData(data: Map<String, String>) {
        _ocrData.value = data
    }

    fun resetCreateState() {
        _createState.value = null
    }
}
