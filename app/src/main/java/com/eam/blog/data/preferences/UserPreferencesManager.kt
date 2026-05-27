package com.eam.blog.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.eam.blog.models.User
import com.eam.blog.models.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesManager(private val context: Context) {

    companion object {
        private val KEY_USER_ID    = stringPreferencesKey("user_id")
        private val KEY_USER_NAME  = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_ROLE  = stringPreferencesKey("user_role")
    }

    val currentUserFlow: Flow<User?> = context.dataStore.data.map { preferences ->
        val id    = preferences[KEY_USER_ID]    ?: return@map null
        val name  = preferences[KEY_USER_NAME]  ?: return@map null
        val email = preferences[KEY_USER_EMAIL] ?: return@map null
        val role  = preferences[KEY_USER_ROLE]  ?: return@map null
        User(id = id, name = name, email = email, role = UserRole.valueOf(role))
    }

    suspend fun saveUser(user: User) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_ID]    = user.id
            preferences[KEY_USER_NAME]  = user.name
            preferences[KEY_USER_EMAIL] = user.email
            preferences[KEY_USER_ROLE]  = user.role.name
        }
    }

    suspend fun clearUser() {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_USER_NAME)
            preferences.remove(KEY_USER_EMAIL)
            preferences.remove(KEY_USER_ROLE)
        }
    }
}
