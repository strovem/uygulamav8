package com.example.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Retro 8-bit/16-bit arcade sound effect catalog.
 * Each effect is synthesized into deterministic 16-bit mono PCM WAV bytes for Android SoundPool.
 */
enum class ArcadeSfx(val fileName: String) {
  UI_CLICK("sfx_ui_click_v2.wav"),
  TAPE_SLICE("sfx_tape_slice_v2.wav"),
  BOX_OPEN("sfx_box_open_v2.wav"),
  COIN("sfx_coin_v2.wav"),
  GOLD_SHIMMER("sfx_gold_shimmer_v2.wav"),
  SUCCESS_FANFARE("sfx_success_fanfare_v2.wav"),
  EPIC_FANFARE("sfx_epic_fanfare_v2.wav"),
  REPAIR_TICK("sfx_repair_tick_v2.wav"),
  ITEM_COMMON_POP("sfx_item_pop_v2.wav"),
  ITEM_RARE_CHIME("sfx_item_rare_v2.wav"),
  UV_ORIGINAL("sfx_uv_original_v2.wav"),
  DOOR_BELL("sfx_door_bell_v2.wav"),
  TRAP_FAIL("sfx_trap_fail_v2.wav"),
  FRAUD_ALARM("sfx_fraud_alarm_v2.wav"),
}

/**
 * Pure-Kotlin retro chiptune waveform & RIFF/WAVE encoder.
 * Synthesizes crisp pulse/square waves, triangle bass, and 15-bit LFSR arcade noise
 * with zero external audio asset dependencies.
 */
object RetroArcadeWaveGenerator {

  const val SAMPLE_RATE: Int = 22_050
  private const val WAV_HEADER_SIZE: Int = 44

  fun generateWavBytes(sfx: ArcadeSfx): ByteArray {
    val samples = generatePcmSamples(sfx)
    return encodeWav(samples, SAMPLE_RATE)
  }

  fun generatePcmSamples(sfx: ArcadeSfx): ShortArray = when (sfx) {
    ArcadeSfx.UI_CLICK -> generateUiClick()
    ArcadeSfx.TAPE_SLICE -> generateTapeSlice()
    ArcadeSfx.BOX_OPEN -> generateBoxOpen()
    ArcadeSfx.COIN -> generateArcadeCoin()
    ArcadeSfx.GOLD_SHIMMER -> generateGoldShimmer()
    ArcadeSfx.SUCCESS_FANFARE -> generateSuccessFanfare()
    ArcadeSfx.EPIC_FANFARE -> generateEpicFanfare()
    ArcadeSfx.REPAIR_TICK -> generateRepairTick()
    ArcadeSfx.ITEM_COMMON_POP -> generateItemCommonPop()
    ArcadeSfx.ITEM_RARE_CHIME -> generateItemRareChime()
    ArcadeSfx.UV_ORIGINAL -> generateUvOriginal()
    ArcadeSfx.DOOR_BELL -> generateDoorBell()
    ArcadeSfx.TRAP_FAIL -> generateTrapFail()
    ArcadeSfx.FRAUD_ALARM -> generateFraudAlarm()
  }

  /**
   * Encodes mono 16-bit signed PCM samples into a standard little-endian RIFF/WAVE byte array.
   */
  fun encodeWav(samples: ShortArray, sampleRate: Int = SAMPLE_RATE): ByteArray {
    val dataSize = samples.size * 2
    val chunkSize = 36 + dataSize
    val byteRate = sampleRate * 2 // mono * 16-bit (2 bytes)
    val bytes = ByteArray(WAV_HEADER_SIZE + dataSize)

    // "RIFF"
    bytes[0] = 'R'.code.toByte()
    bytes[1] = 'I'.code.toByte()
    bytes[2] = 'F'.code.toByte()
    bytes[3] = 'F'.code.toByte()
    writeIntLE(bytes, 4, chunkSize)

    // "WAVE"
    bytes[8] = 'W'.code.toByte()
    bytes[9] = 'A'.code.toByte()
    bytes[10] = 'V'.code.toByte()
    bytes[11] = 'E'.code.toByte()

    // "fmt "
    bytes[12] = 'f'.code.toByte()
    bytes[13] = 'm'.code.toByte()
    bytes[14] = 't'.code.toByte()
    bytes[15] = ' '.code.toByte()
    writeIntLE(bytes, 16, 16) // PCM subchunk size
    writeShortLE(bytes, 20, 1) // AudioFormat = 1 (PCM)
    writeShortLE(bytes, 22, 1) // NumChannels = 1 (Mono)
    writeIntLE(bytes, 24, sampleRate)
    writeIntLE(bytes, 28, byteRate)
    writeShortLE(bytes, 32, 2) // BlockAlign = 2
    writeShortLE(bytes, 34, 16) // BitsPerSample = 16

    // "data"
    bytes[36] = 'd'.code.toByte()
    bytes[37] = 'a'.code.toByte()
    bytes[38] = 't'.code.toByte()
    bytes[39] = 'a'.code.toByte()
    writeIntLE(bytes, 40, dataSize)

    var offset = WAV_HEADER_SIZE
    for (sample in samples) {
      val v = sample.toInt()
      bytes[offset] = (v and 0xFF).toByte()
      bytes[offset + 1] = ((v ushr 8) and 0xFF).toByte()
      offset += 2
    }
    return bytes
  }

