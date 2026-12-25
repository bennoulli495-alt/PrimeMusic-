package com.primemusic.data.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.primemusic.data.model.PlayerState
import com.primemusic.data.model.Song
import com.primemusic.data.repository.RecentlyPlayedRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerController private constructor(
    private val appContext: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recentlyPlayedRepository by lazy {
        RecentlyPlayedRepository.getInstance(appContext)
    }
    private var lastRecordedSongId: Long? = null

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var currentQueue: List<Song> = emptyList()
    private var isInitialized = false

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            updateState()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            _state.value = _state.value.copy(currentPositionMs = 0)
            updateState()
        }
    }

    fun initialize() {
        if (isInitialized) return
        isInitialized = true

        val sessionToken = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )
        val future: ListenableFuture<MediaController> =
            MediaController.Builder(appContext, sessionToken).buildAsync()
        future.addListener({
            try {
                controller = future.get()
                controller?.addListener(listener)
                updateState()
            } catch (e: Exception) {
                // Connection failed — controller stays null
            }
        }, MoreExecutors.directExecutor())
    }

    fun playSong(song: Song, queue: List<Song>) {
        val ctrl = controller ?: return
        if (queue.isEmpty()) return
        currentQueue = queue
        val items = queue.map { it.toMediaItem() }
        val startIndex = queue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        ctrl.setMediaItems(items, startIndex, 0)
        ctrl.prepare()
        ctrl.play()
    }

    fun togglePlayPause() {
        val ctrl = controller ?: return
        if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
    }

    fun seekTo(positionMs: Long) {
        val ctrl = controller ?: return
        val clamped = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
        ctrl.seekTo(clamped)
        _state.value = _state.value.copy(currentPositionMs = clamped)
    }

    fun next() {
        controller?.seekToNextMediaItem()
    }

    fun previous() {
        val ctrl = controller ?: return
        if (ctrl.currentPosition > 3000) {
            ctrl.seekTo(0)
            _state.value = _state.value.copy(currentPositionMs = 0)
        } else {
            ctrl.seekToPreviousMediaItem()
        }
    }

    fun toggleShuffle() {
        val ctrl = controller ?: return
        ctrl.shuffleModeEnabled = !ctrl.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val ctrl = controller ?: return
        val nextMode = when (ctrl.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        ctrl.repeatMode = nextMode
    }

    fun refreshPosition() {
        val ctrl = controller ?: return
        if (ctrl.currentMediaItem == null) return
        val pos = ctrl.currentPosition.coerceAtLeast(0)
        if (_state.value.currentPositionMs != pos) {
            _state.value = _state.value.copy(currentPositionMs = pos)
        }
    }

    private fun updateState() {
        val ctrl = controller
        if (ctrl == null) {
            _state.value = PlayerState()
            return
        }
        val index = ctrl.currentMediaItemIndex
        val song = currentQueue.getOrNull(index)

        // Record play when a new song starts playing
        if (ctrl.isPlaying && song != null && song.id != lastRecordedSongId) {
            lastRecordedSongId = song.id
            scope.launch {
                try {
                    recentlyPlayedRepository.recordPlay(song)
                } catch (e: Exception) {
                    // Silent fail
                }
            }
        }

        _state.value = PlayerState(
            currentSong = song,
            isPlaying = ctrl.isPlaying,
            currentPositionMs = _state.value.currentPositionMs,
            durationMs = song?.durationMs ?: 0,
            repeatMode = ctrl.repeatMode,
            shuffleMode = ctrl.shuffleModeEnabled
        )
    }

    private fun Song.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setUri(uri)
            .setMediaId(id.toString())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(artworkUri?.let(Uri::parse))
                    .build()
            )
            .build()

    companion object {
        @Volatile
        private var instance: PlayerController? = null

        fun getInstance(context: Context): PlayerController {
            return instance ?: synchronized(this) {
                instance ?: PlayerController(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
