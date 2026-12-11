package com.example

import com.example.audio.ArcadeSfx
import com.example.audio.RetroArcadeWaveGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class RetroArcadeWaveGeneratorTest {

  @Test
  fun everyArcadeSfxProducesValidNonSilentRiffWaveBytes() {
    for (sfx in ArcadeSfx.entries) {
      val samples = RetroArcadeWaveGenerator.generatePcmSamples(sfx)
      assertTrue("${sfx.name} should have PCM samples", samples.size >= 500)

      val maxAmplitude = samples.maxOf { abs(it.toInt()) }
      assertTrue("${sfx.name} should be audible (peak=$maxAmplitude)", maxAmplitude >= 2_500)

      val wav = RetroArcadeWaveGenerator.generateWavBytes(sfx)
      assertEquals(44 + samples.size * 2, wav.size)

      // Verify RIFF / WAVE / fmt / data header tags
      assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
      assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
      assertEquals("fmt ", String(wav, 12, 4, Charsets.US_ASCII))
      assertEquals("data", String(wav, 36, 4, Charsets.US_ASCII))

      // Verify PCM format (1), mono channel (1), sample rate (22050), 16-bit depth
      assertEquals(1, readShortLE(wav, 20))
      assertEquals(1, readShortLE(wav, 22))
      assertEquals(RetroArcadeWaveGenerator.SAMPLE_RATE, readIntLE(wav, 24))
      assertEquals(16, readShortLE(wav, 34))
      assertEquals(samples.size * 2, readIntLE(wav, 40))
      assertEquals(36 + samples.size * 2, readIntLE(wav, 4))
    }
  }

  @Test
  fun waveGenerationIsDeterministicAcrossRuns() {
    val first = RetroArcadeWaveGenerator.generateWavBytes(ArcadeSfx.COIN)
    val second = RetroArcadeWaveGenerator.generateWavBytes(ArcadeSfx.COIN)
    assertTrue(first.contentEquals(second))
  }

  private fun readShortLE(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or ((bytes[offset + 1].toInt() and 0xFF) shl 8)

  private fun readIntLE(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or
      ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
      ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
      ((bytes[offset + 3].toInt() and 0xFF) shl 24)
}
