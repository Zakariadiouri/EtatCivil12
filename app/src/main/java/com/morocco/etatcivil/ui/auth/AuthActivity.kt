package com.morocco.etatcivil.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.morocco.etatcivil.R
import com.morocco.etatcivil.databinding.ActivityAuthBinding
import com.morocco.etatcivil.ui.admin.AdminActivity
import com.morocco.etatcivil.ui.citizen.MainActivity
import com.google.firebase.auth.FirebaseAuth

/**
 * Host activity for authentication flow.
 * Handles navigation between Login and Register fragments.
 */
class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- 1. هاد الجزء هو اللي كيدير الخدمة ديال الـ Role ---
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser != null) {
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

            firestore.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val isAdmin = document.getBoolean("admin") ?: false
                        if (isAdmin) {
                            navigateToAdmin()
                        } else {
                            navigateToMain()
                        }
                    } else {
                        navigateToMain()
                    }
                }
                .addOnFailureListener {
                    navigateToMain()
                }
            return // مهم بزاف باش ميكملش الكود اللي لتحت فاش كيكون المستخدم مسجل
        }
        // ----------------------------------------------------

        // --- 2. الكود العادي اللي كيبين واجهة الدخول (كيبقا هو هو) ---
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.auth_nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
    }
    fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    fun navigateToAdmin() {
        startActivity(Intent(this, AdminActivity::class.java))
        finish()
    }
}
