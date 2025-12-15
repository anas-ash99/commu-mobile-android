package com.commu.mobile.data.data_store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.commu.mobile.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class UserStore @Inject constructor(
    @ApplicationContext context: Context
) {
    val Context.dataStore by preferencesDataStore(name = "user")
    companion object{
        val USER_KEY = stringPreferencesKey("user")
    }
    private val dataStore = context.dataStore

    val getUserFlow: Flow<User?> = dataStore.data
        .map { preferences ->
            val userString = preferences[USER_KEY] ?: ""
            if (userString.isNotBlank()){
                Json.decodeFromString(userString)
            }else{
                null
            }
        }


    suspend fun saveUser(user: String) {
        dataStore.edit { preferences ->
            preferences[USER_KEY] = user
        }
    }


    suspend fun clearUser() {
        dataStore.edit { prefs ->
            prefs.remove(USER_KEY)
        }
    }


}