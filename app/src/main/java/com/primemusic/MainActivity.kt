package com.primemusic

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.primemusic.data.player.PlayerController
import com.primemusic.ui.components.MiniPlayer
import com.primemusic.ui.navigation.BottomNavBar
import com.primemusic.ui.navigation.PrimeNavHost
import com.primemusic.ui.player.FullPlayerSheet
import com.primemusic.ui.theme.PrimeMusicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PrimeMusicTheme {
                PrimeMusicApp()
            }
        }
    }
}

@Composable
fun PrimeMusicApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val playerController = remember { PlayerController.getInstance(context) }
    val playerState by playerController.state.collectAsState()

    LaunchedEffect(Unit) {
        playerController.initialize()
    }

    var hasAskedNotification by rememberSaveable { mutableStateOf(false) }
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(playerState.currentSong) {
        if (!hasAskedNotification &&
            playerState.currentSong != null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            hasAskedNotification = true
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var showFullPlayer by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                MiniPlayer(
                    song = playerState.currentSong,
                    isPlaying = playerState.isPlaying,
                    onPlayPauseClick = { playerController.togglePlayPause() },
                    onClick = { showFullPlayer = true }
                )
                BottomNavBar(navController = navController)
            }
        }
    ) { innerPadding ->
        PrimeNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (showFullPlayer && playerState.currentSong != null) {
        FullPlayerSheet(
            playerState = playerState,
            onDismiss = { showFullPlayer = false },
            onPlayPauseClick = { playerController.togglePlayPause() },
            onNextClick = { playerController.next() },
            onPreviousClick = { playerController.previous() },
            onSeek = { playerController.seekTo(it) },
            onToggleShuffle = { playerController.toggleShuffle() },
            onCycleRepeat = { playerController.cycleRepeatMode() },
            onRefreshPosition = { playerController.refreshPosition() }
        )
    }
}
