package alrawdhi.musahafmadina.ui.screens

import alrawdhi.musahafmadina.audio.PlaybackUiState
import alrawdhi.musahafmadina.audio.RepeatScope
import alrawdhi.musahafmadina.data.local.BookmarkEntity
import alrawdhi.musahafmadina.data.local.UserPreferences
import alrawdhi.musahafmadina.data.model.AyahBound
import alrawdhi.musahafmadina.data.model.AyahRecord
import alrawdhi.musahafmadina.data.model.PageFrameStyle
import alrawdhi.musahafmadina.data.model.ReadingDisplayMode
import alrawdhi.musahafmadina.data.model.ReadingThemeMode
import alrawdhi.musahafmadina.data.model.ReciterCatalog
import alrawdhi.musahafmadina.ui.MushafViewModel
import alrawdhi.musahafmadina.ui.PageMetadataUi
import alrawdhi.musahafmadina.data.model.SurahInfo
import alrawdhi.musahafmadina.ui.components.EightPointStarMedallion
import alrawdhi.musahafmadina.ui.components.MushafPageFramedContainer
import alrawdhi.musahafmadina.ui.components.MushafPageOrnamentalFrame
import alrawdhi.musahafmadina.ui.components.SurahOrnamentalBanner
import alrawdhi.musahafmadina.ui.theme.AmiriFontFamily
import alrawdhi.musahafmadina.ui.theme.LocalMushafTokens
import alrawdhi.musahafmadina.ui.theme.ScheherazadeFontFamily
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val MUSHAF_PAGE_WIDTH = 1024f
private const val MUSHAF_PAGE_HEIGHT = 1656f
private const val MUSHAF_ASPECT_RATIO = MUSHAF_PAGE_WIDTH / MUSHAF_PAGE_HEIGHT

