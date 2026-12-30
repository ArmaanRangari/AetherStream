package com.aetherstream.app.ui

import androidx.compose.material.icons.rounded.SystemUpdate
import coil3.compose.AsyncImage
import java.io.File
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import kotlinx.coroutines.delay
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.focusGroup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherstream.app.data.CardDesign
import com.aetherstream.app.data.FilenameParser

@Composable
private fun SettingsScaffold(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    AetherGlassBackground(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.tvFocusRing(androidx.compose.foundation.shape.CircleShape, 1.04f),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text)
            }
            Text(title, color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
            Spacer(Modifier.height(32.dp))
        }
    }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusRing(RoundedCornerShape(16.dp), 1.0f)
            .glassSurface(RoundedCornerShape(16.dp))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Palette.Muted, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Palette.Text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = Palette.Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun SettingsRootScreen(
    onBack: () -> Unit,
    onOpen: (OverlayScreen) -> Unit,
    initialSectionKey: String = "Playback",
    onSectionOpened: (String) -> Unit = {},
) {
    val focusMap = remember {
        listOf(
            "Playback", "Explore", "Appearance", "Content Controls",
            "Storage", "Backup & Restore", "Account", "Check for Updates", "About",
        ).associateWith { FocusRequester() }
    }
    LaunchedEffect(initialSectionKey) {
        val req = focusMap[initialSectionKey] ?: focusMap["Playback"]
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { req?.requestFocus() }
        kotlinx.coroutines.delay(130)
        runCatching { req?.requestFocus() }
    }
    fun openSection(key: String, screen: OverlayScreen) {
        onSectionOpened(key)
        onOpen(screen)
    }
    val updater = rememberUpdateChecker()
    SettingsScaffold("Settings", onBack) {
        SettingsRow("Playback", icon = Icons.Rounded.PlayCircle, focusRequester = focusMap.getValue("Playback")) { openSection("Playback", OverlayScreen.SettingsPlayback) }
        SettingsRow("Explore", icon = Icons.Rounded.Explore, focusRequester = focusMap.getValue("Explore")) { openSection("Explore", OverlayScreen.SettingsDiscover) }
        SettingsRow("Appearance", icon = Icons.Rounded.Palette, focusRequester = focusMap.getValue("Appearance")) { openSection("Appearance", OverlayScreen.SettingsAppearance) }
        SettingsRow("Content Controls", icon = Icons.Rounded.Lock, focusRequester = focusMap.getValue("Content Controls")) { openSection("Content Controls", OverlayScreen.SettingsContentControls) }
        SettingsRow("Storage", icon = Icons.Rounded.Storage, focusRequester = focusMap.getValue("Storage")) { openSection("Storage", OverlayScreen.SettingsStorage) }
        SettingsRow("Backup & Restore", icon = Icons.Rounded.Sync, focusRequester = focusMap.getValue("Backup & Restore")) { openSection("Backup & Restore", OverlayScreen.SettingsBackup) }
        SettingsRow("Account", icon = Icons.Rounded.Person, focusRequester = focusMap.getValue("Account")) { openSection("Account", OverlayScreen.SettingsAccount) }
        SettingsRow(
            "Check for Updates",
            updater.subtitle,
            icon = Icons.Rounded.SystemUpdate,
            focusRequester = focusMap.getValue("Check for Updates"),
        ) { updater.checkNow() }
        SettingsRow("About", icon = Icons.Rounded.Info, focusRequester = focusMap.getValue("About")) { openSection("About", OverlayScreen.SettingsAbout) }
    }
}

