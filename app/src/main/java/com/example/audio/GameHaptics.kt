package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.atomic.AtomicLong

/**
 * Tactile haptic feedback engine for mobile game feel:
 * - lightClick: crisp 3D button press
 * - tapeSliceTick: rhythmic resistance while slicing cardboard tape
 * - mediumSnap: repair screw snap, bid placed, scrap collected
 * - heavySuccess: box pop open, sale completed, upgrade purchased
 * - celebrationBurst: legendary reveal, jackpot, achievement/bonus claim
 * - warningBuzz: auction final 3 seconds, trap item, fraud caught
 */
class GameHaptics(context: Context) {

  private val vibrator: Vibrator? = runCatching {
    val appCtx = context.applicationContext
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val mgr = appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      mgr?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
  }.getOrNull()

  private val lastClickMs = AtomicLong(0L)

  @Volatile
  var enabled: Boolean = true

  fun lightClick() {
    if (!canVibrate()) return
    val now = System.currentTimeMillis()
    val prev = lastClickMs.get()
    if (now - prev < 40L) return
    if (!lastClickMs.compareAndSet(prev, now)) return
    oneShot(durationMs = 12L, amplitude = 70)
  }

  fun tapeSliceTick() {
    if (!canVibrate()) return
    oneShot(durationMs = 15L, amplitude = 105)
  }

  fun mediumSnap() {
    if (!canVibrate()) return
    oneShot(durationMs = 24L, amplitude = 155)
  }

  fun heavySuccess() {
    if (!canVibrate()) return
    waveform(
      timings = longArrayOf(0L, 26L, 38L, 42L),
      amplitudes = intArrayOf(0, 175, 0, 235),
    )
  }

  fun celebrationBurst() {
    if (!canVibrate()) return
    waveform(
      timings = longArrayOf(0L, 20L, 32L, 26L, 32L, 52L),
      amplitudes = intArrayOf(0, 150, 0, 200, 0, 255),
    )
  }

  fun warningBuzz() {
    if (!canVibrate()) return
    waveform(
      timings = longArrayOf(0L, 36L, 44L, 54L),
      amplitudes = intArrayOf(0, 200, 0, 225),
    )
  }

  private fun canVibrate(): Boolean {
    if (!enabled) return false
    val v = vibrator ?: return false
    return runCatching { v.hasVibrator() }.getOrDefault(false)
  }

  private fun oneShot(durationMs: Long, amplitude: Int) {
    val v = vibrator ?: return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val effect = if (v.hasAmplitudeControl()) {
          VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
        } else {
          VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        v.vibrate(effect)
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(durationMs)
      }
    }
  }

  private fun waveform(timings: LongArray, amplitudes: IntArray) {
    val v = vibrator ?: return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val effect = if (v.hasAmplitudeControl()) {
          VibrationEffect.createWaveform(timings, amplitudes, -1)
        } else {
          VibrationEffect.createWaveform(timings, -1)
        }
        v.vibrate(effect)
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(timings, -1)
      }
    }
  }
}
