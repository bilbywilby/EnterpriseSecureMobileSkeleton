package com.yourorg.esms.security

import android.content.Context
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom

class SecureDatabaseKeyProvider(context: Context) {
    private val envelope = File(context.filesDir, "secure_db.envelope")

    fun getOrCreatePassphrase(): ByteArray {
        if (envelope.exists()) return unwrap()
        return provision()
    }

    private fun provision(): ByteArray {
        val dek = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val wrapped = TEEKeyManager.encrypt(dek)
        writeEnvelopeAtomic(wrapped)
        return dek
    }

    private fun writeEnvelopeAtomic(ciphertext: ByteArray) {
        val tmp = File(envelope.parentFile, envelope.name + ".tmp")
        val checksum = MessageDigest.getInstance("SHA-256").digest(ciphertext)

        tmp.outputStream().use { out ->
            out.write(checksum)
            out.write(ciphertext)
            out.fd.sync()
        }
        if (!tmp.renameTo(envelope)) {
            tmp.delete()
            throw IllegalStateException("Envelope atomic rename failed")
        }
        envelope.setReadable(true, true)
        envelope.setWritable(true, true)
        envelope.setExecutable(false, false)
    }

    private fun unwrap(): ByteArray {
        val blob = envelope.readBytes()
        require(blob.size > HASH_LEN) { "Envelope truncated" }
        val stored = blob.copyOfRange(0, HASH_LEN)
        val ciphertext = blob.copyOfRange(HASH_LEN, blob.size)
        val computed = MessageDigest.getInstance("SHA-256").digest(ciphertext)
        if (!MessageDigest.isEqual(stored, computed)) {
            throw IllegalStateException("Envelope checksum mismatch (corruption/tamper)")
        }
        return TEEKeyManager.decrypt(ciphertext)
    }

    companion object { private const val HASH_LEN = 32 }
}