@Composable
fun SettingsPlaybackScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var showGestureDialog by remember { mutableStateOf(false) }

    val firstPlaybackFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { firstPlaybackFocus.requestFocus() }
    }
    SettingsScaffold("Playback", onBack) {
        Text("Player", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp, start = 8.dp))
        SettingsRow("Video Player", "libmpv + FFmpeg", focusRequester = firstPlaybackFocus) {}

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .clickable { vm.setHwDecode(!st.hwDecode) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Hardware Decoding", color = Palette.Text, fontSize = 15.sp)
                Text(if (st.hwDecode) "MediaCodec enabled" else "Software (FFmpeg)", color = Palette.Muted, fontSize = 12.sp)
            }
            Switch(checked = st.hwDecode, onCheckedChange = null)
        }

        Text("Behavior", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp, start = 8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .clickable { vm.setAutoPlayNext(!st.autoPlayNext) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Auto-play next video", color = Palette.Text, fontSize = 15.sp)
                Text(if (st.autoPlayNext) "Enabled" else "Disabled", color = Palette.Muted, fontSize = 12.sp)
            }
            Switch(checked = st.autoPlayNext, onCheckedChange = null)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .clickable { vm.setRememberLoop(!st.rememberLoop) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Remember loop", color = Palette.Text, fontSize = 15.sp)
                Text(if (st.rememberLoop) "Enabled" else "Disabled", color = Palette.Muted, fontSize = 12.sp)
            }
            Switch(checked = st.rememberLoop, onCheckedChange = null)
        }
        val gestureSummary = listOfNotNull(
            if (st.doubleTapSeek) "Double Tap ±10s" else null,
            if (st.swipeBrightness) "Brightness" else null,
            if (st.swipeVolume) "Volume" else null,
        ).joinToString(", ").ifBlank { "No gestures enabled" }
        SettingsRow("Gesture Controls", gestureSummary) { showGestureDialog = true }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .clickable { vm.setDoubleBackToExit(!st.doubleBackToExit) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Double back to exit player", color = Palette.Text, fontSize = 15.sp)
                Text(if (st.doubleBackToExit) "Enabled" else "Disabled", color = Palette.Muted, fontSize = 12.sp)
            }
            Switch(checked = st.doubleBackToExit, onCheckedChange = null)
        }
    }

    if (showGestureDialog) {
        var dtap by remember { mutableStateOf(st.doubleTapSeek) }
        var bright by remember { mutableStateOf(st.swipeBrightness) }
        var vol by remember { mutableStateOf(st.swipeVolume) }
        AlertDialog(
            onDismissRequest = { showGestureDialog = false },
            containerColor = Palette.CardElevated,
            title = { Text("Gesture Controls", color = Palette.Text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().tvFocusRing(RoundedCornerShape(10.dp), 1.02f).clickable { dtap = !dtap }.padding(horizontal = 6.dp, vertical = 6.dp),
                    ) { Checkbox(dtap, null); Spacer(Modifier.width(8.dp)); Text("Double Tap ±10s", color = Palette.Text) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().tvFocusRing(RoundedCornerShape(10.dp), 1.02f).clickable { bright = !bright }.padding(horizontal = 6.dp, vertical = 6.dp),
                    ) { Checkbox(bright, null); Spacer(Modifier.width(8.dp)); Text("Brightness", color = Palette.Text) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().tvFocusRing(RoundedCornerShape(10.dp), 1.02f).clickable { vol = !vol }.padding(horizontal = 6.dp, vertical = 6.dp),
                    ) { Checkbox(vol, null); Spacer(Modifier.width(8.dp)); Text("Volume", color = Palette.Text) }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { vm.setGestures(dtap, bright, vol); showGestureDialog = false },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("OK", color = Palette.PillWhite) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showGestureDialog = false },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Cancel", color = Palette.Muted) }
            },
        )
    }
}

@Composable
fun SettingsDiscoverScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var editing by remember { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf("") }

    val firstDiscoverFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { firstDiscoverFocus.requestFocus() }
    }
    SettingsScaffold("Explore", onBack) {
        Text("Search Format", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp, start = 8.dp))
        SettingsRow("Movie search format", "${st.movieTemplate}, Preview: MovieTitle 2026", focusRequester = firstDiscoverFocus) {
            draft = st.movieTemplate
            editing = "movie"
        }
        SettingsRow("Show search format", "${st.showTemplate}, Preview: ShowTitle 2026") {
            draft = st.showTemplate
            editing = "show"
        }
        SettingsRow("Season & episode format", "${st.episodeTemplate}, Preview: 1 3") {
            draft = st.episodeTemplate
            editing = "episode"
        }
    }

    editing?.let { mode ->
        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = Palette.CardElevated,
            title = {
                Text(
                    when (mode) {
                        "tmdb" -> "TMDB API Key (v3)"
                        "movie" -> "Movie search format"
                        "show" -> "Show search format"
                        else -> "Season & episode format"
                    },
                    color = Palette.Text,
                )
            },
            text = { OutlinedTextField(value = draft, onValueChange = { draft = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (mode) {
                            "tmdb" -> vm.saveTmdbKey(draft)
                            "movie" -> vm.saveMovieTemplate(draft)
                            "show" -> vm.saveShowTemplate(draft)
                            else -> vm.saveEpisodeTemplate(draft)
                        }
                        editing = null
                    },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Apply", color = Palette.PillWhite) }
            },
            dismissButton = {
                TextButton(
                    onClick = { editing = null },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Cancel", color = Palette.Muted) }
            },
        )
    }
}

