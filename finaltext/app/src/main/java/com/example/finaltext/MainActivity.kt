package com.example.finaltext

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.finaltext.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var appStartTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appStartTime = System.currentTimeMillis()

        setupBottomNavigation()

        // 預設顯示買書 (BookListFragment)
        if (savedInstanceState == null) {
            loadFragment(BookListFragment())
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavView.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_buy -> BookListFragment()
                R.id.nav_upload -> UploadFragment()
                R.id.nav_timer -> FocusTimerFragment()
                R.id.nav_chat -> ChatListFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> BookListFragment()
            }
            loadFragment(fragment)
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        val duration = (System.currentTimeMillis() - appStartTime) / 1000
        val dbHelper = com.example.finaltext.data.DatabaseHelper(this)
        dbHelper.logPageUsage("App_Total", duration)
    }
}
