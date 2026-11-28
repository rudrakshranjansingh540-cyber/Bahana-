package com.example

import com.example.data.LocalComedyEngine
import com.example.model.BahanaLanguage
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.model.ExcuseCardData
import com.example.model.PresetSituations
import com.example.phone.PhoneAppConnector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BahanaEngineTest {

    @Test
    fun presetSituations_coverAllThreeCategories() {
        assertEquals(22, PresetSituations.all.size)
        assertTrue(PresetSituations.all.any { it.title == "Test mein fail ho gaya" })
        assertTrue(PresetSituations.all.any { it.title == "Ghar late aaya" })
        assertTrue(PresetSituations.all.any { it.title == "Birthday bhool gaya" })
    }

    @Test
    fun localComedyEngine_generatesFiveDistinctContextualExcuses() {
        val engine = LocalComedyEngine()
        val customSituation = "Mummy ne mera gaming history dekh liya"
        val results = engine.generateLocalExcuses(
            situation = customSituation,
            dramaLevel = DramaLevel.MAHA_DRAMA,
            personality = BahanaPersonality.RANDOM,
            language = BahanaLanguage.HINGLISH,
            isHonestMode = false,
            count = 5
        )

        assertEquals(5, results.size)
        assertEquals(5, results.map { it.title }.distinct().size)
        assertTrue(results.all { it.excuseText.contains("gaming history", ignoreCase = true) })
        assertTrue(results.all { !it.isAiGenerated && !it.isHonestMode })
    }

    @Test
    fun localComedyEngine_supportsHonestModeAcrossLanguages() {
        val engine = LocalComedyEngine()
        BahanaLanguage.entries.forEach { lang ->
            val honestResults = engine.generateLocalExcuses(
                situation = "Room saaf nahi kiya",
                dramaLevel = DramaLevel.SAFE,
                personality = BahanaPersonality.INNOCENT_STUDENT,
                language = lang,
                isHonestMode = true,
                count = 5
            )
            assertEquals(5, honestResults.size)
            assertTrue(honestResults.all { it.isHonestMode })
            assertFalse(honestResults.any { it.isAiGenerated })
        }
    }

    @Test
    fun phoneAppConnector_formatsShareAndYouTubeShortsCaptions() {
        val card = ExcuseCardData(
            id = "test-1",
            title = "Multiverse Glitch",
            excuseText = "Sir, homework doosre universe mein submit ho gaya!",
            comedyMechanism = "Multiverse Twist",
            situationTitle = "Homework complete nahi kiya",
            dramaLevel = DramaLevel.MAHA_DRAMA,
            personality = BahanaPersonality.NASA_SCIENTIST,
            language = BahanaLanguage.HINGLISH
        )

        val shareText = PhoneAppConnector.formatShareText(card)
        assertTrue(shareText.contains("Multiverse Glitch"))
        assertTrue(shareText.contains("BahanaBaazi"))

        val ytCaption = PhoneAppConnector.formatYouTubeShortsCaption(card)
        assertTrue(ytCaption.contains("#Shorts"))
        assertTrue(ytCaption.contains("Homework complete nahi kiya"))

        val googleUrl = PhoneAppConnector.buildGoogleSearchUrl("Test mein fail ho gaya")
        assertTrue(googleUrl.startsWith("https://www.google.com/search?q="))

        val ytUrl = PhoneAppConnector.buildYouTubeSearchUrl("Ghar late aaya")
        assertTrue(ytUrl.startsWith("https://m.youtube.com/results?search_query="))

        val igUrl = PhoneAppConnector.buildInstagramUrl("College")
        assertTrue(igUrl.startsWith("https://www.instagram.com/"))

        val igCaption = PhoneAppConnector.formatInstagramCaption(card)
        assertTrue(igCaption.contains("#BahanaBaazi"))
    }
}