@Composable
fun SettingsAppearanceScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var picker by remember { mutableStateOf<String?>(null) }

    val firstAppearanceFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { firstAppearanceFocus.requestFocus() }
    }
    SettingsScaffold("Appearance", onBack) {
        Text("Home Screen", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp, start = 8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .focusRequester(firstAppearanceFocus)
                .clickable { vm.setShowSeeAll(!st.showSeeAllCards) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Show \"See all\" cards", color = Palette.Text, fontSize = 15.sp)
                Text(if (st.showSeeAllCards) "Enabled" else "Disabled", color = Palette.Muted, fontSize = 12.sp)
            }
            Switch(checked = st.showSeeAllCards, onCheckedChange = null)
        }

        Text("Card Designs", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp, start = 8.dp))
        SettingsRow("Media Card Design", st.mediaCardDesign.label) { picker = "media" }
        SettingsRow("Channel Card Design", st.channelCardDesign.label) { picker = "channel" }
        SettingsRow("Quality & Size badges", st.badgesMode) { picker = "badges" }

        fun tmdbScopeSummary(onlySelected: Boolean, included: Int, excluded: Int): String = when {
            onlySelected && included == 0 -> "Only selected · none"
            onlySelected -> "Only selected · $included"
            excluded == 0 -> "All channels & chats"
            else -> "All except $excluded excluded"
        }

        Text("TMDB Metadata", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp, start = 8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .clickable { vm.setTmdbChannelCovers(!st.tmdbChannelCovers) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("TMDB channel covers", color = Palette.Text, fontSize = 15.sp)
                Text(
                    if (st.tmdbChannelCovers) "Use TMDB posters when no Telegram photo" else "Telegram channel photo only",
                    color = Palette.Muted,
                    fontSize = 12.sp,
                )
            }
            Switch(checked = st.tmdbChannelCovers, onCheckedChange = null)
        }
        if (st.tmdbChannelCovers) {
            SettingsRow(
                "Channel covers · Apply / Ignore",
                tmdbScopeSummary(st.tmdbCoverOnlySelected, st.tmdbCoverIncludedChatIds.size, st.tmdbCoverExcludedChatIds.size),
            ) { picker = "tmdb_covers" }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .clickable { vm.setTmdbMediaThumbnails(!st.tmdbMediaThumbnails) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("TMDB media thumbnails", color = Palette.Text, fontSize = 15.sp)
                Text(
                    if (st.tmdbMediaThumbnails) "Use TMDB covers & episode stills" else "Telegram thumbnails only",
                    color = Palette.Muted,
                    fontSize = 12.sp,
                )
            }
            Switch(checked = st.tmdbMediaThumbnails, onCheckedChange = null)
        }
        if (st.tmdbMediaThumbnails) {
            SettingsRow(
                "Media thumbnails · Apply / Ignore",
                tmdbScopeSummary(st.tmdbThumbOnlySelected, st.tmdbThumbIncludedChatIds.size, st.tmdbThumbExcludedChatIds.size),
            ) { picker = "tmdb_thumbs" }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                .clickable { vm.setTmdbEpisodeTitles(!st.tmdbEpisodeTitles) }
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("TMDB media titles", color = Palette.Text, fontSize = 15.sp)
                Text(
                    if (st.tmdbEpisodeTitles) "Show clean TMDB titles + quality & source" else "Original Telegram filenames",
                    color = Palette.Muted,
                    fontSize = 12.sp,
                )
            }
            Switch(checked = st.tmdbEpisodeTitles, onCheckedChange = null)
        }
        if (st.tmdbEpisodeTitles) {
            SettingsRow(
                "Media titles · Apply / Ignore",
                tmdbScopeSummary(st.tmdbTitleOnlySelected, st.tmdbTitleIncludedChatIds.size, st.tmdbTitleExcludedChatIds.size),
            ) { picker = "tmdb_titles" }
        }
    }

    if (picker == "media" || picker == "channel") {
        val current = if (picker == "media") st.mediaCardDesign else st.channelCardDesign
        AlertDialog(
            onDismissRequest = { picker = null },
            containerColor = Palette.CardElevated,
            title = { Text(if (picker == "media") "Media Card Design" else "Channel Card Design", color = Palette.Text) },
            text = {
                Column {
                    CardDesign.entries.forEach { d ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusRing(RoundedCornerShape(10.dp), 1.02f)
                                .clickable {
                                    if (picker == "media") vm.setMediaCardDesign(d) else vm.setChannelCardDesign(d)
                                    picker = null
                                }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                        ) {
                            RadioButton(selected = current == d, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text(d.label, color = Palette.Text)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { picker = null },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Cancel", color = Palette.Muted) }
            },
        )
    } else if (picker == "badges") {
        AlertDialog(
            onDismissRequest = { picker = null },
            containerColor = Palette.CardElevated,
            title = { Text("Quality & Size badges", color = Palette.Text) },
            text = {
                Column {
                    listOf("Always", "Search only", "Never").forEach { opt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusRing(RoundedCornerShape(10.dp), 1.02f)
                                .clickable { vm.setBadgesMode(opt); picker = null }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                        ) {
                            RadioButton(selected = st.badgesMode == opt, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text(opt, color = Palette.Text)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { picker = null },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Cancel", color = Palette.Muted) }
            },
        )
    } else if (picker == "tmdb_covers" || picker == "tmdb_thumbs" || picker == "tmdb_titles") {
        val feature = when (picker) {
            "tmdb_covers" -> TmdbFeature.COVERS
            "tmdb_thumbs" -> TmdbFeature.THUMBS
            else -> TmdbFeature.TITLES
        }
        val onlySelected = when (feature) {
            TmdbFeature.COVERS -> st.tmdbCoverOnlySelected
            TmdbFeature.THUMBS -> st.tmdbThumbOnlySelected
            TmdbFeature.TITLES -> st.tmdbTitleOnlySelected
        }
        val selectedIds = when (feature) {
            TmdbFeature.COVERS -> if (onlySelected) st.tmdbCoverIncludedChatIds else st.tmdbCoverExcludedChatIds
            TmdbFeature.THUMBS -> if (onlySelected) st.tmdbThumbIncludedChatIds else st.tmdbThumbExcludedChatIds
            TmdbFeature.TITLES -> if (onlySelected) st.tmdbTitleIncludedChatIds else st.tmdbTitleExcludedChatIds
        }
        var chatQuery by remember(picker) { mutableStateOf("") }
        val hiddenIds = remember(st.hiddenChannelIds, st.hiddenFolderIds, st.folderChatIds) {
            st.hiddenChannelIds + st.hiddenFolderIds.flatMap { st.folderChatIds[it].orEmpty() }
        }
        val filteredChats = remember(st.channels, hiddenIds, chatQuery, selectedIds) {
            st.channels
                .filter { ch ->
                    ch.chatId !in hiddenIds &&
                        (chatQuery.isBlank() || ch.title.contains(chatQuery, ignoreCase = true))
                }
                .sortedByDescending { it.chatId in selectedIds }
        }
        AlertDialog(
            onDismissRequest = { picker = null },
            containerColor = Palette.CardElevated,
            title = { Text("${feature.label} · Apply / Ignore", color = Palette.Text, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        false to "All channels (ignore checked)",
                        true to "Only checked channels",
                    ).forEach { (mode, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusRing(RoundedCornerShape(10.dp), 1.02f)
                                .clickable { vm.setTmdbOnlySelectedChats(feature, mode) }
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                        ) {
                            RadioButton(selected = onlySelected == mode, onClick = null)
                            Spacer(Modifier.width(6.dp))
                            Text(label, color = Palette.Text, fontSize = 13.5.sp)
                        }
                    }
                    androidx.compose.material3.OutlinedTextField(
                        value = chatQuery,
                        onValueChange = { chatQuery = it },
                        placeholder = { Text("Search channels, groups, chats", color = Palette.Muted, fontSize = 13.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        if (onlySelected) "Enable ${feature.label.lowercase()} for:" else "Ignore ${feature.label.lowercase()} for:",
                        color = Palette.Muted,
                        fontSize = 12.sp,
                    )
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
                    ) {
                        items(filteredChats.size, key = { filteredChats[it].chatId }) { idx ->
                            val ch = filteredChats[idx]
                            val checked = ch.chatId in selectedIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tvFocusRing(RoundedCornerShape(10.dp), 1.02f)
                                    .clickable { vm.toggleTmdbChatSelection(feature, ch.chatId) }
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                            ) {
                                androidx.compose.material3.Checkbox(checked = checked, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    ch.title,
                                    color = Palette.Text,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { vm.clearTmdbChatSelection(feature) },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Clear all", color = Palette.Muted) }
            },
            confirmButton = {
                TextButton(
                    onClick = { picker = null },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Done", color = Palette.Accent) }
            },
        )
    }
}

@Composable
fun SettingsContentControlsScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var showPinCreator by remember { mutableStateOf(false) }
    var showLockedDialog by remember { mutableStateOf(false) }
    var showLockedChannelsDialog by remember { mutableStateOf(false) }
    var showLockedFoldersDialog by remember { mutableStateOf(false) }
    var showHiddenChannelsDialog by remember { mutableStateOf(false) }
    var showHiddenFoldersDialog by remember { mutableStateOf(false) }

    val firstContentCtrlFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { firstContentCtrlFocus.requestFocus() }
    }
    Box(Modifier.fillMaxSize()) {
        SettingsScaffold("Content Controls", onBack) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .tvFocusRing(RoundedCornerShape(14.dp), 1.02f)
                    .focusRequester(firstContentCtrlFocus)
                    .clickable {
                        val want = !st.contentControlsEnabled
                        if (want && !st.hasPin) showPinCreator = true else vm.setContentControlsEnabled(want)
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Enable Content Controls", color = Palette.Text, fontSize = 15.sp)
                    Text(if (st.contentControlsEnabled) "Enabled (6-digit lock)" else "Disabled", color = Palette.Muted, fontSize = 12.sp)
                }
                Switch(checked = st.contentControlsEnabled, onCheckedChange = null)
            }
            SettingsRow(
                "Locked screens",
                if (st.lockedScreens.isEmpty()) "None locked" else st.lockedScreens.joinToString(", "),
            ) { showLockedDialog = true }
            SettingsRow("Change 6-digit PIN", if (st.hasPin) "6-digit PIN set" else "No 6-digit PIN set") { showPinCreator = true }

            Text("Channel & Folder Lock (6-digit PIN)", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, start = 8.dp))
            SettingsRow(
                "Locked channels, groups & chats",
                if (st.lockedChannelIds.isEmpty()) "None locked" else "${st.lockedChannelIds.size} locked",
            ) { showLockedChannelsDialog = true }
            SettingsRow(
                "Locked folders",
                if (st.lockedFolderIds.isEmpty()) "None locked" else "${st.lockedFolderIds.size} locked",
            ) { showLockedFoldersDialog = true }

            Text("Hide from App", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp, start = 8.dp))
            SettingsRow(
                "Hidden channels, groups & chats",
                if (st.hiddenChannelIds.isEmpty()) "None hidden" else "${st.hiddenChannelIds.size} hidden",
            ) { showHiddenChannelsDialog = true }
            SettingsRow(
                "Hidden folders",
                if (st.hiddenFolderIds.isEmpty()) "None hidden" else "${st.hiddenFolderIds.size} hidden",
            ) { showHiddenFoldersDialog = true }
        }

        if (showPinCreator) {
            PinKeypadDialog(
                title = "Choose a 6-digit PIN",
                onPinComplete = { pin -> vm.savePin(pin); showPinCreator = false },
                onDismiss = { showPinCreator = false },
            )
        }
    }

    if (showLockedDialog) {
        val options = listOf("Explore", "Search", "My Channels", "Library", "Settings – Playback", "Settings – Discover", "Settings – Appearance")
        var selected by remember { mutableStateOf(st.lockedScreens) }
        AlertDialog(
            onDismissRequest = { showLockedDialog = false },
            containerColor = Palette.CardElevated,
            title = { Text("Locked screens", color = Palette.Text) },
            text = {
                Column {
                    options.forEach { opt ->
                        val chk = opt in selected
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusRing(RoundedCornerShape(10.dp), 1.02f)
                                .clickable { selected = if (chk) selected - opt else selected + opt }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                        ) {
                            Checkbox(checked = chk, onCheckedChange = null)
                            Spacer(Modifier.width(8.dp))
                            Text(opt, color = Palette.Text, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.setLockedScreens(selected)
                        showLockedDialog = false
                        if (selected.isNotEmpty() && !st.hasPin) showPinCreator = true
                    },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("OK", color = Palette.PillWhite) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLockedDialog = false },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
                ) { Text("Cancel", color = Palette.Muted) }
            },
        )
    }

    if (showLockedChannelsDialog) {
        ChannelMultiSelectDialog(
            title = "Lock channels, groups & chats",
            channels = st.channels,
            initialSelected = st.lockedChannelIds,
            onDismiss = { showLockedChannelsDialog = false },
            onConfirm = { chosen ->
                vm.setLockedChannelIds(chosen)
                showLockedChannelsDialog = false
                if (chosen.isNotEmpty() && !st.hasPin) showPinCreator = true
            },
        )
    }

    if (showLockedFoldersDialog) {
        FolderMultiSelectDialog(
            title = "Lock folders",
            folders = st.folders,
            initialSelected = st.lockedFolderIds,
            onDismiss = { showLockedFoldersDialog = false },
            onConfirm = { chosen ->
                vm.setLockedFolderIds(chosen)
                showLockedFoldersDialog = false
                if (chosen.isNotEmpty() && !st.hasPin) showPinCreator = true
            },
        )
    }

    if (showHiddenChannelsDialog) {
        ChannelMultiSelectDialog(
            title = "Hide channels, groups & chats",
            channels = st.channels,
            initialSelected = st.hiddenChannelIds,
            onDismiss = { showHiddenChannelsDialog = false },
            onConfirm = { chosen ->
                vm.setHiddenChannelIds(chosen)
                showHiddenChannelsDialog = false
            },
        )
    }

    if (showHiddenFoldersDialog) {
        FolderMultiSelectDialog(
            title = "Hide folders",
            folders = st.folders,
            initialSelected = st.hiddenFolderIds,
            onDismiss = { showHiddenFoldersDialog = false },
            onConfirm = { chosen ->
                vm.setHiddenFolderIds(chosen)
                showHiddenFoldersDialog = false
            },
        )
    }
}

@Composable
private fun ChannelMultiSelectDialog(
    title: String,
    channels: List<com.aetherstream.app.data.ChannelInfo>,
    initialSelected: Set<Long>,
    onDismiss: () -> Unit,
    onConfirm: (Set<Long>) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(initialSelected) }
    val filtered = remember(channels, query) {
        if (query.isBlank()) channels else channels.filter { it.title.contains(query, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.CardElevated,
        title = { Text(title, color = Palette.Text, fontSize = 18.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search...", color = Palette.Muted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (filtered.isEmpty()) {
                    Text("No channels or chats found", color = Palette.Muted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 12.dp))
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        filtered.forEach { ch ->
                            val chk = ch.chatId in selected
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .tvFocusRing(RoundedCornerShape(10.dp), 1.02f)
                                    .clickable { selected = if (chk) selected - ch.chatId else selected + ch.chatId }
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                            ) {
                                Checkbox(checked = chk, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.title, color = Palette.Text, fontSize = 14.sp, maxLines = 1)
                                    Text(ch.subtitle, color = Palette.Muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selected) },
                modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
            ) { Text("Save", color = Palette.PillWhite) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
            ) { Text("Cancel", color = Palette.Muted) }
        },
    )
}

@Composable
private fun FolderMultiSelectDialog(
    title: String,
    folders: List<com.aetherstream.app.data.TelegramFolder>,
    initialSelected: Set<Int>,
    onDismiss: () -> Unit,
    onConfirm: (Set<Int>) -> Unit,
) {
    var selected by remember { mutableStateOf(initialSelected) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.CardElevated,
        title = { Text(title, color = Palette.Text, fontSize = 18.sp) },
        text = {
            if (folders.isEmpty()) {
                Text("No Telegram folders found", color = Palette.Muted, fontSize = 13.sp)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    folders.forEach { f ->
                        val chk = f.id in selected
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusRing(RoundedCornerShape(10.dp), 1.02f)
                                .clickable { selected = if (chk) selected - f.id else selected + f.id }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                        ) {
                            Checkbox(checked = chk, onCheckedChange = null)
                            Spacer(Modifier.width(8.dp))
                            Text(f.title, color = Palette.Text, fontSize = 14.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selected) },
                modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
            ) { Text("Save", color = Palette.PillWhite) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.tvFocusRing(RoundedCornerShape(12.dp), 1.04f),
            ) { Text("Cancel", color = Palette.Muted) }
        },
    )
}

@Composable
fun SettingsStorageScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var selVideos by remember { mutableStateOf(true) }
    var selDocs by remember { mutableStateOf(true) }
    var selThumbs by remember { mutableStateOf(true) }
    var selWatch by remember { mutableStateOf(false) }
    var selOther by remember { mutableStateOf(true) }
    val firstStorageFocus = remember { FocusRequester() }
    var chartPlayed by remember { mutableStateOf(false) }

    val chartProgress by animateFloatAsState(
        targetValue = if (chartPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "storageChartProgress",
    )

    LaunchedEffect(Unit) {
        chartPlayed = true
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { firstStorageFocus.requestFocus() }
    }

    val selectedBytes = (if (selVideos) st.storage.videoBytes else 0L) +
        (if (selDocs) st.storage.documentBytes else 0L) +
        (if (selThumbs) st.storage.thumbBytes else 0L) +
        (if (selOther) st.storage.otherBytes else 0L)

    val total = st.storage.totalBytes.coerceAtLeast(1L).toFloat()
    val vSweep = 360f * (st.storage.videoBytes / total) * chartProgress
    val dSweep = 360f * (st.storage.documentBytes / total) * chartProgress
    val tSweep = 360f * (st.storage.thumbBytes / total) * chartProgress
    val oSweep = 360f * (st.storage.otherBytes / total) * chartProgress

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideTv = maxWidth >= 680.dp
        if (isWideTv) {
            AetherGlassBackground(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 28.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.tvFocusRing(CircleShape, 1.04f),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text)
                        }
                        Text("Storage", color = Palette.Text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Left card: Full unclipped animated donut chart + summary
                        Column(
                            modifier = Modifier
                                .width(300.dp)
                                .glassSurface(RoundedCornerShape(24.dp))
                                .padding(horizontal = 24.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Box(modifier = Modifier.size(184.dp), contentAlignment = Alignment.Center) {
                                Canvas(Modifier.fillMaxSize()) {
                                    val stroke = Stroke(22.dp.toPx(), cap = StrokeCap.Butt)
                                    drawArc(Palette.CardElevated, 0f, 360f, false, style = stroke)
                                    var start = -90f
                                    if (vSweep > 0f) { drawArc(Palette.Accent, start, vSweep, false, style = stroke); start += vSweep }
                                    if (dSweep > 0f) { drawArc(Palette.Green, start, dSweep, false, style = stroke); start += dSweep }
                                    if (tSweep > 0f) { drawArc(Palette.Yellow, start, tSweep, false, style = stroke); start += tSweep }
                                    if (oSweep > 0f) { drawArc(Palette.Purple, start, oSweep, false, style = stroke) }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        FilenameParser.formatBytes(st.storage.totalBytes),
                                        color = Palette.Text,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text("Total Used", color = Palette.Muted, fontSize = 11.sp)
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    "Selected to clear: ${FilenameParser.formatBytes(selectedBytes)}",
                                    color = Palette.Text,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    "${st.watchProgress.size} continue watching items",
                                    color = Palette.Muted,
                                    fontSize = 11.sp,
                                )
                            }
                        }

                        // Right column: Category checklist + Clear Cache CTA
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("Device Storage", color = Palette.Muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSurface(RoundedCornerShape(22.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                StorageCategoryRow("Videos", FilenameParser.formatBytes(st.storage.videoBytes), Palette.Accent, selVideos, focusRequester = firstStorageFocus) { selVideos = !selVideos }
                                StorageCategoryRow("Documents", FilenameParser.formatBytes(st.storage.documentBytes), Palette.Green, selDocs) { selDocs = !selDocs }
                                StorageCategoryRow("Thumbnails", FilenameParser.formatBytes(st.storage.thumbBytes), Palette.Yellow, selThumbs) { selThumbs = !selThumbs }
                                StorageCategoryRow("Continue Watching", "${st.watchProgress.size}", Palette.Red, selWatch) { selWatch = !selWatch }
                                StorageCategoryRow("Other Data", FilenameParser.formatBytes(st.storage.otherBytes), Palette.Purple, selOther) { selOther = !selOther }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                Button(
                                    onClick = { vm.clearStorage(selVideos, selDocs, selThumbs, selOther, selWatch) },
                                    enabled = !st.isClearingCache && (selectedBytes > 0L || selWatch),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Palette.Accent,
                                        disabledContainerColor = Palette.CardElevated,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(46.dp)
                                        .tvFocusRing(RoundedCornerShape(14.dp), 1.04f),
                                ) {
                                    Text(
                                        if (st.isClearingCache) "Clearing..." else "Clear Cache (${FilenameParser.formatBytes(selectedBytes)})",
                                        color = if (!st.isClearingCache && (selectedBytes > 0L || selWatch)) Color.Black else Palette.Muted,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            SettingsScaffold("Storage", onBack) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            val stroke = Stroke(24.dp.toPx(), cap = StrokeCap.Butt)
                            drawArc(Palette.CardElevated, 0f, 360f, false, style = stroke)
                            var start = -90f
                            if (vSweep > 0f) { drawArc(Palette.Accent, start, vSweep, false, style = stroke); start += vSweep }
                            if (dSweep > 0f) { drawArc(Palette.Green, start, dSweep, false, style = stroke); start += dSweep }
                            if (tSweep > 0f) { drawArc(Palette.Yellow, start, tSweep, false, style = stroke); start += tSweep }
                            if (oSweep > 0f) { drawArc(Palette.Purple, start, oSweep, false, style = stroke) }
                        }
                        Text(FilenameParser.formatBytes(st.storage.totalBytes), color = Palette.Text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text("Device Storage", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))

                StorageCategoryRow("Videos", FilenameParser.formatBytes(st.storage.videoBytes), Palette.Accent, selVideos, focusRequester = firstStorageFocus) { selVideos = !selVideos }
                StorageCategoryRow("Documents", FilenameParser.formatBytes(st.storage.documentBytes), Palette.Green, selDocs) { selDocs = !selDocs }
                StorageCategoryRow("Thumbnails", FilenameParser.formatBytes(st.storage.thumbBytes), Palette.Yellow, selThumbs) { selThumbs = !selThumbs }
                StorageCategoryRow("Continue Watching", "${st.watchProgress.size}", Palette.Red, selWatch) { selWatch = !selWatch }
                StorageCategoryRow("Other Data", FilenameParser.formatBytes(st.storage.otherBytes), Palette.Purple, selOther) { selOther = !selOther }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { vm.clearStorage(selVideos, selDocs, selThumbs, selOther, selWatch) },
                    enabled = !st.isClearingCache && (selectedBytes > 0L || selWatch),
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).tvFocusRing(RoundedCornerShape(26.dp), 1.03f),
                ) {
                    Text(
                        if (st.isClearingCache) "Clearing..." else "Clear Cache, ${FilenameParser.formatBytes(selectedBytes)}",
                        color = Palette.PillDarkText,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StorageCategoryRow(
    label: String,
    value: String,
    color: Color,
    checked: Boolean,
    focusRequester: FocusRequester? = null,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusRing(RoundedCornerShape(12.dp), 1.02f)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier.size(22.dp).clip(CircleShape).background(if (checked) color else Palette.CardElevated),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
            }
            Text(label, color = Palette.Text, fontSize = 15.sp)
        }
        Text(value, color = Palette.Muted, fontSize = 13.sp)
    }
}

@Composable
fun SettingsBackupScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    val context = LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val payload = vm.exportBackupJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Unable to open destination file.")
        }.onSuccess {
            vm.setBackupStatus("Exported backup file successfully.")
        }.onFailure { err ->
            vm.setBackupStatus("Export failed: ${err.message ?: "Unknown error"}")
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("Unable to read selected file.")
        }.onSuccess { raw ->
            vm.importBackupJson(raw, sourceLabel = "local file")
        }.onFailure { err ->
            vm.setBackupStatus("Import failed: ${err.message ?: "Unknown error"}")
        }
    }

    SettingsScaffold("Backup & Restore", onBack) {
        Text(
            "Saves pinned channels, hidden/locked controls, channel sort order, playback & subtitle styles, appearance, TMDB templates, collections, and Continue Watching.",
            color = Palette.Muted,
            fontSize = 12.5.sp,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        st.backupStatus?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(RoundedCornerShape(14.dp), tint = Palette.CardElevated)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
            ) {
                Text(msg, color = Palette.Text, fontSize = 13.sp)
            }
            Spacer(Modifier.height(6.dp))
        }

        Text("Local File (.json)", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
        SettingsRow(
            title = "Export Backup to Device",
            subtitle = "Save all settings & channels as a .json file",
            icon = Icons.Rounded.UploadFile,
        ) {
            if (!st.isBackupBusy) {
                val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmm", java.util.Locale.US).format(java.util.Date())
                exportLauncher.launch("aetherstream_backup_$stamp.json")
            }
        }
        SettingsRow(
            title = "Import Backup from Device",
            subtitle = "Restore from a previously exported .json file",
            icon = Icons.Rounded.Download,
        ) {
            if (!st.isBackupBusy) {
                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            }
        }

        Text("Telegram Saved Messages", color = Palette.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp, bottom = 2.dp))
        SettingsRow(
            title = if (st.isBackupBusy) "Working..." else "Backup to Saved Messages",
            subtitle = "Upload backup file to your Telegram Saved Messages",
            icon = Icons.Rounded.CloudUpload,
        ) {
            if (!st.isBackupBusy) vm.backupToSavedMessages()
        }
        SettingsRow(
            title = if (st.isBackupBusy) "Working..." else "Restore Latest from Saved Messages",
            subtitle = "Find & restore the newest #AetherStreamBackup file",
            icon = Icons.Rounded.CloudDownload,
        ) {
            if (!st.isBackupBusy) vm.restoreFromSavedMessages()
        }
    }
}

@Composable
fun SettingsAccountScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    val firstAccountFocus = remember { FocusRequester() }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        kotlinx.coroutines.delay(50)
        runCatching { firstAccountFocus.requestFocus() }
    }

    val displayName = st.userProfile.displayName.ifBlank { "Telegram User" }
    val avatarPath = st.userProfile.photoFileId?.let { st.thumbsByFileId[it] }
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "TG" }

    SettingsScaffold("Account", onBack) {
        // Profile Hero Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Palette.Accent.copy(alpha = 0.22f))
                        .border(1.5.dp, Color(0x44FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (avatarPath != null) {
                        AsyncImage(
                            model = File(avatarPath),
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(initials, color = Palette.PillWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = displayName,
                        color = Palette.Text,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Palette.Green.copy(alpha = 0.16f))
                            .border(0.8.dp, Palette.Green.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Palette.Green,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            "Connected \u2022 Telegram MTProto",
                            color = Palette.Green,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Library Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val stats = listOf(
                    "Channels" to st.channels.size.toString(),
                    "Folders" to st.folders.size.toString(),
                    "In Progress" to st.watchProgress.size.toString(),
                )
                stats.forEach { (label, value) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x1AFFFFFF))
                            .border(0.7.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(value, color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(label, color = Palette.Muted, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Session & Sign Out Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("SESSION", color = Palette.Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                "Logging out removes your active Telegram session from this device. Your cloud channels and messages stay untouched.",
                color = Palette.Muted,
                fontSize = 13.sp,
            )
            Button(
                onClick = { showLogoutConfirm = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Palette.Danger.copy(alpha = 0.18f),
                    contentColor = Palette.Danger,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .border(1.dp, Palette.Danger.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .tvFocusRing(RoundedCornerShape(16.dp), 1.03f)
                    .focusRequester(firstAccountFocus),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = Palette.Danger,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Log Out Telegram", color = Palette.Danger, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = Palette.CardElevated,
            title = { Text("Log out of Telegram?", color = Palette.Text, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You'll need to sign in again to access your Telegram channels on this device.",
                    color = Palette.Muted,
                    fontSize = 13.sp,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        vm.logOut()
                    },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(10.dp), 1.05f),
                ) {
                    Text("Log Out", color = Palette.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirm = false },
                    modifier = Modifier.tvFocusRing(RoundedCornerShape(10.dp), 1.05f),
                ) {
                    Text("Cancel", color = Palette.Text)
                }
            },
        )
    }
}

@Composable
fun SettingsAboutScreen(onBack: () -> Unit) {
    SettingsScaffold("About", onBack) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Palette.Accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("AS", color = Palette.PillWhite, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                Column {
                    Text("Aether Stream", color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Version ${com.aetherstream.app.BuildConfig.VERSION_NAME}  •  Phone & Android TV", color = Palette.Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Telegram Media Center built for fast, ad-free streaming across Android phones and TVs.",
                color = Palette.Muted,
                fontSize = 13.sp,
            )
        }

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("CREDITS", color = Palette.Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Created by Armaan (Built with AI)", color = Palette.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Design, architecture, Android TV experience, and custom playback pipeline.",
                color = Palette.Muted,
                fontSize = 13.sp,
            )
        }

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("POWERED BY", color = Palette.Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                "TDLib MTProto  •  libmpv & FFmpeg  •  Jetpack Compose  •  TMDB",
                color = Palette.Text,
                fontSize = 13.sp,
            )
        }
    }
}
