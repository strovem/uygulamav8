package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.model.RarityTier
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Android SoundPool tabanlı retro arcade ses motoru.
 * 8-bit/16-bit sentezlenmiş WAV kliplerini uygulama önbelleğine üretir ve düşük gecikmeli
 * çok kanallı (polyphonic) SoundPool üzerinden çalar.
 */
class SyntheticSoundEngine(
  context: Context,
) {

  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val soundIds = ConcurrentHashMap<ArcadeSfx, Int>()
  private val loadedSoundIds = ConcurrentHashMap<Int, Boolean>()
  private val isReleased = AtomicBoolean(false)
  private val lastClickTimestampMs = AtomicLong(0L)

  private val soundPool: SoundPool = SoundPool.Builder()
    .setMaxStreams(8)
    .setAudioAttributes(
      AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build(),
    )
    .build()

  @Volatile
  var enabled: Boolean = true

  init {
    soundPool.setOnLoadCompleteListener { _, sampleId, status ->
      if (status == 0 && !isReleased.get()) {
        loadedSoundIds[sampleId] = true
      }
    }
    preloadRetroArcadeClips()
  }

  private fun preloadRetroArcadeClips() {
    scope.launch {
      runCatching {
        val sfxDir = File(appContext.cacheDir, SFX_CACHE_DIR).apply { mkdirs() }
        for (sfx in ArcadeSfx.entries) {
          if (isReleased.get()) return@launch
          val wavFile = File(sfxDir, sfx.fileName)
          if (!wavFile.exists() || wavFile.length() < 48L) {
            val wavBytes = RetroArcadeWaveGenerator.generateWavBytes(sfx)
            wavFile.writeBytes(wavBytes)
          }
          if (isReleased.get()) return@launch
          val sampleId = soundPool.load(wavFile.absolutePath, 1)
          if (sampleId != 0) {
            soundIds[sfx] = sampleId
          }
        }
      }
    }
  }

  fun playUiClick() {
    if (!enabled || isReleased.get()) return
    val now = System.currentTimeMillis()
    val prev = lastClickTimestampMs.get()
    if (now - prev < CLICK_DEBOUNCE_MS) return
    if (!lastClickTimestampMs.compareAndSet(prev, now)) return
    playClip(sfx = ArcadeSfx.UI_CLICK, volume = 0.50f, rate = 1.0f, priority = 0)
  }

  fun playTapeTear(progress: Float) {
    val clamped = progress.coerceIn(0f, 1f)
    val rate = 0.85f + clamped * 0.65f
    playClip(sfx = ArcadeSfx.TAPE_SLICE, volume = 0.78f, rate = rate, priority = 1)
  }

  fun playBoxOpen() {
    playClip(sfx = ArcadeSfx.BOX_OPEN, volume = 0.92f, rate = 1.0f, priority = 2)
  }

  fun playItemReveal(rarity: RarityTier) {
    when (rarity) {
      RarityTier.TUZAK -> playClip(ArcadeSfx.TRAP_FAIL, volume = 0.84f, rate = 1.0f, priority = 2)
      RarityTier.YAYGIN -> playClip(ArcadeSfx.ITEM_COMMON_POP, volume = 0.78f, rate = 1.0f, priority = 1)
      RarityTier.NADIR -> playClip(ArcadeSfx.ITEM_RARE_CHIME, volume = 0.86f, rate = 1.0f, priority = 2)
      RarityTier.EPIK -> playClip(ArcadeSfx.SUCCESS_FANFARE, volume = 0.90f, rate = 1.06f, priority = 3)
      RarityTier.EFSANEVI -> playClip(ArcadeSfx.EPIC_FANFARE, volume = 0.96f, rate = 1.0f, priority = 4)
    }
  }

  fun playCoinSound() {
    playClip(sfx = ArcadeSfx.COIN, volume = 0.90f, rate = 1.0f, priority = 2)
  }

  fun playGoldShimmer(pitchBoost: Float = 1.0f) {
    playClip(
      sfx = ArcadeSfx.GOLD_SHIMMER,
      volume = 0.82f,
      rate = pitchBoost.coerceIn(0.85f, 1.35f),
      priority = 2,
    )
  }

  fun playSuccessFanfare() {
    playClip(sfx = ArcadeSfx.SUCCESS_FANFARE, volume = 0.88f, rate = 1.0f, priority = 3)
  }

  fun playRepairClick(stepIndex: Int) {
    val rate = (0.92f + stepIndex * 0.14f).coerceIn(0.85f, 1.75f)
    playClip(sfx = ArcadeSfx.REPAIR_TICK, volume = 0.76f, rate = rate, priority = 1)
  }

  fun playUvReveal(isOriginal: Boolean) {
    if (isOriginal) {
      playClip(sfx = ArcadeSfx.UV_ORIGINAL, volume = 0.88f, rate = 1.0f, priority = 2)
    } else {
      playClip(sfx = ArcadeSfx.TRAP_FAIL, volume = 0.84f, rate = 0.94f, priority = 2)
    }
  }

  fun playDoorBell() {
    playClip(sfx = ArcadeSfx.DOOR_BELL, volume = 0.72f, rate = 1.0f, priority = 1)
  }

  fun playFraudAlarm() {
    playClip(sfx = ArcadeSfx.FRAUD_ALARM, volume = 0.90f, rate = 1.0f, priority = 3)
  }

  fun release() {
    if (!isReleased.compareAndSet(false, true)) return
    scope.cancel()
    loadedSoundIds.clear()
    soundIds.clear()
    runCatching { soundPool.release() }
  }

  private fun playClip(
    sfx: ArcadeSfx,
    volume: Float,
    rate: Float,
    priority: Int,
  ) {
    if (!enabled || isReleased.get()) return
    val soundId = soundIds[sfx] ?: return
    if (loadedSoundIds[soundId] != true) return
    val clampedVol = volume.coerceIn(0f, 1f)
    val clampedRate = rate.coerceIn(0.5f, 2.0f)
    runCatching {
      soundPool.play(soundId, clampedVol, clampedVol, priority, 0, clampedRate)
    }
  }

  private companion object {
    const val SFX_CACHE_DIR = "retro_arcade_sfx_v2"
    const val CLICK_DEBOUNCE_MS = 45L
  }
}
