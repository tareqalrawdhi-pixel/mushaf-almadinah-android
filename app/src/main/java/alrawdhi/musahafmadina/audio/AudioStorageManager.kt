package alrawdhi.musahafmadina.audio

import alrawdhi.musahafmadina.data.local.DownloadedAudioEntity
import alrawdhi.musahafmadina.data.local.QuranAssetsRepository
import alrawdhi.musahafmadina.data.model.AudioStorageMode
import alrawdhi.musahafmadina.data.model.ReciterCatalog
import alrawdhi.musahafmadina.data.model.ReciterInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.DocumentsContract
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class StorageLocationStats(
    val mode: AudioStorageMode,
    val isAvailable: Boolean,
    val pathLabel: String,
    val availableBytes: Long,
    val usedAudioBytes: Long
)

data class ReciterStorageSummary(
    val reciter: ReciterInfo,
    val surahCount: Int,
    val totalBytes: Long,
    val surahNumbers: List<Int>
)

data class AudioMigrationProgress(
    val isMigrating: Boolean = false,
    val movedCount: Int = 0,
    val totalCount: Int = 0,
    val statusText: String = ""
)

data class ImportedAudioSummary(
    val reciterName: String,
    val reciterId: String,
    val surahCount: Int,
    val ayahCount: Int,
    val importedDownloads: List<DownloadedAudioEntity>
)

class AudioStorageManager(private val context: Context) {

    private val safDirCache = ConcurrentHashMap<String, Uri>()
    private val safWriteLock = Any()

    fun clearSafCache() {
        safDirCache.clear()
    }

    fun getExternalAppBaseDir(): File? {
        val dirs = context.getExternalFilesDirs(Environment.DIRECTORY_DOWNLOADS).filterNotNull()
        val removableSd = dirs.drop(1).firstOrNull { dir ->
            runCatching { Environment.getExternalStorageState(dir) == Environment.MEDIA_MOUNTED }.getOrDefault(false)
        }
        return removableSd ?: dirs.firstOrNull { dir ->
            runCatching { Environment.getExternalStorageState(dir) == Environment.MEDIA_MOUNTED }.getOrDefault(false)
        }
    }

    fun hasRemovableSdCard(): Boolean {
        val dirs = context.getExternalFilesDirs(null).filterNotNull()
        return dirs.drop(1).any { dir ->
            runCatching { Environment.getExternalStorageState(dir) == Environment.MEDIA_MOUNTED }.getOrDefault(false)
        }
    }

    fun getFileAudioRoot(mode: AudioStorageMode): File? {
        return when (mode) {
            AudioStorageMode.INTERNAL -> context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?.let { File(it, "MushafAlMadinahAudio") }
            AudioStorageMode.EXTERNAL_APP -> getExternalAppBaseDir()
                ?.let { File(it, "MushafAlMadinahAudio") }
            AudioStorageMode.APP_INTERNAL -> File(context.filesDir, "audio")
        }
    }

    fun resolveLocalFile(mode: AudioStorageMode, reciterId: String, surah: Int, ayah: Int): File? {
        val root = getFileAudioRoot(mode) ?: return null
        val dir = File(root, String.format(Locale.US, "%s/%03d", reciterId, surah))
        return File(dir, String.format(Locale.US, "%03d%03d.mp3", surah, ayah))
    }

    fun getStatsForMode(mode: AudioStorageMode, customTreeUri: String): StorageLocationStats {
        return when (mode) {
            AudioStorageMode.INTERNAL -> {
                val root = getFileAudioRoot(mode)
                val avail = safeAvailableBytes(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir)
                val used = root?.let { computeDirectorySize(it) } ?: 0L
                StorageLocationStats(
                    mode = mode,
                    isAvailable = true,
                    pathLabel = "التنزيلات الداخلية للتطبيق",
                    availableBytes = avail,
                    usedAudioBytes = used
                )
            }
            AudioStorageMode.EXTERNAL_APP -> {
                val base = getExternalAppBaseDir()
                val removable = hasRemovableSdCard()
                val label = if (removable) {
                    "بطاقة الذاكرة الخارجية (SD Card)"
                } else {
                    "مجلد التطبيق على التخزين المشترك"
                }
                val root = base?.let { File(it, "audio") }
                StorageLocationStats(
                    mode = mode,
                    isAvailable = base != null,
                    pathLabel = "التنزيلات الخارجية (SD)".takeIf { removable } ?: "التنزيلات على التخزين الخارجي",
                    availableBytes = if (base != null) safeAvailableBytes(base) else 0L,
                    usedAudioBytes = if (root != null) computeDirectorySize(root) else 0L
                )
            }
            AudioStorageMode.APP_INTERNAL -> {
                val root = getFileAudioRoot(mode)
                StorageLocationStats(
                    mode = mode,
                    isAvailable = root != null,
                    pathLabel = "ملفات التطبيق الداخلية",
                    availableBytes = safeAvailableBytes(context.filesDir),
                    usedAudioBytes = root?.let { computeDirectorySize(it) } ?: 0L
                )
            }
        }
    }

