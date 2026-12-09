package alrawdhi.musahafmadina.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Progress of an APK download managed by Android's system DownloadManager. */
data class UpdateDownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long,
    val percent: Int,
    val completed: Boolean = false
)

object UpdateDownloadManager {
    private const val PREFS = "mushaf_update_download"
    private const val KEY_ID = "download_id"
    private const val KEY_URL = "download_url"

    private fun manager(context: Context): DownloadManager =
        context.getSystemService(DownloadManager::class.java)

    suspend fun download(
        context: Context,
        url: String,
        versionName: String,
        onProgress: suspend (UpdateDownloadProgress) -> Unit
    ): Uri = withContext(Dispatchers.IO) {
        val dm = manager(context)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var id = prefs.getLong(KEY_ID, -1L)
        val savedUrl = prefs.getString(KEY_URL, null)

        // Android's DownloadManager owns the transfer, so it continues while the app is
        // backgrounded or its process is stopped and resumes partial content after a
        // temporary network interruption. Only a failed, stale, or different download
        // is replaced; paused/running/completed downloads are deliberately reused.
        if (id < 0L || savedUrl != url || !hasReusableDownload(dm, id)) {
            if (id >= 0L) runCatching { dm.remove(id) }
            val fileName = "MushafAlMadinah-v${versionName}-update.apk"
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("تحديث مصحف المدينة المنورة")
                .setDescription("تنزيل الإصدار $versionName")
                .setMimeType("application/vnd.android.package-archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)
                .setVisibleInDownloadsUi(true)
                .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
            id = dm.enqueue(request)
            prefs.edit().putLong(KEY_ID, id).putString(KEY_URL, url).apply()
        }

        var completedUri: Uri? = null
        var finished = false
        while (!finished) {
            val state = query(dm, id)
            onProgress(state.progress)
            when (state.status) {
                DownloadManager.STATUS_SUCCESSFUL -> {
                    completedUri = dm.getUriForDownloadedFile(id)
                        ?: error("تعذر الوصول إلى ملف التحديث")
                    onProgress(state.progress.copy(completed = true))
                    finished = true
                }
                DownloadManager.STATUS_FAILED -> error("تعذر تنزيل التحديث (${state.reason})")
                DownloadManager.STATUS_PAUSED -> delay(1000L)
                else -> delay(400L)
            }
        }
        return@withContext completedUri ?: error("تعذر الوصول إلى ملف التحديث")
    }

    private fun hasReusableDownload(dm: DownloadManager, id: Long): Boolean =
        runCatching {
            dm.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
                cursor.moveToFirst() &&
                    cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) !=
                    DownloadManager.STATUS_FAILED
            }
        }.getOrDefault(false)

    private data class QueryState(
        val status: Int,
        val reason: Int,
        val progress: UpdateDownloadProgress
    )

    private fun query(dm: DownloadManager, id: Long): QueryState {
        dm.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
            if (!cursor.moveToFirst()) error("لم يتم العثور على تنزيل التحديث")
            val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            val reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
            val downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
            val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
            val percent = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else 0
            return QueryState(status, reason, UpdateDownloadProgress(downloaded, total, percent))
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "—"
        val units = arrayOf("بايت", "ك.ب", "م.ب", "ج.ب")
        var value = bytes.toDouble()
        var index = 0
        while (value >= 1024 && index < units.lastIndex) {
            value /= 1024
            index++
        }
        return if (index == 0) "${bytes} ${units[index]}" else String.format("%.1f %s", value, units[index])
    }
}
