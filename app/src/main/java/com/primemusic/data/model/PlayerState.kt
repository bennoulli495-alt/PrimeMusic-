package com.primemusic.data.model

data class PlayerState(
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0,
    val durationMs: Long = 0,
    val repeatMode: Int = 0,
    val shuffleMode: Boolean = false
)