  // --- Retro Arcade Oscillators ---

  private fun pulseWave(phase: Double, duty: Double = 0.5): Double {
    val frac = phase - kotlin.math.floor(phase)
    return if (frac < duty) 1.0 else -1.0
  }

  private fun triangleWave(phase: Double): Double {
    val frac = phase - kotlin.math.floor(phase)
    return 4.0 * kotlin.math.abs(frac - 0.5) - 1.0
  }

  private fun sawWave(phase: Double): Double {
    val frac = phase - kotlin.math.floor(phase)
    return 2.0 * frac - 1.0
  }

  private class ArcadeNoiseLfsr(seed: Int = 0x5A3D) {
    private var state: Int = if (seed == 0) 0x5A3D else seed
    private var holdCounter: Int = 0
    private var currentValue: Double = 1.0

    fun next(divider: Int = 4): Double {
      if (holdCounter <= 0) {
        holdCounter = divider.coerceAtLeast(1)
        val bit = (state xor (state ushr 1)) and 1
        state = (state ushr 1) or (bit shl 14)
        currentValue = if ((state and 1) != 0) 1.0 else -1.0
      }
      holdCounter--
      return currentValue
    }
  }

  private fun toPcmShort(value: Double): Short =
    (value.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()

  // --- Individual Retro Arcade SFX Generators ---

  private fun generateUiClick(): ShortArray {
    val durationSec = 0.038
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var phase = 0.0
    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val progress = i.toDouble() / total
      val freq = 720.0 + 540.0 * progress
      phase += freq / SAMPLE_RATE
      val attack = (1.0 - exp(-t * 420.0))
      val decay = exp(-t * 82.0)
      val sample = pulseWave(phase, 0.25) * attack * decay * 0.44
      out[i] = toPcmShort(sample)
    }
    return out
  }

