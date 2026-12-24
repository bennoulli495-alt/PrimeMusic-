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
                // Phase 5 (playback) မှာ real song ကို pass လုပ်မယ်။
                // ခုတော့ null → MiniPlayer က ဘာမှ မပြဘူး။
                MiniPlayer(
                    song = null,
                    isPlaying = false,
                    onPlayPauseClick = {}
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
