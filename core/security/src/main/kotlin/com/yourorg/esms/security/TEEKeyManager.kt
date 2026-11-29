package com.yourorg.esms.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import java.security.KeyStore
import java.security.PrivateKey
import java.security.PublicKey
import javax.crypto.Cipher

object TEEKeyManager {
    private const val PROVIDER = "AndroidKeyStore"
    private const val ALIAS = "EnterpriseSecureDbMasterKey"
    private const val TRANSFORM = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"

    private fun keyStore(): KeyStore =
        KeyStore.getInstance(PROVIDER).apply { load(null) }

    @Synchronized
    fun ensureMasterKey() {
        val ks = keyStore()
        if (ks.containsAlias(ALIAS)) return
        try {
            generateKey(strongBox = true)
        } catch (_: StrongBoxUnavailableException) {
            // Explicit fallback: regenerate TEE-backed (no silent downgrade semantics)
            generateKey(strongBox = false)
        }
    }

    private fun generateKey(strongBox: Boolean) {
        val spec = KeyGenParameterSpec.Builder(
            ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(4096)
            .setBlockModes(KeyProperties.BLOCK_MODE_ECB)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
            .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA512)
            .apply { if (strongBox) setIsStrongBoxBacked(true) }
            .build()
        val kg = javax.crypto.KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_RSA, PROVIDER
        )
        kg.init(spec)
        kg.generateKey()
    }

    private fun entry(): KeyStore.PrivateKeyEntry {
        ensureMasterKey()
        val ks = keyStore()
        return ks.getEntry(ALIAS, null) as KeyStore.PrivateKeyEntry
    }

    fun encrypt(plaintext: ByteArray): ByteArray = Cipher.getInstance(TRANSFORM).run {
        init(Cipher.ENCRYPT_MODE, entry().certificate.publicKey)
        doFinal(plaintext)
    }

    fun decrypt(ciphertext: ByteArray): ByteArray = Cipher.getInstance(TRANSFORM).run {
        init(Cipher.DECRYPT_MODE, entry().privateKey)
        doFinal(ciphertext)
    }
}
