
package com.example.fitgrid.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.integration.android.AndroidKeystore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.GeneralSecurityException

private val Context.sessionDataStore by preferencesDataStore(
    name = "fitgrid_session"
)

class SecureTokenStore(context: Context) {

    private val dataStore =
        context.applicationContext.sessionDataStore

    private val tokenKey =
        stringPreferencesKey("encrypted_access_token")

    private val keyAlias = "fitgrid_session_key"

    private val associatedData =
        "fitgrid_access_token".toByteArray(Charsets.UTF_8)

    private val mutex = Mutex()

    val hasToken = dataStore.data.map { preferences ->
        preferences[tokenKey] != null
    }

    suspend fun saveToken(token: String) =
        withContext(Dispatchers.IO) {
            mutex.withLock {

                require(token.isNotBlank())

                if (!AndroidKeystore.hasKey(keyAlias)) {
                    AndroidKeystore.generateNewAes256GcmKey(
                        keyAlias
                    )
                }

                val aead =
                    AndroidKeystore.getAead(keyAlias)

                val encrypted = aead.encrypt(
                    token.toByteArray(Charsets.UTF_8),
                    associatedData
                )

                val encoded = Base64.encodeToString(
                    encrypted,
                    Base64.NO_WRAP
                )

                dataStore.edit { preferences ->
                    preferences[tokenKey] = encoded
                }
            }
        }

    suspend fun readToken(): String? =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                readTokenLocked()
            }
        }

    private suspend fun readTokenLocked(): String? {

        val encoded = dataStore.data.first()[tokenKey]
            ?: return null

        return try {

            val encrypted = Base64.decode(
                encoded,
                Base64.NO_WRAP
            )

            val aead =
                AndroidKeystore.getAead(keyAlias)

            val decrypted = aead.decrypt(
                encrypted,
                associatedData
            )

            String(decrypted, Charsets.UTF_8)

        } catch (e: GeneralSecurityException) {

            dataStore.edit {
                it.remove(tokenKey)
            }

            null

        } catch (e: IllegalArgumentException) {

            dataStore.edit {
                it.remove(tokenKey)
            }

            null
        }
    }

    suspend fun clearToken() =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                dataStore.edit {
                    it.remove(tokenKey)
                }
            }
        }

    suspend fun clearIfMatches(token: String) =
        withContext(Dispatchers.IO) {
            mutex.withLock {

                if (readTokenLocked() == token) {
                    dataStore.edit {
                        it.remove(tokenKey)
                    }
                }
            }
        }
}
