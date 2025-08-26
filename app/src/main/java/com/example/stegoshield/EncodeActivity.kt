package com.example.stegoshield

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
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

class EncodeActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var drawerToggle: ActionBarDrawerToggle
    private lateinit var imageView: ImageView
    private lateinit var etMessage: EditText
    private lateinit var etEncryptionKey: EditText
    private lateinit var selectedImageUri: Uri
    private lateinit var selectedBitmap: Bitmap

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_encode)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawerLayout)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)

        drawerToggle = ActionBarDrawerToggle(this, drawerLayout, toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close)
        drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()

        navigationView.setNavigationItemSelectedListener(this)

        val headerView = navigationView.getHeaderView(0)
        val tvDrawerUsername = headerView.findViewById<TextView>(R.id.tvDrawerUsername)
        FirebaseAuth.getInstance().currentUser?.let {
            tvDrawerUsername.text = "Welcome, ${it.email}"
        }

        imageView = findViewById(R.id.imageView)
        etMessage = findViewById(R.id.etMessage)
        etEncryptionKey = findViewById(R.id.etEncryptionKey)

        val btnUploadImage = findViewById<Button>(R.id.btnUploadImage)
        val btnEncode = findViewById<Button>(R.id.btnEncode)

        btnUploadImage.setOnClickListener {
            selectImageFromGallery()
        }

        btnEncode.setOnClickListener {
            val message = etMessage.text.toString()
            val key = etEncryptionKey.text.toString()

            if (::selectedBitmap.isInitialized) {
                if (message.isNotEmpty() && key.isNotEmpty()) {
                    encodeMessageIntoImage(message, key)
                } else {
                    Toast.makeText(this, "Please enter both message and key", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please upload an image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun selectImageFromGallery() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data!!
            val inputStream: InputStream? = contentResolver.openInputStream(selectedImageUri)
            selectedBitmap = BitmapFactory.decodeStream(inputStream)
            imageView.setImageBitmap(selectedBitmap)
        }
    }

    private fun encodeMessageIntoImage(message: String, key: String) {
        val encryptedMessage = EncryptionUtils.encrypt(message, key)

        if (encryptedMessage != null) {
            val encodedBitmap = addMessageToBitmap(selectedBitmap, encryptedMessage)
            if (encodedBitmap != null) {
                saveEncodedImageToGallery(encodedBitmap)
            } else {
                Toast.makeText(this, "Failed to encode image", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Encryption failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addMessageToBitmap(bitmap: Bitmap, message: String): Bitmap? {
        return try {
            val mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
            val messageBytes = message.toByteArray(Charsets.UTF_8)

            val length = messageBytes.size
            for (i in 0 until 4) {
                val red = (length shr (8 * i)) and 0xFF
                val pixelColor = Color.argb(255, red, 0, 0)
                mutableBitmap.setPixel(i, 0, pixelColor)
            }

            var byteIndex = 0
            for (y in 1 until mutableBitmap.height) {
                for (x in 0 until mutableBitmap.width) {
                    if (byteIndex >= messageBytes.size) break
                    val originalPixel = mutableBitmap.getPixel(x, y)
                    val green = Color.green(originalPixel)
                    val blue = Color.blue(originalPixel)
                    val red = messageBytes[byteIndex].toInt() and 0xFF
                    val encodedColor = Color.argb(255, red, green, blue)
                    mutableBitmap.setPixel(x, y, encodedColor)
                    byteIndex++
                }
            }
            mutableBitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveEncodedImageToGallery(bitmap: Bitmap) {
        val fileName = "encoded_${System.currentTimeMillis()}.png"
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/StegoShield")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        if (imageUri != null) {
            try {
                contentResolver.openOutputStream(imageUri)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(imageUri, contentValues, null, null)
                Toast.makeText(this, "Message encrypted and hidden in image!", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Error saving image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Failed to save image.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> startActivity(Intent(this, HomeActivity::class.java))
            R.id.nav_profile -> startActivity(Intent(this, ProfileActivity::class.java))
            R.id.nav_encoded_list -> startActivity(Intent(this, ViewEncodedImageActivity::class.java))
            R.id.nav_about -> startActivity(Intent(this, AboutAppActivity::class.java))
            R.id.nav_logout -> {
                FirebaseAuth.getInstance().signOut()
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
