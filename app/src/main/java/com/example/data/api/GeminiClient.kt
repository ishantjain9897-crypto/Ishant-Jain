package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    /**
     * Generates a personalized recommendation based on user's progress & schedule.
         */
    suspend fun generatePersonalizedRecommendation(prompt: String): String {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return "Note: Gemini API key is currently in local dummy mode or not configured. To enable live recommendations, add your GEMINI_API_KEY to user secrets. \n\n💡 General Recommendation: Break your study tasks into 2 or 3 solid 25-minute Pomodoro sessions today with 5-minute intervals. Focus on high priority items first!"
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.7f),
            systemInstruction = Content(parts = listOf(Part(text = "You are Inprep, a super encouraging AI academic advisor. Provide direct, highly motivational, bulleted study recommendations based on the student's study logs and tasks. Limit advice to 3 key bullet items.")))
        )

        return try {
            val response = service.generateContent(
                model = "gemini-3.5-flash",
                apiKey = apiKey,
                request = request
            )
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No recommendation generated. Keep doing your best!"
        } catch (e: Exception) {
            "Offline/Alternative Mode: Focus on high-priority subjects for 45 minutes today, drink water, and review key definitions. [Error: ${e.localizedMessage ?: "Network issue"}]"
        }
    }

    /**
     * Solves a student doubt step-by-step using live Gemini models.
     */
    suspend fun solveDoubtWithAi(question: String, subjectContext: String, classLevel: String): String {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return "Note: No Gemini API key has been registered in the Secrets panel yet, running in smart offline/fallback mode.\n\n📚 DOUBT ANSWER (GUIDELINE):\nFor the question: \"$question\"\n\n1. Identify given parameters & formulas. (e.g. for Newton's laws use F=ma, or for Light reflection use Snell's Law or 1/f = 1/v + 1/u).\n2. Apply algebraic operations step-by-step.\n3. Verify your results against standard NCERT back-of-the-chapter solution papers.\n\n💡 Pro Tip: Study CBSE exam prep guides on learninsta and PhysicsWallah for highly useful solved exercises of $classLevel level."
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = question)))),
            generationConfig = GenerationConfig(temperature = 0.7f),
            systemInstruction = Content(parts = listOf(Part(text = "You are Inprep AI Tutor, an elite academy instructor. Solve the user's study doubt for $classLevel $subjectContext. Break your solution into clear step-by-step mathematical or conceptual stages, list critical formulas, and provide a clear final answer. Keep it extremely encouraging and student-friendly.")))
        )

        return try {
            val response = service.generateContent(
                model = "gemini-3.5-flash",
                apiKey = apiKey,
                request = request
            )
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I attempted to calculate an explanation, but no response parts were returned by the model. Try rephrasing your homework query!"
        } catch (e: Exception) {
            "An error occurred while connecting to the tutor server: ${e.localizedMessage ?: "Unknown network exception"}. Recommended step: Double check that your device is online!"
        }
    }
}
