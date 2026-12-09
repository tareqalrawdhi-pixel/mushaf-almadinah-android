package alrawdhi.musahafmadina

import alrawdhi.musahafmadina.data.model.AyahRecord
import alrawdhi.musahafmadina.data.model.ReadingThemeMode
import alrawdhi.musahafmadina.data.model.TafsirSource
import alrawdhi.musahafmadina.data.AvailableUpdate
import alrawdhi.musahafmadina.data.UpdateChecker
import alrawdhi.musahafmadina.data.UpdateDownloadManager
import alrawdhi.musahafmadina.data.UpdateDownloadProgress
import alrawdhi.musahafmadina.reminders.ReminderWorker
import alrawdhi.musahafmadina.ui.MushafViewModel
import alrawdhi.musahafmadina.ui.screens.AddBookmarkDialog
import alrawdhi.musahafmadina.ui.screens.AyahActionBottomSheet
import alrawdhi.musahafmadina.ui.screens.BookmarksAndNotesScreen
import alrawdhi.musahafmadina.ui.screens.DownloadsScreen
import alrawdhi.musahafmadina.ui.screens.IndexScreen
import alrawdhi.musahafmadina.ui.screens.MushafReaderScreen
import alrawdhi.musahafmadina.ui.screens.NearbySyncAndSettingsScreen
import alrawdhi.musahafmadina.ui.screens.NoteEditorDialog
import alrawdhi.musahafmadina.ui.screens.ShareAyahBottomSheet
import alrawdhi.musahafmadina.ui.screens.SplashIntroScreen
import alrawdhi.musahafmadina.ui.screens.TafsirBottomSheet
import alrawdhi.musahafmadina.ui.theme.MushafTheme
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object Routes {
    const val READER = "reader"
    const val INDEX = "index"
    const val BOOKMARKS_NOTES = "bookmarks_notes"
    const val DOWNLOADS = "downloads"
    const val SETTINGS_SYNC = "settings_sync"
}

