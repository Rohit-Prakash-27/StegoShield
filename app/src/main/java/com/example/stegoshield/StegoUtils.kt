package com.example.stegoshield

import android.graphics.Bitmap
import android.graphics.Color

object StegoUtils {

    fun extractMessageFromBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height

        // Extract message length (first 4 pixels store the length in red channel)
        var messageLength = 0
        for (i in 0 until 4) {
            val pixel = bitmap.getPixel(i, 0)
            val red = Color.red(pixel)
            messageLength = messageLength or (red shl (8 * i))
        }

        if (messageLength <= 0 || messageLength > width * height) {
            return null // Invalid length
        }

        val messageBytes = ByteArray(messageLength)
        var byteIndex = 0

        for (y in 1 until height) {
            for (x in 0 until width) {
                if (byteIndex >= messageLength) break
                val pixel = bitmap.getPixel(x, y)
                messageBytes[byteIndex] = Color.red(pixel).toByte()
                byteIndex++
            }
            if (byteIndex >= messageLength) break
        }

        return String(messageBytes, Charsets.UTF_8)
    }
}
