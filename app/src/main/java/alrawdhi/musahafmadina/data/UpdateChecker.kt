package alrawdhi.musahafmadina.data

import alrawdhi.musahafmadina.BuildConfig
import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Information about an available public release. */
data class AvailableUpdate(
    val versionName: String,
    val releaseName: String,
    val releaseUrl: String,
    val downloadUrl: String
)

data class UpdateCheckResult(
    val update: AvailableUpdate?,
    val checkedSuccessfully: Boolean
)

object UpdateChecker {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/tareqalrawdhi-pixel/mushaf-almadinah-android/releases/latest"
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(10, TimeUnit.SECONDS)
        .build()
    private val downloadClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(3, TimeUnit.MINUTES)
        .build()

    suspend fun check(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(LATEST_RELEASE_API)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "MushafAlMadinah/${BuildConfig.VERSION_NAME}")
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use UpdateCheckResult(null, false)
                val json = JSONObject(response.body?.string().orEmpty())
                val tag = json.optString("tag_name").trim().removePrefix("v")
                val url = json.optString("html_url").trim()
                if (tag.isBlank() || url.isBlank() || !isNewer(tag, BuildConfig.VERSION_NAME)) {
                    UpdateCheckResult(null, true)
                } else {
                    val assets = json.optJSONArray("assets")
                    val directApk = (0 until (assets?.length() ?: 0))
                        .map { assets?.optJSONObject(it)?.optString("browser_download_url").orEmpty() }
                        .firstOrNull { it.endsWith(".apk", ignoreCase = true) }
                        ?: url
                    AvailableUpdate(
                        versionName = tag,
                        releaseName = json.optString("name").ifBlank { "إصدار $tag" },
                        releaseUrl = url,
                        downloadUrl = directApk
                    ).let { UpdateCheckResult(it, true) }
                }
            }
        }.getOrNull()
            ?: UpdateCheckResult(null, false)
    }

    suspend fun downloadApk(context: Context, url: String): File = withContext(Dispatchers.IO) {
        val target = File(context.filesDir, "updates/MushafAlMadinah-update.apk")
        target.parentFile?.mkdirs()
        val temporary = File(target.parentFile, "MushafAlMadinah-update.apk.part")
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "MushafAlMadinah/${BuildConfig.VERSION_NAME}")
            .build()
        downloadClient.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "تعذر تنزيل التحديث (${response.code})" }
            val body = response.body ?: error("ملف التحديث فارغ")
            body.byteStream().use { input ->
                temporary.outputStream().use { output -> input.copyTo(output) }
            }
        }
        check(temporary.length() > 0L) { "ملف التحديث فارغ" }
        check(target.delete() || !target.exists()) { "تعذر استبدال ملف التحديث" }
        check(temporary.renameTo(target)) { "تعذر حفظ ملف التحديث" }
        target
    }

    private fun isNewer(candidate: String, current: String): Boolean {
        fun parts(value: String): List<Int> = value
            .substringBefore('-')
            .split('.')
            .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
            .take(3)
            .let { it + List(3 - it.size) { 0 } }
        val remote = parts(candidate)
        val local = parts(current)
        return remote.zip(local).firstOrNull { (r, l) -> r != l }?.let { it.first > it.second } == true
    }
}
