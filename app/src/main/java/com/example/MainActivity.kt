package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.ui.AuthenticatedDeserversApp
import com.example.ui.GuestBrowseApp
import com.example.ui.theme.DeserversTheme
import com.example.ui.theme.ThemePreferences
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableStateOf(ThemePreferences.load(this@MainActivity)) }

            DeserversTheme(themeMode = themeMode) {
                val auth = Firebase.auth
                val currentUser by auth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = auth.currentUser)
                val user = currentUser

                val credentialManager = remember { CredentialManager.create(this) }
                val scope = rememberCoroutineScope()
                LaunchedEffect(Unit) {
                    if (auth.currentUser == null) {
                        attemptAutoSignIn(
                            context = this@MainActivity,
                            credentialManager = credentialManager,
                            onAuthSuccess = {},
                            onUnauthenticated = {},
                            scope = scope
                        )
                    }
                }

                val onThemeModeChange: (com.example.ui.theme.AppThemeMode) -> Unit = { selected ->
                    themeMode = selected
                    ThemePreferences.save(this@MainActivity, selected)
                }

                if (user == null) {
                    GuestBrowseApp(
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange
                    )
                } else {
                    key(user.uid) {
                        AuthenticatedDeserversApp(
                            currentUserId = user.uid,
                            userDisplayName = user.displayName ?: "Karnataka Student",
                            userEmail = user.email,
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange
                        )
                    }
                }
            }
        }
    }
}
