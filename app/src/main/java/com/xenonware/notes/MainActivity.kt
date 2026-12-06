package com.xenonware.notes

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.xenonware.notes.data.SharedPreferenceManager
import com.xenonware.notes.presentation.sign_in.GoogleAuthUiClient
import com.xenonware.notes.presentation.sign_in.SignInEvent
import com.xenonware.notes.presentation.sign_in.SignInViewModel
import com.xenonware.notes.ui.layouts.notes.Notes
import com.xenonware.notes.ui.theme.ScreenEnvironment
import com.xenonware.notes.util.audio.GlobalAudioPlayer
import com.xenonware.notes.viewmodel.NotesViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: NotesViewModel by viewModels()
    private val signInViewModel: SignInViewModel by viewModels {
        SignInViewModel.SignInViewModelFactory(application)
    }

    private lateinit var sharedPreferenceManager: SharedPreferenceManager

    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(
            context = applicationContext
        )
    }

    private val themePreferenceState = mutableStateOf(0)
    private val blackedOutModeState = mutableStateOf(false)
    private val coverThemeEnabledState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        sharedPreferenceManager = SharedPreferenceManager(applicationContext)

        updateAppCompatDelegateTheme(sharedPreferenceManager.theme)

        themePreferenceState.value = sharedPreferenceManager.theme
        blackedOutModeState.value = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState.value = sharedPreferenceManager.coverThemeEnabled

        setContent {
            val currentContext = LocalContext.current
            val currentContainerSize = LocalWindowInfo.current.containerSize
            val applyCoverTheme = remember(currentContainerSize, coverThemeEnabledState.value) {
                sharedPreferenceManager.isCoverThemeApplied(currentContainerSize)
            }

            // REAL-TIME SYNC ON SIGN-IN
            LaunchedEffect(Unit) {
                signInViewModel.signInEvent.collect { event ->
                    if (event is SignInEvent.SignedInSuccessfully) {
                        viewModel.onSignedIn()
                    }
                }
            }

            ScreenEnvironment(
                themePreference = themePreferenceState.value,
                coverTheme = applyCoverTheme,
                blackedOutModeEnabled = blackedOutModeState.value
            ) { layoutType, isLandscape ->
                Column(modifier = Modifier.fillMaxSize()) {
                    Notes(
                        viewModel = viewModel,
                        layoutType = layoutType,
                        isLandscape = isLandscape,
                        appSize = currentContainerSize,
                        onOpenSettings = {
                            val intent = Intent(currentContext, SettingsActivity::class.java)
                            currentContext.startActivity(intent)
                        },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        lifecycleScope.launch {
            val user = googleAuthUiClient.getSignedInUser()
            val isSignedIn = user != null
            val wasSignedIn = sharedPreferenceManager.isUserLoggedIn

            // Sync login state
            sharedPreferenceManager.isUserLoggedIn = isSignedIn
            signInViewModel.updateSignInState(isSignedIn)

            // Start real-time sync when app resumes (if already signed in)
            if (isSignedIn) {
                viewModel.onSignedIn() 
            } else if (wasSignedIn) {
                viewModel.onSignedOut()
            }
        }

        themePreferenceState.value = sharedPreferenceManager.theme
        blackedOutModeState.value = sharedPreferenceManager.blackedOutModeEnabled
        coverThemeEnabledState.value = sharedPreferenceManager.coverThemeEnabled
    }

    override fun onDestroy() {
        GlobalAudioPlayer.release()
        super.onDestroy()
    }

    private fun updateAppCompatDelegateTheme(themePref: Int) {
        if (themePref >= 0 && themePref < sharedPreferenceManager.themeFlag.size) {
            AppCompatDelegate.setDefaultNightMode(sharedPreferenceManager.themeFlag[themePref])
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
}

