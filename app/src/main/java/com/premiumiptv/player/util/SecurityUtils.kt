package com.premiumiptv.player.util

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Simple encryption helpers for storing sensitive credentials locally.
 * Uses AndroidX Security Crypto for EncryptedSharedPreferences + AES-GCM for passwords.
 */
object SecurityUtils {

    private const val PREFS_NAME = "encrypted_prefs"
    private const val KEY_ALIAS = "premium_iptv_master"

    fun createEncryptedPrefs(context: Context) =
        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

    /**
     * Encrypt a password using a derived key from a device-specific seed.
     * For production, prefer EncryptedSharedPreferences or Android Keystore directly.
     */
    fun encryptPassword(plain: String, seed: String): String {
        val key = deriveKey(seed)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"))
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val combined = iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decryptPassword(encryptedBase64: String, seed: String): String {
        val combined = Base64.decode(encryptedBase64, Base64.NO_WRAP)
        val iv = combined.copyOfRange(0, 12)
        val encrypted = combined.copyOfRange(12, combined.size)
        val key = deriveKey(seed)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    private fun deriveKey(seed: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(seed.toByteArray(Charsets.UTF_8)).copyOf(16) // AES-128
    }
}
