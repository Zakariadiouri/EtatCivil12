package com.morocco.etatcivil.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.morocco.etatcivil.databinding.FragmentRegisterBinding
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.utils.hide
import com.morocco.etatcivil.utils.show
import com.morocco.etatcivil.utils.snackbar
import com.morocco.etatcivil.viewmodel.AuthViewModel

/**
 * Registration screen fragment. Creates new citizen accounts via Firebase Auth.
 */
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()

        binding.btnRegister.setOnClickListener {
            val name = binding.etFullName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirm = binding.etConfirmPassword.text.toString().trim()

            when {
                name.isBlank() -> binding.root.snackbar("Le nom complet est requis")
                email.isBlank() -> binding.root.snackbar("L'email est requis")
                password.length < 6 -> binding.root.snackbar("Mot de passe trop court")
                password != confirm -> binding.root.snackbar("Les mots de passe ne correspondent pas")
                else -> authViewModel.register(email, password, name, phone)
            }
        }

        binding.tvLogin.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupObservers() {
        authViewModel.registerState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnRegister.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    binding.root.snackbar("Compte créé avec succès!")
                    val activity = requireActivity() as AuthActivity
                    activity.navigateToMain()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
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
