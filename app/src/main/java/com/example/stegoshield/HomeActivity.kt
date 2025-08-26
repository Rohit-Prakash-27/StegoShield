package com.example.stegoshield

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth

class HomeActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var auth: FirebaseAuth
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var drawerToggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()

        // Setup Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Setup Drawer Layout
        drawerLayout = findViewById(R.id.drawerLayout)
        drawerToggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()

        // Setup Navigation View
        val navigationView = findViewById<NavigationView>(R.id.navigationView)
        navigationView.setNavigationItemSelectedListener(this)

        // Main content buttons
        val welcomeText = findViewById<TextView>(R.id.tvWelcome)
        val encodeButton = findViewById<Button>(R.id.btnEncode)
        val decodeButton = findViewById<Button>(R.id.btnDecode)
        val headerView = navigationView.getHeaderView(0)
        val tvDrawerUsername = headerView.findViewById<TextView>(R.id.tvDrawerUsername)

        val user = FirebaseAuth.getInstance().currentUser
        user?.let {
            tvDrawerUsername.text = "Welcome, ${it.email}"  // or it.displayName
        }

        // Encode
        encodeButton.setOnClickListener {
            startActivity(Intent(this, EncodeActivity::class.java))
        }

        // Decode
        decodeButton.setOnClickListener {
            startActivity(Intent(this, DecodeActivity::class.java))
        }
    }

    // Handle drawer item clicks
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> {
                startActivity(Intent(this, HomeActivity::class.java))
            }
            R.id.nav_profile -> {
                startActivity(Intent(this, ProfileActivity::class.java))
            }
            R.id.nav_encoded_list -> {
                startActivity(Intent(this, ViewEncodedImageActivity::class.java))
            }
            R.id.nav_about -> {
                startActivity(Intent(this, AboutAppActivity::class.java))
            }
            R.id.nav_logout -> {
                performLogout()
            }
        }

        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun performLogout() {
        auth.signOut()
        Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
