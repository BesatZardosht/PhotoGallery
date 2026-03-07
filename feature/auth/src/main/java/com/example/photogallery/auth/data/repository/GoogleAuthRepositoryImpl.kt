package com.example.photogallery.auth.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.photogallery.auth.di.AuthDataStore
import com.example.photogallery.auth.domain.model.AuthUser
import com.example.photogallery.auth.domain.repository.AuthRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Replace with your Web Client ID from Google Cloud Console:
 * console.cloud.google.com → APIs & Services → Credentials → OAuth 2.0 Client IDs → Web client
 */
private const val WEB_CLIENT_ID = "925137388261-mrv15cv0d6mcd0gi42tl2f2d9i5hmehg.apps.googleusercontent.com"

class GoogleAuthRepositoryImpl @Inject constructor(
    @AuthDataStore private val dataStore: DataStore<Preferences>,
) : AuthRepository {

    private object Keys {
        val USER_ID = stringPreferencesKey("auth_user_id")
        val DISPLAY_NAME = stringPreferencesKey("auth_display_name")
        val EMAIL = stringPreferencesKey("auth_email")
        val PHOTO_URL = stringPreferencesKey("auth_photo_url")
    }

    override val currentUser: Flow<AuthUser?> = dataStore.data.map { prefs ->
        val id = prefs[Keys.USER_ID] ?: return@map null
        AuthUser(
            id = id,
            displayName = prefs[Keys.DISPLAY_NAME],
            email = prefs[Keys.EMAIL],
            photoUrl = prefs[Keys.PHOTO_URL],
        )
    }

    override suspend fun signInWithGoogle(activityContext: Context): AuthUser {
        val credentialManager = CredentialManager.create(activityContext)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(WEB_CLIENT_ID)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(activityContext, request)
        val credential = result.credential

        require(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) { "Unexpected credential type: ${credential.type}" }

        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)

        val user = AuthUser(
            id = googleCredential.id,
            displayName = googleCredential.displayName,
            email = googleCredential.id,
            photoUrl = googleCredential.profilePictureUri?.toString(),
        )

        dataStore.edit { prefs ->
            prefs[Keys.USER_ID] = user.id
            user.displayName?.let { prefs[Keys.DISPLAY_NAME] = it }
            user.email?.let { prefs[Keys.EMAIL] = it }
            user.photoUrl?.let { prefs[Keys.PHOTO_URL] = it }
        }

        return user
    }

    override suspend fun signOut() {
        dataStore.edit { it.clear() }
    }
}
