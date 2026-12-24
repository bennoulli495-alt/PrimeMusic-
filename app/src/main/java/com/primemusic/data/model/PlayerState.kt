package com.primemusic.data.model

data class PlayerState(
    val currentSong: Song? = null,
    val isPlaying: Boolean = false
)
