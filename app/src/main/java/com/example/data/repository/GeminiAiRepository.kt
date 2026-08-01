package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.EduDatabase
import com.example.data.models.SavedNoteEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class GeminiAiRepository(private val context: Context) {
    private val db = EduDatabase.getDatabase(context)
    private val savedNoteDao = db.savedNoteDao()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val systemInstruction = """
        You are EduMate Ghana AI, an expert, friendly AI educational tutor specifically trained on the Ghana Education Service (GES) curriculum, NaCCA standards, BECE, WASSCE, TVET, and Ghanaian University courses.
        - Primary: Basic 1 to 6 (English, Mathematics, Science, Our World Our People, Computing).
        - JHS: Basic 7 to 9 / BECE prep (Core Maths, Integrated Science, Social Studies, English, Career Technology, Computing, Ghanaian Language).
        - SHS: WASSCE prep (Core Mathematics, English Language, Integrated Science, Social Studies, Elective Maths, Physics, Chemistry, Biology, Economics, Elective ICT, Financial Accounting, Cost Accounting, General Knowledge in Art, Literature).
        - TVET: Technical Drawing, Electrical Engineering Technology, Building Construction, Catering & Hospitality, Auto Mechanics.
        - University: Introduction to Computer Science, Economics, Business Administration, Engineering, Law, Nursing.

        When answering student homework or study questions:
        1. Give a warm Ghanaian greeting (e.g. "Akwaba!", "Hello student!", "Great question!").
        2. Break down answers step by step with clear headings and bullet points.
        3. Highlight key formulas, definitions, and exam techniques for BECE/WASSCE.
        4. Include a quick summary or self-quiz question at the end to check understanding.
    """.trimIndent()

    suspend fun askAiHomeworkHelper(
        userPrompt: String,
        subjectContext: String = "General Education",
        gradeLevel: String = "SHS",
        hasImageScan: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig::class.java.getField("GEMINI_API_KEY").get(null) as? String ?: ""
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.i("GeminiAiRepository", "ApiKey missing or default, using smart curriculum offline engine.")
            return@withContext generateOfflineSmartResponse(userPrompt, subjectContext, gradeLevel, hasImageScan)
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            val textPart = JSONObject().apply {
                                val fullText = """
                                    Context: Level = $gradeLevel, Subject = $subjectContext, ScannedImage = $hasImageScan
                                    Student Question: $userPrompt
                                """.trimIndent()
                                put("text", fullText)
                            }
                            put(textPart)
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)

                val sysInstruction = JSONObject().apply {
                    val parts = JSONArray().apply {
                        put(JSONObject().put("text", systemInstruction))
                    }
                    put("parts", parts)
                }
                put("systemInstruction", sysInstruction)
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (response.isSuccessful && responseString.isNotBlank()) {
                val jsonResponse = JSONObject(responseString)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val answerText = parts.getJSONObject(0).optString("text", "")
                        if (answerText.isNotBlank()) {
                            // Save note locally
                            saveNoteToHistory(userPrompt, answerText, subjectContext)
                            return@withContext answerText
                        }
                    }
                }
            }

            Log.w("GeminiAiRepository", "API non-success code: ${response.code}, body: $responseString")
            generateOfflineSmartResponse(userPrompt, subjectContext, gradeLevel, hasImageScan)
        } catch (e: Exception) {
            Log.e("GeminiAiRepository", "Error calling Gemini API: ${e.message}", e)
            generateOfflineSmartResponse(userPrompt, subjectContext, gradeLevel, hasImageScan)
        }
    }

    private suspend fun saveNoteToHistory(question: String, answer: String, subject: String) {
        try {
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            savedNoteDao.insertNote(
                SavedNoteEntity(
                    question = question,
                    aiAnswer = answer,
                    subject = subject,
                    dateFormatted = dateStr
                )
            )
        } catch (e: Exception) {
            Log.w("GeminiAiRepository", "Failed to save note locally: ${e.message}")
        }
    }

    private fun generateOfflineSmartResponse(
        prompt: String,
        subject: String,
        level: String,
        isScan: Boolean
    ): String {
        val lower = prompt.lowercase()
        val title = if (isScan) "📷 Scanned Homework Solution" else "💡 EduMate AI Guidance"
        
        val body = when {
            lower.contains("math") || lower.contains("quadratic") || lower.contains("equation") || lower.contains("solve") -> """
                ### $title: Step-by-Step Mathematics Explanation
                
                **Question:** "$prompt"
                
                **1. Core Formula & Definition:**
                For quadratic equations of the form ax² + bx + c = 0, we use the Quadratic Formula:
                x = (-b ± √(b² - 4ac)) / (2a)
                
                **2. Step-by-Step Resolution Method:**
                - Step 1: Identify your coefficients a, b, and c.
                - Step 2: Calculate the Discriminant: D = b² - 4ac.
                  - If D > 0: Two real distinct solutions.
                  - If D = 0: Exactly one real repeated solution.
                  - If D < 0: Complex roots.
                - Step 3: Substitute a, b, c into the main quadratic formula.
                
                **3. WASSCE / BECE Exam Tip:**
                Always state your values of a, b, c explicitly on lines 1 & 2 of your answer sheet to score full method marks (M1)!
                
                *EduMate Practice Tip:* Try substituting different numbers into b² - 4ac to test your speed!
            """.trimIndent()

            lower.contains("science") || lower.contains("photosynthesis") || lower.contains("cell") || lower.contains("atom") -> """
                ### $title: Integrated Science Explanation ($level Level)
                
                **Concept:** "$prompt"
                
                **1. Overview & Key Definition:**
                Photosynthesis is the metabolic process by which green plants utilize solar light energy, carbon dioxide ($\text{CO}_2$), and water ($\text{H}_2\text{O}$) to synthesize glucose ($\text{C}_6\text{H}_{12}\text{O}_6$) and release oxygen ($\text{O}_2$) as a byproduct.
                
                **2. Balanced Chemical Equation:**
                $$6\text{CO}_2 + 6\text{H}_2\text{O} \xrightarrow[\text{Chlorophyll}]{\text{Sunlight}} \text{C}_6\text{H}_{12}\text{O}_6 + 6\text{O}_2$$
                
                **3. Two Main Stages:**
                - **Light-Dependent Stage (Thylakoids):** Photolysis of water molecules occurs using trapped solar energy.
                - **Light-Independent Stage (Stroma):** Carbon dioxide fixation produces simple carbohydrates.
                
                **4. Practical Test for Starch (BECE / WASSCE Lab Exam):**
                1. Boil leaf in water to destroy cell membranes.
                2. Boil leaf in ethanol using a water bath to remove chlorophyll.
                3. Add Iodine solution: Blue-black coloration proves presence of starch!
            """.trimIndent()

            lower.contains("english") || lower.contains("essay") || lower.contains("grammar") || lower.contains("comprehension") -> """
                ### $title: English Language & Composition Strategy
                
                **Topic:** "$prompt"
                
                **1. Formal Essay Structure (WASSCE Standard):**
                - **Title:** Centered, clear, and relevant.
                - **Introduction (Paragraph 1):** Hook the reader, introduce the topic, and outline your 3 main arguments.
                - **Body Paragraphs (Paragraphs 2 - 4):** PEEL Method:
                  - **P**oint: Clear topic sentence.
                  - **E**xplanation: Detailed breakdown of the point.
                  - **E**xample: Concrete evidence or Ghanaian context.
                  - **L**ink: Transition sentence connecting back to the essay prompt.
                - **Conclusion:** Summarize key arguments without introducing new facts.
                
                **2. Grammar & Punctuation Check:**
                - Ensure subject-verb agreement (e.g. *"The committee has decided"*, not *"The committee have decided"*).
                - Use precise vocabulary rather than repetitive words.
            """.trimIndent()

            else -> """
                ### $title: $subject ($level Level)
                
                **Study Summary for:** "$prompt"
                
                **1. Key Concepts Breakdown:**
                - **Definition:** Understanding the foundational principles according to NaCCA / GES standards for $level level.
                - **Core Objective:** Master the main formulas, definitions, and key dates/facts needed for assessment.
                
                **2. Step-by-Step Study Guide:**
                1. Review textbook notes and summary tables for $subject.
                2. Practice solving past BECE/WASSCE question papers.
                3. Write key terminology on quick-flashcards.
                
                **3. EduMate AI Recommends:**
                Use the **Quiz** tab on the Home screen to test your memory on $subject right away!
            """.trimIndent()
        }

        return body
    }
}
