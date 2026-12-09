package alrawdhi.musahafmadina.ui.screens

import alrawdhi.musahafmadina.data.local.UserPreferences
import alrawdhi.musahafmadina.data.AvailableUpdate
import alrawdhi.musahafmadina.data.UpdateChecker
import alrawdhi.musahafmadina.data.UpdateDownloadManager
import alrawdhi.musahafmadina.data.UpdateDownloadProgress
import alrawdhi.musahafmadina.data.model.PageFrameStyle
import alrawdhi.musahafmadina.data.model.ReadingDisplayMode
import alrawdhi.musahafmadina.data.model.ReadingThemeMode
import alrawdhi.musahafmadina.sync.NearbySyncStatus
import alrawdhi.musahafmadina.sync.NearbySyncUiState
import alrawdhi.musahafmadina.ui.MushafViewModel
import alrawdhi.musahafmadina.ui.components.IslamicGeometricWatermark
import alrawdhi.musahafmadina.ui.theme.AmiriFontFamily
import alrawdhi.musahafmadina.ui.theme.LocalMushafTokens
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

private const val RELEASES_URL = "https://github.com/tareqalrawdhi-pixel/mushaf-almadinah-android/releases/latest/download/MushafAlMadinah-v1.0.2-release.apk"
private const val QURAN_COMPLEX_SOURCE_URL = "https://qurancomplex.gov.sa/"
private const val JALALAYN_SOURCE_URL = "https://quranpedia.net/book/14637"
private const val SIRAJ_SOURCE_URL = "https://tafsir.net/authors/4088"

