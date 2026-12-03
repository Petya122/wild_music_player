package com.wildmusicplayer.platform

import com.wildmusicplayer.data.DownloadIndex
import com.wildmusicplayer.data.OnlineTrack
import com.wildmusicplayer.model.Song
import kotlinx.coroutines.flow.StateFlow

/** The songs on the device (MediaStore on Android). */
interface MusicLibrary {
    suspend fun loadSongs(filterShortAudio: Boolean, filterRecordings: Boolean): List<Song>
}

/** Starts and controls playback (Media3 on Android). */
interface PlayerController {
    val currentSong: StateFlow<Song?>
    val isPlaying: StateFlow<Boolean>
    val currentPosition: StateFlow<Long>
    val duration: StateFlow<Long>
    val isShuffleEnabled: StateFlow<Boolean>

    /** One of [RepeatMode]. */
    val repeatMode: StateFlow<Int>

    fun playSong(song: Song, playlist: List<Song>)
    /**
     * Replaces the queue. [listStart] is for the Play / Shuffle buttons: the list plays exactly as
     * given (already shuffled for Shuffle), so the shuffle switch turns off, like in the car and widget.
     * Tapping one song keeps the shuffle switch as it is.
     */
    fun playQueue(songs: List<Song>, startIndex: Int, listStart: Boolean = false)
    fun togglePlayPause()
    fun skipToNext()
    fun skipToPrevious()
    fun seekTo(positionMs: Long)
    fun toggleShuffle()
    fun toggleRepeatMode()

    /** Stops playback and clears the queue (the player bar disappears). */
    fun stopPlayback()

    /** The queue in the order it will play (shuffled order when shuffle is on). */
    val queue: StateFlow<List<QueueItem>>

    /** Position of the playing song in [queue], or -1 when nothing is loaded. */
    val currentQueuePosition: StateFlow<Int>

    /** Plays [song] right after the current one (also with shuffle on). Starts playback if nothing is queued. */
    fun playNext(song: Song)

    /** Plays [song] after everything already queued (also with shuffle on). */
    fun addToQueue(song: Song)

    /** Moves a song within [queue]; only while shuffle is off, when the queue order is the list order. */
    fun moveQueueItem(from: Int, to: Int)

    fun removeQueueItem(position: Int)

    /** Undo for [removeQueueItem]: puts a removed item back where it was. */
    fun restoreQueueItem(item: QueueItem) {}

    /** Takes every copy of [song] out of the queue (it was deleted); the next song plays if it was playing. */
    fun removeFromQueue(song: Song)

    /** Jumps to the song at [position] in [queue] and plays it. */
    fun skipToQueueItem(position: Int)

    /** Queued online songs that have been downloaded since play from the file instead. */
    fun useDownloadedCopies(downloadIndex: DownloadIndex)

    /** Disconnects from the playback service (playback itself keeps going). */
    fun release()
}

/** Repeat modes, numbered like Media3's Player.REPEAT_MODE_* (also how saved queues store them). */
object RepeatMode {
    const val OFF = 0
    const val ONE = 1
    const val ALL = 2
}

/** Why a download can't start right now. */
enum class DownloadBlock { OFFLINE_MODE, NO_NETWORK, METERED }

/** Background downloads of online playlist tracks. */
interface TrackDownloader {
    /** Progress 0..1 of each track downloading right now, by track ID. */
    val activeDownloads: StateFlow<Map<String, Float>>

    /** Null if downloads may start now, otherwise why not. */
    fun blockedReason(): DownloadBlock?

    fun start(tracks: List<OnlineTrack>)
}

/** One song in the play queue; [playerIndex] is its place in the player's own (unshuffled) list. */
data class QueueItem(val song: Song, val playerIndex: Int)
