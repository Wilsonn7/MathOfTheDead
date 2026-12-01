package com.example.mobiletechnologysolution.audio

import android.content.Context
import android.media.MediaPlayer
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences

/**
 * Singleton MusicManager managing BGM playback using Android MediaPlayer with applicationContext.
 * Handles bgm_menu.mp3 and bgm_gameplay.mp3 seamlessly without restarting on screen changes.
 * Features state guards, lifecycle pause/resume, and SharedPreferences ("bgm_muted") persistence.
 */
object MusicManager {

    private const val PREF_NAME = "math_of_the_dead_music_prefs"
    private const val KEY_MUTED = "bgm_muted"

    private var appContext: Context? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentResId: Int = -1

    var isMuted: Boolean = false
        private set

    fun init(context: Context) {
        this.appContext = context.applicationContext
        loadMuteState()
    }

    private fun getPrefs(): Preferences? {
        return try {
            Gdx.app.getPreferences(PREF_NAME)
        } catch (_: Throwable) {
            null
        }
    }

    private fun loadMuteState() {
        try {
            isMuted = getPrefs()?.getBoolean(KEY_MUTED, false) ?: false
        } catch (_: Throwable) {
            isMuted = false
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        try {
            val p = getPrefs()
            p?.putBoolean(KEY_MUTED, muted)
            p?.flush()
        } catch (_: Throwable) {
        }

        if (isMuted) {
            try {
                if (mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                }
            } catch (_: Throwable) {
            }
        } else {
            if (mediaPlayer != null && currentResId != -1) {
                try {
                    mediaPlayer?.start()
                } catch (e: Throwable) {
                    Gdx.app?.error("MusicManager", "Error resuming audio on unmute", e)
                }
            }
        }
    }

    fun toggleMute(): Boolean {
        setMuted(!isMuted)
        return isMuted
    }

    fun playMenuMusic(rawResIdMenu: Int) {
        playTrack(rawResIdMenu)
    }

    fun playGameplayMusic(rawResIdGameplay: Int) {
        playTrack(rawResIdGameplay)
    }

    fun playTrack(resId: Int) {
        val ctx = appContext ?: return

        // Seamless transition guard: if same track is already playing, do NOT restart!
        if (currentResId == resId && mediaPlayer != null) {
            try {
                if (!isMuted && mediaPlayer?.isPlaying == false) {
                    mediaPlayer?.start()
                }
            } catch (_: Throwable) {
            }
            return
        }

        // Release previous player
        stopAndRelease()

        currentResId = resId
        if (isMuted) return

        try {
            val mp = MediaPlayer.create(ctx, resId) ?: return
            mp.isLooping = true
            mp.start()
            mediaPlayer = mp
        } catch (e: Throwable) {
            Gdx.app?.error("MusicManager", "Error playing music resId=$resId", e)
        }
    }

    fun onPause() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (e: Throwable) {
            Gdx.app?.error("MusicManager", "Error onPause music", e)
        }
    }

    fun onResume() {
        if (isMuted) return
        try {
            if (mediaPlayer != null && mediaPlayer?.isPlaying == false && currentResId != -1) {
                mediaPlayer?.start()
            }
        } catch (e: Throwable) {
            Gdx.app?.error("MusicManager", "Error onResume music", e)
        }
    }

    fun stopAndRelease() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Throwable) {
        } finally {
            mediaPlayer = null
        }
    }

    fun release() {
        stopAndRelease()
        currentResId = -1
    }
}