    fun hasPersistableAccess(treeUri: Uri): Boolean {
        val persisted = context.contentResolver.persistedUriPermissions
        return persisted.any { it.uri == treeUri && it.isReadPermission && it.isWritePermission }
    }

    fun isAyahDownloaded(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surah: Int,
        ayah: Int
    ): Boolean {
        return resolvePlaybackUri(mode, customTreeUri, reciterId, surah, ayah) != null
    }

    fun resolvePlaybackUri(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surah: Int,
        ayah: Int
    ): Uri? {
        // 1. Check active configured mode first
        findUriInMode(mode, customTreeUri, reciterId, surah, ayah)?.let { return it }
        // 2. Fallback check across other file-based storage roots so nothing previously downloaded is lost
        if (mode != AudioStorageMode.INTERNAL) {
            findUriInMode(AudioStorageMode.INTERNAL, "", reciterId, surah, ayah)?.let { return it }
        }
        if (mode != AudioStorageMode.EXTERNAL_APP) {
            findUriInMode(AudioStorageMode.EXTERNAL_APP, "", reciterId, surah, ayah)?.let { return it }
        }
        return null
    }

    private fun findUriInMode(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surah: Int,
        ayah: Int
    ): Uri? {
        return when (mode) {
            AudioStorageMode.INTERNAL, AudioStorageMode.EXTERNAL_APP, AudioStorageMode.APP_INTERNAL -> {
                val f = resolveLocalFile(mode, reciterId, surah, ayah)
                if (f != null && f.exists() && f.length() > 512) Uri.fromFile(f) else null
            }
        }
    }

    suspend fun saveAyahAudio(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surah: Int,
        ayah: Int,
        bytes: ByteArray
    ): Boolean = withContext(Dispatchers.IO) {
        when (mode) {
            AudioStorageMode.INTERNAL, AudioStorageMode.EXTERNAL_APP -> {
                val target = resolveLocalFile(mode, reciterId, surah, ayah) ?: return@withContext false
                target.parentFile?.let { if (!it.exists()) it.mkdirs() }
                val tmp = File(target.parentFile, "${target.name}.tmp")
                tmp.writeBytes(bytes)
                if (target.exists()) target.delete()
                tmp.renameTo(target)
            }
            AudioStorageMode.APP_INTERNAL -> {
                val target = resolveLocalFile(mode, reciterId, surah, ayah) ?: return@withContext false
                target.parentFile?.mkdirs()
                val tmp = File(target.parentFile, "${target.name}.tmp")
                tmp.writeBytes(bytes)
                if (target.exists()) target.delete()
                tmp.renameTo(target)
            }
        }
    }

