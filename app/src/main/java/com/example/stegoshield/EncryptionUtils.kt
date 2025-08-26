package com.example.stegoshield

import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import android.util.Base64
import android.util.Log

object EncryptionUtils {

    private const val SEPARATOR = "|||"
    private const val METHOD = "AES"

    fun encrypt(message: String, key: String): String? {
        return try {
            val secretKey = generateKey(key)
            val cipher = Cipher.getInstance("$METHOD/ECB/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val encryptedData = cipher.doFinal(message.toByteArray(Charsets.UTF_8))
            val base64Encrypted = Base64.encodeToString(encryptedData, Base64.DEFAULT)
            val encodedMessage = "$METHOD$SEPARATOR$base64Encrypted"
            Log.d("EncryptionUtils", "Encoded Message: $encodedMessage")
            encodedMessage
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun decrypt(encodedMessage: String, key: String): String? {
        return try {
            Log.d("EncryptionUtils", "Encoded Message to Decrypt: $encodedMessage")
            val parts = encodedMessage.split(SEPARATOR, limit = 2)
            if (parts.size != 2) {
                Log.e("EncryptionUtils", "Invalid encoded message format.")
                return null
            }

            val encryptedData = Base64.decode(parts[1], Base64.DEFAULT)
            val secretKey = generateKey(key)
            val cipher = Cipher.getInstance("$METHOD/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey)
            val decryptedData = cipher.doFinal(encryptedData)
            String(decryptedData, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("EncryptionUtils", "Decryption failed: ${e.message}")
            null
        }
    }

    private fun generateKey(key: String): SecretKey {
        val keySize = 16 // AES uses 128-bit (16 bytes) key
        val keyBytes = ByteArray(keySize)
        val inputBytes = key.toByteArray(Charsets.UTF_8)
        System.arraycopy(inputBytes, 0, keyBytes, 0, minOf(inputBytes.size, keyBytes.size))
        return SecretKeySpec(keyBytes, METHOD)
    }
}
