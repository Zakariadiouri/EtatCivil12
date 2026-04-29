package com.morocco.etatcivil.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.morocco.etatcivil.R
import com.morocco.etatcivil.databinding.FragmentLoginBinding
import com.morocco.etatcivil.model.Resource
import com.morocco.etatcivil.utils.ValidationUtils
import com.morocco.etatcivil.utils.hide
import com.morocco.etatcivil.utils.show
import com.morocco.etatcivil.utils.snackbar
import com.morocco.etatcivil.viewmodel.AuthViewModel

/**
 * Login screen fragment. Validates input and triggers Firebase authentication.
 */
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            val error = ValidationUtils.validateLoginForm(email, password)
            if (error != null) {
                binding.root.snackbar(error)
                return@setOnClickListener
            }
            authViewModel.login(email, password)
        }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isBlank()) {
                binding.root.snackbar("Entrez votre email d'abord")
            }
        }
    }

    private fun setupObservers() {
        authViewModel.loginState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnLogin.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    binding.root.snackbar(resource.message)
                }
            }
        }

        authViewModel.isAdmin.observe(viewLifecycleOwner) { isAdmin ->
            val activity = requireActivity() as AuthActivity
            if (isAdmin) activity.navigateToAdmin()
            else activity.navigateToMain()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
