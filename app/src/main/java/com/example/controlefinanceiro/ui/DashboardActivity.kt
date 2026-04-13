package com.example.controlefinanceiro.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.controlefinanceiro.R
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardActivity : AppCompatActivity() {

    private var userId: Int = -1
    private lateinit var bottomNav: BottomNavigationView
    private var currentFragment: Fragment? = null
    private var currentFragmentTag: String? = null

    companion object {
        private const val TAG = "DashboardActivity"
        private const val FRAGMENT_HOME = "fragment_home"
        private const val FRAGMENT_STATEMENT = "fragment_statement"
        private const val FRAGMENT_STATS = "fragment_stats"
        private const val CURRENT_FRAGMENT_TAG = "current_fragment_tag"
    }

    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Refresh current fragment if it's TransactionsFragment
            if (currentFragment is TransactionsFragment) {
                (currentFragment as? TransactionsFragment)?.updateUIForSelectedMonth()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        userId = intent.getIntExtra("USER_ID", -1)
        if (userId == -1) {
            Log.e(TAG, "USER_ID não foi passado!")
            finish()
            return
        }

        // Setup toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Finance Control"

        // Setup bottom navigation
        bottomNav = findViewById(R.id.bottomNavigation)
        setupBottomNavigation()

        // Restore fragment state or load initial fragment
        if (savedInstanceState == null) {
            loadFragment(FRAGMENT_HOME, R.id.nav_home)
        } else {
            currentFragmentTag = savedInstanceState.getString(CURRENT_FRAGMENT_TAG, FRAGMENT_HOME)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CURRENT_FRAGMENT_TAG, currentFragmentTag)
    }

    private fun setupBottomNavigation() {
        bottomNav.setOnItemSelectedListener { menuItem ->
            try {
                when (menuItem.itemId) {
                    R.id.nav_home -> {
                        loadFragment(FRAGMENT_HOME, R.id.nav_home)
                        true
                    }
                    R.id.nav_transactions -> {
                        loadFragment(FRAGMENT_STATEMENT, R.id.nav_transactions)
                        true
                    }
                    R.id.nav_stats -> {
                        loadFragment(FRAGMENT_STATS, R.id.nav_stats)
                        true
                    }
                    R.id.nav_profile -> {
                        openSettingsActivity()
                        true
                    }
                    else -> {
                        Log.w(TAG, "Unknown menu item: ${menuItem.itemId}")
                        false
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Erro ao processar menu item", e)
                false
            }
        }
    }

    private fun loadFragment(fragmentTag: String, menuItemId: Int) {
        try {
            // Verificar se já é o fragmento atual
            if (currentFragmentTag == fragmentTag) {
                Log.d(TAG, "Fragment $fragmentTag já está carregado")
                return
            }

            currentFragmentTag = fragmentTag
            val fragment = createFragment(fragmentTag)

            supportFragmentManager.commit {
                setReorderingAllowed(true)
                replace(R.id.fragmentContainer, fragment, fragmentTag)
                addToBackStack(fragmentTag)
            }

            currentFragment = fragment
            Log.d(TAG, "Fragment carregado: $fragmentTag")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao carregar fragmento $fragmentTag", e)
            showErrorMessage()
        }
    }

    private fun createFragment(fragmentTag: String): Fragment {
        return when (fragmentTag) {
            FRAGMENT_HOME -> {
                TransactionsFragment().apply {
                    arguments = Bundle().apply {
                        putInt("USER_ID", userId)
                        putBoolean("IS_HOME_VIEW", true)
                    }
                }
            }
            FRAGMENT_STATEMENT -> {
                StatementFragment().apply {
                    arguments = Bundle().apply {
                        putInt("USER_ID", userId)
                    }
                }
            }
            FRAGMENT_STATS -> {
                CryptoFragment()
            }
            else -> TransactionsFragment().apply {
                arguments = Bundle().apply {
                    putInt("USER_ID", userId)
                    putBoolean("IS_HOME_VIEW", true)
                }
            }
        }
    }

    private fun openSettingsActivity() {
        try {
            val intent = Intent(this, SettingsActivity::class.java).apply {
                putExtra("USER_ID", userId)
            }
            settingsLauncher.launch(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao abrir SettingsActivity", e)
            showErrorMessage()
        }
    }

    private fun showErrorMessage() {
        // Você pode adicionar um toast ou snackbar aqui
        Log.e(TAG, "Erro ao processar ação")
    }

    override fun onBackPressed() {
        if (supportFragmentManager.backStackEntryCount > 1) {
            supportFragmentManager.popBackStack()
            currentFragmentTag = supportFragmentManager.getBackStackEntryAt(
                supportFragmentManager.backStackEntryCount - 1
            ).name
            updateBottomNavSelection()
        } else {
            super.onBackPressed()
        }
    }

    private fun updateBottomNavSelection() {
        val menuItemId = when (currentFragmentTag) {
            FRAGMENT_HOME -> R.id.nav_home
            FRAGMENT_STATEMENT -> R.id.nav_transactions
            FRAGMENT_STATS -> R.id.nav_stats
            else -> R.id.nav_home
        }
        bottomNav.selectedItemId = menuItemId
    }
}
