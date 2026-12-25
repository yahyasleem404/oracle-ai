package com.yahyasleem.oracle.data.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.yahyasleem.oracle.domain.ai.ApiKeyStore
import com.yahyasleem.oracle.domain.ai.SelectedModelStore
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts API keys with an Android Keystore-backed AES-GCM key and stores
 * only ciphertext (plus the GCM IV) in application-private preferences.
 * The preferences file is excluded from backup/device-transfer by the
 * manifest backup rules; the Keystore key itself never leaves the device
 * keystore. Plaintext keys are never logged or returned to UI state.
 */
interface ApiKeyCipher {
    fun encrypt(plaintext: String): String

    fun decrypt(payload: String): String?
}

/** AES-256-GCM with a non-exportable Android Keystore key. */
class AndroidKeystoreApiKeyCipher : ApiKeyCipher {
    override fun encrypt(plaintext: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val iv = cipher.iv
        return PAYLOAD_PREFIX + ":" + encode(iv) + ":" + encode(ciphertext)
    }

    override fun decrypt(payload: String): String? {
        return try {
            val parts = payload.split(":")
            if (parts.size != 3 || parts[0] != PAYLOAD_PREFIX) return null
            val iv = decode(parts[1])
            val ciphertext = decode(parts[2])
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(GCM_TAG_BITS, iv),
            )
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
        keyStore.load(null)
        val existing = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private fun encode(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)

    private fun decode(value: String): ByteArray = Base64.decode(value, Base64.NO_WRAP)

    private companion object {
        const val KEY_ALIAS = "oracle_openrouter_api_key"
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
        const val PAYLOAD_PREFIX = "v1"
    }
}

/**
 * Stores the encrypted API key in [SECURE_PREFS_NAME] (excluded from backup
 * — see `res/xml/backup_rules.xml` / `data_extraction_rules.xml`) and the
 * selected model id in a separate ordinary preferences file.
 */
class AndroidAiSettingsStore(
    context: Context,
    private val cipher: ApiKeyCipher = AndroidKeystoreApiKeyCipher(),
) : ApiKeyStore, SelectedModelStore {
    private val securePrefs = context.applicationContext
        .getSharedPreferences(SECURE_PREFS_NAME, Context.MODE_PRIVATE)
    private val plainPrefs = context.applicationContext
        .getSharedPreferences(PLAIN_PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadApiKey(): String? {
        val payload = securePrefs.getString(KEY_ENCRYPTED_API_KEY, null) ?: return null
        return cipher.decrypt(payload)?.takeIf { it.isNotBlank() }
    }

    override fun saveApiKey(apiKey: String) {
        securePrefs.edit()
            .putString(KEY_ENCRYPTED_API_KEY, cipher.encrypt(apiKey.trim()))
            .commit()
    }

    override fun clearApiKey() {
        securePrefs.edit().remove(KEY_ENCRYPTED_API_KEY).commit()
    }

    override fun selectedModelId(): String? =
        plainPrefs.getString(KEY_SELECTED_MODEL, null)?.takeIf { it.isNotBlank() }

    override fun setSelectedModelId(modelId: String?) {
        val editor = plainPrefs.edit()
        if (modelId.isNullOrBlank()) {
            editor.remove(KEY_SELECTED_MODEL)
        } else {
            editor.putString(KEY_SELECTED_MODEL, modelId)
        }
        editor.commit()
    }

    companion object {
        const val SECURE_PREFS_NAME = "oracle_ai_secure_prefs"
        const val PLAIN_PREFS_NAME = "oracle_ai_prefs"
        private const val KEY_ENCRYPTED_API_KEY = "encrypted_api_key"
        private const val KEY_SELECTED_MODEL = "selected_model_id"
    }
}
