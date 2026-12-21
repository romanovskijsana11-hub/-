package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.UiState
import com.example.game.HeroSave
import com.example.game.WorldSaveRepository
import com.example.ui.screens.GameWorldScreen
import com.example.ui.screens.PixelAuthScreen
import com.example.ui.theme.AincradBladesTheme
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HpCrimson
import com.example.ui.theme.VoidObsidian
import com.example.viewmodel.WorldViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AincradBladesTheme {
                AincradPixelRoot()
            }
        }
    }
}

@Composable
private fun AincradPixelRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        PixelAuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AincradWorldShell(
                currentUserId = user.uid,
                defaultDisplayName = user.displayName ?: "Мечник"
            )
        }
    }
}

@Composable
private fun AincradWorldShell(
    currentUserId: String,
    defaultDisplayName: String
) {
    val viewModel: WorldViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                WorldViewModel(
                    repository = WorldSaveRepository(db),
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName
                )
            }
        }
    )

    val heroState by viewModel.heroState.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(toast) {
        toast?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToast()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = VoidObsidian
    ) { _ ->
        when (val state = heroState) {
            UiState.Loading -> {
                Box(Modifier.fillMaxSize().background(VoidObsidian), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = HoloCyan)
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize().background(VoidObsidian).padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(state.message, color = HpCrimson, style = MaterialTheme.typography.bodyLarge)
                }
            }
            is UiState.Success -> {
                val initial = state.data ?: HeroSave(userId = currentUserId, characterName = defaultDisplayName)
                GameWorldScreen(
                    initialSave = initial,
                    viewModel = viewModel,
                    onSignOut = { signOut(credentialManager, scope) }
                )
            }
        }
    }
}