private fun installSettingsUpdate(context: android.content.Context, uri: Uri) {
    context.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbySyncAndSettingsScreen(
    viewModel: MushafViewModel,
    preferences: UserPreferences,
    nearbySyncState: NearbySyncUiState,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalMushafTokens.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val storageStats by viewModel.storageStats.collectAsStateWithLifecycle()
    val reciterSummaries by viewModel.reciterStorageSummaries.collectAsStateWithLifecycle()
    val migrationProgress by viewModel.migrationProgress.collectAsStateWithLifecycle()

    var showStorageSheet by remember { mutableStateOf(false) }
    var showAllRecitersSheet by remember { mutableStateOf(false) }
    var pendingNearbyCallback by remember { mutableStateOf<(() -> Unit)?>(null) }
    var settingsAvailableUpdate by remember { mutableStateOf<AvailableUpdate?>(null) }
    var settingsDownloadProgress by remember { mutableStateOf<UpdateDownloadProgress?>(null) }
    var settingsDownloading by remember { mutableStateOf(false) }

    val nearbyPermissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_ADVERTISE)
                add(Manifest.permission.BLUETOOTH_CONNECT)
                add(Manifest.permission.BLUETOOTH_SCAN)
            } else {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }.toTypedArray()
    }

    val nearbyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        pendingNearbyCallback?.invoke()
        pendingNearbyCallback = null
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.updateDailyReminder(true, preferences.reminderHour, preferences.reminderMinute)
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importSyncFile(context, uri)
        }
    }

    val importAudioZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importAudioZipFromUri(context, uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "الإعدادات والتخزين والمزامنة",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.pageBackground)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            IslamicGeometricWatermark()

            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
            ) {
                // Quick-Jump Category Pills Bar for instant visual navigation
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { scope.launch { listState.animateScrollToItem(0) } },
                            leadingIcon = { Icon(Icons.Rounded.ColorLens, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("المظهر والتصفح") }
                        )
                        AssistChip(
                            onClick = { scope.launch { listState.animateScrollToItem(1) } },
                            leadingIcon = { Icon(Icons.Rounded.SdStorage, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("التخزين والتلاوات") }
                        )
                        AssistChip(
                            onClick = { scope.launch { listState.animateScrollToItem(2) } },
                            leadingIcon = { Icon(Icons.Rounded.Devices, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("المزامنة والنقل القريب") }
                        )
                        AssistChip(
                            onClick = { scope.launch { listState.animateScrollToItem(3) } },
                            leadingIcon = { Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("التنبيهات") }
                        )
                    }
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
                    // 0. Reading Appearance & Swipe Behavior
                    item(key = "appearance") {
                        SectionCard(
                            title = "مظهر المصحف والتصفح",
                            subtitle = "ألوان القراءة، وضع العرض، البرواز، واتجاه السحب",
                            icon = Icons.Rounded.ColorLens,
                            accentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text("نمط الألوان المريح للعين:", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReadingThemeMode.entries.forEach { mode ->
                                    val selected = preferences.themeMode == mode
                                    val swatchColor = when (mode) {
                                        ReadingThemeMode.PARCHMENT -> Color(0xFFFAF6EB)
                                        ReadingThemeMode.SEPIA -> Color(0xFFF3E6CA)
                                        ReadingThemeMode.NIGHT -> Color(0xFF142119)
                                    }
                                    val swatchInk = if (mode == ReadingThemeMode.NIGHT) Color.White else Color(0xFF2D2518)
                                    Surface(
                                        onClick = { viewModel.setThemeMode(mode) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 0.8.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else tokens.frameGold.copy(alpha = 0.35f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchColor)
                                                    .border(1.dp, tokens.frameGold, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = swatchInk,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = mode.arabicLabel,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            Text("وضع عرض الآيات:", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReadingDisplayMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = preferences.displayMode == mode,
                                        onClick = { viewModel.setDisplayMode(mode) },
                                        label = { Text(mode.arabicLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(2.dp))
                            Text("برواز صفحة المصحف:", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PageFrameStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = preferences.pageFrameStyle == style,
                                        onClick = { viewModel.setPageFrameStyle(style) },
                                        label = { Text(style.shortLabel) }
                                    )
                                }
                            }

                            if (preferences.displayMode == ReadingDisplayMode.FLEXIBLE_TEXT) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "حجم الخط في الوضع المرن: ${preferences.flexibleFontSizeSp.roundToInt()} sp",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Slider(
                                    value = preferences.flexibleFontSizeSp,
                                    onValueChange = { viewModel.setFlexibleFontSize(it) },
                                    valueRange = 18f..36f
                                )
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            SettingsSwitchRow(
                                title = "اتجاه السحب في الوضع الطولي",
                                subtitle = if (!preferences.reversePortraitSwipe) {
                                    "الافتراضي: السحب لليمين يتقدم، ولليسار يرجع"
                                } else {
                                    "معكوس: السحب لليسار يتقدم، ولليمين يرجع"
                                },
                                checked = preferences.reversePortraitSwipe,
                                onCheckedChange = { viewModel.setReversePortraitSwipe(it) }
                            )
                        }
                    }

                    // 1. Storage Location, Migration & Offline Playback
                    item(key = "storage") {
                        val activeStats = storageStats.firstOrNull { it.mode == preferences.audioStorageMode }
                        val totalStoredBytes = reciterSummaries.sumOf { it.totalBytes }
                        SectionCard(
                            title = "التخزين والتلاوات والتشغيل أوفلاين",
                            subtitle = "تحديد مكان حفظ الملفات الصوتية، نقلها، وحماية الباقة",
                            icon = Icons.Rounded.SdStorage,
                            accentColor = Color(0xFF0E7A4B)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0E7A4B).copy(alpha = 0.08f),
                                border = BorderStroke(0.9.dp, Color(0xFF0E7A4B).copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "مسار الحفظ النشط حالياً:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF0E7A4B),
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (activeStats != null && activeStats.availableBytes > 0L) {
                                            Text(
                                                text = "المتاح: ${formatBytesCompact(activeStats.availableBytes)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${preferences.audioStorageMode.arabicLabel} • ${activeStats?.pathLabel ?: preferences.audioStorageMode.subtitle}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    if (migrationProgress.isMigrating) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "جاري النقل (${migrationProgress.movedCount}/${migrationProgress.totalCount}): ${migrationProgress.statusText}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        val prog = if (migrationProgress.totalCount > 0) {
                                            migrationProgress.movedCount.toFloat() / migrationProgress.totalCount.toFloat()
                                        } else 0f
                                        LinearProgressIndicator(
                                            progress = { prog.coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Button(
                                        onClick = { showStorageSheet = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 46.dp)
                                            .testTag("settings_open_storage_migration_button")
                                    ) {
                                        Icon(Icons.Rounded.DriveFileMove, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("تغيير مكان الحفظ / نقل التلاوات المحفوظة")
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            SettingsSwitchRow(
                                title = "التنزيل عبر الواي فاي فقط",
                                subtitle = "تأجيل تحميل التلاوات الجديدة حتى الاتصال بشبكة Wi-Fi",
                                icon = Icons.Rounded.Wifi,
                                checked = preferences.downloadWifiOnly,
                                onCheckedChange = { viewModel.setDownloadWifiOnly(it) },
                                testTag = "settings_wifi_only_switch"
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            SettingsSwitchRow(
                                title = "وضع عدم الاتصال فقط (إيقاف البث)",
                                subtitle = "تشغيل السور والآيات المحفوظة على الجهاز فقط دون سحب بيانات إنترنت",
                                icon = Icons.Rounded.OfflinePin,
                                checked = preferences.offlineOnlyPlayback,
                                onCheckedChange = { viewModel.setOfflineOnlyPlayback(it) },
                                testTag = "settings_offline_only_switch"
                            )

                            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "مساحة كل القراء المحملين (${reciterSummaries.size})",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = if (reciterSummaries.isEmpty()) {
                                            "لا توجد تلاوات محملة حالياً"
                                        } else {
                                            "الحجم الإجمالي: ${formatBytesCompact(totalStoredBytes)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showAllRecitersSheet = true },
                                    modifier = Modifier.testTag("settings_manage_reciters_storage_button")
                                ) {
                                    Icon(Icons.Rounded.Storage, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("إدارة / حذف")
                                }
                            }
                        }
                    }

                    // 2. Nearby Device Sync Only (Data + Audio Bundles)
                    item(key = "nearby") {
                        SectionCard(
                            title = "المزامنة والنقل القريب (بدون إنترنت)",
                            subtitle = "نقل العلامات والملاحظات أو السور والتلاوات الصوتية مباشرة بين أجهزتك",
                            icon = Icons.Rounded.Devices,
                            accentColor = tokens.frameGold
                        ) {
                            val statusText = when (val st = nearbySyncState.status) {
                                NearbySyncStatus.Idle -> "جاهز للإرسال أو الاستقبال القريب (بيانات أو تلاوات)"
                                NearbySyncStatus.Advertising -> "جاري البث للأجهزة القريبة... افتح «استقبال قريب» في الجهاز الآخر"
                                NearbySyncStatus.Discovering -> "جاري البحث عن أجهزة قريبة..."
                                is NearbySyncStatus.Connecting -> "جاري الاتصال بـ ${st.deviceName}..."
                                is NearbySyncStatus.Connected -> "متصل بـ ${st.deviceName}"
                                is NearbySyncStatus.Success -> st.message
                                is NearbySyncStatus.Error -> st.message
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Radar, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(statusText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (!nearbySyncState.activeTransferDescription.isNullOrBlank()) {
                                        Text(
                                            text = nearbySyncState.activeTransferDescription,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    val pct = nearbySyncState.transferProgressPercent
                                    if (pct != null) {
                                        LinearProgressIndicator(
                                            progress = { pct / 100f },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = "جاري النقل: $pct%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            if (nearbySyncState.status is NearbySyncStatus.Error) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "تأكد من تشغيل أجهزة الراديو في التابلت والهاتف:",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "يلزم تفعيل الواي فاي والبلوتوث و«الموقع الجغرافي GPS» في أندرويد لكي يتصل الجهازان ببعضهما، أو يمكنك استخدام خيار مشاركة/استيراد الملفات أدناه.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("ضبط الموقع", style = MaterialTheme.typography.labelSmall)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("ضبط الواي فاي", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        pendingNearbyCallback = { viewModel.startNearbySend() }
                                        nearbyPermissionLauncher.launch(nearbyPermissions)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("nearby_send_button")
                                ) {
                                    Text("إرسال العلامات")
                                }
                                OutlinedButton(
                                    onClick = {
                                        pendingNearbyCallback = { viewModel.startNearbyReceive() }
                                        nearbyPermissionLauncher.launch(nearbyPermissions)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("nearby_receive_button")
                                ) {
                                    Text("استقبال قريب")
                                }
                            }

                            if (nearbySyncState.status !is NearbySyncStatus.Idle) {
                                OutlinedButton(
                                    onClick = { viewModel.stopNearbySync() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("إيقاف الاتصال القريب")
                                }
                            }

                            nearbySyncState.discoveredDevices.forEach { device ->
                                Surface(
                                    onClick = { viewModel.connectNearbyDevice(device) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(device.name, style = MaterialTheme.typography.titleSmall)
                                        Text("اتصال", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text("أو عبر مشاركة/استيراد الملفات (Quick Share / واتساب / ملفات):", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.exportSyncFile(context) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تصدير العلامات")
                                }
                                OutlinedButton(
                                    onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("استيراد العلامات")
                                }
                            }
                            OutlinedButton(
                                onClick = { importAudioZipLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_import_audio_zip_button")
                            ) {
                                Icon(Icons.Rounded.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("استيراد حزمة تلاوات صوتية (.zip) من جهاز آخر")
                            }
                        }
                    }

                    // 3. Daily Reading Reminders
                    item(key = "reminders") {
                        SectionCard(
                            title = "التنبيهات اليومية والورد",
                            subtitle = "تنبيه يومي للورد وتذكير سورة الكهف يوم الجمعة",
                            icon = Icons.Rounded.NotificationsActive,
                            accentColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("تذكير الورد اليومي", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "الساعة %02d:%02d يومياً",
                                            preferences.reminderHour,
                                            preferences.reminderMinute
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Switch(
                                    checked = preferences.dailyReminderEnabled,
                                    onCheckedChange = { enabled ->
                                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            viewModel.updateDailyReminder(enabled, preferences.reminderHour, preferences.reminderMinute)
                                        }
                                    },
                                    modifier = Modifier.testTag("daily_reminder_switch")
                                )
                            }

                            if (preferences.dailyReminderEnabled) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val nextHour = (preferences.reminderHour + 1) % 24
                                            viewModel.updateDailyReminder(true, nextHour, preferences.reminderMinute)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("الساعة: ${preferences.reminderHour}")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val nextMin = (preferences.reminderMinute + 15) % 60
                                            viewModel.updateDailyReminder(true, preferences.reminderHour, nextMin)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("الدقيقة: ${preferences.reminderMinute}")
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            SettingsSwitchRow(
                                title = "تذكير سورة الكهف (يوم الجمعة)",
                                subtitle = "إشعار صباح كل جمعة لفتح صفحة سورة الكهف",
                                checked = preferences.fridayKahfReminderEnabled,
                                onCheckedChange = { viewModel.updateFridayKahfReminder(it) }
                            )
                        }
                    }

                    // 4. About & Contact Card
                    item(key = "about") {
                        SectionCard(
                            title = "عن التطبيق والتواصل",
                            subtitle = "القرآن الكريم • مصحف المدينة برواية حفص",
                            icon = Icons.Rounded.Email,
                            accentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "أهدي هذا العمل إلى جميع المسلمين صدقة جارية\nإلى والدي الحبيب والغالي، أسأل الله له الشفاء العاجل.\nإلى روح والدتي، رحمها الله رحمة واسعة\n\nأسأل الله أن يجعل هذا العمل خالصًا لوجهه الكريم\n\nانشر التطبيق لنتشارك الأجر ولا تجعله يقف عندك.\nأبلغونا عن أي ملاحظات أو تصحيح ليتم تضمينها في الإصدارات القادمة",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AmiriFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "أهم المميزات",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "قراءة صفحات مصحف المدينة المنورة (604 صفحة)، البحث والفهرس، العلامات والملاحظات، الاستماع للتلاوات مع التشغيل دون اتصال بعد التنزيل، واختيار التفاسير المتوفرة داخل التطبيق.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "المصادر والاعتمادات",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "صور صفحات المصحف من إصدارات مجمع الملك فهد لطباعة المصحف الشريف، وبالأخص مصحف المدينة النبوية. التفسير الميسر من مجمع الملك فهد لطباعة المصحف الشريف، وتفسير الجلالين من جلال الدين المحلي وجلال الدين السيوطي، ومعاني الكلمات من كتاب السراج في غريب القرآن.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SourceLinkRow(context, "مجمع الملك فهد لطباعة المصحف الشريف", QURAN_COMPLEX_SOURCE_URL)
                            SourceLinkRow(context, "تفسير الجلالين — Quranpedia", JALALAYN_SOURCE_URL)
                            SourceLinkRow(context, "السراج في غريب القرآن — تفسير نت", SIRAJ_SOURCE_URL)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { openSupportEmail(context) }
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Email,
                                    contentDescription = "إيميل التواصل",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "tareqalrawdhi@gmail.com",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        Toast.makeText(context, "جارٍ البحث عن تحديثات...", Toast.LENGTH_SHORT).show()
                                        val result = UpdateChecker.check()
                                        val update = result.update
                                        if (update == null && !result.checkedSuccessfully) {
                                            Toast.makeText(context, "تعذر فحص التحديثات", Toast.LENGTH_LONG).show()
                                        } else if (update != null) {
                                            settingsAvailableUpdate = update
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("البحث عن تحديثات")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStorageSheet) {
        StorageLocationAndMigrationBottomSheet(
            currentMode = preferences.audioStorageMode,
            customTreeUri = preferences.customStorageTreeUri,
            statsList = storageStats,
            migrationProgress = migrationProgress,
            onSelectMode = { mode, uri -> viewModel.selectAudioStorageLocation(mode, uri) },
            onMigrateTo = { mode, uri -> viewModel.migrateAudioStorageTo(mode, uri) },
            onDismiss = { showStorageSheet = false }
        )
    }

    if (showAllRecitersSheet) {
        AllRecitersStorageBottomSheet(
            summaries = reciterSummaries,
            onShareZip = { recId ->
                showAllRecitersSheet = false
                viewModel.shareReciterDownloadsAsZip(recId)
            },
            onSendNearby = { recId ->
                showAllRecitersSheet = false
                pendingNearbyCallback = {
                    viewModel.sendReciterDownloadsViaNearby(recId) {}
                }
                nearbyPermissionLauncher.launch(nearbyPermissions)
            },
            onDeleteReciter = { recId -> viewModel.deleteAllDownloadsForReciter(recId) },
            onDismiss = { showAllRecitersSheet = false }
        )
    }

    settingsAvailableUpdate?.let { update ->
        AlertDialog(
            onDismissRequest = { if (!settingsDownloading) settingsAvailableUpdate = null },
            title = { Text("إصدار جديد متوفر") },
            text = {
                Column {
                    Text("يتوفر الإصدار ${update.versionName} من مصحف المدينة المنورة.")
                    settingsDownloadProgress?.let { progress ->
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { progress.percent / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("${progress.percent}% · ${UpdateDownloadManager.formatBytes(progress.downloadedBytes)} / ${UpdateDownloadManager.formatBytes(progress.totalBytes)}")
                    }
                    if (settingsDownloading) {
                        Spacer(Modifier.height(8.dp))
                        Text("يمكنك إغلاق هذه النافذة وسيستمر التنزيل في الخلفية.")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !settingsDownloading,
                    onClick = {
                        settingsDownloading = true
                        settingsDownloadProgress = null
                        scope.launch {
                            runCatching {
                                val uri = UpdateDownloadManager.download(
                                    context,
                                    update.downloadUrl,
                                    update.versionName
                                ) { progress ->
                                    withContext(Dispatchers.Main) { settingsDownloadProgress = progress }
                                }
                                installSettingsUpdate(context, uri)
                                settingsAvailableUpdate = null
                            }.onFailure {
                                Toast.makeText(context, "تعذر تنزيل التحديث: ${it.message ?: "خطأ غير معروف"}", Toast.LENGTH_LONG).show()
                            }
                            settingsDownloading = false
                        }
                    }
                ) { Text(if (settingsDownloading) "جارٍ التنزيل..." else "تحديث الآن") }
            },
            dismissButton = {
                OutlinedButton(onClick = { settingsAvailableUpdate = null }, enabled = !settingsDownloading) {
                    Text("متابعة في الخلفية")
                }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@Composable
private fun SourceLinkRow(context: android.content.Context, label: String, url: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            }
            .padding(vertical = 2.dp)
    ) {
        Icon(
            Icons.Rounded.Public,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String = "",
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val tokens = LocalMushafTokens.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.9.dp, tokens.frameGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (icon != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.padding(8.dp).size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            HorizontalDivider(color = tokens.frameGold.copy(alpha = 0.18f))
            content()
        }
    }
}
