package com.example.data

import android.util.Log
import com.example.model.BahanaLanguage
import com.example.model.BahanaPersonality
import com.example.model.DramaLevel
import com.example.model.ExcuseCardData
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "ExcuseGeneratorRepo"

class ExcuseGeneratorRepository {

    private val comedyMechanisms = listOf(
        "Fake Scientific Theory",
        "Bollywood Courtroom Argument",
        "Object Personification",
        "Corporate Quarterly Pivot",
        "Cosmic Multiverse Misunderstanding",
        "Cricket Commentary Replay",
        "Desi Family Psychology",
        "Absurd Bureaucratic Committee",
        "Reverse Logic Uno Card",
        "Poetic Shayari Tragedy",
        "Supervillain Masterplan",
        "Philosophy & Moh-Maya"
    )

    private val excuseListSchema = Schema.obj(
        properties = mapOf(
            "excuses" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(
                            description = "Short, catchy, hilarious 2-5 word title for this excuse (e.g. 'Operation Marks Recovery')"
                        ),
                        "excuseText" to Schema.string(
                            description = "2-4 sentences of funny, punchy excuse or honest comedy line with an unexpected twist and personality voice"
                        ),
                        "comedyMechanism" to Schema.string(
                            description = "The comedy device used (e.g. 'Multiverse Twist', 'Corporate Pivot', 'Courtroom Logic')"
                        ),
                        "personalityUsed" to Schema.string(
                            description = "Name of the personality style actually used for this card"
                        )
                    )
                ),
                description = "Exactly the requested number of genuinely distinct, creative excuses"
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                temperature = 1.0f
                topP = 0.95f
                responseMimeType = "application/json"
                responseSchema = excuseListSchema
            }
        )
    }

    suspend fun generateExcuses(
        situation: String,
        dramaLevel: DramaLevel,
        personality: BahanaPersonality,
        language: BahanaLanguage,
        isHonestMode: Boolean,
        count: Int = 5,
        recentAvoidList: List<String> = emptyList()
    ): List<ExcuseCardData> {
        val chosenMechanisms = comedyMechanisms.shuffled().take(count)
        val prompt = buildPrompt(
            situation = situation,
            dramaLevel = dramaLevel,
            personality = personality,
            language = language,
            isHonestMode = isHonestMode,
            count = count,
            chosenMechanisms = chosenMechanisms,
            recentAvoidList = recentAvoidList
        )

        try {
            val response = withTimeout(15_000L) {
                model.generateContent(prompt)
            }
            val rawJson = response.text
            if (rawJson.isNullOrBlank()) {
                throw IllegalStateException("Story writer returned an empty response.")
            }
            return parseExcusesJson(
                rawJson = rawJson,
                situation = situation,
                dramaLevel = dramaLevel,
                requestedPersonality = personality,
                language = language,
                isHonestMode = isHonestMode
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Cloud story generation timed out", e)
            throw IllegalStateException("Bahana Studio took too long — switching to instant comedy lines.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Cloud excuse generation failed", e)
            throw e
        }
    }

    private fun buildPrompt(
        situation: String,
        dramaLevel: DramaLevel,
        personality: BahanaPersonality,
        language: BahanaLanguage,
        isHonestMode: Boolean,
        count: Int,
        chosenMechanisms: List<String>,
        recentAvoidList: List<String>
    ): String {
        val personalityBlock = if (personality == BahanaPersonality.RANDOM) {
            val picked = BahanaPersonality.concretePersonalities().shuffled().take(count)
            "Use a DIFFERENT personality for each of the $count items: " +
                picked.mapIndexed { i, p -> "#${i + 1}: ${p.label} (${p.promptGuidance})" }.joinToString("; ")
        } else {
            "Personality: ${personality.label} — ${personality.promptGuidance}"
        }

        val modeInstruction = if (isHonestMode) {
            """
            HONEST MODE IS ACTIVE ("Bahana nahi, sach bolne ka funny tareeka"):
            - Do NOT invent deceptive lies or fake stories!
            - The person MUST admit the truth respectfully and directly, while making the explanation hilarious, self-aware, relatable, and charming so the listener laughs instead of getting angry.
            - Keep the truth intact (e.g., admitting they forgot, wasted time, messed up, or felt lazy) with witty Indian humor and a constructive closing line.
            """.trimIndent()
        } else {
            """
            CREATIVE EXCUSE MODE:
            - Invent wildly creative, memorable excuses tailored SPECIFICALLY to the exact situation above.
            - Every excuse MUST directly reference specific nouns, people, or context from the user's situation! Never give generic excuses that ignore the user's prompt.
            - NEVER use cliché excuses: NO internet/Wi-Fi down, NO alarm didn't ring, NO dog ate homework, NO traffic jam, NO generic "I forgot", NO generic family emergency, NO boring 1-liners.
            """.trimIndent()
        }

        val avoidSection = if (recentAvoidList.isNotEmpty()) {
            "ALREADY GENERATED IN THIS SESSION (DO NOT REPEAT OR CLOSELY PARAPHRASE):\n- " +
                recentAvoidList.take(20).joinToString("\n- ")
        } else {
            ""
        }

        return """
            You are BahanaBaazi, India's funniest comedy writer blending Indian meme culture, Bollywood drama, college/school banter, and desi family humour.

            USER'S SITUATION:
            "$situation"

            REQUIREMENTS:
            - Generate EXACTLY $count completely distinct, unexpected outputs.
            - Drama Level: ${dramaLevel.label} — ${dramaLevel.promptGuidance}
            - $personalityBlock
            - Language Rule: ${language.promptGuidance}
            - Assign a DIFFERENT comedy angle to each item: ${chosenMechanisms.mapIndexed { idx, m -> "${idx + 1}. $m" }.joinToString(", ")}.
            - Keep every line clean, punchy, fun, and non-offensive.
            - Each `title` must be catchy (2-5 words). Each `excuseText` should be 2-4 crisp, hilarious sentences with a clear setup and an unexpected twist/punchline.

            $modeInstruction

            $avoidSection
        """.trimIndent()
    }

    private fun parseExcusesJson(
        rawJson: String,
        situation: String,
        dramaLevel: DramaLevel,
        requestedPersonality: BahanaPersonality,
        language: BahanaLanguage,
        isHonestMode: Boolean
    ): List<ExcuseCardData> {
        val root = JSONObject(rawJson)
        val array = root.getJSONArray("excuses")
        val results = mutableListOf<ExcuseCardData>()
        val concrete = BahanaPersonality.concretePersonalities()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val title = item.optString("title").trim().ifBlank { "Bahana #${i + 1}" }
            val text = item.optString("excuseText").trim()
            if (text.isBlank()) continue
            val mech = item.optString("comedyMechanism").trim().ifBlank { "Desi Plot Twist" }
            val usedName = item.optString("personalityUsed").trim()
            val resolvedPersonality = if (requestedPersonality == BahanaPersonality.RANDOM) {
                concrete.firstOrNull { usedName.contains(it.label, ignoreCase = true) }
                    ?: concrete[i % concrete.size]
            } else {
                requestedPersonality
            }

            results.add(
                ExcuseCardData(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    excuseText = text,
                    comedyMechanism = mech,
                    situationTitle = situation,
                    dramaLevel = dramaLevel,
                    personality = resolvedPersonality,
                    language = language,
                    isHonestMode = isHonestMode,
                    isAiGenerated = true
                )
            )
        }

        if (results.isEmpty()) {
            throw IllegalStateException("No excuses parsed from response.")
        }
        return results
    }
}
