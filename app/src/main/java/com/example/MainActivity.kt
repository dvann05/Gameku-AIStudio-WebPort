package com.example

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GameRepository
import com.example.game.GameViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.CharacterSelectScreen
import com.example.ui.auth.signOutFromValley
import com.example.ui.game.GameScreen
import com.example.ui.theme.LembahAgungTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBarsForImmersiveGame()
        requestGamePermissionsIfNeeded()
        setContent {
            LembahAgungTheme {
                AppContent()
            }
        }
    }

    private fun requestGamePermissionsIfNeeded() {
        // Progres lokal disimpan di penyimpanan internal privat aplikasi (SharedPreferences),
        // sehingga tidak memerlukan izin foto/galeri atau penyimpanan eksternal.
        ensureNotificationChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                "lembah_agung_general",
                "Lembah Agung",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi event, panen, masakan, dan pengingat Lembah Agung"
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun hideSystemBarsForImmersiveGame() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val isFirebaseReady = remember(context) {
        try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    if (!isFirebaseReady) {
        val offlineUid = "local_player"
        val offlineRepo = remember(context) {
            GameRepository(db = null, auth = null, appContext = context.applicationContext)
        }
        var selectedOfflineSlot by remember { mutableStateOf<Pair<String, String>?>(null) }
        val activeSlot = selectedOfflineSlot
        if (activeSlot == null) {
            CharacterSelectScreen(
                repository = offlineRepo,
                userId = offlineUid,
                accountLabel = "Mode Offline",
                defaultSuggestedName = "Perintis Lembah",
                onSelectSlot = { slotId, name -> selectedOfflineSlot = slotId to name },
                onSignOut = {},
                showSignOut = false
            )
        } else {
            val (slotId, initialName) = activeSlot
            val vmKey = "$offlineUid:$slotId"
            key(vmKey) {
                val gameViewModel: GameViewModel = viewModel(
                    key = vmKey,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            GameViewModel(
                                repository = GameRepository(db = null, auth = null, appContext = app),
                                currentUserId = offlineUid,
                                initialDisplayName = initialName,
                                slotId = slotId
                            )
                        }
                    }
                )
                LaunchedEffect(vmKey, initialName) {
                    gameViewModel.resumeSessionIfNeeded(initialName)
                }
                GameScreen(
                    viewModel = gameViewModel,
                    onSwitchCharacter = { selectedOfflineSlot = null },
                    onSignOut = {}
                )
            }
        }
        return
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var skipAutoSignIn by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            skipAutoSignIn = skipAutoSignIn,
            onAuthSuccess = {
                skipAutoSignIn = false
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        val defaultName = user.displayName?.takeIf { it.isNotBlank() } ?: "Perintis Lembah"
        val accountLabel = user.email?.takeIf { it.isNotBlank() } ?: defaultName
        val scope = rememberCoroutineScope()
        val credentialManager = remember(context) { CredentialManager.create(context) }

        var selectedSlot by remember(uid) { mutableStateOf<Pair<String, String>?>(null) }
        val slotRepo = remember(uid, context) {
            val app = context.applicationContext
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            GameRepository(db = db, auth = Firebase.auth, appContext = app)
        }

        val handleSignOut: () -> Unit = {
            skipAutoSignIn = true
            selectedSlot = null
            signOutFromValley(
                credentialManager = credentialManager,
                scope = scope,
                onSignOutComplete = {
                    currentUser = null
                }
            )
        }

        val activeSlot = selectedSlot
        if (activeSlot == null) {
            CharacterSelectScreen(
                repository = slotRepo,
                userId = uid,
                accountLabel = accountLabel,
                defaultSuggestedName = defaultName,
                onSelectSlot = { slotId, name -> selectedSlot = slotId to name },
                onSignOut = handleSignOut,
                showSignOut = true
            )
        } else {
            val (slotId, initialName) = activeSlot
            val vmKey = "$uid:$slotId"
            key(vmKey) {
                val gameViewModel: GameViewModel = viewModel(
                    key = vmKey,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) {
                                "APPLICATION_KEY missing from CreationExtras"
                            }
                            val databaseId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(databaseId)
                            GameViewModel(
                                repository = GameRepository(db = db, auth = Firebase.auth, appContext = app),
                                currentUserId = uid,
                                initialDisplayName = initialName,
                                slotId = slotId
                            )
                        }
                    }
                )

                LaunchedEffect(vmKey, initialName) {
                    gameViewModel.resumeSessionIfNeeded(initialName)
                }

                GameScreen(
                    viewModel = gameViewModel,
                    onSwitchCharacter = {
                        selectedSlot = null
                    },
                    onSignOut = handleSignOut
                )
            }
        }
    }
}
