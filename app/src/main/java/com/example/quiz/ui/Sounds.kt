package com.example.quiz.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.example.quiz.R

object Sounds {
    private var soundPool: SoundPool? = null
    private var clickId = 0
    private var correctId = 0
    private var wrongId = 0
    private var winId = 0
    private var musicPlayer: MediaPlayer? = null
    private var winPlayer: MediaPlayer? = null
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()

        clickId = soundPool!!.load(context, R.raw.click, 1)
        correctId = soundPool!!.load(context, R.raw.correct, 1)
        wrongId = soundPool!!.load(context, R.raw.wrong, 1)
        winId = soundPool!!.load(context, R.raw.win, 1)
    }

    fun playClick() { soundPool?.play(clickId, 1f, 1f, 1, 0, 1f) }
    fun playCorrect() { soundPool?.play(correctId, 1f, 1f, 1, 0, 1f) }
    fun playWrong() { soundPool?.play(wrongId, 1f, 1f, 1, 0, 1f) }

    fun playWin(context: Context) {
        winPlayer?.release()
        winPlayer = MediaPlayer.create(context, R.raw.win)?.apply {
            setVolume(1f, 1f)
            start()
            setOnCompletionListener { it.release() }
        }
    }

    fun stopWin() {
        winPlayer?.stop()
        winPlayer?.release()
        winPlayer = null
    }

    fun startMusic(context: Context) {
        if (musicPlayer != null) return
        musicPlayer = MediaPlayer.create(context, R.raw.music)?.apply {
            setVolume(0.4f, 0.4f)
            setOnCompletionListener { mp ->
                mp.seekTo(0)
                mp.start()
            }
            start()
        }
    }

    fun pauseMusic() {
        musicPlayer?.takeIf { it.isPlaying }?.pause()
    }

    fun resumeMusic() {
        musicPlayer?.takeIf { !it.isPlaying }?.start()
    }

    fun stopMusic() {
        musicPlayer?.stop()
        musicPlayer?.release()
        musicPlayer = null
    }
}
