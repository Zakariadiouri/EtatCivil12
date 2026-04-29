package com.morocco.etatcivil.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.morocco.etatcivil.R
import com.morocco.etatcivil.databinding.ActivityAdminBinding
import com.morocco.etatcivil.ui.auth.AuthActivity

/**
 * Host activity for the admin panel with its own navigation graph.
 */
class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.admin_nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfig = AppBarConfiguration(
            setOf(R.id.adminDashboardFragment)
        )
        binding.toolbar.setupWithNavController(navController, appBarConfig)
    }

    fun logout() {
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
