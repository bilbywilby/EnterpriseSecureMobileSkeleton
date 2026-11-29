package com.yourorg.esms.data

import android.content.Context
import androidx.room.Room
import com.yourorg.esms.security.SecureDatabaseKeyProvider
import net.zetetic.database.sqlcipher.SQLiteDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/** Thrown when the envelope cannot be unwrapped; :app must halt fail-closed. */
class DatabaseUnlockException(cause: Throwable) : RuntimeException(cause)

object EncryptedDatabaseProvider {

    @Volatile private var instance: AppDatabase? = null

    fun provide(context: Context): AppDatabase =
        instance ?: synchronized(this) {
            instance ?: build(context.applicationContext).also { instance = it }
        }

    private fun build(appContext: Context): AppDatabase {
        try {
            SQLiteDatabase.loadLibs(appContext)
            val passphrase = SecureDatabaseKeyProvider(appContext).getOrCreatePassphrase()

            // SupportOpenHelperFactory keeps its own reference for the
            // connection lifetime — see docs/storage-encryption.md "Known limits".
            val factory = SupportOpenHelperFactory(passphrase)

            return Room.databaseBuilder(appContext, AppDatabase::class.java, "esms.db")
                .openHelperFactory(factory)
                .build()
        } catch (e: Exception) {
            throw DatabaseUnlockException(e)
        }
    }
}
