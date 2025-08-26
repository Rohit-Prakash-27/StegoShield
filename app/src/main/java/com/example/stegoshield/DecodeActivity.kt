package com.example.stegoshield

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import java.io.InputStream

class DecodeActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var ivDecodedImage: ImageView
    private lateinit var etDecryptionKey: EditText
    private lateinit var tvDecodedMessage: TextView
    private lateinit var selectedImageUri: Uri

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var drawerToggle: ActionBarDrawerToggle
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_decode)

        auth = FirebaseAuth.getInstance()

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawerLayout)
        drawerToggle = ActionBarDrawerToggle(this, drawerLayout, toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()

        val navigationView = findViewById<NavigationView>(R.id.navigationView)
        navigationView.setNavigationItemSelectedListener(this)

        val headerView = navigationView.getHeaderView(0)
        val tvDrawerUsername = headerView.findViewById<TextView>(R.id.tvDrawerUsername)
        auth.currentUser?.let {
            tvDrawerUsername.text = "Welcome, ${it.email}"
        }

        ivDecodedImage = findViewById(R.id.ivDecodedImage)
        etDecryptionKey = findViewById(R.id.etDecryptionKey)
        tvDecodedMessage = findViewById(R.id.tvDecodedMessage)

        findViewById<Button>(R.id.btnSelectEncodedImage).setOnClickListener {
            selectEncodedImageFromGallery()
        }

        findViewById<Button>(R.id.btnDecode).setOnClickListener {
            val key = etDecryptionKey.text.toString()
            if (key.isNotEmpty()) {
                decodeMessageFromImage(key)
            } else {
                Toast.makeText(this, "Please enter decryption key", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun selectEncodedImageFromGallery() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        startActivityForResult(intent, 200)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 200 && resultCode == RESULT_OK) {
            selectedImageUri = data?.data!!
            ivDecodedImage.setImageURI(selectedImageUri)
        }
    }

    private fun decodeMessageFromImage(key: String) {
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(selectedImageUri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val encodedMessage = StegoUtils.extractMessageFromBitmap(bitmap)

            if (encodedMessage.isNullOrEmpty()) {
                Toast.makeText(this, "No encoded message found in the image", Toast.LENGTH_SHORT).show()
                return
            }

            Log.d("DecodeActivity", "Extracted Encoded Message: $encodedMessage")

            val decryptedMessage = EncryptionUtils.decrypt(encodedMessage, key)

            if (decryptedMessage != null) {
                tvDecodedMessage.text = "Decoded Message: $decryptedMessage"
            } else {
                Toast.makeText(this, "Decryption failed", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error decoding image", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> startActivity(Intent(this, HomeActivity::class.java))
            R.id.nav_profile -> startActivity(Intent(this, ProfileActivity::class.java))
            R.id.nav_encoded_list -> startActivity(Intent(this, ViewEncodedImageActivity::class.java))
            R.id.nav_about -> startActivity(Intent(this, AboutAppActivity::class.java))
            R.id.nav_logout -> {
                auth.signOut()
                Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