@Composable
fun MushafReaderScreen(
    viewModel: MushafViewModel,
    currentPage: Int,
    preferences: UserPreferences,
    playbackState: PlaybackUiState,
    bookmarks: List<BookmarkEntity>,
    selectedAyah: AyahRecord?,
    onOpenIndex: () -> Unit,
    onOpenBookmarksNotes: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettingsSync: () -> Unit,
    onRequestAddBookmark: (page: Int, surah: Int, ayah: Int) -> Unit,
    onShowAyahActions: (AyahRecord) -> Unit
) {
    val tokens = LocalMushafTokens.current
    val scope = rememberCoroutineScope()
    var toolsVisible by remember { mutableStateOf(true) }
    var showFontSlider by remember { mutableStateOf(false) }
    var showSurahAudioPicker by remember { mutableStateOf(false) }
    var showReciterPicker by remember { mutableStateOf(false) }
    var showRepeatMenu by remember { mutableStateOf(false) }
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadUiState.collectAsStateWithLifecycle()

    val activeMeta by produceState(initialValue = PageMetadataUi(page = currentPage), key1 = currentPage) {
        value = viewModel.loadPageMetadata(currentPage)
    }

    val isCurrentPageBookmarked = remember(bookmarks, currentPage) {
        bookmarks.any { it.page == currentPage }
    }

    var showDivisionHint by remember { mutableStateOf(false) }
    var visibleDivisionText by remember { mutableStateOf<String?>(null) }
    var lastAnnouncedPage by remember { mutableIntStateOf(currentPage) }
    var lastAnnouncedAudioAyah by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // Auto-turn page when recitation moves to another page
    LaunchedEffect(playbackState.isPlaying, playbackState.currentPage) {
        if (playbackState.isPlaying && playbackState.currentPage in 1..604 && playbackState.currentPage != currentPage) {
            viewModel.openPage(playbackState.currentPage)
        }
    }

    // Silent reading: show floating milestone ONLY on pages that start/contain a new division
    LaunchedEffect(currentPage, activeMeta.page, activeMeta.ayahs, playbackState.isPlaying) {
        if (activeMeta.page == currentPage && activeMeta.ayahs.isNotEmpty() && currentPage != lastAnnouncedPage) {
            lastAnnouncedPage = currentPage
            if (!playbackState.isPlaying) {
                val milestone = activeMeta.divisionMilestoneLabel
                if (milestone != null) {
                    visibleDivisionText = milestone
                    showDivisionHint = true
                    delay(2000)
                    showDivisionHint = false
                } else {
                    showDivisionHint = false
                }
            }
        }
    }

    // Audio playback: show floating milestone at the exact ayah that starts the division
    LaunchedEffect(playbackState.isPlaying, playbackState.currentSurah, playbackState.currentAyah) {
        if (!playbackState.isPlaying) {
            lastAnnouncedAudioAyah = null
            return@LaunchedEffect
        }
        val key = playbackState.currentSurah to playbackState.currentAyah
        if (key != lastAnnouncedAudioAyah) {
            lastAnnouncedAudioAyah = key
            val milestone = viewModel.getMilestoneLabelForAyah(key.first, key.second)
            if (milestone != null) {
                visibleDivisionText = milestone
                showDivisionHint = true
                delay(2000)
                showDivisionHint = false
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
    ) {
        val isLandscape = maxWidth > maxHeight

        if (!isLandscape) {
            // PORTRAIT MODE: Horizontal swipe (Right to advance, Left to go back in RTL)
            val pagerState = rememberPagerState(
                initialPage = (currentPage - 1).coerceIn(0, 603),
                pageCount = { 604 }
            )

            SyncPagerWithCurrentPage(
                pagerState = pagerState,
                currentPage = currentPage,
                onUserSettledPage = { viewModel.openPage(it) }
            )

            HorizontalPager(
                state = pagerState,
                reverseLayout = preferences.reversePortraitSwipe,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("mushaf_portrait_pager")
            ) { pageIndex ->
                val pageNum = pageIndex + 1
                MushafPageCanvas(
                    pageNumber = pageNum,
                    isLandscape = false,
                    viewModel = viewModel,
                    preferences = preferences,
                    playbackState = playbackState,
                    selectedAyah = selectedAyah,
                    onTapPage = {
                        showFontSlider = false
                        toolsVisible = !toolsVisible
                    },
                    onLongPressAyah = { ayah ->
                        viewModel.selectAyah(ayah)
                        onShowAyahActions(ayah)
                    }
                )
            }
        } else {
            // LANDSCAPE MODE: Full-width page without shrinking, vertical scroll inside page + vertical swipe up/down for next/prev page
            val verticalPagerState = rememberPagerState(
                initialPage = (currentPage - 1).coerceIn(0, 603),
                pageCount = { 604 }
            )

            SyncPagerWithCurrentPage(
                pagerState = verticalPagerState,
                currentPage = currentPage,
                onUserSettledPage = { viewModel.openPage(it) }
            )

            VerticalPager(
                state = verticalPagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("mushaf_landscape_pager")
            ) { pageIndex ->
                val pageNum = pageIndex + 1
                MushafPageCanvas(
                    pageNumber = pageNum,
                    isLandscape = true,
                    viewModel = viewModel,
                    preferences = preferences,
                    playbackState = playbackState,
                    selectedAyah = selectedAyah,
                    onTapPage = {
                        showFontSlider = false
                        toolsVisible = !toolsVisible
                    },
                    onLongPressAyah = { ayah ->
                        viewModel.selectAyah(ayah)
                        onShowAyahActions(ayah)
                    }
                )
            }
        }

        // FLOATING LOWER-THIRD SINGLE MILESTONE TEXT (2 seconds, soft highlight, no card)
        AnimatedVisibility(
            visible = showDivisionHint && !visibleDivisionText.isNullOrBlank(),
            enter = fadeIn(animationSpec = tween(200)) + scaleIn(initialScale = 0.94f, animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(280)) + scaleOut(targetScale = 0.96f, animationSpec = tween(280)),
            modifier = Modifier
                .align(BiasAlignment(horizontalBias = 0f, verticalBias = 0.36f))
                .padding(horizontal = 24.dp)
        ) {
            MushafDivisionFloatingPill(milestoneText = visibleDivisionText.orEmpty())
        }

        // TOP OVERLAY BAR (Fades & slides in/out on page tap)
        AnimatedVisibility(
            visible = toolsVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 780.dp)
        ) {
            Surface(
                color = tokens.toolbarSurface,
                shadowElevation = 6.dp,
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 0.8.dp,
                        color = tokens.frameGold.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Right side (in RTL): Index/Search & Bookmarks browser
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenIndex,
                            modifier = Modifier.testTag("top_index_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "فهرس السور والبحث",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = onOpenBookmarksNotes,
                            modifier = Modifier.testTag("top_saved_bookmarks_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmarks,
                                contentDescription = "استعراض العلامات والملاحظات المحفوظة",
                                tint = tokens.frameGold
                            )
                        }
                    }

                    // Center: Surah Title & Juz/Page metadata
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenIndex() }
                            .padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = activeMeta.surahName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "الجزء ${activeMeta.juzNumber} • الصفحة ${activeMeta.page}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Left side (in RTL): Add Bookmark, Theme Cycle, Display Mode / Settings
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val first = activeMeta.ayahs.firstOrNull()
                                onRequestAddBookmark(
                                    currentPage,
                                    first?.surah ?: activeMeta.surahNumber,
                                    first?.ayah ?: 1
                                )
                            },
                            modifier = Modifier.testTag("top_add_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isCurrentPageBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkAdd,
                                contentDescription = "إضافة علامة",
                                tint = if (isCurrentPageBookmarked) tokens.frameGold else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { viewModel.cycleThemeMode() },
                            modifier = Modifier.testTag("top_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (preferences.themeMode == ReadingThemeMode.NIGHT) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = "تبديل وضع القراءة الليلي",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = onOpenSettingsSync,
                            modifier = Modifier.testTag("top_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "الإعدادات والمزامنة القريبة",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // BOTTOM FLOATING DOCK (Audio sync + Quick Actions)
        AnimatedVisibility(
            visible = toolsVisible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 720.dp)
            ) {
                // Optional Font Size / Display Mode quick bar
                AnimatedVisibility(visible = showFontSlider) {
                    Surface(
                        color = tokens.toolbarSurface,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .border(0.8.dp, tokens.frameGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "وضع العرض:",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DisplayModeChip(
                                        label = "صفحة المجمع",
                                        selected = preferences.displayMode == ReadingDisplayMode.OFFICIAL_PAGES,
                                        onClick = { viewModel.setDisplayMode(ReadingDisplayMode.OFFICIAL_PAGES) }
                                    )
                                    DisplayModeChip(
                                        label = "خط مرن",
                                        selected = preferences.displayMode == ReadingDisplayMode.FLEXIBLE_TEXT,
                                        onClick = { viewModel.setDisplayMode(ReadingDisplayMode.FLEXIBLE_TEXT) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "البرواز:",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PageFrameStyle.entries.forEach { style ->
                                        DisplayModeChip(
                                            label = style.shortLabel,
                                            selected = preferences.pageFrameStyle == style,
                                            onClick = { viewModel.setPageFrameStyle(style) }
                                        )
                                    }
                                }
                            }
                            if (preferences.displayMode == ReadingDisplayMode.FLEXIBLE_TEXT) {
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "حجم الخط: ${preferences.flexibleFontSizeSp.roundToInt()}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Slider(
                                        value = preferences.flexibleFontSizeSp,
                                        onValueChange = { viewModel.setFlexibleFontSize(it) },
                                        valueRange = 18f..36f,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Floating Control Dock
                Surface(
                    color = tokens.toolbarSurface,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, tokens.frameGold.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        val activeReciter = ReciterCatalog.byId(preferences.selectedReciterId)

                        // Top Header of Audio Dock: Surah & Page & Reciter Info + 114 Surah Picker Trigger
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val isOfflineSource = if (playbackState.hasActiveQueue && playbackState.isPlayingOffline != null) {
                                playbackState.isPlayingOffline
                            } else {
                                downloadState.downloadedSurahs.any { it.surahNumber == activeMeta.surahNumber }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showReciterPicker = true }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (playbackState.hasActiveQueue) {
                                        "${playbackState.currentSurahName} • آية ${playbackState.currentAyah}"
                                    } else {
                                        "${activeMeta.surahName} • صفحة $currentPage"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    val badgeColor = if (isOfflineSource) Color(0xFF0E7A4B) else MaterialTheme.colorScheme.primary
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = badgeColor.copy(alpha = 0.13f),
                                        border = BorderStroke(0.6.dp, badgeColor.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isOfflineSource) Icons.Rounded.OfflinePin else Icons.Rounded.CloudQueue,
                                                contentDescription = if (isOfflineSource) "من الجهاز أوفلاين" else "بث أونلاين",
                                                tint = badgeColor,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = if (isOfflineSource) "أوفلاين" else "أونلاين",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = badgeColor
                                            )
                                        }
                                    }
                                    Text(
                                        text = activeReciter.arabicName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Memorization Repeat Menu Button (on the right of Surahs 114 in RTL)
                                val repeatActive = playbackState.isRepeatActive
                                val ayahStepLabel = when (playbackState.ayahRepeatCount) {
                                    1 -> null
                                    0 -> if (playbackState.hasActiveQueue && playbackState.currentAyahRepeat > 0) {
                                        "∞${playbackState.currentAyahRepeat}"
                                    } else "∞"
                                    else -> if (playbackState.hasActiveQueue && playbackState.currentAyahRepeat > 0) {
                                        "${playbackState.currentAyahRepeat}"
                                    } else "${playbackState.ayahRepeatCount}"
                                }
                                val repeatBadgeText = when (playbackState.repeatScope) {
                                    RepeatScope.CONTINUOUS -> ayahStepLabel
                                    RepeatScope.PAGE -> {
                                        val cycleTxt = if (playbackState.scopeRepeatCount == 0) {
                                            "ص ∞"
                                        } else {
                                            "ص ${playbackState.currentScopeCycle}/${playbackState.scopeRepeatCount}"
                                        }
                                        if (ayahStepLabel != null) "$cycleTxt • $ayahStepLabel" else cycleTxt
                                    }
                                    RepeatScope.SURAH -> {
                                        val cycleTxt = if (playbackState.scopeRepeatCount == 0) {
                                            "س ∞"
                                        } else {
                                            "س ${playbackState.currentScopeCycle}/${playbackState.scopeRepeatCount}"
                                        }
                                        if (ayahStepLabel != null) "$cycleTxt • $ayahStepLabel" else cycleTxt
                                    }
                                }
                                Surface(
                                    onClick = { showRepeatMenu = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (repeatActive) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    },
                                    border = BorderStroke(
                                        width = if (repeatActive) 1.1.dp else 0.8.dp,
                                        color = if (repeatActive) tokens.frameGold else tokens.frameGold.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.testTag("audio_repeat_ayah_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Repeat,
                                            contentDescription = "تكرار السماع للحفظ",
                                            tint = if (repeatActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        if (repeatBadgeText != null) {
                                            Box(
                                                modifier = Modifier
                                                    .heightIn(min = 17.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(tokens.frameGold)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = repeatBadgeText,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                // Interactive 114 Surah Selector Button
                                Surface(
                                    onClick = { showSurahAudioPicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    border = BorderStroke(0.8.dp, tokens.frameGold.copy(alpha = 0.5f)),
                                    modifier = Modifier.testTag("audio_surah_picker_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QueueMusic,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "السور (114)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        // Audio Player & Navigation Control Bar (Pages, Surahs, Ayahs, Play/Pause, Stop)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            // Previous Page Button (الصفحة السابقة)
                            IconButton(
                                onClick = { if (currentPage > 1) viewModel.openPage(currentPage - 1) },
                                enabled = currentPage > 1,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("audio_prev_page_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "الصفحة السابقة",
                                    tint = if (currentPage > 1) tokens.frameGold else tokens.frameGold.copy(alpha = 0.25f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Previous Surah Button (السورة السابقة)
                            IconButton(
                                onClick = { viewModel.skipPreviousSurah() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("audio_prev_surah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FastRewind,
                                    contentDescription = "السورة السابقة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Previous Ayah Button (الآية السابقة)
                            IconButton(
                                onClick = { viewModel.skipPreviousAyah() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("audio_prev_ayah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "الآية السابقة",
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Main Play / Pause Button (تشغيل / إيقاف مؤقت)
                            FilledIconButton(
                                onClick = { viewModel.togglePlayback(currentPage) },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("audio_play_pause_button")
                            ) {
                                if (playbackState.isBuffering && playbackState.isPlaying) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playbackState.isPlaying) "إيقاف مؤقت" else "تشغيل التلاوة",
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            // Next Ayah Button (الآية التالية)
                            IconButton(
                                onClick = { viewModel.skipNextAyah() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("audio_next_ayah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "الآية التالية",
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Next Surah Button (السورة التالية)
                            IconButton(
                                onClick = { viewModel.skipNextSurah() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("audio_next_surah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FastForward,
                                    contentDescription = "السورة التالية",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // Next Page Button (الصفحة التالية)
                            IconButton(
                                onClick = { if (currentPage < 604) viewModel.openPage(currentPage + 1) },
                                enabled = currentPage < 604,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("audio_next_page_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "الصفحة التالية",
                                    tint = if (currentPage < 604) tokens.frameGold else tokens.frameGold.copy(alpha = 0.25f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Stop Audio Button (إيقاف تام)
                            IconButton(
                                onClick = { viewModel.stopAudio() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("audio_stop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "إيقاف التلاوة",
                                    tint = if (playbackState.hasActiveQueue || playbackState.isPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        if (!playbackState.errorMessage.isNullOrBlank()) {
                            Text(
                                text = playbackState.errorMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp)
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        // Quick Feature Actions Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DockActionItem(
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                label = "التفسير",
                                tag = "dock_tafsir_button",
                                onClick = {
                                    val target = selectedAyah ?: activeMeta.ayahs.firstOrNull()
                                    if (target != null) viewModel.openTafsirForAyah(target)
                                }
                            )
                            DockActionItem(
                                icon = Icons.Rounded.EditNote,
                                label = "ملاحظة",
                                tag = "dock_note_button",
                                onClick = {
                                    val target = selectedAyah ?: activeMeta.ayahs.firstOrNull()
                                    if (target != null) viewModel.openNoteEditor(target)
                                }
                            )
                            DockActionItem(
                                icon = Icons.Rounded.Share,
                                label = "مشاركة",
                                tag = "dock_share_button",
                                onClick = {
                                    val target = selectedAyah ?: activeMeta.ayahs.firstOrNull()
                                    if (target != null) viewModel.openShareSheet(target)
                                }
                            )
                            DockActionItem(
                                icon = Icons.Rounded.FormatSize,
                                label = "الخط والعرض",
                                tag = "dock_display_button",
                                onClick = { showFontSlider = !showFontSlider }
                            )
                            DockActionItem(
                                icon = Icons.Rounded.CloudDownload,
                                label = "التنزيلات",
                                tag = "dock_downloads_button",
                                onClick = onOpenDownloads
                            )
                            DockActionItem(
                                icon = Icons.AutoMirrored.Rounded.List,
                                label = "الفهرس",
                                tag = "dock_index_button",
                                onClick = onOpenIndex
                            )
                        }
                    }
                }
            }
        }

        if (showSurahAudioPicker) {
            val downloadedSurahNums = remember(downloadState.downloadedSurahs) {
                downloadState.downloadedSurahs.map { it.surahNumber }.toSet()
            }
            SurahAudioPickerDialog(
                surahs = surahs,
                currentSurahNumber = if (playbackState.hasActiveQueue) playbackState.currentSurah else activeMeta.surahNumber,
                downloadedSurahNumbers = downloadedSurahNums,
                offlineOnlyPlayback = preferences.offlineOnlyPlayback,
                onSelectSurah = { surah ->
                    viewModel.openPage(surah.startPage)
                    viewModel.playSurah(surah.number)
                    showSurahAudioPicker = false
                },
                onDismiss = { showSurahAudioPicker = false }
            )
        }

        if (showReciterPicker) {
            ReciterDirectoryBottomSheet(
                selectedReciterId = preferences.selectedReciterId,
                favoriteReciterIds = preferences.favoriteReciterIds,
                onSelectReciter = { reciterId ->
                    viewModel.selectReciter(reciterId)
                    showReciterPicker = false
                },
                onToggleFavorite = { reciterId ->
                    viewModel.toggleFavoriteReciter(reciterId)
                },
                onDismiss = { showReciterPicker = false }
            )
        }

        if (showRepeatMenu) {
            RepeatForMemorizationBottomSheet(
                playbackState = playbackState,
                readerPage = currentPage,
                readerSurahName = activeMeta.surahName,
                onApply = { scopeChoice, scopeCount, ayahCount, startNow ->
                    viewModel.configureRepeat(
                        repeatScope = scopeChoice,
                        scopeRepeatCount = scopeCount,
                        ayahRepeatCount = ayahCount,
                        fallbackPage = currentPage,
                        startImmediately = startNow
                    )
                },
                onDisableAll = { viewModel.disableRepeat() },
                onDismiss = { showRepeatMenu = false }
            )
        }
    }
}

@Composable
private fun SyncPagerWithCurrentPage(
    pagerState: androidx.compose.foundation.pager.PagerState,
    currentPage: Int,
    onUserSettledPage: (Int) -> Unit
) {
    val latestCurrentPage by rememberUpdatedState(currentPage)
    val latestOnUserSettled by rememberUpdatedState(onUserSettledPage)
    var isProgrammaticMove by remember { mutableStateOf(false) }

    LaunchedEffect(currentPage) {
        val target = (currentPage - 1).coerceIn(0, 603)
        if (pagerState.currentPage != target || pagerState.settledPage != target) {
            isProgrammaticMove = true
            try {
                if (kotlin.math.abs(pagerState.currentPage - target) == 1) {
                    pagerState.animateScrollToPage(target)
                } else {
                    pagerState.scrollToPage(target)
                }
            } finally {
                isProgrammaticMove = false
            }
        }
    }

    LaunchedEffect(pagerState) {
        var wasScrolling = false
        snapshotFlow {
            Triple(pagerState.isScrollInProgress, pagerState.settledPage, isProgrammaticMove)
        }.collect { (isScrolling, settledIdx, programmatic) ->
            if (isScrolling && !programmatic) {
                wasScrolling = true
            } else if (!isScrolling && wasScrolling && !programmatic) {
                wasScrolling = false
                val settledPage = settledIdx + 1
                if (settledPage != latestCurrentPage) {
                    latestOnUserSettled(settledPage)
                }
            } else if (!isScrolling && programmatic) {
                wasScrolling = false
            }
        }
    }
}

@Composable
private fun MushafPageCanvas(
    pageNumber: Int,
    isLandscape: Boolean,
    viewModel: MushafViewModel,
    preferences: UserPreferences,
    playbackState: PlaybackUiState,
    selectedAyah: AyahRecord?,
    onTapPage: () -> Unit,
    onLongPressAyah: (AyahRecord) -> Unit
) {
    val tokens = LocalMushafTokens.current
    val pageMeta by produceState(initialValue = PageMetadataUi(page = pageNumber), key1 = pageNumber) {
        value = viewModel.loadPageMetadata(pageNumber)
    }

    val activeHighlightKey: Pair<Int, Int>? = when {
        playbackState.isPlaying && playbackState.currentPage == pageNumber ->
            playbackState.currentSurah to playbackState.currentAyah
        selectedAyah != null && selectedAyah.page == pageNumber ->
            selectedAyah.surah to selectedAyah.ayah
        else -> null
    }

    if (preferences.displayMode == ReadingDisplayMode.OFFICIAL_PAGES) {
        val pageBitmap by produceState<Bitmap?>(initialValue = null, key1 = pageNumber) {
            value = viewModel.loadPageBitmap(pageNumber)
        }
        val colorFilter = remember(preferences.themeMode) {
            when (preferences.themeMode) {
                ReadingThemeMode.NIGHT -> ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            -0.92f, 0f, 0f, 0f, 234f,
                            0f, -0.89f, 0f, 0f, 227f,
                            0f, 0f, -0.82f, 0f, 210f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
                ReadingThemeMode.SEPIA -> ColorFilter.colorMatrix(
                    ColorMatrix(
                        floatArrayOf(
                            0.96f, 0f, 0f, 0f, 4f,
                            0f, 0.92f, 0f, 0f, 0f,
                            0f, 0f, 0.80f, 0f, -14f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
                ReadingThemeMode.PARCHMENT -> null
            }
        }

        if (!isLandscape) {
            // Portrait: Maximize width edge-to-edge while keeping page strictly between status bar and navigation buttons
            MushafPageFramedContainer(
                frameStyle = preferences.pageFrameStyle,
                pageNumber = pageNumber,
                pageBounds = pageMeta.bounds,
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.pageBackground)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                OfficialPageInteractiveSurface(
                    bitmap = pageBitmap,
                    colorFilter = colorFilter,
                    pageMeta = pageMeta,
                    activeHighlightKey = activeHighlightKey,
                    modifier = Modifier.fillMaxSize(),
                    onTap = onTapPage,
                    onLongPressAyah = onLongPressAyah
                )
            }
        } else {
            // Landscape: Fill full width without shrinking, vertical scroll inside page
            val scrollState = rememberScrollState()
            var containerHeightPx by remember { mutableStateOf(0) }
            var imageWidthPx by remember { mutableStateOf(0) }

            // Auto-scroll vertically to keep currently playing Ayah visible in Landscape mode
            LaunchedEffect(activeHighlightKey, imageWidthPx, containerHeightPx) {
                if (activeHighlightKey != null && imageWidthPx > 0 && containerHeightPx > 0) {
                    val targetBound = pageMeta.bounds.firstOrNull {
                        it.surah == activeHighlightKey.first && it.ayah == activeHighlightKey.second
                    }
                    if (targetBound != null) {
                        val scale = imageWidthPx / MUSHAF_PAGE_WIDTH
                        val centerY = ((targetBound.minY + targetBound.maxY) / 2f) * scale
                        val desiredScroll = (centerY - containerHeightPx / 2f).toInt().coerceAtLeast(0)
                        scrollState.animateScrollTo(desiredScroll)
                    }
                }
            }

            MushafPageFramedContainer(
                frameStyle = preferences.pageFrameStyle,
                pageNumber = pageNumber,
                pageBounds = pageMeta.bounds,
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.pageBackground)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { containerHeightPx = it.height }
                        .verticalScroll(scrollState)
                ) {
                    OfficialPageInteractiveSurface(
                        bitmap = pageBitmap,
                        colorFilter = colorFilter,
                        pageMeta = pageMeta,
                        activeHighlightKey = activeHighlightKey,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(MUSHAF_ASPECT_RATIO)
                            .onSizeChanged { imageWidthPx = it.width },
                        onTap = onTapPage,
                        onLongPressAyah = onLongPressAyah
                    )
                }
            }
        }
    } else {
        // Flexible Text Mode (Uses exact unmodified official Uthmanic text with adjustable font size)
        val scrollState = rememberScrollState()
        val flexHorizontalPad = if (preferences.pageFrameStyle == PageFrameStyle.NONE) 20.dp else 8.dp
        val flexVerticalPad = if (preferences.pageFrameStyle == PageFrameStyle.NONE) 22.dp else 10.dp
        MushafPageFramedContainer(
            frameStyle = preferences.pageFrameStyle,
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.pageBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (preferences.pageFrameStyle == PageFrameStyle.NONE) {
                MushafPageOrnamentalFrame()
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .pointerInput(pageMeta.ayahs) {
                        detectTapGestures(onTap = { onTapPage() })
                    }
                    .padding(horizontal = flexHorizontalPad, vertical = flexVerticalPad),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val groupedBySurah = pageMeta.ayahs.groupBy { it.surah }
                groupedBySurah.forEach { (surahNum, ayahs) ->
                    if (ayahs.firstOrNull()?.ayah == 1) {
                        SurahOrnamentalBanner(
                            surahName = viewModel.getSurahName(surahNum),
                            subtitle = "الصفحة $pageNumber"
                        )
                    }
                    ayahs.forEach { ayah ->
                        val isHighlighted = activeHighlightKey?.first == ayah.surah &&
                            activeHighlightKey.second == ayah.ayah
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isHighlighted) tokens.highlightFill else Color.Transparent)
                                .pointerInput(ayah) {
                                    detectTapGestures(
                                        onTap = { onTapPage() },
                                        onLongPress = { onLongPressAyah(ayah) }
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${ayah.textUthmani} ﴿${ayah.ayah}﴾",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = ScheherazadeFontFamily,
                                    fontSize = preferences.flexibleFontSizeSp.sp,
                                    lineHeight = (preferences.flexibleFontSizeSp * 1.75f).sp,
                                    color = tokens.pageInk
                                ),
                                textAlign = TextAlign.Justify,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialPageInteractiveSurface(
    bitmap: Bitmap?,
    colorFilter: ColorFilter?,
    pageMeta: PageMetadataUi,
    activeHighlightKey: Pair<Int, Int>?,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
    onLongPressAyah: (AyahRecord) -> Unit
) {
    val tokens = LocalMushafTokens.current
    var drawnSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .onSizeChanged { drawnSize = it }
            .pointerInput(pageMeta.bounds, pageMeta.ayahs, drawnSize) {
                detectTapGestures(
                    onTap = { onTap() },
                    onLongPress = { offset ->
                        if (drawnSize.width > 0 && drawnSize.height > 0) {
                            val imgX = (offset.x / drawnSize.width) * MUSHAF_PAGE_WIDTH
                            val imgY = (offset.y / drawnSize.height) * MUSHAF_PAGE_HEIGHT
                            val hitBound = pageMeta.bounds.firstOrNull { b ->
                                imgX >= b.minX - 16 && imgX <= b.maxX + 16 &&
                                    imgY >= b.minY - 12 && imgY <= b.maxY + 12
                            }
                            val matchedAyah = if (hitBound != null) {
                                pageMeta.ayahs.firstOrNull {
                                    it.surah == hitBound.surah && it.ayah == hitBound.ayah
                                }
                            } else {
                                // Closest ayah fallback by Y distance
                                val nearest = pageMeta.bounds.minByOrNull { b ->
                                    val cy = (b.minY + b.maxY) / 2f
                                    kotlin.math.abs(cy - imgY)
                                }
                                pageMeta.ayahs.firstOrNull {
                                    nearest != null && it.surah == nearest.surah && it.ayah == nearest.ayah
                                }
                            }
                            if (matchedAyah != null) {
                                onLongPressAyah(matchedAyah)
                            }
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap == null) {
            CircularProgressIndicator(color = tokens.frameGold)
        } else {
            val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
            Image(
                bitmap = imageBitmap,
                contentDescription = "صفحة ${pageMeta.page} من مصحف المدينة",
                contentScale = ContentScale.FillBounds,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxSize()
            )
            if (activeHighlightKey != null) {
                val activeBounds = pageMeta.bounds.filter {
                    it.surah == activeHighlightKey.first && it.ayah == activeHighlightKey.second
                }
                if (activeBounds.isNotEmpty()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sx = size.width / MUSHAF_PAGE_WIDTH
                        val sy = size.height / MUSHAF_PAGE_HEIGHT
                        for (b in activeBounds) {
                            val padX = 4f * sx
                            val padY = 2f * sy
                            drawRoundRect(
                                color = tokens.highlightFill,
                                topLeft = Offset(b.minX * sx - padX, b.minY * sy - padY),
                                size = Size((b.maxX - b.minX) * sx + padX * 2, (b.maxY - b.minY) * sy + padY * 2),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplayModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DockActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun SurahAudioPickerDialog(
    surahs: List<SurahInfo>,
    currentSurahNumber: Int,
    downloadedSurahNumbers: Set<Int>,
    offlineOnlyPlayback: Boolean,
    onSelectSurah: (SurahInfo) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalMushafTokens.current
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(surahs, searchQuery) {
        if (searchQuery.isBlank()) surahs
        else {
            val q = searchQuery.trim()
            surahs.filter {
                it.number.toString() == q || it.name.contains(q)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "اختيار السورة لتشغيل التلاوة (114)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (offlineOnlyPlayback) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF0E7A4B).copy(alpha = 0.12f),
                        border = BorderStroke(0.7.dp, Color(0xFF0E7A4B).copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = Color(0xFF0E7A4B),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "وضع عدم الاتصال فقط مفعّل • السور بعلامة أوفلاين جاهزة للتشغيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0E7A4B)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث باسم السورة أو رقمها...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.number }) { surah ->
                        val isCurrent = surah.number == currentSurahNumber
                        val isOfflineReady = surah.number in downloadedSurahNumbers
                        Surface(
                            onClick = { onSelectSurah(surah) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else if (offlineOnlyPlayback && !isOfflineReady) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            border = BorderStroke(
                                0.8.dp,
                                if (isCurrent) tokens.frameGold else tokens.frameGold.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    EightPointStarMedallion(numberText = "${surah.number}", size = 34.dp)
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = surah.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = AmiriFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            if (isOfflineReady) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFF0E7A4B).copy(alpha = 0.14f),
                                                    border = BorderStroke(0.6.dp, Color(0xFF0E7A4B).copy(alpha = 0.45f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.OfflinePin,
                                                            contentDescription = "محفوظة أوفلاين",
                                                            tint = Color(0xFF0E7A4B),
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Text(
                                                            text = "أوفلاين",
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = Color(0xFF0E7A4B)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${surah.ayahCount} آية • ${if (surah.isMeccan) "مكية" else "مدنية"} • صفحة ${surah.startPage}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = "تشغيل ${surah.name}",
                                    tint = if (offlineOnlyPlayback && !isOfflineReady) {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun MushafDivisionFloatingPill(milestoneText: String) {
    val tokens = LocalMushafTokens.current
    val softBackdrop = if (tokens.isDark) {
        Color(0xFF132219).copy(alpha = 0.72f)
    } else {
        tokens.highlightFill.copy(alpha = 0.88f)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        softBackdrop.copy(alpha = 0.12f),
                        softBackdrop,
                        softBackdrop,
                        softBackdrop.copy(alpha = 0.12f)
                    )
                )
            )
            .padding(horizontal = 26.dp, vertical = 7.dp)
            .testTag("floating_page_division_pill"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = milestoneText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = AmiriFontFamily,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (tokens.isDark) tokens.frameGold else MaterialTheme.colorScheme.primary,
            maxLines = 1
        )
    }
}