  private fun generateTapeSlice(): ShortArray {
    val durationSec = 0.072
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    val lfsr = ArcadeNoiseLfsr(0x4C11)
    var phase = 0.0
    var prevNoise = 0.0
    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val progress = i.toDouble() / total
      val env = sin(PI * progress) * exp(-t * 11.0)
      val rawNoise = lfsr.next(divider = 3)
      val crispNoise = rawNoise - 0.65 * prevNoise
      prevNoise = rawNoise

      val freq = 1_050.0 + 1_150.0 * progress
      phase += freq / SAMPLE_RATE
      val zip = pulseWave(phase, 0.25) * 0.34
      val sample = (crispNoise * 0.48 + zip) * env * 0.56
      out[i] = toPcmShort(sample)
    }
    return out
  }

  private fun generateBoxOpen(): ShortArray {
    val durationSec = 0.28
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    val lfsr = ArcadeNoiseLfsr(0x71E2)
    var bassPhase = 0.0
    var popPhase = 0.0
    var sparklePhase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val bassFreq = 148.0 - 90.0 * (t / durationSec)
      bassPhase += bassFreq / SAMPLE_RATE
      val thump = triangleWave(bassPhase) * exp(-t * 16.0) * 0.55

      val pop = if (t >= 0.04) {
        val pt = t - 0.04
        val popFreq = 280.0 + 460.0 * (1.0 - exp(-pt * 26.0))
        popPhase += popFreq / SAMPLE_RATE
        pulseWave(popPhase, 0.25) * exp(-pt * 15.0) * 0.38
      } else {
        0.0
      }

      val sparkle = if (t >= 0.11) {
        val st = t - 0.11
        val spFreq = if (st < 0.06) 1_046.50 else 1_567.98
        sparklePhase += spFreq / SAMPLE_RATE
        pulseWave(sparklePhase, 0.18) * exp(-st * 13.0) * 0.25
      } else {
        0.0
      }

      val burst = lfsr.next(divider = 5) * exp(-t * 34.0) * 0.16
      out[i] = toPcmShort((thump + pop + sparkle + burst) * 0.82)
    }
    return out
  }

  /**
   * Classic retro arcade coin sound: B5 (987.77 Hz) snap -> E6 (1318.51 Hz) sparkling sustain.
   */
  private fun generateArcadeCoin(): ShortArray {
    val durationSec = 0.31
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var p1 = 0.0
    var p2 = 0.0
    var pHarm = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val sample = if (t < 0.068) {
        p1 += 987.77 / SAMPLE_RATE
        val attack = (1.0 - exp(-t * 320.0))
        pulseWave(p1, 0.50) * attack * 0.50
      } else {
        val st = t - 0.068
        p2 += 1_318.51 / SAMPLE_RATE
        pHarm += 2_637.02 / SAMPLE_RATE
        val env = exp(-st * 10.5)
        (pulseWave(p2, 0.35) * 0.52 + pulseWave(pHarm, 0.25) * 0.18) * env
      }
      out[i] = toPcmShort(sample * 0.85)
    }
    return out
  }

  /**
   * Sparkling 8-bit golden glitter shimmer cascade (B5 -> D#6 -> F#6 -> B6 -> D#7 -> F#7)
   * synced with golden particle bursts on parcel opens, jackpots, and sales.
   */
  private fun generateGoldShimmer(): ShortArray {
    val notes = doubleArrayOf(987.77, 1_244.51, 1_479.98, 1_975.53, 2_489.02, 2_959.96)
    val noteStep = 0.044
    val durationSec = 0.38
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var leadPhase = 0.0
    var shimmerPhase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val idx = (t / noteStep).toInt().coerceAtMost(notes.lastIndex)
      val localT = t - idx * noteStep
      val freq = notes[idx]
      leadPhase += freq / SAMPLE_RATE
      shimmerPhase += (freq * 1.5) / SAMPLE_RATE

      val attack = 1.0 - exp(-localT * 320.0)
      val decay = if (idx == notes.lastIndex) exp(-localT * 8.5) else exp(-localT * 15.0)
      val tremolo = 0.78 + 0.22 * sin(2.0 * PI * 28.0 * t)
      val sparkle = (pulseWave(leadPhase, 0.22) * 0.44 + triangleWave(shimmerPhase) * 0.24) *
        attack * decay * tremolo
      out[i] = toPcmShort(sparkle * 0.86)
    }
    return out
  }

  /**
   * Upbeat 8-bit major arpeggio victory fanfare (C5 -> E5 -> G5 -> C6) with triangle bass.
   */
  private fun generateSuccessFanfare(): ShortArray {
    val notes = doubleArrayOf(523.25, 659.25, 783.99, 1_046.50)
    val noteStep = 0.072
    val durationSec = 0.44
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var leadPhase = 0.0
    var bassPhase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val noteIndex = (t / noteStep).toInt().coerceAtMost(notes.lastIndex)
      val localT = t - noteIndex * noteStep
      val freq = notes[noteIndex]
      leadPhase += freq / SAMPLE_RATE
      bassPhase += (if (noteIndex < 3) 261.63 else 523.25) / SAMPLE_RATE

      val env = if (noteIndex == notes.lastIndex) {
        exp(-localT * 6.5) * (1.0 - exp(-localT * 260.0))
      } else {
        exp(-localT * 11.0) * (1.0 - exp(-localT * 300.0))
      }
      val lead = pulseWave(leadPhase, 0.25) * 0.46
      val bass = triangleWave(bassPhase) * 0.24
      out[i] = toPcmShort((lead + bass) * env * 0.85)
    }
    return out
  }

  /**
   * Heroic arcade jackpot fanfare (C5 -> E5 -> G5 -> B5 -> C6 -> E6 -> G6).
   */
  private fun generateEpicFanfare(): ShortArray {
    val notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1_046.50, 1_318.51, 1_567.98)
    val noteStep = 0.064
    val durationSec = 0.64
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var leadPhase = 0.0
    var harmPhase = 0.0
    var bassPhase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val noteIndex = (t / noteStep).toInt().coerceAtMost(notes.lastIndex)
      val localT = t - noteIndex * noteStep
      val freq = notes[noteIndex]
      leadPhase += freq / SAMPLE_RATE
      harmPhase += (freq * 0.5) / SAMPLE_RATE
      bassPhase += (if (noteIndex < 4) 261.63 else 392.00) / SAMPLE_RATE

      val env = if (noteIndex == notes.lastIndex) {
        exp(-localT * 5.2) * (1.0 - exp(-localT * 240.0))
      } else {
        exp(-localT * 9.0) * (1.0 - exp(-localT * 280.0))
      }
      val lead = pulseWave(leadPhase, 0.25) * 0.42
      val harm = pulseWave(harmPhase, 0.50) * 0.18
      val bass = triangleWave(bassPhase) * 0.22
      out[i] = toPcmShort((lead + harm + bass) * env * 0.86)
    }
    return out
  }

  private fun generateRepairTick(): ShortArray {
    val durationSec = 0.095
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    val lfsr = ArcadeNoiseLfsr(0x2B91)
    var phase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val freq = if (t < 0.036) 460.0 else 740.0
      phase += freq / SAMPLE_RATE
      val snap = lfsr.next(divider = 3) * exp(-t * 95.0) * 0.30
      val tone = pulseWave(phase, 0.25) * exp(-t * 28.0) * 0.46
      out[i] = toPcmShort((tone + snap) * 0.85)
    }
    return out
  }

  private fun generateItemCommonPop(): ShortArray {
    val durationSec = 0.12
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var phase = 0.0
    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val progress = i.toDouble() / total
      val freq = 350.0 + 360.0 * progress
      phase += freq / SAMPLE_RATE
      val env = exp(-t * 24.0) * (1.0 - exp(-t * 260.0))
      out[i] = toPcmShort(pulseWave(phase, 0.5) * env * 0.52)
    }
    return out
  }

  private fun generateItemRareChime(): ShortArray {
    val notes = doubleArrayOf(587.33, 739.99, 880.00, 1_174.66)
    val noteStep = 0.058
    val durationSec = 0.33
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var phase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val idx = (t / noteStep).toInt().coerceAtMost(notes.lastIndex)
      val localT = t - idx * noteStep
      phase += notes[idx] / SAMPLE_RATE
      val env = if (idx == notes.lastIndex) exp(-localT * 9.0) else exp(-localT * 14.0)
      out[i] = toPcmShort(pulseWave(phase, 0.25) * env * 0.54)
    }
    return out
  }

  private fun generateUvOriginal(): ShortArray {
    val notes = doubleArrayOf(659.25, 880.00, 1_174.66, 1_318.51)
    val noteStep = 0.062
    val durationSec = 0.36
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var p1 = 0.0
    var p2 = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val idx = (t / noteStep).toInt().coerceAtMost(notes.lastIndex)
      val localT = t - idx * noteStep
      val freq = notes[idx]
      p1 += freq / SAMPLE_RATE
      p2 += (freq * 1.5) / SAMPLE_RATE
      val env = if (idx == notes.lastIndex) exp(-localT * 8.0) else exp(-localT * 12.0)
      val s = (pulseWave(p1, 0.25) * 0.44 + triangleWave(p2) * 0.20) * env
      out[i] = toPcmShort(s * 0.85)
    }
    return out
  }

  private fun generateDoorBell(): ShortArray {
    val durationSec = 0.26
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var phase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val second = t >= 0.105
      val localT = if (second) t - 0.105 else t
      val freq = if (second) 523.25 else 659.25
      phase += freq / SAMPLE_RATE
      val env = exp(-localT * 13.0) * (1.0 - exp(-localT * 240.0))
      out[i] = toPcmShort(pulseWave(phase, 0.35) * env * 0.52)
    }
    return out
  }

  private fun generateTrapFail(): ShortArray {
    val durationSec = 0.27
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var phase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val freq = when {
        t < 0.11 -> 235.0 - 45.0 * (t / 0.11)
        else -> 165.0 - 80.0 * ((t - 0.11) / (durationSec - 0.11))
      }
      phase += freq / SAMPLE_RATE
      val env = exp(-t * 7.5)
      val s = (sawWave(phase) * 0.38 + pulseWave(phase * 0.5, 0.5) * 0.24) * env
      out[i] = toPcmShort(s * 0.80)
    }
    return out
  }

  private fun generateFraudAlarm(): ShortArray {
    val durationSec = 0.42
    val total = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(total)
    var phase = 0.0

    for (i in 0 until total) {
      val t = i.toDouble() / SAMPLE_RATE
      val cycle = ((t / 0.095).toInt()) % 2
      val freq = if (cycle == 0) 620.0 else 390.0
      phase += freq / SAMPLE_RATE
      val env = exp(-t * 2.8) * (1.0 - exp(-t * 240.0))
      val s = (pulseWave(phase, 0.5) * 0.42 + sawWave(phase * 0.5) * 0.18) * env
      out[i] = toPcmShort(s * 0.85)
    }
    return out
  }

  private fun writeIntLE(buffer: ByteArray, offset: Int, value: Int) {
    buffer[offset] = (value and 0xFF).toByte()
    buffer[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    buffer[offset + 2] = ((value ushr 16) and 0xFF).toByte()
    buffer[offset + 3] = ((value ushr 24) and 0xFF).toByte()
  }

  private fun writeShortLE(buffer: ByteArray, offset: Int, value: Int) {
    buffer[offset] = (value and 0xFF).toByte()
    buffer[offset + 1] = ((value ushr 8) and 0xFF).toByte()
  }
}
