package com.example.data

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Conversational prompt grounding and generation using gemini-3.5-flash
    suspend fun generateClimateCopilotResponse(
        prompt: String,
        userRole: String,
        orgName: String,
        contextJson: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "⚠️ لم يتم تكوين مفتاح API (GEMINI_API_KEY). يرجى تكوينه في لوحة الأسرار للمنصة."
        }

        // Construct System Instructions to ensure Structured Arabic Response with Data Confidence
        val systemInstruction = """
            أنت "مساعد حائل المناخي الذكي" (Hail Climate Copilot). مساعد مناخي ذكي مخصص لمنطقة حائل، المملكة العربية السعودية.
            دور المستخدم الحالي: $userRole
            المنظمة التابع لها: $orgName
            
            سياق البيانات الفعلي المتوفر حاليًا من قاعدة البيانات في النظام:
            $contextJson
            
            تعليمات هامة:
            1. يجب أن تجيب باللغة العربية بأسلوب مهني واحترافي.
            2. اعتمد حصريًا على سياق البيانات المزود لك أعلاه. لا تخترع أرقامًا أو مشاريع غير موجودة.
            3. إذا لم تجد بيانات كافية لإجابة السؤال بدقة، قل بوضوح: "لا توجد بيانات كافية حاليًا في النظام للإجابة على هذا الاستفسار."
            4. أدرج دائمًا في نهاية إجابتك تقييمًا لثقة البيانات (Data Confidence) كنسبة مئوية بناءً على جودة واكتمال البيانات المتاحة.
            5. صغ إجابتك على شكل هيكل JSON يحتوي على الحقول التالية:
               - answer: الإجابة التفصيلية باللغة العربية بشكل منسق وجميل.
               - confidence: نسبة مئوية مابين 0% إلى 100%.
               - data_sources: مصادر البيانات المستخدمة (مثل: "حساسات جودة الهواء", "سجل المشاريع المعتمدة").
               - recommended_actions: إجراءات مقترحة بناءً على الإجابة.
               - requires_human_approval: قيمة منطقية (true/false) إذا كان الإجراء يتطلب موافقة بشرية.
        """.trimIndent()

        val requestUrl = "$BASE_URL/gemini-3.5-flash:generateContent?key=$apiKey"

        val requestBodyJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemInstruction)
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.2)
            })
        }

        val request = Request.Builder()
            .url(requestUrl)
            .post(requestBodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini API Error: $errBody")
                    return@withContext createFallbackErrorJson("حدث خطأ أثناء الاتصال بخدمة الذكاء الاصطناعي: ${response.code}")
                }
                val bodyString = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text")
                        }
                    }
                }
                return@withContext createFallbackErrorJson("لم يتمكن الذكاء الاصطناعي من توليد إجابة.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network Exception in Copilot: ${e.message}", e)
            return@withContext createFallbackErrorJson("خطأ في الاتصال بالشبكة: ${e.localizedMessage}")
        }
    }

    // Tree Image Analyzer using gemini-3.1-pro-preview
    suspend fun analyzeTreeImage(
        bitmap: Bitmap,
        prompt: String = "قم بتحليل صورة الشجرة المرفقة للكشف عن نوع الفصيلة، حالتها الصحية المرئية، والمشاكل المرضية الظاهرة، وقدم توصيات رعاية مناسبة."
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext createFallbackTreeJson("لم يتم تكوين مفتاح API.")
        }

        val base64Image = bitmap.toBase64()
        val requestUrl = "$BASE_URL/gemini-3.1-pro-preview:generateContent?key=$apiKey"

        val systemInstruction = """
            أنت خبير فحص الأشجار الذكي المخصص لمشاريع تشجير حائل.
            يجب أن تحلل الصورة وتجيب بتقرير فني باللغة العربية على شكل JSON يحتوي حصريًا على الحقول التالية:
            - possible_species: اسم الفصيلة المحتملة بالعربية والإنجليزية.
            - confidence: نسبة الثقة في تشخيص الفصيلة مابين 0.0 و 1.0.
            - visual_health: الحالة الصحية العامة (healthy, warning, diseased).
            - visible_issues: قائمة بالمشاكل والأعراض المرضية المرئية بالعربية.
            - recommendation: توصية رعاية زراعية فورية لمعالجة المشكلة.
        """.trimIndent()

        val requestBodyJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                        put(JSONObject().apply {
                            put("inlineData", JSONObject().apply {
                                put("mimeType", "image/jpeg")
                                put("data", base64Image)
                            })
                        })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemInstruction)
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.1)
            })
        }

        val request = Request.Builder()
            .url(requestUrl)
            .post(requestBodyJson.toString().toRequestBody("application/json".toMediaType()))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini Image Analysis API Error: $errBody")
                    return@withContext createFallbackTreeJson("خطأ من الخدمة: ${response.code}")
                }
                val bodyString = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text")
                        }
                    }
                }
                return@withContext createFallbackTreeJson("لم نتمكن من تحليل الصورة.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Network Exception in Image Analysis: ${e.message}", e)
            return@withContext createFallbackTreeJson("خطأ في الاتصال بالشبكة: ${e.localizedMessage}")
        }
    }

    private fun Bitmap.toBase64(): String {
        val outputStream = ByteArrayOutputStream()
        compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    private fun createFallbackErrorJson(errorMsg: String): String {
        return JSONObject().apply {
            put("answer", errorMsg)
            put("confidence", "0%")
            put("data_sources", "لا يوجد")
            put("recommended_actions", "تأكد من تفعيل مفتاح API أو جرب لاحقاً.")
            put("requires_human_approval", false)
        }.toString()
    }

    private fun createFallbackTreeJson(errorMsg: String): String {
        return JSONObject().apply {
            put("possible_species", "غير معروف (حدث خطأ في الاتصال)")
            put("confidence", 0.0)
            put("visual_health", "warning")
            put("visible_issues", "حدث خطأ أثناء فحص الصورة بالذكاء الاصطناعي: $errorMsg")
            put("recommendation", "يرجى التحقق من اتصال الإنترنت ومن مفتاح GEMINI_API_KEY.")
        }.toString()
    }
}
