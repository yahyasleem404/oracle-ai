package com.yahyasleem.oracle.data.ai

import android.content.Context
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Exercises the settings-store persistence/encryption contract with a JVM
 * AES-GCM cipher standing in for the Android Keystore cipher (same
 * encrypt/decrypt contract). Real Keystore behaviour requires a device.
 */
@RunWith(RobolectricTestRunner::class)
class AndroidAiSettingsStoreTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val cipher = TestAesGcmCipher()

    @Test
    fun saveAndLoad_roundTripsKeyWithoutStoringPlaintext() {
        val store = AndroidAiSettingsStore(context, cipher)

        store.saveApiKey("test-secret-key-value")

        assertEquals("test-secret-key-value", store.loadApiKey())
        assertTrue(store.hasApiKey())
        val persisted = context.getSharedPreferences(
            AndroidAiSettingsStore.SECURE_PREFS_NAME,
            Context.MODE_PRIVATE,
        ).getString("encrypted_api_key", null)
        assertTrue(persisted != null)
        assertFalse(persisted!!.contains("test-secret-key-value"))

        // A fresh store instance over the same preferences sees the key.
        val reopened = AndroidAiSettingsStore(context, cipher)
        assertEquals("test-secret-key-value", reopened.loadApiKey())
    }

    @Test
    fun save_replacesPreviousKeyAndClear_removesIt() {
        val store = AndroidAiSettingsStore(context, cipher)
        store.saveApiKey("first-key")
        store.saveApiKey("second-key")
        assertEquals("second-key", store.loadApiKey())

        store.clearApiKey()

        assertNull(store.loadApiKey())
        assertFalse(store.hasApiKey())
    }

    @Test
    fun corruptedPayload_loadsAsMissingKey() {
        val store = AndroidAiSettingsStore(context, cipher)
        context.getSharedPreferences(AndroidAiSettingsStore.SECURE_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("encrypted_api_key", "not-a-valid-payload")
            .commit()

        assertNull(store.loadApiKey())
    }

    @Test
    fun selectedModel_persistsSeparatelyFromApiKey() {
        val store = AndroidAiSettingsStore(context, cipher)

        store.setSelectedModelId("test/model-a")
        assertEquals("test/model-a", store.selectedModelId())

        store.setSelectedModelId(null)
        assertNull(store.selectedModelId())
    }

    private class TestAesGcmCipher : ApiKeyCipher {
        private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

        override fun encrypt(plaintext: String): String {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            val encoder = Base64.getEncoder()
            return "v1:" + encoder.encodeToString(cipher.iv) + ":" +
                encoder.encodeToString(ciphertext)
        }

        override fun decrypt(payload: String): String? {
            return try {
                val parts = payload.split(":")
                if (parts.size != 3 || parts[0] != "v1") return null
                val decoder = Base64.getDecoder()
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    key,
                    GCMParameterSpec(128, decoder.decode(parts[1])),
                )
                String(cipher.doFinal(decoder.decode(parts[2])), Charsets.UTF_8)
            } catch (_: Exception) {
                null
            }
        }
    }
}
