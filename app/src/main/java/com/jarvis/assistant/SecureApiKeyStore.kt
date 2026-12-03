package com.jarvis.assistant

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Stores the API key encrypted with an AES key held by Android Keystore. */
class SecureApiKeyStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("jarvis_secure_settings", Context.MODE_PRIVATE)

    fun hasKey(): Boolean = preferences.contains(ENCRYPTED_KEY)

    fun saveApiKey(apiKey: String) {
        require(apiKey.isNotBlank()) { "La clave está vacía." }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val encrypted = cipher.doFinal(apiKey.trim().toByteArray(Charsets.UTF_8))
        val combined = cipher.iv + encrypted
        check(preferences.edit().putString(ENCRYPTED_KEY, Base64.encodeToString(combined, Base64.NO_WRAP)).commit()) {
            "No se pudo guardar la clave cifrada."
        }
    }

    fun readApiKey(): String? {
        val stored = preferences.getString(ENCRYPTED_KEY, null) ?: return null
        val combined = Base64.decode(stored, Base64.NO_WRAP)
        require(combined.size > IV_LENGTH) { "La clave guardada está dañada." }
        val iv = combined.copyOfRange(0, IV_LENGTH)
        val encrypted = combined.copyOfRange(IV_LENGTH, combined.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(TAG_LENGTH_BITS, iv))
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    fun clearApiKey() {
        preferences.edit().remove(ENCRYPTED_KEY).apply()
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "jarvis_gemini_api_key"
        const val ENCRYPTED_KEY = "gemini_api_key_encrypted"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_LENGTH = 12
        const val TAG_LENGTH_BITS = 128
    }
}
