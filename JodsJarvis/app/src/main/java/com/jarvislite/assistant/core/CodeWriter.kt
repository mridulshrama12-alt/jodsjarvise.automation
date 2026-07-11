package com.jarvislite.assistant.core

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object CodeWriter {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // language name (as people say it) -> file extension
    private val extensions = mapOf(
        "python" to "py", "java" to "java", "kotlin" to "kt",
        "javascript" to "js", "js" to "js", "typescript" to "ts", "ts" to "ts",
        "c++" to "cpp", "cpp" to "cpp", "c" to "c", "c#" to "cs", "csharp" to "cs",
        "html" to "html", "css" to "css", "php" to "php", "ruby" to "rb",
        "go" to "go", "golang" to "go", "rust" to "rs", "swift" to "swift",
        "bash" to "sh", "shell" to "sh", "sql" to "sql", "r" to "r", "dart" to "dart"
    )

    /** Generates code for [description] in [language] (defaults to python) and saves it to Downloads/JodsJarvis. */
    suspend fun generateAndSave(context: Context, description: String, language: String?): String =
        withContext(Dispatchers.IO) {
            if (Config.GEMINI_API_KEY == "PUT_YOUR_FREE_GEMINI_KEY_HERE" || Config.GEMINI_API_KEY.isBlank()) {
                return@withContext "Code generation needs a free Gemini API key. Get one at " +
                    "aistudio.google.com/apikey and paste it into Config.kt, then rebuild the app."
            }

            val lang = (language ?: "python").lowercase()
            val ext = extensions[lang] ?: "txt"

            val prompt = "Write a complete, working $lang program for the following request. " +
                "Return ONLY the raw code with no explanation, no markdown fences, no commentary: $description"

            val body = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    }
                ))
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/" +
                "${Config.GEMINI_MODEL}:generateContent?key=${Config.GEMINI_API_KEY}"

            val request = Request.Builder()
                .url(url)
                .post(body.toString().toRequestBody("application/json".toMediaType()))
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string() ?: "{}"
                    if (!response.isSuccessful) {
                        return@withContext "Code generation failed (server said: ${response.code}). " +
                            "Double check your free Gemini key in Config.kt."
                    }
                    val json = JSONObject(raw)
                    val text = json.optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text")
                        ?: return@withContext "The model returned nothing usable. Try rephrasing."

                    val code = text.trim()
                        .removePrefix("```$lang").removePrefix("```")
                        .removeSuffix("```").trim()

                    val fileName = slugify(description) + "." + ext
                    val savedPath = saveFile(context, fileName, code)
                    "Saved ${lang.replaceFirstChar { it.uppercase() }} code to $savedPath"
                }
            } catch (e: Exception) {
                "Couldn't reach the code-generation service: ${e.message}"
            }
        }

    private fun slugify(text: String): String {
        val slug = text.trim().lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        return if (slug.isBlank()) "generated_code" else slug.take(40)
    }

    /** Saves [content] as a text file visible in the phone's Downloads/JodsJarvis folder. */
    private fun saveFile(context: Context, fileName: String, content: String): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/JodsJarvis")
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let {
                resolver.openOutputStream(it)?.use { out -> out.write(content.toByteArray()) }
            }
            "Downloads/JodsJarvis/$fileName"
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "JodsJarvis")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            file.writeText(content)
            file.absolutePath
        }
    }
}
