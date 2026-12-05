package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.GameRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOutSession
import com.example.data.model.CinematicSpot
import com.example.ui.GameMode
import com.example.ui.GameViewModel
import com.example.ui.ProfileUiState
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GoogleAuthGateScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashVideoScreen
import com.example.ui.screens.UsernameSetupScreen
import com.example.ui.theme.AsphaltDark
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.DragDriveCityTheme
import com.example.ui.theme.TurboAmber
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

sealed interface AppScreen {
    data object Lobby : AppScreen
    data object Playing : AppScreen
    data object Settings : AppScreen
    data object Credits : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DragDriveCityTheme {
                DragDriveAppRoot()
            }
        }
    }
}

@Composable
fun DragDriveAppRoot() {
    var splashFinished by remember { mutableStateOf(false) }

    if (!splashFinished) {
        SplashVideoScreen(onFinished = { splashFinished = true })
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    val user = currentUser
    if (user == null) {
        GoogleAuthGateScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        val email = user.email ?: "pembalap@dragdrive.id"
        key(uid) {
            val vm: GameViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) as Application
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        GameViewModel(GameRepository(db), uid, email)
                    }
                }
            )
            AuthenticatedAppContent(
                vm = vm,
                credentialManager = credentialManager
            )
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    vm: GameViewModel,
    credentialManager: CredentialManager
) {
    val scope = rememberCoroutineScope()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val bikeMods by vm.bikeMods.collectAsStateWithLifecycle()
    val onlinePlayers by vm.onlinePlayers.collectAsStateWithLifecycle()
    val worldConfig by vm.worldConfig.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val isSuperAdmin by vm.isSuperAdmin.collectAsStateWithLifecycle()
    val godModeEnabled by vm.godModeEnabled.collectAsStateWithLifecycle()
    val bodyScale by vm.bodyScale.collectAsStateWithLifecycle()
    val weather by vm.weather.collectAsStateWithLifecycle()
    val activeQuest by vm.activeQuest.collectAsStateWithLifecycle()
    val gameMode by vm.gameMode.collectAsStateWithLifecycle()
    val localUpdateTitle by vm.localUpdateTitle.collectAsStateWithLifecycle()
    val localUpdateTargetMillis by vm.localUpdateTargetMillis.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Lobby) }
    var previousScreen by remember { mutableStateOf<AppScreen>(AppScreen.Lobby) }
    var cinematicSpot by remember { mutableStateOf<CinematicSpot?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.safeDrawingPadding()
            )
        },
        containerColor = AsphaltDark
    ) { _ ->
        when (val state = profileState) {
            is ProfileUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = TurboAmber)
                        Spacer(Modifier.height(12.dp))
                        Text("Memuat garasi Pulau Panci...", color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
            is ProfileUiState.NeedsUsername -> {
                UsernameSetupScreen(
                    email = vm.currentUserEmail,
                    onRegisterUsername = { username, onDone ->
                        vm.registerUsername(username, onDone)
                    }
                )
            }
            is ProfileUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(CarbonPanel)
                            .padding(24.dp)
                    ) {
                        Text("Gagal terhubung ke server: ${state.message}", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            signOutSession(credentialManager, scope)
                        }) {
                            Text("Ganti Akun")
                        }
                    }
                }
            }
            is ProfileUiState.Ready -> {
                val profile = state.profile
                when (currentScreen) {
                    AppScreen.Lobby -> {
                        LobbyScreen(
                            profile = profile,
                            bikeMods = bikeMods,
                            worldConfig = worldConfig,
                            localUpdateTitle = localUpdateTitle,
                            localUpdateTargetMillis = localUpdateTargetMillis,
                            isSuperAdmin = isSuperAdmin,
                            godModeEnabled = godModeEnabled,
                            bodyScale = bodyScale,
                            weather = weather,
                            onStartStory = {
                                vm.setGameMode(GameMode.STORY)
                                cinematicSpot = null
                                currentScreen = AppScreen.Playing
                            },
                            onStartMultiplayer = {
                                vm.setGameMode(GameMode.MULTIPLAYER)
                                cinematicSpot = null
                                currentScreen = AppScreen.Playing
                            },
                            onStartCinematic = { spot ->
                                vm.setGameMode(GameMode.CINEMATIC)
                                cinematicSpot = spot
                                currentScreen = AppScreen.Playing
                            },
                            onOpenSettings = {
                                previousScreen = AppScreen.Lobby
                                currentScreen = AppScreen.Settings
                            },
                            onOpenCredits = {
                                previousScreen = AppScreen.Lobby
                                currentScreen = AppScreen.Credits
                            },
                            onRedeemCode = vm::redeemCode,
                            onSpawnBike = vm::selectBike,
                            onApplyMod = vm::applyBikeMod,
                            onSubmitAdminCode = vm::submitMobiladorCode,
                            onToggleGodMode = vm::toggleGodMode,
                            onBodyScaleChange = vm::setBodyScale,
                            onGrantMoney = vm::adminGrantMoneyByUsername,
                            onSetUpdateCountdown = vm::setUpdateCountdown,
                            onSetWeather = vm::setWeather,
                            onSignOut = {
                                signOutSession(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    beforeSignOut = { vm.goOfflineBeforeSignOut() }
                                )
                            }
                        )
                    }
                    AppScreen.Playing -> {
                        GamePlayScreen(
                            mode = gameMode,
                            initialCinematicSpot = cinematicSpot,
                            profile = profile,
                            bikeMods = bikeMods,
                            settings = settings,
                            weather = weather,
                            worldConfig = worldConfig,
                            localUpdateTitle = localUpdateTitle,
                            localUpdateTargetMillis = localUpdateTargetMillis,
                            activeQuest = activeQuest,
                            onlinePlayers = onlinePlayers,
                            isSuperAdmin = isSuperAdmin,
                            godModeEnabled = godModeEnabled,
                            bodyScale = bodyScale,
                            onUpdateSoundTelemetry = { r, s, n, sr, rn, ex, tr, ct ->
                                vm.soundEngine.updateTelemetry(r, s, n, sr, rn, ex, tr, ct)
                            },
                            onPlayJumpSfx = { vm.soundEngine.playJumpSfx() },
                            onPlayPunchSfx = { vm.soundEngine.playPunchSfx() },
                            onPlayHornSfx = { vm.soundEngine.playHornSfx() },
                            onSyncMultiplayer = vm::syncMultiplayerPresence,
                            onQuestCompleted = vm::completeQuest,
                            onPoliceTilang = vm::payPoliceTicket,
                            onPlayerDamaged = vm::updatePlayerHp,
                            onStartQuest = vm::startQuest,
                            onCancelQuest = vm::cancelActiveQuest,
                            onSpawnBike = vm::selectBike,
                            onApplyMod = vm::applyBikeMod,
                            onBuyFood = vm::buyFood,
                            onBuyDoc = vm::buyLegalDocument,
                            onRedeemCode = vm::redeemCode,
                            onCycleWeather = vm::cycleRandomWeather,
                            onSetWeather = vm::setWeather,
                            onSubmitAdminCode = vm::submitMobiladorCode,
                            onToggleGodMode = vm::toggleGodMode,
                            onBodyScaleChange = vm::setBodyScale,
                            onGrantMoney = vm::adminGrantMoneyByUsername,
                            onSetUpdateCountdown = vm::setUpdateCountdown,
                            onOpenSettings = {
                                previousScreen = AppScreen.Playing
                                currentScreen = AppScreen.Settings
                            },
                            onShowToast = vm::showToast,
                            onBackToLobby = {
                                vm.setGameMode(GameMode.STORY)
                                currentScreen = AppScreen.Lobby
                            }
                        )
                    }
                    AppScreen.Settings -> {
                        BackHandler { currentScreen = previousScreen }
                        SettingsScreen(
                            settings = settings,
                            onApplyPreset = vm::applyGraphicsPreset,
                            onSetRenderApi = vm::setRenderApi,
                            onUpdateSettings = vm::updateSettings,
                            onBack = { currentScreen = previousScreen }
                        )
                    }
                    AppScreen.Credits -> {
                        BackHandler { currentScreen = AppScreen.Lobby }
                        CreditsScreen(onBack = { currentScreen = AppScreen.Lobby })
                    }
                }
            }
        }
    }
}
