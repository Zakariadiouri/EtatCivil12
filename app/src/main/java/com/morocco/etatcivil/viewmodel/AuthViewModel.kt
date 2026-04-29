package com.morocco.etatcivil.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.model.User
import com.morocco.etatcivil.repository.AuthRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for authentication screens (Login & Register).
 * Exposes LiveData states consumed by AuthActivity fragments.
 */
class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginState = MutableLiveData<Resource<FirebaseUser>>()
    val loginState: LiveData<Resource<FirebaseUser>> = _loginState

    private val _registerState = MutableLiveData<Resource<FirebaseUser>>()
    val registerState: LiveData<Resource<FirebaseUser>> = _registerState

    private val _userProfile = MutableLiveData<Resource<User>>()
    val userProfile: LiveData<Resource<User>> = _userProfile

    private val _isAdmin = MutableLiveData<Boolean>()
    val isAdmin: LiveData<Boolean> = _isAdmin

    val currentUser get() = repository.currentUser
    val isLoggedIn get() = repository.isLoggedIn

    fun login(email: String, password: String) {
        _loginState.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.login(email, password)
            _loginState.value = result
            if (result is Resource.Success) {
                checkAdminStatus(result.data.uid)
            }
        }
    }

    fun register(email: String, password: String, displayName: String, phone: String) {
        _registerState.value = Resource.Loading
        viewModelScope.launch {
            _registerState.value = repository.register(email, password, displayName, phone)
        }
    }

    fun checkAdminStatus(uid: String) {
        viewModelScope.launch {
            _isAdmin.value = repository.isAdmin(uid)
        }
    }

    fun loadUserProfile() {
        val uid = repository.currentUser?.uid ?: return
        _userProfile.value = Resource.Loading
        viewModelScope.launch {
            _userProfile.value = repository.getUserProfile(uid)
        }
    }

    fun logout() = repository.logout()
}
