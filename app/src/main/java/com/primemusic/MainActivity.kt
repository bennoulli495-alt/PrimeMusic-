package com.primemusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.primemusic.data.sample.SampleData
import com.primemusic.ui.components.MiniPlayer
import com.primemusic.ui.navigation.BottomNavBar
import com.primemusic.ui.navigation.PrimeNavHost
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
    val navController = rememberNavController()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                MiniPlayer(
                    song = SampleData.currentlyPlaying,
                    isPlaying = false,
                    onPlayPauseClick = { /* Phase 5 will wire up real playback */ }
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
}
