package com.kitchensynch.app

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.kitchensynch.app.databinding.ActivityMainBinding
import com.kitchensynch.app.ui.product.ProductViewModel
import com.kitchensynch.app.ui.product.ServerSettingsDialogFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var viewModel: ProductViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        applySystemBarInsets()

        viewModel = ViewModelProvider(this)[ProductViewModel::class.java]

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.productListFragment, R.id.profileFragment)
        )

        binding.topAppBar.setupWithNavController(navController, appBarConfiguration)
        binding.bottomNavigation.setupWithNavController(navController)

        setupAppBarMenu()
        observeNavigationDestination()
    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.appBarLayout.updatePadding(top = systemBars.top)
            binding.bottomNavigation.updatePadding(bottom = systemBars.bottom)
            insets
        }
    }

    private fun setupAppBarMenu() {
        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_refresh -> {
                    viewModel.loadProducts()
                    true
                }

                R.id.action_server_settings -> {
                    ServerSettingsDialogFragment().show(
                        supportFragmentManager,
                        ServerSettingsDialogFragment.TAG
                    )
                    true
                }

                else -> false
            }
        }
    }

    private fun observeNavigationDestination() {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isProductList = destination.id == R.id.productListFragment
            val isTopLevel = isProductList || destination.id == R.id.profileFragment

            binding.bottomNavigation.visibility = if (isTopLevel) View.VISIBLE else View.GONE
            binding.bottomDivider.visibility = if (isTopLevel) View.VISIBLE else View.GONE

            binding.topAppBar.menu.findItem(R.id.action_refresh)?.isVisible = isProductList
            binding.topAppBar.menu.findItem(R.id.action_server_settings)?.isVisible = isProductList
        }
    }
}
