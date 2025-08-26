package com.example.stegoshield

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class ViewEncodedImageActivity : AppCompatActivity() {

    private lateinit var gridViewEncodedImages: GridView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_viewencoded)

        gridViewEncodedImages = findViewById(R.id.gridViewEncodedImages)

        val imageUris = getEncodedImages()

        if (imageUris.isNotEmpty()) {
            val adapter = EncodedImageAdapter(this, imageUris)
            gridViewEncodedImages.adapter = adapter
        } else {
            Toast.makeText(this, "No encoded images found!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getEncodedImages(): List<Uri> {
        val uriList = mutableListOf<Uri>()

        val projection = arrayOf(MediaStore.Images.Media._ID)
        val selection = "${MediaStore.Images.Media.RELATIVE_PATH} = ?"
        val selectionArgs = arrayOf("Pictures/StegoShield/") // Important: trailing slash!

        val cursor = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )

        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val contentUri = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id.toString()
                )
                uriList.add(contentUri)
            }
        }

        return uriList
    }

    inner class EncodedImageAdapter(context: Context, private val imageUris: List<Uri>) :
        ArrayAdapter<Uri>(context, 0, imageUris) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val imageView = convertView as? ImageView ?: ImageView(context).apply {
                layoutParams = ViewGroup.LayoutParams(400, 400)
                scaleType = ImageView.ScaleType.CENTER_CROP
                setPadding(8, 8, 8, 8)
            }

            val uri = imageUris[position]

            Glide.with(context).load(uri).into(imageView)

            imageView.setOnClickListener {
                val intent = Intent(context, FullscreenImageActivity::class.java)
                intent.putExtra("imageUri", uri.toString())
                context.startActivity(intent)
            }

            imageView.setOnLongClickListener {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_STREAM, uri)
                    type = "image/png"
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                true
            }

            return imageView
        }
    }
}