    fun getSavedAyahBytes(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surah: Int,
        ayah: Int
    ): ByteArray? {
        val uri = resolvePlaybackUri(mode, customTreeUri, reciterId, surah, ayah) ?: return null
        return runCatching {
            if (uri.scheme == "file") {
                uri.path?.let { File(it).takeIf { f -> f.exists() && f.length() > 512 }?.readBytes() }
            } else {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }?.takeIf { it.size > 512 }
            }
        }.getOrNull()
    }

    fun verifySurahComplete(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surah: Int,
        expectedAyahCount: Int
    ): Boolean {
        for (ayah in 1..expectedAyahCount) {
            if (!isAyahDownloaded(mode, customTreeUri, reciterId, surah, ayah)) {
                return false
            }
        }
        return true
    }

    suspend fun deleteSurah(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surah: Int
    ) = withContext(Dispatchers.IO) {
        // Remove from internal & external file roots
        listOf(AudioStorageMode.INTERNAL, AudioStorageMode.EXTERNAL_APP).forEach { m ->
            getFileAudioRoot(m)?.let { root ->
                File(root, String.format(Locale.US, "%s/%03d", reciterId, surah)).deleteRecursively()
            }
        }
        // Remove from SAF if configured
        if (mode == AudioStorageMode.APP_INTERNAL && customTreeUri.isNotBlank()) {
            runCatching {
                val tree = Uri.parse(customTreeUri)
                val surahDir = findExistingSafSubDir(tree, listOf("MushafMadinahAudio", reciterId, String.format(Locale.US, "%03d", surah)))
                if (surahDir != null) {
                    DocumentsContract.deleteDocument(context.contentResolver, surahDir)
                }
                safDirCache.clear()
            }
        }
    }

    suspend fun deleteAllForReciter(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String
    ) = withContext(Dispatchers.IO) {
        listOf(AudioStorageMode.INTERNAL, AudioStorageMode.EXTERNAL_APP).forEach { m ->
            getFileAudioRoot(m)?.let { root ->
                File(root, reciterId).deleteRecursively()
            }
        }
        if (mode == AudioStorageMode.APP_INTERNAL && customTreeUri.isNotBlank()) {
            runCatching {
                val tree = Uri.parse(customTreeUri)
                val recDir = findExistingSafSubDir(tree, listOf("MushafMadinahAudio", reciterId))
                if (recDir != null) {
                    DocumentsContract.deleteDocument(context.contentResolver, recDir)
                }
                safDirCache.clear()
            }
        }
    }

    suspend fun migrateAllSavedAudio(
        fromMode: AudioStorageMode,
        fromTreeUri: String,
        toMode: AudioStorageMode,
        toTreeUri: String,
        onProgress: (moved: Int, total: Int, label: String) -> Unit
    ): Int = withContext(Dispatchers.IO) {
        if (fromMode == toMode && fromTreeUri == toTreeUri) return@withContext 0

        data class AudioItemRef(
            val reciterId: String,
            val surah: Int,
            val ayah: Int,
            val readBytes: () -> ByteArray?,
            val deleteSource: () -> Unit
        )

        val items = mutableListOf<AudioItemRef>()
        // Collect from Internal & External file roots (excluding target if same)
        listOf(AudioStorageMode.INTERNAL, AudioStorageMode.EXTERNAL_APP).forEach { srcMode ->
            if (srcMode == toMode) return@forEach
            val root = getFileAudioRoot(srcMode) ?: return@forEach
            if (!root.exists()) return@forEach
            root.listFiles()?.filter { it.isDirectory }?.forEach { recDir ->
                val recId = recDir.name
                recDir.listFiles()?.filter { it.isDirectory }?.forEach { surahDir ->
                    val surahNum = surahDir.name.toIntOrNull() ?: return@forEach
                    surahDir.listFiles()?.filter { it.isFile && it.extension == "mp3" && it.length() > 512 }?.forEach { mp3 ->
                        val base = mp3.nameWithoutExtension
                        val ayahNum = base.takeLast(3).toIntOrNull() ?: return@forEach
                        items.add(
                            AudioItemRef(
                                reciterId = recId,
                                surah = surahNum,
                                ayah = ayahNum,
                                readBytes = { mp3.readBytes() },
                                deleteSource = { mp3.delete() }
                            )
                        )
                    }
                }
            }
        }

        // Collect from SAF source if moving away from APP_INTERNAL
        if (fromMode == AudioStorageMode.APP_INTERNAL && fromTreeUri.isNotBlank() &&
            (toMode != AudioStorageMode.APP_INTERNAL || fromTreeUri != toTreeUri)
        ) {
            val tree = Uri.parse(fromTreeUri)
            val appRoot = findExistingSafSubDir(tree, listOf("MushafMadinahAudio"))
            if (appRoot != null) {
                listSafChildren(tree, appRoot).filter { it.isDir }.forEach { recNode ->
                    val recId = recNode.name
                    listSafChildren(tree, recNode.uri).filter { it.isDir }.forEach { surahNode ->
                        val surahNum = surahNode.name.toIntOrNull() ?: return@forEach
                        listSafChildren(tree, surahNode.uri).filter { !it.isDir && it.name.endsWith(".mp3") }.forEach { fileNode ->
                            val ayahNum = fileNode.name.removeSuffix(".mp3").takeLast(3).toIntOrNull() ?: return@forEach
                            items.add(
                                AudioItemRef(
                                    reciterId = recId,
                                    surah = surahNum,
                                    ayah = ayahNum,
                                    readBytes = { context.contentResolver.openInputStream(fileNode.uri)?.use { it.readBytes() } },
                                    deleteSource = { DocumentsContract.deleteDocument(context.contentResolver, fileNode.uri) }
                                )
                            )
                        }
                    }
                }
            }
        }

        // The same ayah can exist in both legacy roots. Migrate each logical file once.
        val uniqueItems = items.distinctBy { Triple(it.reciterId, it.surah, it.ayah) }
        val total = uniqueItems.size
        if (total == 0) return@withContext 0
        var moved = 0
        uniqueItems.forEachIndexed { idx, ref ->
            val bytes = ref.readBytes()
            if (bytes != null && bytes.size > 512) {
                val alreadyInTarget = isAyahDownloaded(
                    toMode,
                    toTreeUri,
                    ref.reciterId,
                    ref.surah,
                    ref.ayah
                )
                val ok = alreadyInTarget || saveAyahAudio(
                    toMode,
                    toTreeUri,
                    ref.reciterId,
                    ref.surah,
                    ref.ayah,
                    bytes
                )
                if (ok) {
                    moved++
                    runCatching { ref.deleteSource() }
                }
            }
            if ((idx + 1) % 5 == 0 || idx + 1 == total) {
                val recName = ReciterCatalog.byId(ref.reciterId).arabicName
                onProgress(moved, total, "$recName • سورة ${ref.surah}")
            }
        }
        // Clean empty folders in old roots
        listOf(AudioStorageMode.INTERNAL, AudioStorageMode.EXTERNAL_APP).forEach { m ->
            if (m != toMode) {
                getFileAudioRoot(m)?.let { cleanEmptyDirs(it) }
            }
        }
        safDirCache.clear()
        moved
    }

    suspend fun buildSingleMergedSurahMp3(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surahNumber: Int,
        surahName: String,
        ayahCount: Int
    ): File? = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared_audio").apply { mkdirs() }
        val reciter = ReciterCatalog.byId(reciterId)
        val safeSurah = surahName.replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_")
        val safeReciter = reciter.arabicName.replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_")
        val outFile = File(dir, "${safeSurah}_$safeReciter.mp3")
        var wroteAny = false
        FileOutputStream(outFile).use { fos ->
            BufferedOutputStream(fos).use { bos ->
                for (ayah in 1..ayahCount) {
                    val bytes = getSavedAyahBytes(mode, customTreeUri, reciterId, surahNumber, ayah) ?: continue
                    val stripped = stripId3v2IfPresent(bytes)
                    bos.write(stripped)
                    wroteAny = true
                }
                bos.flush()
            }
        }
        if (wroteAny && outFile.length() > 512) outFile else {
            outFile.delete()
            null
        }
    }

    suspend fun buildAudioBundleZip(
        mode: AudioStorageMode,
        customTreeUri: String,
        reciterId: String,
        surahNumbers: List<Int>,
        assetsRepo: QuranAssetsRepository
    ): File? = withContext(Dispatchers.IO) {
        assetsRepo.ensureInitialized()
        val surahInfos = assetsRepo.getSurahs().associateBy { it.number }
        val dir = File(context.cacheDir, "shared_audio").apply { mkdirs() }
        val suffix = if (surahNumbers.size == 1) "surah_${surahNumbers.first()}" else "collection_${surahNumbers.size}"
        val zipFile = File(dir, "mushaf_audio_${reciterId}_$suffix.zip")

        val manifestSurahs = JSONArray()
        var totalFiles = 0

        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
            for (surahNum in surahNumbers.sorted()) {
                val info = surahInfos[surahNum] ?: continue
                var surahBytes = 0L
                var surahFiles = 0
                for (ayah in 1..info.ayahCount) {
                    val bytes = getSavedAyahBytes(mode, customTreeUri, reciterId, surahNum, ayah) ?: continue
                    val entryName = String.format(Locale.US, "audio/%s/%03d/%03d%03d.mp3", reciterId, surahNum, surahNum, ayah)
                    zos.putNextEntry(ZipEntry(entryName))
                    zos.write(bytes)
                    zos.closeEntry()
                    surahBytes += bytes.size
                    surahFiles++
                    totalFiles++
                }
                if (surahFiles > 0) {
                    manifestSurahs.put(
                        JSONObject().apply {
                            put("surahNumber", surahNum)
                            put("ayahCount", surahFiles)
                            put("totalBytes", surahBytes)
                        }
                    )
                }
            }
            val manifest = JSONObject().apply {
                put("version", 1)
                put("reciterId", reciterId)
                put("surahs", manifestSurahs)
            }
            zos.putNextEntry(ZipEntry("audio_manifest.json"))
            zos.write(manifest.toString().toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        if (totalFiles > 0 && zipFile.exists() && zipFile.length() > 128) zipFile else {
            zipFile.delete()
            null
        }
    }

    suspend fun importAudioBundleZip(
        zipFile: File,
        targetMode: AudioStorageMode,
        targetTreeUri: String
    ): ImportedAudioSummary = withContext(Dispatchers.IO) {
        var detectedReciterId: String? = null
        val surahCounts = mutableMapOf<Int, Int>()
        val surahBytes = mutableMapOf<Int, Long>()
        var totalAyahs = 0

        ZipInputStream(BufferedInputStream(zipFile.inputStream())).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                val name = entry.name
                if (!entry.isDirectory && name.endsWith(".mp3")) {
                    // Expected format: audio/{reciterId}/{surah}/{surah}{ayah}.mp3
                    val parts = name.trimStart('/').split('/')
                    if (parts.size >= 4 && parts[0] == "audio") {
                        val recId = parts[1]
                        val surahNum = parts[2].toIntOrNull()
                        val ayahNum = parts.last().removeSuffix(".mp3").takeLast(3).toIntOrNull()
                        if (surahNum != null && ayahNum != null) {
                            val bytes = zis.readBytes()
                            if (bytes.size > 512) {
                                val saved = saveAyahAudio(targetMode, targetTreeUri, recId, surahNum, ayahNum, bytes)
                                if (saved) {
                                    detectedReciterId = recId
                                    surahCounts[surahNum] = (surahCounts[surahNum] ?: 0) + 1
                                    surahBytes[surahNum] = (surahBytes[surahNum] ?: 0L) + bytes.size
                                    totalAyahs++
                                }
                            }
                        }
                    }
                } else if (!entry.isDirectory && name == "audio_manifest.json") {
                    val json = zis.readBytes().toString(Charsets.UTF_8)
                    runCatching {
                        val obj = JSONObject(json)
                        if (detectedReciterId == null) {
                            detectedReciterId = obj.optString("reciterId").takeIf { it.isNotBlank() }
                        }
                    }
                }
                zis.closeEntry()
            }
        }

        val finalReciterId = detectedReciterId ?: ReciterCatalog.reciters.first().id
        val reciterName = ReciterCatalog.byId(finalReciterId).arabicName
        val entities = surahCounts.keys.sorted().map { surahNum ->
            DownloadedAudioEntity(
                reciterId = finalReciterId,
                surahNumber = surahNum,
                ayahCount = surahCounts[surahNum] ?: 0,
                totalBytes = surahBytes[surahNum] ?: 0L
            )
        }
        ImportedAudioSummary(
            reciterName = reciterName,
            reciterId = finalReciterId,
            surahCount = entities.size,
            ayahCount = totalAyahs,
            importedDownloads = entities
        )
    }

    fun shareAudioFile(file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun stripId3v2IfPresent(bytes: ByteArray): ByteArray {
        if (bytes.size > 10 && bytes[0] == 'I'.code.toByte() && bytes[1] == 'D'.code.toByte() && bytes[2] == '3'.code.toByte()) {
            val tagSize = ((bytes[6].toInt() and 0x7F) shl 21) or
                ((bytes[7].toInt() and 0x7F) shl 14) or
                ((bytes[8].toInt() and 0x7F) shl 7) or
                (bytes[9].toInt() and 0x7F)
            val totalTag = 10 + tagSize
            if (totalTag in 10 until bytes.size) {
                return bytes.copyOfRange(totalTag, bytes.size)
            }
        }
        return bytes
    }

    private fun safeAvailableBytes(dir: File): Long {
        return runCatching {
            val stat = StatFs(dir.absolutePath)
            stat.availableBytes
        }.getOrDefault(0L)
    }

    private fun computeDirectorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { f ->
            if (f.isFile) total += f.length()
        }
        return total
    }

    private fun cleanEmptyDirs(dir: File) {
        if (!dir.exists() || !dir.isDirectory) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                cleanEmptyDirs(child)
                if (child.listFiles()?.isEmpty() == true) {
                    child.delete()
                }
            }
        }
    }

    // --- SAF Helpers (Zero-Permission Scoped Storage) ---

    private data class SafChildNode(val uri: Uri, val name: String, val isDir: Boolean)

    private fun listSafChildren(treeUri: Uri, parentDocUri: Uri): List<SafChildNode> {
        val parentDocId = runCatching { DocumentsContract.getDocumentId(parentDocUri) }
            .getOrElse { DocumentsContract.getTreeDocumentId(treeUri) }
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        val result = mutableListOf<SafChildNode>()
        runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(0)
                    val name = cursor.getString(1) ?: ""
                    val mime = cursor.getString(2) ?: ""
                    val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    result.add(
                        SafChildNode(
                            uri = childUri,
                            name = name,
                            isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
                        )
                    )
                }
            }
        }
        return result
    }

    private fun findExistingSafSubDir(treeUri: Uri, segments: List<String>): Uri? {
        var current = DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri)
        )
        for (seg in segments) {
            val key = "$treeUri/$seg/${current.lastPathSegment}"
            val cached = safDirCache[key]
            if (cached != null) {
                current = cached
                continue
            }
            val found = listSafChildren(treeUri, current).firstOrNull { it.isDir && it.name == seg }?.uri
                ?: return null
            safDirCache[key] = found
            current = found
        }
        return current
    }

    private fun findOrCreateSafSubDir(treeUri: Uri, segments: List<String>): Uri? {
        synchronized(safWriteLock) {
            var current = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            for (seg in segments) {
                val key = "$treeUri/$seg/${current.lastPathSegment}"
                val cached = safDirCache[key]
                if (cached != null) {
                    current = cached
                    continue
                }
                val existing = listSafChildren(treeUri, current).firstOrNull { it.isDir && it.name == seg }?.uri
                val next = existing ?: DocumentsContract.createDocument(
                    context.contentResolver,
                    current,
                    DocumentsContract.Document.MIME_TYPE_DIR,
                    seg
                ) ?: return null
                safDirCache[key] = next
                current = next
            }
            return current
        }
    }

    private fun findSafAudioFileUri(treeUri: Uri, reciterId: String, surah: Int, ayah: Int): Uri? {
        val surahSeg = String.format(Locale.US, "%03d", surah)
        val fileName = String.format(Locale.US, "%03d%03d.mp3", surah, ayah)
        val surahDir = findExistingSafSubDir(treeUri, listOf("MushafMadinahAudio", reciterId, surahSeg)) ?: return null
        return listSafChildren(treeUri, surahDir).firstOrNull { !it.isDir && it.name == fileName }?.uri
    }

    private fun writeSafAudioFile(treeUri: Uri, reciterId: String, surah: Int, ayah: Int, bytes: ByteArray): Boolean {
        val surahSeg = String.format(Locale.US, "%03d", surah)
        val fileName = String.format(Locale.US, "%03d%03d.mp3", surah, ayah)
        val surahDir = findOrCreateSafSubDir(treeUri, listOf("MushafMadinahAudio", reciterId, surahSeg)) ?: return false
        val existing = listSafChildren(treeUri, surahDir).firstOrNull { !it.isDir && it.name == fileName }?.uri
        val targetUri = existing ?: synchronized(safWriteLock) {
            DocumentsContract.createDocument(context.contentResolver, surahDir, "audio/mpeg", fileName)
        } ?: return false
        return runCatching {
            context.contentResolver.openOutputStream(targetUri, "wt")?.use { out ->
                out.write(bytes)
                out.flush()
            }
            true
        }.getOrDefault(false)
    }
}
