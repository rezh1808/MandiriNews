package com.example.news

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.news.databinding.ActivityMainBinding
import com.example.news.ui.fragment.HomeFragment
import com.example.news.ui.fragment.ProfileFragment
import com.example.news.ui.fragment.SavedFragment
import com.example.news.ui.fragment.SearchFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load HomeFragment on first launch
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home    -> { loadFragment(HomeFragment());    true }
                R.id.nav_search  -> { loadFragment(SearchFragment());  true }
                R.id.nav_saved   -> { loadFragment(SavedFragment());   true }
                R.id.nav_profile -> { loadFragment(ProfileFragment()); true }
                else             -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}