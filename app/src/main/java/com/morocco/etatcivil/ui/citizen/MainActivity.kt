package com.morocco.etatcivil.ui.citizen

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.morocco.etatcivil.R
import com.morocco.etatcivil.databinding.ActivityMainBinding
import com.morocco.etatcivil.ui.auth.AuthActivity

/**
 * Main citizen-facing activity. Hosts the bottom navigation and NavGraph.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.citizen_nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfig = AppBarConfiguration(
            setOf(R.id.dashboardFragment, R.id.requestsListFragment)
        )
        binding.toolbar.setupWithNavController(navController, appBarConfig)
        binding.bottomNavigation.setupWithNavController(navController)
    }

    fun logout() {
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
