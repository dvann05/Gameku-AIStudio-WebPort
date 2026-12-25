package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

enum class SfxType {
    STEP,
    CHOP,
    MINE,
    SWORD,
    MAGE_ATTACK,
    MAGIC,
    SKILL,
    HIT,
    HURT,
    DEFEAT,
    COIN,
    WATER,
    FISH_CAST,
    FISH_CATCH,
    BUILD,
    LEVELUP,
    UI_CLICK
}

data class SfxEvent(
    val type: SfxType,
    val volume: Float = 0.80f,
    val pitchJitter: Float = 0.06f
)

class GameAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<SfxType, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()

    private val prefs = appContext.getSharedPreferences("lembah_agung_audio_prefs", Context.MODE_PRIVATE)

    var muted by mutableStateOf(false)
        private set

    var musicVolume by mutableStateOf(prefs.getFloat("music_volume", 0.60f).coerceIn(0f, 1f))
        private set

    var sfxVolume by mutableStateOf(prefs.getFloat("sfx_volume", 0.85f).coerceIn(0f, 1f))
        private set

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attrs)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }

        soundIds[SfxType.STEP] = soundPool.load(appContext, R.raw.sfx_step, 1)
        soundIds[SfxType.CHOP] = soundPool.load(appContext, R.raw.sfx_chop, 1)
        soundIds[SfxType.MINE] = soundPool.load(appContext, R.raw.sfx_mine, 1)
        soundIds[SfxType.SWORD] = soundPool.load(appContext, R.raw.sfx_sword, 1)
        soundIds[SfxType.MAGE_ATTACK] = soundPool.load(appContext, R.raw.sfx_mage_attack, 1)
        soundIds[SfxType.MAGIC] = soundPool.load(appContext, R.raw.sfx_magic, 1)
        soundIds[SfxType.SKILL] = soundPool.load(appContext, R.raw.sfx_skill, 1)
        soundIds[SfxType.HIT] = soundPool.load(appContext, R.raw.sfx_hit, 1)
        soundIds[SfxType.HURT] = soundPool.load(appContext, R.raw.sfx_hurt, 1)
        soundIds[SfxType.DEFEAT] = soundPool.load(appContext, R.raw.sfx_defeat, 1)
        soundIds[SfxType.COIN] = soundPool.load(appContext, R.raw.sfx_coin, 1)
        soundIds[SfxType.WATER] = soundPool.load(appContext, R.raw.sfx_water, 1)
        soundIds[SfxType.FISH_CAST] = soundPool.load(appContext, R.raw.sfx_fish_cast, 1)
        soundIds[SfxType.FISH_CATCH] = soundPool.load(appContext, R.raw.sfx_fish_catch, 1)
        soundIds[SfxType.BUILD] = soundPool.load(appContext, R.raw.sfx_build, 1)
        soundIds[SfxType.LEVELUP] = soundPool.load(appContext, R.raw.sfx_levelup, 1)
        soundIds[SfxType.UI_CLICK] = soundPool.load(appContext, R.raw.sfx_ui_click, 1)
    }

    fun startBgm() {
        if (muted || musicVolume <= 0.005f) return
        try {
            val bgmGain = (musicVolume * 0.85f).coerceIn(0f, 1f)
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(appContext, R.raw.bgm_valley)?.apply {
                    isLooping = true
                    setVolume(bgmGain, bgmGain)
                }
            } else {
                mediaPlayer?.setVolume(bgmGain, bgmGain)
            }
            if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } catch (_: Exception) {
            // Ignore audio focus/device errors safely
        }
    }

    fun pauseBgm() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    fun updateMusicVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        musicVolume = clamped
        if (clamped > 0.005f && muted) {
            muted = false
        }
        prefs.edit().putFloat("music_volume", clamped).apply()
        if (clamped <= 0.005f) {
            pauseBgm()
        } else {
            val bgmGain = (clamped * 0.85f).coerceIn(0f, 1f)
            try {
                if (mediaPlayer == null) {
                    startBgm()
                } else {
                    mediaPlayer?.setVolume(bgmGain, bgmGain)
                    if (mediaPlayer?.isPlaying == false) {
                        mediaPlayer?.start()
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun updateSfxVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        sfxVolume = clamped
        if (clamped > 0.005f && muted) {
            muted = false
        }
        prefs.edit().putFloat("sfx_volume", clamped).apply()
    }

    fun toggleMute() {
        muted = !muted
        if (muted) {
            pauseBgm()
        } else {
            startBgm()
        }
    }

    fun playSfx(type: SfxType, volume: Float = 0.80f, rate: Float = 1.0f, pitchJitter: Float = 0.05f) {
        if (muted || sfxVolume <= 0.005f) return
        val id = soundIds[type] ?: return
        if (!loadedIds.contains(id)) return
        val jitter = if (pitchJitter > 0f) (Random.nextFloat() * 2f - 1f) * pitchJitter else 0f
        val finalRate = (rate + jitter).coerceIn(0.65f, 1.55f)
        val clampedVol = (volume * sfxVolume).coerceIn(0f, 1f)
        val priority = when (type) {
            SfxType.LEVELUP, SfxType.SKILL, SfxType.BUILD, SfxType.DEFEAT -> 3
            SfxType.STEP -> 0
            else -> 1
        }
        try {
            soundPool.play(id, clampedVol, clampedVol, priority, 0, finalRate)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        try {
            soundPool.release()
        } catch (_: Exception) {
        }
        loadedIds.clear()
    }
}

@Composable
fun rememberGameAudioManager(): GameAudioManager {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val manager = remember(context) { GameAudioManager(context) }

    DisposableEffect(manager, lifecycleOwner) {
        manager.startBgm()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> manager.startBgm()
                Lifecycle.Event.ON_PAUSE -> manager.pauseBgm()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            manager.release()
        }
    }
    return manager
}
