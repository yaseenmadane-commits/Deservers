package com.example

import com.example.data.CenterCategory
import com.example.data.KarnatakaCentersDirectory
import com.example.data.WavAudioUtils
import com.example.ui.ChatModelTier
import com.example.ui.ChatPersonaPreset
import com.example.ui.ImageAspectChoice
import com.example.ui.LiveVoiceOption
import com.example.ui.theme.AppThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewAiMapFeaturesTest {

    @Test
    fun wavHeaderHasValidRiffWaveChunksAndPayloadSize() {
        val pcm = ByteArray(3200) { (it % 127).toByte() }
        val wav = WavAudioUtils.buildWavBytes(pcm)

        assertEquals(44 + pcm.size, wav.size)
        assertEquals("RIFF", String(wav.copyOfRange(0, 4), Charsets.US_ASCII))
        assertEquals("WAVE", String(wav.copyOfRange(8, 12), Charsets.US_ASCII))
        assertEquals("fmt ", String(wav.copyOfRange(12, 16), Charsets.US_ASCII))
        assertEquals("data", String(wav.copyOfRange(36, 40), Charsets.US_ASCII))
    }

    @Test
    fun rmsComputationStaysNormalizedWithinZeroToOne() {
        assertEquals(0f, WavAudioUtils.computeRmsNormalized(ShortArray(10), 0), 0.0001f)
        val loud = ShortArray(64) { Short.MAX_VALUE }
        val level = WavAudioUtils.computeRmsNormalized(loud, loud.size)
        assertTrue(level in 0.9f..1.0f)
    }

    @Test
    fun karnatakaCentersDirectoryHasValidCoordinatesAndFiltering() {
        val all = KarnatakaCentersDirectory.allCenters
        assertTrue(all.size >= 8)
        all.forEach { center ->
            assertTrue("Latitude out of Karnataka range for ${center.id}", center.latitude in 11.5..18.5)
            assertTrue("Longitude out of Karnataka range for ${center.id}", center.longitude in 74.0..78.5)
            assertTrue(center.portalUrl.startsWith("https://"))
        }

        val kmdc = KarnatakaCentersDirectory.filterCenters("", CenterCategory.MINORITY_KMDC)
        assertTrue(kmdc.isNotEmpty() && kmdc.all { it.category == CenterCategory.MINORITY_KMDC })

        val mysuru = KarnatakaCentersDirectory.filterCenters("Mysuru", null)
        assertTrue(mysuru.any { it.district.contains("Mysuru", ignoreCase = true) })
    }

    @Test
    fun mapsKeyValidationRejectsBlankAndPlaceholder() {
        assertFalse(KarnatakaCentersDirectory.isMapsKeyConfigured(""))
        assertFalse(KarnatakaCentersDirectory.isMapsKeyConfigured("   "))
        assertFalse(KarnatakaCentersDirectory.isMapsKeyConfigured("YOUR_GOOGLE_MAPS_API_KEY"))
        assertTrue(KarnatakaCentersDirectory.isMapsKeyConfigured("AIzaSyFakeKeyForFormatCheck123456"))
    }

    @Test
    fun chatModelTiersUseSupportedGeminiModelsOnly() {
        val ids = ChatModelTier.entries.map { it.modelId }
        assertTrue("gemini-3.8-flash" in ids)
        assertTrue("gemini-3.5-flash-lite" in ids)
        assertTrue("gemini-4-argon" in ids)
        assertTrue(ids.none { it.contains("1.5") || it.contains("2.0") || it.contains("2.5") })
        assertTrue(ChatPersonaPreset.entries.size >= 3)
        assertTrue(LiveVoiceOption.entries.isNotEmpty())
        assertTrue(ImageAspectChoice.entries.size == 3)
    }

    @Test
    fun themeModeRoundTripSupportsPureWhiteAndSystemFallback() {
        assertEquals(AppThemeMode.WHITE, AppThemeMode.fromCode("white"))
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromCode("light"))
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromCode("dark"))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromCode("system"))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromCode("unknown_value"))
    }
}