private fun installDownloadedApk(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MushafViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleTargetPageIntent(intent)

        setContent {
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val isDark = preferences.themeMode == ReadingThemeMode.NIGHT
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MushafTheme(themeMode = preferences.themeMode) {
                    MushafRootApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleTargetPageIntent(intent)
    }

    private fun handleTargetPageIntent(intent: Intent?) {
        val targetPage = intent?.getIntExtra(ReminderWorker.EXTRA_TARGET_PAGE, -1) ?: -1
        if (targetPage in 1..604) {
            viewModel.openPage(targetPage)
        }
    }
}

@Composable
private fun MushafRootApp(viewModel: MushafViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val isReady by viewModel.isReady.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val noteSearchQuery by viewModel.noteSearchQuery.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val juzList by viewModel.juzList.collectAsStateWithLifecycle()
    val indexSearchQuery by viewModel.indexSearchQuery.collectAsStateWithLifecycle()
    val verseResults by viewModel.verseSearchResults.collectAsStateWithLifecycle()
    val selectedAyah by viewModel.selectedAyah.collectAsStateWithLifecycle()
    val ayahInspection by viewModel.ayahInspection.collectAsStateWithLifecycle()
    val sharePreviewAyah by viewModel.sharePreviewAyah.collectAsStateWithLifecycle()
    val noteEditorTarget by viewModel.noteEditorTarget.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadUiState.collectAsStateWithLifecycle()
    val nearbySyncState by viewModel.nearbySyncState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.syncToastMessage.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    var actionSheetAyah by remember { mutableStateOf<AyahRecord?>(null) }
    var bookmarkDialogTarget by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) } // page, surah, ayah
    var availableUpdate by remember { mutableStateOf<AvailableUpdate?>(null) }
    var updateCheckStarted by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateProgress by remember { mutableStateOf<UpdateDownloadProgress?>(null) }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToastMessage()
        }
    }

    LaunchedEffect(isReady, showSplash, preferences.updatePromptSnoozeUntil) {
        if (isReady && !showSplash && !updateCheckStarted &&
            preferences.updatePromptSnoozeUntil <= System.currentTimeMillis()
        ) {
            updateCheckStarted = true
            val result = UpdateChecker.check()
            result.update?.let { update ->
                val shouldShow = preferences.lastPromptedUpdateVersion != update.versionName ||
                    preferences.updatePromptSnoozeUntil <= System.currentTimeMillis()
                if (shouldShow) {
                    viewModel.markUpdatePromptShown(update.versionName)
                    availableUpdate = update
                }
            }
        }
    }

    if (showSplash) {
        SplashIntroScreen(
            isDataReady = isReady,
            onContinueToMushaf = { showSplash = false }
        )
        return
    }

    if (!isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.READER
        ) {
            composable(Routes.READER) {
                MushafReaderScreen(
                    viewModel = viewModel,
                    currentPage = currentPage,
                    preferences = preferences,
                    playbackState = playbackState,
                    bookmarks = bookmarks,
                    selectedAyah = selectedAyah,
                    onOpenIndex = { navController.navigate(Routes.INDEX) },
                    onOpenBookmarksNotes = { navController.navigate(Routes.BOOKMARKS_NOTES) },
                    onOpenDownloads = { navController.navigate(Routes.DOWNLOADS) },
                    onOpenSettingsSync = { navController.navigate(Routes.SETTINGS_SYNC) },
                    onRequestAddBookmark = { pg, su, ay ->
                        bookmarkDialogTarget = Triple(pg, su, ay)
                    },
                    onShowAyahActions = { ayah ->
                        actionSheetAyah = ayah
                    }
                )
            }

            composable(Routes.INDEX) {
                IndexScreen(
                    viewModel = viewModel,
                    surahs = surahs,
                    juzList = juzList,
                    searchQuery = indexSearchQuery,
                    verseResults = verseResults,
                    onNavigateToPage = { page ->
                        viewModel.openPage(page)
                        navController.popBackStack(Routes.READER, inclusive = false)
                    },
                    onNavigateToAyah = { ayah ->
                        viewModel.selectAyah(ayah)
                        viewModel.openPage(ayah.page)
                        navController.popBackStack(Routes.READER, inclusive = false)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.BOOKMARKS_NOTES) {
                BookmarksAndNotesScreen(
                    viewModel = viewModel,
                    currentPage = currentPage,
                    bookmarks = bookmarks,
                    notes = notes,
                    noteSearchQuery = noteSearchQuery,
                    onOpenPage = { page ->
                        viewModel.openPage(page)
                        navController.popBackStack(Routes.READER, inclusive = false)
                    },
                    onRequestAddBookmark = {
                        scope.launch {
                            val meta = viewModel.loadPageMetadata(currentPage)
                            val first = meta.ayahs.firstOrNull()
                            bookmarkDialogTarget = Triple(
                                currentPage,
                                first?.surah ?: meta.surahNumber,
                                first?.ayah ?: 1
                            )
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DOWNLOADS) {
                DownloadsScreen(
                    viewModel = viewModel,
                    preferences = preferences,
                    surahs = surahs,
                    juzList = juzList,
                    downloadState = downloadState,
                    onOpenSettingsSync = { navController.navigate(Routes.SETTINGS_SYNC) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS_SYNC) {
                NearbySyncAndSettingsScreen(
                    viewModel = viewModel,
                    preferences = preferences,
                    nearbySyncState = nearbySyncState,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )

        // Ayah Quick Action Bottom Sheet
        actionSheetAyah?.let { ayah ->
            AyahActionBottomSheet(
                ayah = ayah,
                surahName = viewModel.getSurahName(ayah.surah),
                onDismiss = { actionSheetAyah = null },
                onPlayFromHere = {
                    actionSheetAyah = null
                    viewModel.playFromAyah(ayah)
                },
                onOpenTafsir = {
                    actionSheetAyah = null
                    viewModel.openTafsirForAyah(ayah, TafsirSource.MUYASSAR)
                },
                onOpenWordMeanings = {
                    actionSheetAyah = null
                    viewModel.openTafsirForAyah(ayah, TafsirSource.WORD_MEANINGS)
                },
                onAddBookmark = {
                    actionSheetAyah = null
                    bookmarkDialogTarget = Triple(ayah.page, ayah.surah, ayah.ayah)
                },
                onAddNote = {
                    actionSheetAyah = null
                    viewModel.openNoteEditor(ayah)
                },
                onShare = {
                    actionSheetAyah = null
                    viewModel.openShareSheet(ayah)
                }
            )
        }

        // Tafsir & Word Meanings Bottom Sheet
        ayahInspection?.let { state ->
            TafsirBottomSheet(
                state = state,
                onSelectSource = { viewModel.switchTafsirSource(it) },
                onNavigateAyah = { viewModel.navigateTafsirAyah(it) },
                onCopyTafsir = { viewModel.copyTafsirText(context, state) },
                onShareTafsirText = { viewModel.shareTafsirText(context, state) },
                onShareTafsirCard = {
                    val cardTheme = when (preferences.themeMode) {
                        ReadingThemeMode.NIGHT -> alrawdhi.musahafmadina.data.model.ShareCardTheme.EMERALD_NIGHT
                        ReadingThemeMode.SEPIA -> alrawdhi.musahafmadina.data.model.ShareCardTheme.ROYAL_IVORY
                        ReadingThemeMode.PARCHMENT -> alrawdhi.musahafmadina.data.model.ShareCardTheme.PARCHMENT_GOLD
                    }
                    viewModel.shareTafsirCard(context, state, cardTheme)
                },
                onDismiss = { viewModel.closeTafsir() }
            )
        }

        // Add Bookmark Dialog
        bookmarkDialogTarget?.let { (pg, su, ay) ->
            AddBookmarkDialog(
                page = pg,
                surahName = viewModel.getSurahName(su),
                ayahNumber = ay,
                onConfirm = { label, colorArgb, isKhatmahPin ->
                    viewModel.addCustomBookmark(pg, su, ay, label, colorArgb, isKhatmahPin)
                    bookmarkDialogTarget = null
                },
                onDismiss = { bookmarkDialogTarget = null }
            )
        }

        // Personal Note Editor Dialog
        noteEditorTarget?.let { (ayah, existing) ->
            NoteEditorDialog(
                ayah = ayah,
                surahName = viewModel.getSurahName(ayah.surah),
                existing = existing,
                onSave = { title, body, tags ->
                    viewModel.saveNote(ayah, existing?.id ?: 0L, title, body, tags)
                },
                onDismiss = { viewModel.closeNoteEditor() }
            )
        }

        // Share Ayah (Verbatim Text or Designed Card) Bottom Sheet
        sharePreviewAyah?.let { ayah ->
            ShareAyahBottomSheet(
                ayah = ayah,
                surahName = viewModel.getSurahName(ayah.surah),
                onShareVerbatimText = {
                    viewModel.shareVerbatimText(context, ayah)
                    viewModel.closeShareSheet()
                },
                onShareCard = { theme ->
                    viewModel.shareDesignedCard(context, ayah, theme)
                    viewModel.closeShareSheet()
                },
                onDismiss = { viewModel.closeShareSheet() }
            )
        }

        availableUpdate?.let { update ->
            AlertDialog(
                onDismissRequest = {
                    if (isDownloadingUpdate) {
                        availableUpdate = null
                    } else {
                        viewModel.snoozeUpdatePromptForTwoWeeks()
                        availableUpdate = null
                    }
                },
                title = {
                    Text(
                        text = "إصدار جديد متوفر",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Column {
                        Text("يتوفر إصدار أحدث من مصحف المدينة المنورة:")
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${update.releaseName} • الإصدار ${update.versionName}",
                            color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (isDownloadingUpdate) "جارٍ تنزيل التحديث وحفظه، ثم فتح مثبت الحزم..."
                            else "سيتم تنزيل التحديث وحفظه داخل التطبيق، ثم فتح مثبت الحزم مباشرة."
                        )
                        updateProgress?.let { progress ->
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress.percent / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${progress.percent}% · ${UpdateDownloadManager.formatBytes(progress.downloadedBytes)} / ${UpdateDownloadManager.formatBytes(progress.totalBytes)}",
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            enabled = !isDownloadingUpdate,
                            onClick = {
                                viewModel.snoozeUpdatePromptForThreeDays()
                                availableUpdate = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ذكرني لاحقًا — التذكير بعد 3 أيام")
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !isDownloadingUpdate,
                        onClick = {
                            isDownloadingUpdate = true
                            updateProgress = null
                            scope.launch {
                                runCatching {
                                    val uri = UpdateDownloadManager.download(
                                        context = context,
                                        url = update.downloadUrl,
                                        versionName = update.versionName
                                    ) { progress ->
                                        withContext(Dispatchers.Main) { updateProgress = progress }
                                    }
                                    installDownloadedApk(context, uri)
                                    availableUpdate = null
                                }.onFailure {
                                    snackbarHostState.showSnackbar(
                                        "تعذر تنزيل التحديث: ${it.message ?: "خطأ غير معروف"}"
                                    )
                                }
                                isDownloadingUpdate = false
                            }
                        }
                    ) {
                        Text(if (isDownloadingUpdate) "جارٍ التنزيل..." else "تنزيل وتثبيت")
                    }
                },
                dismissButton = {
                        TextButton(
                            onClick = {
                                if (isDownloadingUpdate) {
                                    availableUpdate = null
                                } else {
                                    viewModel.snoozeUpdatePromptForTwoWeeks()
                                    availableUpdate = null
                                }
                            }
                        ) {
                            Text(if (isDownloadingUpdate) "متابعة في الخلفية" else "إلغاء — عدم التذكير لمدة أسبوعين")
                    }
                }
            )
        }
    }
}
