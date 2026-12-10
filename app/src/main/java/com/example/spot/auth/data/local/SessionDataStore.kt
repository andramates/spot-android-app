package com.example.spot.auth.data.local
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
private val Context.sessionStore by preferencesDataStore("spot_session_v3")
data class Session(val owner: String, val token: String, val name: String)
class SessionDataStore(private val context: Context) {
    private val owner = stringPreferencesKey("owner")
    private val token = stringPreferencesKey("jwt")
    private val name = stringPreferencesKey("name")
    suspend fun get(): Session? {
        val p = context.sessionStore.data.first()
        return Session(p[owner] ?: return null,p[token] ?: return null,p[name] ?: "")
    }
    suspend fun save(s: Session) { context.sessionStore.edit { it[owner]=s.owner; it[token]=s.token; it[name]=s.name } }
    suspend fun clear() { context.sessionStore.edit { it.clear() } }
}