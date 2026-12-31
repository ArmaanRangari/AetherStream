package com.aetherstream.app.ui
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.graphics.asImageBitmap
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Share
import androidx.compose.runtime.collectAsState
import com.aetherstream.app.tdlib.DownloadRecord
import com.aetherstream.app.tdlib.DownloadStatus
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.focusGroup
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalFocusManager
import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import kotlinx.coroutines.delay

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.layout
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.aetherstream.app.data.ChannelInfo
import com.aetherstream.app.data.MediaItem
import com.aetherstream.app.data.MediaKind
import com.aetherstream.app.data.TelegramFolder
import com.aetherstream.app.player.PlayerActivity
import com.aetherstream.app.tdlib.TgAuthState
import kotlinx.coroutines.flow.distinctUntilChanged
import java.io.File

@Composable
fun AetherRoot(vm: AetherViewModel) {
    val context = LocalContext.current
    val isTv = remember { context.isTvDevice() }
    val auth by vm.authState.collectAsStateWithLifecycle()
    val st by vm.state.collectAsStateWithLifecycle()

    if (auth !is TgAuthState.Ready) {
        AuthScreen(isTv = isTv, authState = auth, vm = vm)
        return
    }

    if (!st.isChannelSetupComplete) {
        if (st.showPostLoginBackupPrompt) {
            PostLoginBackupPromptScreen(st = st, vm = vm)
        } else {
            MandatoryChannelSetupScreen(isTv = isTv, st = st, vm = vm)
        }
        return
    }

    val tvRailTabFocus = remember { AppTab.entries.associateWith { FocusRequester() } }
    var tvRailHasFocus by remember { mutableStateOf(false) }
    val tvBackScope = rememberCoroutineScope()

    BackHandler(enabled = st.overlay != OverlayScreen.None) { vm.goBack() }
    BackHandler(enabled = isTv && st.overlay == OverlayScreen.None && (!tvRailHasFocus || st.activeTab != AppTab.HOME)) {
        if (vm.goBack()) return@BackHandler
        if (!tvRailHasFocus) {
            runCatching { tvRailTabFocus[st.activeTab]?.requestFocus() }
        } else if (st.activeTab != AppTab.HOME) {
            vm.selectTab(AppTab.HOME)
            tvBackScope.launch {
                androidx.compose.runtime.withFrameNanos { }
                delay(40)
                runCatching { tvRailTabFocus[AppTab.HOME]?.requestFocus() }
            }
        }
    }

    val onPlayQueue: (List<MediaItem>, Int) -> Unit = { q, idx -> q.getOrNull(idx)?.let { vm.requestMediaPlay(it) { com.aetherstream.app.player.PlayerQueue.episodeTitlesByKey = st.episodeTitlesByKey; PlayerActivity.launch(context, q, idx) } } }

    val overlayStack = remember(st.overlayBackStack, st.overlay) {
        if (st.overlay == OverlayScreen.None) emptyList() else st.overlayBackStack + st.overlay
    }

    val visibleOverlays = if (isTv) listOfNotNull(overlayStack.lastOrNull()) else overlayStack
    var lastSettingsSection by remember { mutableStateOf("Playback") }
    AutoUpdatePrompt()
    LaunchedEffect(st.overlay) {
        if (st.overlay == OverlayScreen.None) lastSettingsSection = "Playback"
    }

    AetherGlassBackground(modifier = Modifier.fillMaxSize()) {
        // Keep root tabs mounted underneath overlays on phone so scroll positions stay intact;
        // on TV, unmount hidden background layers so D-pad focus cannot get trapped behind overlays.
        if (isTv) {
            // tvFullBleedOverlayShell
            val tvHasOverlay = overlayStack.isNotEmpty()
            val tvContentFocus = remember { FocusRequester() }
            val tvFocusManager = LocalFocusManager.current
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF060913))
                    .layout { measurable, constraints ->
                        if (tvHasOverlay) {
                            layout(0, 0) {}
                        } else {
                            val placeable = measurable.measure(constraints)
                            layout(placeable.width, placeable.height) {
                                placeable.placeRelative(0, 0)
                            }
                        }
                    },
            ) {
                Box(Modifier.fillMaxSize()) {
                    RootTabBody(true, st, vm, onPlayQueue, tvContentFocus = tvContentFocus)
                }
                TvLeftRail(
                    st = st,
                    onSelect = vm::selectTab,
                    tabFocusRequesters = tvRailTabFocus,
                    onRailFocusChanged = { tvRailHasFocus = it },
                    onMoveRight = {
                        if (runCatching { tvContentFocus.requestFocus() }.isFailure) {
                            tvFocusManager.moveFocus(FocusDirection.Right)
                        }
                    },
                )
            }
        } else {
            Box(Modifier.fillMaxSize()) {
                RootTabBody(false, st, vm, onPlayQueue)
            }
            if (st.activeTab != AppTab.SEARCH) {
                FloatingBottomBar(
                    st = st,
                    onSelect = vm::selectTab,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 10.dp),
                )
            }
        }

        @Composable
        fun RenderOverlayContent(ov: OverlayScreen) {
            when (ov) {
                OverlayScreen.None -> {}
                OverlayScreen.MyChannelsPicker -> MyChannelsPickerScreen(isTv, st, vm) { vm.goBack() }
                is OverlayScreen.ChannelDetail -> ChannelDetailScreen(isTv, ov.channel, st, vm, onPlayQueue) { vm.goBack() }
                OverlayScreen.LibraryGrid -> LibraryGridScreen(st, vm) { vm.goBack() }
                OverlayScreen.Downloads -> DownloadsScreen(isTv, st, vm, onPlayQueue) { vm.goBack() }
                is OverlayScreen.FolderChannels -> FolderChannelsScreen(isTv, ov.folder, st, vm) { vm.goBack() }
                is OverlayScreen.TmdbDetail -> MediaDetailScreen(
                    detail = ov.detail,
                    isTvShow = ov.isTv,
                    isTvDevice = isTv,
                    onBack = { vm.goBack() },
                    onSearchChannels = { vm.searchFromTmdb(ov.detail, ov.isTv) },
                    onOpenSimilar = { vm.openTmdbTitle(it) },
                )
                OverlayScreen.SettingsRoot -> SettingsRootScreen(
                    onBack = { vm.goBack() },
                    onOpen = vm::openOverlay,
                    initialSectionKey = lastSettingsSection,
                    onSectionOpened = { lastSettingsSection = it },
                )
                OverlayScreen.SettingsPlayback -> SettingsPlaybackScreen(st, vm) { vm.goBack() }
                OverlayScreen.SettingsAppearance -> SettingsAppearanceScreen(st, vm) { vm.goBack() }
                OverlayScreen.SettingsContentControls -> SettingsContentControlsScreen(st, vm) { vm.goBack() }
                OverlayScreen.SettingsStorage -> SettingsStorageScreen(st, vm) { vm.goBack() }
                OverlayScreen.SettingsBackup -> SettingsBackupScreen(st, vm) { vm.goBack() }
                OverlayScreen.SettingsAccount -> SettingsAccountScreen(st, vm) { vm.goBack() }
                OverlayScreen.SettingsAbout -> SettingsAboutScreen { vm.goBack() }
            }
        }

        if (isTv) {
            AnimatedContent(
                targetState = overlayStack.lastOrNull(),
                transitionSpec = {
                    (fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.97f, animationSpec = tween(180, easing = FastOutSlowInEasing)))
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "tvOverlayAnim",
            ) { ov ->
                if (ov != null) {
                    Box(modifier = Modifier.fillMaxSize().background(Palette.Bg)) {
                        RenderOverlayContent(ov)
                    }
                }
            }
        } else {
            visibleOverlays.forEach { ov ->
                androidx.compose.runtime.key(ov) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Palette.Bg)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            ),
                    ) {
                        RenderOverlayContent(ov)
                    }
                }
            }
        }

        if (st.pendingPinTarget != null) {
            BackHandler { vm.cancelPinGate() }
            PinKeypadDialog(
                title = "Enter 6-digit PIN",
                errorText = st.pinError,
                onPinComplete = vm::submitPinForGate,
                onDismiss = vm::cancelPinGate,
            )
        }
    }

}

@Composable
private fun RootTabBody(
    isTv: Boolean,
    st: MainUiState,
    vm: AetherViewModel,
    onPlayQueue: (List<MediaItem>, Int) -> Unit,
    tvContentFocus: FocusRequester? = null,
) {
    var visited by remember { mutableStateOf(setOf(st.activeTab)) }
    LaunchedEffect(st.activeTab) {
        if (st.activeTab !in visited) visited = visited + st.activeTab
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AppTab.entries.forEach { tab ->
            val shouldCompose = if (isTv) (tab == st.activeTab) else (tab in visited)
            if (shouldCompose) {
                val isActive = tab == st.activeTab
                val isActiveState = rememberUpdatedState(isActive)
                val alphaState = animateFloatAsState(
                    targetValue = if (isActive) 1f else 0f,
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                    label = "tabAlpha_${tab.name}",
                )
                val tabScaleState = animateFloatAsState(
                    targetValue = if (isActive) 1f else 0.985f,
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                    label = "tabScale_${tab.name}",
                )
                val shouldPlace by remember {
                    derivedStateOf { isActiveState.value || alphaState.value > 0.01f }
                }

                val pageMod = (if (!isTv && tab != AppTab.EXPLORE) {
                    Modifier.fillMaxSize().statusBarsPadding()
                } else {
                    Modifier.fillMaxSize()
                })
                    .zIndex(if (isActive) 1f else 0f)
                    .layout { measurable, constraints ->
                        if (!shouldPlace) {
                            layout(0, 0) {}
                        } else {
                            val placeable = measurable.measure(constraints)
                            layout(placeable.width, placeable.height) {
                                placeable.placeRelative(0, 0)
                            }
                        }
                    }
                    .graphicsLayer {
                        alpha = alphaState.value
                        scaleX = tabScaleState.value
                        scaleY = tabScaleState.value
                    }

                Box(modifier = pageMod) {
                    when (tab) {
                        AppTab.HOME -> HomeScreen(isTv, st, vm, onPlayQueue, primaryFocus = tvContentFocus)
                        AppTab.SEARCH -> SearchTabScreen(isTv, st, vm, onPlayQueue, primaryFocus = tvContentFocus)
                        AppTab.EXPLORE -> ExploreTabScreen(isTv, st, vm, primaryFocus = tvContentFocus)
                        AppTab.PROFILE -> ProfileTabScreen(isTv, st, vm, primaryFocus = tvContentFocus)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    st: MainUiState,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val avatarPath = st.userProfile.photoFileId?.let { st.thumbsByFileId[it] }
    val tabs = remember { listOf(AppTab.HOME, AppTab.EXPLORE, AppTab.PROFILE) }
    val selectedIndex = tabs.indexOf(st.activeTab).coerceAtLeast(0)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var innerWidthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragHoverIndex by remember { mutableIntStateOf(selectedIndex) }
    val pillX = remember { Animatable(0f) }

    val slotWidthPx = if (innerWidthPx > 0f) innerWidthPx / tabs.size else 0f
    LaunchedEffect(selectedIndex, slotWidthPx) {
        if (!isDragging && slotWidthPx > 0f) {
            pillX.animateTo(
                targetValue = selectedIndex * slotWidthPx,
                animationSpec = spring(stiffness = 780f, dampingRatio = 0.84f),
            )
        }
    }
    val pillScale by animateFloatAsState(
        targetValue = if (isDragging) 1.06f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.75f),
        label = "tabPillScale",
    )

    Box(
        modifier = modifier
            .width(222.dp)
            .height(54.dp)
            .glassFloatingBar(RoundedCornerShape(28.dp))
            .padding(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged {
                    val w = it.width.toFloat()
                    if (w > 0f && innerWidthPx == 0f) {
                        scope.launch { pillX.snapTo(currentSelectedIndex * (w / tabs.size)) }
                    }
                    innerWidthPx = w
                }
                .pointerInput(tabs.size) {
                    detectTapGestures { offset ->
                        val sw = if (innerWidthPx > 0f) innerWidthPx / tabs.size else return@detectTapGestures
                        val idx = (offset.x / sw).toInt().coerceIn(0, tabs.lastIndex)
                        if (idx != currentSelectedIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        currentOnSelect(tabs[idx])
                    }
                }
                .pointerInput(tabs.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val sw = if (innerWidthPx > 0f) innerWidthPx / tabs.size else return@detectHorizontalDragGestures
                            val maxX = (innerWidthPx - sw).coerceAtLeast(0f)
                            isDragging = true
                            scope.launch { pillX.snapTo((offset.x - sw / 2f).coerceIn(0f, maxX)) }
                            val idx = (offset.x / sw).toInt().coerceIn(0, tabs.lastIndex)
                            dragHoverIndex = idx
                            if (idx != currentSelectedIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val sw = if (innerWidthPx > 0f) innerWidthPx / tabs.size else return@detectHorizontalDragGestures
                            val maxX = (innerWidthPx - sw).coerceAtLeast(0f)
                            scope.launch { pillX.snapTo((change.position.x - sw / 2f).coerceIn(0f, maxX)) }
                            val idx = (change.position.x / sw).toInt().coerceIn(0, tabs.lastIndex)
                            if (idx != dragHoverIndex) {
                                dragHoverIndex = idx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            val sw = if (innerWidthPx > 0f) innerWidthPx / tabs.size else 0f
                            val targetIdx = dragHoverIndex.coerceIn(0, tabs.lastIndex)
                            isDragging = false
                            if (sw > 0f) {
                                scope.launch {
                                    pillX.animateTo(
                                        targetValue = targetIdx * sw,
                                        animationSpec = spring(stiffness = 780f, dampingRatio = 0.84f),
                                    )
                                }
                            }
                            if (targetIdx != currentSelectedIndex) {
                                currentOnSelect(tabs[targetIdx])
                            }
                        },
                        onDragCancel = {
                            val sw = if (innerWidthPx > 0f) innerWidthPx / tabs.size else 0f
                            isDragging = false
                            if (sw > 0f) {
                                scope.launch {
                                    pillX.animateTo(
                                        targetValue = currentSelectedIndex * sw,
                                        animationSpec = spring(stiffness = 780f, dampingRatio = 0.84f),
                                    )
                                }
                            }
                        },
                    )
                },
        ) {
            // GPU-accelerated frosted-glass pill (1:1 finger tracking, settles smoothly without snap-back)
            if (slotWidthPx > 0f) {
                Box(
                    modifier = Modifier
                        .width(with(density) { slotWidthPx.toDp() })
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = pillX.value
                            scaleX = pillScale
                            scaleY = pillScale
                        }
                        .glassSurface(
                            shape = RoundedCornerShape(23.dp),
                            tint = if (isDragging) Color(0x47FFFFFF) else Color(0x2EFFFFFF),
                            borderWidth = if (isDragging) 1.1.dp else 0.75.dp,
                        ),
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val active = if (isDragging) idx == dragHoverIndex else idx == selectedIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (tab == AppTab.PROFILE && avatarPath != null) {
                            AsyncImage(
                                model = File(avatarPath),
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .then(if (active) Modifier.border(1.25.dp, Color.White, CircleShape) else Modifier),
                            )
                        } else {
                            Icon(
                                imageVector = when (tab) {
                                    AppTab.HOME -> Icons.Rounded.Home
                                    AppTab.SEARCH -> Icons.Rounded.Search
                                    AppTab.EXPLORE -> Icons.Rounded.Explore
                                    AppTab.PROFILE -> Icons.Rounded.Person
                                },
                                contentDescription = tab.label,
                                tint = if (active) Color.White else Color(0xB3CBD5E1),
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Text(
                            text = tab.label,
                            color = if (active) Color.White else Color(0xA6CBD5E1),
                            fontSize = 9.5.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvLeftRail(
    st: MainUiState,
    onSelect: (AppTab) -> Unit,
    tabFocusRequesters: Map<AppTab, FocusRequester> = emptyMap(),
    onRailFocusChanged: (Boolean) -> Unit = {},
    onMoveRight: () -> Unit = {},
) {
    val railInitialFocus = remember { FocusRequester() }
    var railExpanded by remember { mutableStateOf(false) }

    // Always land on the active tab when entering the rail via D-pad Left from any row
    LaunchedEffect(railExpanded) {
        if (railExpanded) {
            tabFocusRequesters[st.activeTab]?.let { req ->
                runCatching { req.requestFocus() }
            }
        }
    }

    val railWidth by animateDpAsState(
        targetValue = if (railExpanded) 216.dp else 72.dp,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "tvRailWidth",
    )
    val scrimWidth by animateDpAsState(
        targetValue = if (railExpanded) 310.dp else 96.dp,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "tvRailScrimWidth",
    )

    val brandGradient = remember {
        Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED)))
    }

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(scrimWidth)
            .zIndex(10f)
            .background(
                Brush.horizontalGradient(
                    0.0f to Color(if (railExpanded) 0xF707090F else 0xD907090F),
                    0.58f to Color(if (railExpanded) 0xDE0A0D14 else 0x590A0D14),
                    1.0f to Color.Transparent,
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(railWidth)
                .onFocusChanged {
                    railExpanded = it.hasFocus
                    onRailFocusChanged(it.hasFocus)
                }
                .padding(top = 24.dp, bottom = 24.dp, start = 12.dp, end = 12.dp),
            horizontalAlignment = if (railExpanded) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            // Top Brand / Profile Mark
            val tvAvatarPath = st.userProfile.photoFileId?.let { st.thumbsByFileId[it] }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (railExpanded) 6.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (railExpanded) Arrangement.spacedBy(12.dp) else Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(brandGradient)
                        .border(1.2.dp, Color(0x44FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (tvAvatarPath != null) {
                        AsyncImage(
                            model = File(tvAvatarPath),
                            contentDescription = st.userProfile.displayName.ifBlank { "Profile" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text("AS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
                if (railExpanded) {
                    Column {
                        Text(
                            "Aether Stream",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                        Text(
                            st.userProfile.displayName.ifBlank { "TV Cinema" },
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            val tvTabs = remember { listOf(AppTab.SEARCH, AppTab.HOME, AppTab.EXPLORE, AppTab.PROFILE) }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = if (railExpanded) Alignment.Start else Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                tvTabs.forEach { tab ->
                    val sel = tab == st.activeTab
                    val tabReq = tabFocusRequesters[tab]
                    var itemFocused by remember { mutableStateOf(false) }

                    val itemBg by animateColorAsState(
                        when {
                            itemFocused -> Color.White
                            sel && railExpanded -> Color(0x24FFFFFF)
                            else -> Color.Transparent
                        },
                        tween(130),
                        label = "railBg_${tab.name}",
                    )
                    val itemFg by animateColorAsState(
                        when {
                            itemFocused -> Color(0xFF0A0D14)
                            sel -> Color.White
                            else -> Color(0xFF8B95A8)
                        },
                        tween(130),
                        label = "railFg_${tab.name}",
                    )
                    val itemScale by animateFloatAsState(
                        if (itemFocused) 1.04f else 1f,
                        tween(130, easing = FastOutSlowInEasing),
                        label = "railScale_${tab.name}",
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .background(itemBg)
                            .onFocusChanged { itemFocused = it.isFocused }
                            .onPreviewKeyEvent { ev ->
                                if (ev.type == KeyEventType.KeyDown && ev.key == Key.DirectionRight) {
                                    onMoveRight()
                                    true
                                } else {
                                    false
                                }
                            }
                            .then(
                                when {
                                    tabReq != null -> Modifier.focusRequester(tabReq)
                                    sel -> Modifier.focusRequester(railInitialFocus)
                                    else -> Modifier
                                },
                            )
                            .clickable {
                                if (sel) onMoveRight() else onSelect(tab)
                            }
                            .padding(horizontal = if (railExpanded) 12.dp else 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (railExpanded) Arrangement.spacedBy(14.dp) else Arrangement.Center,
                    ) {
                        if (!railExpanded && sel && !itemFocused) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(brandGradient),
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Icon(
                            when (tab) {
                                AppTab.HOME -> Icons.Rounded.Home
                                AppTab.SEARCH -> Icons.Rounded.Search
                                AppTab.EXPLORE -> Icons.Rounded.Explore
                                AppTab.PROFILE -> Icons.Rounded.Person
                            },
                            contentDescription = tab.label,
                            tint = itemFg,
                            modifier = Modifier.size(22.dp),
                        )
                        if (railExpanded) {
                            Text(
                                text = if (tab == AppTab.PROFILE) "My Space" else tab.label,
                                color = itemFg,
                                fontSize = 14.sp,
                                fontWeight = if (itemFocused || sel) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeScreen(
    isTv: Boolean,
    st: MainUiState,
    vm: AetherViewModel,
    onPlayQueue: (List<MediaItem>, Int) -> Unit,
    primaryFocus: FocusRequester? = null,
) {
    val heroPrimaryFocus = remember(primaryFocus) { primaryFocus ?: FocusRequester() }
    val myChannels = remember(st.channels, st.pinnedChannelIds, st.hiddenChannelIds) {
        st.channels.filter { it.chatId in st.pinnedChannelIds && it.chatId !in st.hiddenChannelIds }
    }
    val visibleRecent = remember(st.recentMedia, st.hiddenChannelIds) {
        st.recentMedia.filter { it.chatId !in st.hiddenChannelIds }
    }
    val visibleFolders = remember(st.folders, st.hiddenFolderIds) {
        st.folders.filter { it.id !in st.hiddenFolderIds }
    }
    val continueEntries = remember(st.watchProgress, st.recentMedia, st.openChannelMedia, st.searchResults, st.hiddenChannelIds) {
        val knownByKey = (st.recentMedia + st.openChannelMedia + st.searchResults).associateBy { it.key }
        st.watchProgress
            .filter { it.chatId !in st.hiddenChannelIds && it.durationSec > 10.0 && it.positionSec > 5.0 }
            .map { wp ->
                val resolved = knownByKey[wp.key] ?: MediaItem(
                    chatId = wp.chatId,
                    channelTitle = wp.channelTitle,
                    messageId = wp.messageId,
                    fileId = wp.fileId,
                    thumbFileId = wp.thumbFileId,
                    rawFileName = wp.rawFileName.ifBlank { "${wp.title}.mkv" },
                    caption = "",
                    durationSec = wp.durationSec.toInt(),
                    sizeBytes = 0L,
                    dateEpochSec = (wp.updatedAtMs / 1000L).toInt(),
                    kind = MediaKind.VIDEO,
                    meta = com.aetherstream.app.data.ParsedMeta(displayTitle = wp.title),
                )
                wp to resolved
            }
    }
    val continueQueue = remember(continueEntries) { continueEntries.map { it.second } }
    var lastOpenedHomeTarget by remember { mutableStateOf<String?>(null) }
    val restoreHomeFocus = remember { FocusRequester() }
    var prevOverlay by remember { mutableStateOf(st.overlay) }
    var prevHomePin by remember { mutableStateOf(st.pendingPinTarget) }
    LaunchedEffect(st.overlay, st.pendingPinTarget) {
        val returnedToRoot = prevOverlay != OverlayScreen.None && st.overlay == OverlayScreen.None
        val returnedFromPin = prevHomePin != null && st.pendingPinTarget == null && st.overlay == OverlayScreen.None
        prevOverlay = st.overlay
        prevHomePin = st.pendingPinTarget
        if (isTv && (returnedToRoot || returnedFromPin) && lastOpenedHomeTarget != null) {
            androidx.compose.runtime.withFrameNanos { }
            delay(60)
            runCatching { restoreHomeFocus.requestFocus() }
            delay(140)
            runCatching { restoreHomeFocus.requestFocus() }
        }
    }

    var actionMenuTarget by remember { mutableStateOf<Pair<List<MediaItem>, Int>?>(null) }
    val recentSuppressUntil = remember { longArrayOf(0L) }
    actionMenuTarget?.let { (q, idx) ->
        q.getOrNull(idx)?.let { mItem ->
            MediaActionDialog(
                item = mItem,
                onPlay = {
                    actionMenuTarget = null
                    onPlayQueue(q, idx)
                },
                onOpenDownloads = {
                    actionMenuTarget = null
                    vm.openOverlay(OverlayScreen.Downloads)
                },
                onDismiss = { actionMenuTarget = null },
            )
        }
    }

    val tvStartPad = 88.dp
    val tvEndPad = 36.dp
    val jioGradient = remember { Brush.horizontalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED))) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (isTv) Modifier.background(Color(0xFF060913)) else Modifier)
            .verticalScroll(rememberScrollState())
            .padding(vertical = if (isTv) 0.dp else 10.dp),
        verticalArrangement = Arrangement.spacedBy(if (isTv) 20.dp else 22.dp),
    ) {
        var showCastSheet by remember { mutableStateOf(false) }
        var castDevices by remember { mutableStateOf<List<com.aetherstream.app.cast.CastDevice>>(emptyList()) }
        var castScanning by remember { mutableStateOf(false) }
        var castStatus by remember { mutableStateOf<String?>(null) }
        val castScope = rememberCoroutineScope()

        if (isTv) {
            // Full-bleed JioHotstar TV Spotlight Hero
            val featuredContinue = continueEntries.firstOrNull()
            val featuredItem = featuredContinue?.second ?: visibleRecent.firstOrNull()
            LaunchedEffect(isTv, featuredItem != null, st.overlay, st.pendingPinTarget) {
                if (isTv && featuredItem != null && st.overlay == OverlayScreen.None && st.pendingPinTarget == null && lastOpenedHomeTarget == null) {
                    androidx.compose.runtime.withFrameNanos { }
                    delay(80)
                    runCatching { heroPrimaryFocus.requestFocus() }
                }
            }
            if (featuredItem != null) {
                LaunchedEffect(featuredItem.key, featuredItem.thumbFileId) { vm.ensureMediaCover(featuredItem) }
                val featThumb = featuredItem.thumbFileId?.let { st.thumbsByFileId[it] }
                val featTmdb = if (st.showTmdbMediaThumb(featuredItem.chatId)) st.mediaCoversByKey[featuredItem.key] else null

                val tvCanvas = Color(0xFF060913)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(tvCanvas),
                ) {
                    // Right-anchored 16:9 artwork (TopCenter keeps faces/heads uncropped)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxWidth(0.72f)
                            .fillMaxHeight(),
                    ) {
                        when {
                            featTmdb != null -> AsyncImage(
                                model = featTmdb,
                                contentDescription = featuredItem.meta.displayTitle,
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier.fillMaxSize(),
                            )
                            featThumb != null -> AsyncImage(
                                model = File(featThumb),
                                contentDescription = featuredItem.meta.displayTitle,
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier.fillMaxSize(),
                            )
                            else -> VideoGlowPlaceholder(Modifier.fillMaxSize())
                        }
                        // Seamless left feathering into the dark info panel
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0.0f to tvCanvas,
                                        0.16f to tvCanvas.copy(alpha = 0.88f),
                                        0.42f to tvCanvas.copy(alpha = 0.34f),
                                        0.70f to Color.Transparent,
                                        1.0f to tvCanvas.copy(alpha = 0.14f),
                                    ),
                                ),
                        )
                    }

                    // Seamless top vignette + bottom dissolve into the rows below (zero hard seam)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to tvCanvas.copy(alpha = 0.25f),
                                    0.18f to Color.Transparent,
                                    0.58f to tvCanvas.copy(alpha = 0.22f),
                                    0.82f to tvCanvas.copy(alpha = 0.82f),
                                    0.95f to tvCanvas.copy(alpha = 0.98f),
                                    1.0f to tvCanvas,
                                ),
                            ),
                    )

                    // Left Spotlight metadata & CTAs
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = tvStartPad, end = tvEndPad, top = 16.dp, bottom = 20.dp)
                            .widthIn(max = 460.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x33FFFFFF))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = if (featuredContinue != null) "CONTINUE WATCHING" else "FEATURED",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                )
                            }
                            if (featuredItem.channelTitle.isNotBlank()) {
                                Text(
                                    text = featuredItem.channelTitle,
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        val cleanHeroTitle = remember(featuredItem.meta.displayTitle) {
                            val raw = featuredItem.meta.displayTitle
                            val cut = Regex("""(?i)\b(2160p|1080p|720p|480p|4k|uhd|web[-.\s]?dl|webrip|bluray|brrip|hdrip|amzn|nf|ddp\d|x26[45]|h\.?26[45]|hevc|avc|hindi[-.\s]?tamil|dual\s+audio)\b""")
                                .find(raw)?.range?.first
                            val base = if (cut != null && cut >= 3) raw.substring(0, cut) else raw
                            base.replace(Regex("""[._]+"""), " ").trim(' ', '-', '|', '[', '(', ':').ifBlank { raw }
                        }
                        Text(
                            text = cleanHeroTitle,
                            color = Color.White,
                            fontSize = 30.sp,
                            lineHeight = 35.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        if (featuredContinue != null) {
                            val wp = featuredContinue.first
                            val frac = (wp.positionSec / wp.durationSec.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                            val remSec = (wp.durationSec - wp.positionSec).toInt().coerceAtLeast(0)
                            val remLabel = when {
                                remSec >= 3600 -> "${remSec / 3600}h ${(remSec % 3600) / 60}m remaining"
                                remSec >= 60 -> "${remSec / 60}m remaining"
                                else -> "${remSec}s remaining"
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0x44FFFFFF)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(jioGradient),
                                    )
                                }
                                Text(remLabel, color = Color(0xFFB8C4D8), fontSize = 12.sp)
                            }
                        }

                        Spacer(Modifier.height(2.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            var ctaFocused by remember { mutableStateOf(false) }
                            val ctaScale by animateFloatAsState(if (ctaFocused) 1.06f else 1f, tween(130), label = "homeCtaS")
                            Row(
                                modifier = Modifier
                                    .graphicsLayer { scaleX = ctaScale; scaleY = ctaScale }
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (ctaFocused) Brush.horizontalGradient(listOf(Color.White, Color.White)) else jioGradient)
                                    .border(
                                        width = if (ctaFocused) 2.dp else 0.dp,
                                        color = if (ctaFocused) Color.White else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .focusRequester(heroPrimaryFocus)
                                    .onFocusChanged { ctaFocused = it.isFocused }
                                    .clickable {
                                        if (featuredContinue != null) {
                                            onPlayQueue(listOf(featuredContinue.second), 0)
                                        } else {
                                            onPlayQueue(visibleRecent, 0)
                                        }
                                    }
                                    .padding(horizontal = 22.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val fg = if (ctaFocused) Color(0xFF0A0D14) else Color.White
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
                                Text(
                                    text = if (featuredContinue != null) "Resume" else "Watch Now",
                                    color = fg,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            var expFocused by remember { mutableStateOf(false) }
                            val expScale by animateFloatAsState(if (expFocused) 1.05f else 1f, tween(130), label = "homeExpS")
                            Row(
                                modifier = Modifier
                                    .graphicsLayer { scaleX = expScale; scaleY = expScale }
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (expFocused) Color.White else Color(0x28FFFFFF))
                                    .border(1.dp, if (expFocused) Color.White else Color(0x38FFFFFF), RoundedCornerShape(10.dp))
                                    .onFocusChanged { expFocused = it.isFocused }
                                    .clickable { vm.selectTab(AppTab.EXPLORE) }
                                    .padding(horizontal = 18.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val fg = if (expFocused) Color(0xFF0A0D14) else Color.White
                                Icon(Icons.Rounded.Explore, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                                Text("Explore", color = fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = tvStartPad, end = tvEndPad, top = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Aether Stream", color = Palette.Text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Aether Stream", color = Palette.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.selectTab(AppTab.SEARCH) }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Palette.Text)
                    }
                    IconButton(
                        onClick = {
                            showCastSheet = true
                            castScanning = true
                            castStatus = "Scanning Wi-Fi TVs..."
                            castScope.launch {
                                castDevices = com.aetherstream.app.cast.PhoneCastManager.discover()
                                castScanning = false
                                castStatus = if (castDevices.isEmpty()) "No DLNA/UPnP TVs found" else "Select a TV to cast"
                            }
                        },
                    ) {
                        Icon(Icons.Rounded.Cast, contentDescription = "Cast to TV", tint = Palette.Text)
                    }
                }
            }
        }

        if (!isTv && showCastSheet) {
            AlertDialog(
                onDismissRequest = { showCastSheet = false },
                containerColor = Palette.CardElevated,
                title = { Text("Cast to TV", color = Palette.Text) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        castStatus?.let { Text(it, color = Palette.Muted, fontSize = 12.5.sp) }
                        if (castScanning) {
                            Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Palette.PillWhite, modifier = Modifier.size(24.dp))
                            }
                        }
                        castDevices.forEach { dev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Palette.Card)
                                    .clickable {
                                        val targetItem = continueEntries.firstOrNull()?.second ?: visibleRecent.firstOrNull()
                                        if (targetItem == null) {
                                            castStatus = "No playable video available to cast"
                                            return@clickable
                                        }
                                        castStatus = "Casting ${targetItem.meta.displayTitle}..."
                                        castScope.launch {
                                            val lanIp = runCatching {
                                                java.net.NetworkInterface.getNetworkInterfaces().toList()
                                                    .flatMap { it.inetAddresses.toList() }
                                                    .firstOrNull { !it.isLoopbackAddress && it is java.net.Inet4Address }
                                                    ?.hostAddress
                                            }.getOrNull() ?: "127.0.0.1"
                                            val url = "http://$lanIp:8765/stream/${targetItem.chatId}/${targetItem.messageId}"
                                            val res = com.aetherstream.app.cast.PhoneCastManager.playUrl(dev, url, targetItem.meta.displayTitle)
                                            castStatus = if (res.isSuccess) "Playing on ${dev.name}" else "Failed: ${res.exceptionOrNull()?.message}"
                                        }
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(dev.name, color = Palette.Text, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        castScanning = true
                        castStatus = "Rescanning..."
                        castScope.launch {
                            castDevices = com.aetherstream.app.cast.PhoneCastManager.discover()
                            castScanning = false
                            castStatus = if (castDevices.isEmpty()) "No DLNA/UPnP TVs found" else "Select a TV to cast"
                        }
                    }) { Text("Rescan", color = Palette.PillWhite) }
                },
                dismissButton = {
                    TextButton(onClick = { showCastSheet = false }) { Text("Close", color = Palette.Muted) }
                },
            )
        }

        val rowHeaderPad = if (isTv) PaddingValues(start = tvStartPad, end = tvEndPad) else PaddingValues(horizontal = 18.dp)
        val rowContentPad = if (isTv) PaddingValues(start = tvStartPad, end = tvEndPad, top = 8.dp, bottom = 10.dp) else PaddingValues(horizontal = 18.dp)

        // 0. Continue Watching carousel
        if (continueEntries.isNotEmpty()) {
            var editingContinue by remember { mutableStateOf(false) }
            var selectedContinueKeys by remember { mutableStateOf(setOf<String>()) }
            val cwSuppressUntil = remember { longArrayOf(0L) }
            val cwCtx = LocalContext.current

            androidx.activity.compose.BackHandler(enabled = editingContinue) {
                selectedContinueKeys = emptySet()
                editingContinue = false
            }

            Column(verticalArrangement = Arrangement.spacedBy(if (isTv) 4.dp else 10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(rowHeaderPad),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Continue Watching",
                        color = Palette.Text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (editingContinue && selectedContinueKeys.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .then(if (isTv) Modifier.tvFocusRing(CircleShape, 1.06f) else Modifier)
                                    .clip(CircleShape)
                                    .background(Palette.CardElevated)
                                    .clickable {
                                        val dm = com.aetherstream.app.AetherApp.instance.downloadManager
                                        val chosen = continueEntries
                                            .filter { it.first.key in selectedContinueKeys }
                                            .map { it.second }
                                        var added = 0
                                        var already = 0
                                        var lastErr: String? = null
                                        for (m in chosen) {
                                            val cur = dm.getRecord(m.key)
                                            if (cur != null && (cur.status == DownloadStatus.COMPLETED || cur.status == DownloadStatus.DOWNLOADING || cur.status == DownloadStatus.QUEUED)) {
                                                already++
                                            } else {
                                                val res = dm.enqueue(m)
                                                if (res.isSuccess) added++ else lastErr = res.exceptionOrNull()?.message
                                            }
                                        }
                                        val msg = when {
                                            lastErr != null && added == 0 -> lastErr
                                            added > 0 -> if (added == 1) "Added to Downloads" else "Added $added items to Downloads"
                                            already > 0 -> "Already in Downloads"
                                            else -> "Unable to start download"
                                        }
                                        Toast.makeText(cwCtx, msg, Toast.LENGTH_SHORT).show()
                                        selectedContinueKeys = emptySet()
                                        editingContinue = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Download,
                                    contentDescription = "Download selected",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(14.dp), 1.04f) else Modifier)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Palette.PillWhite)
                                    .clickable {
                                        vm.markWatchProgressWatched(selectedContinueKeys)
                                        selectedContinueKeys = emptySet()
                                        editingContinue = false
                                    }
                                    .padding(horizontal = 11.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    "Mark watched (${selectedContinueKeys.size})",
                                    color = Palette.PillDarkText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
                LazyRow(
                    contentPadding = rowContentPad,
                    horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 12.dp),
                ) {
                    itemsIndexed(continueEntries, key = { _, pair -> "cw_${pair.first.key}" }) { idx, (wp, item) ->
                        val isSelected = editingContinue && wp.key in selectedContinueKeys
                        val cardW = if (st.mediaCardDesign == com.aetherstream.app.data.CardDesign.WIDE) 220.dp else 160.dp
                        val remSec = (wp.durationSec - wp.positionSec).toInt().coerceAtLeast(0)
                        val remLabel = when {
                            remSec >= 3600 -> "${remSec / 3600}h ${(remSec % 3600) / 60}m left"
                            remSec >= 60 -> "${remSec / 60}m left"
                            else -> "${remSec}s left"
                        }
                        Column(
                            modifier = Modifier
                                .width(cardW)
                                .tvFocusRing(RoundedCornerShape(if (isTv) 18.dp else 16.dp), 1.04f)
                                .onPreviewKeyEvent { ev ->
                                    if (isTv && (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)) {
                                        if (ev.nativeKeyEvent.repeatCount > 0) return@onPreviewKeyEvent true
                                        val now = android.os.SystemClock.uptimeMillis()
                                        if (now < cwSuppressUntil[0]) {
                                            cwSuppressUntil[0] = now + 260L
                                            return@onPreviewKeyEvent true
                                        }
                                    }
                                    false
                                }
                                .combinedClickable(
                                    onClick = {
                                        val now = android.os.SystemClock.uptimeMillis()
                                        if (now < cwSuppressUntil[0]) {
                                            cwSuppressUntil[0] = now + 260L
                                            return@combinedClickable
                                        }
                                        if (editingContinue) {
                                            val next = if (wp.key in selectedContinueKeys) {
                                                selectedContinueKeys - wp.key
                                            } else {
                                                selectedContinueKeys + wp.key
                                            }
                                            selectedContinueKeys = next
                                            if (next.isEmpty()) editingContinue = false
                                        } else {
                                            onPlayQueue(listOf(continueQueue[idx]), 0)
                                        }
                                    },
                                    onLongClick = {
                                        val now = android.os.SystemClock.uptimeMillis()
                                        if (now < cwSuppressUntil[0]) {
                                            cwSuppressUntil[0] = now + 260L
                                            return@combinedClickable
                                        }
                                        cwSuppressUntil[0] = now + 450L
                                        if (!editingContinue) {
                                            editingContinue = true
                                            selectedContinueKeys = setOf(wp.key)
                                        } else {
                                            val next = if (wp.key in selectedContinueKeys) {
                                                selectedContinueKeys - wp.key
                                            } else {
                                                selectedContinueKeys + wp.key
                                            }
                                            selectedContinueKeys = next
                                            if (next.isEmpty()) editingContinue = false
                                        }
                                    },
                                )
                                .padding(if (isTv) 6.dp else 0.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(st.mediaCardDesign.ratio)
                                    .clip(RoundedCornerShape(16.dp))
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, Palette.PillWhite, RoundedCornerShape(16.dp))
                                        else Modifier,
                                    ),
                            ) {
                                if (editingContinue) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .zIndex(5f)
                                            .background(if (isSelected) Color(0x66000000) else Color(0x33000000))
                                            .padding(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Palette.PillWhite else Color(0x88000000))
                                                .border(1.5.dp, Color.White, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = Palette.PillDarkText,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                LaunchedEffect(item.key, item.thumbFileId) { vm.ensureMediaCover(item) }
                                val thumb = item.thumbFileId?.let { st.thumbsByFileId[it] }
                                val tmdbCover = if (st.showTmdbMediaThumb(item.chatId)) st.mediaCoversByKey[item.key] else null
                                when {
                                    tmdbCover != null -> AsyncImage(
                                        model = tmdbCover,
                                        contentDescription = item.meta.displayTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    thumb != null -> AsyncImage(
                                        model = File(thumb),
                                        contentDescription = item.meta.displayTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    else -> VideoGlowPlaceholder(Modifier.fillMaxSize())
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x88060A14)))),
                                )
                                Text(
                                    text = remLabel,
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = 8.dp, bottom = 10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xB3000000))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 8.dp, bottom = 10.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xD9FFFFFF)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Resume",
                                        tint = Color.Black,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                                ThumbnailProgressBar(
                                    positionSec = wp.positionSec,
                                    durationSec = wp.durationSec,
                                    modifier = Modifier.align(Alignment.BottomStart),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    resolveMediaTitle(st, item, includeEpisodeTag = true),
                                    color = Palette.Text,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.channelTitle.isNotBlank()) {
                                    Text(
                                        item.channelTitle,
                                        color = Palette.Muted,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Recently Added carousel
        Column(verticalArrangement = Arrangement.spacedBy(if (isTv) 4.dp else 10.dp)) {
            Text(
                "Recently Added",
                color = Palette.Text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(rowHeaderPad),
            )
            if (st.isLoadingChannels && st.recentMedia.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Palette.PillWhite)
                }
            } else {
                val recentListState = androidx.compose.foundation.lazy.rememberLazyListState()
                var lastRecentHeadKey by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(visibleRecent.firstOrNull()?.key) {
                    val newHead = visibleRecent.firstOrNull()?.key
                    val oldHead = lastRecentHeadKey
                    if (newHead != null && oldHead != null && newHead != oldHead) {
                        val anchorKey = visibleRecent.getOrNull(recentListState.firstVisibleItemIndex)?.key
                        if (anchorKey == oldHead) {
                            recentListState.scrollToItem(0)
                        }
                    }
                    lastRecentHeadKey = newHead
                }
                LazyRow(
                    state = recentListState,
                    contentPadding = rowContentPad,
                    horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 12.dp),
                ) {
                    itemsIndexed(visibleRecent, key = { _, it -> it.key }) { idx, item ->
                        val cardW = if (st.mediaCardDesign == com.aetherstream.app.data.CardDesign.WIDE) 220.dp else 160.dp
                        Column(
                            modifier = Modifier
                                .width(cardW)
                                .tvFocusRing(RoundedCornerShape(if (isTv) 18.dp else 16.dp), 1.04f)
                                .onPreviewKeyEvent { ev ->
                                    if (isTv && (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)) {
                                        if (ev.nativeKeyEvent.repeatCount > 0) return@onPreviewKeyEvent true
                                        val now = android.os.SystemClock.uptimeMillis()
                                        if (now < recentSuppressUntil[0]) {
                                            recentSuppressUntil[0] = now + 350L
                                            return@onPreviewKeyEvent true
                                        }
                                    }
                                    false
                                }
                                .combinedClickable(
                                    onClick = {
                                        val now = android.os.SystemClock.uptimeMillis()
                                        if (now < recentSuppressUntil[0]) {
                                            recentSuppressUntil[0] = now + 350L
                                            return@combinedClickable
                                        }
                                        onPlayQueue(visibleRecent, idx)
                                    },
                                    onLongClick = {
                                        val now = android.os.SystemClock.uptimeMillis()
                                        recentSuppressUntil[0] = now + 700L
                                        actionMenuTarget = visibleRecent to idx
                                    },
                                )
                                .padding(if (isTv) 6.dp else 0.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(st.mediaCardDesign.ratio)
                                    .clip(RoundedCornerShape(16.dp)),
                            ) {
                                LaunchedEffect(item.key, item.thumbFileId) { vm.ensureMediaCover(item) }
                                val thumb = item.thumbFileId?.let { st.thumbsByFileId[it] }
                                val tmdbCover = if (st.showTmdbMediaThumb(item.chatId)) st.mediaCoversByKey[item.key] else null
                                when {
                                    tmdbCover != null -> AsyncImage(
                                        model = tmdbCover,
                                        contentDescription = item.meta.displayTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    thumb != null -> AsyncImage(
                                        model = File(thumb),
                                        contentDescription = item.meta.displayTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    else -> VideoGlowPlaceholder(Modifier.fillMaxSize())
                                }
                                st.watchProgress.firstOrNull { it.key == item.key }?.let { wp ->
                                    ThumbnailProgressBar(
                                        positionSec = wp.positionSec,
                                        durationSec = wp.durationSec,
                                        modifier = Modifier.align(Alignment.BottomStart),
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    resolveMediaTitle(st, item, includeEpisodeTag = true),
                                    color = Palette.Text,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (item.channelTitle.isNotBlank()) {
                                    Text(
                                        item.channelTitle,
                                        color = Palette.Muted,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. My Channels carousel
        Column(verticalArrangement = Arrangement.spacedBy(if (isTv) 4.dp else 10.dp)) {
            Text(
                "My Channels",
                color = Palette.Text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(rowHeaderPad),
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth().focusGroup(),
                contentPadding = rowContentPad,
                horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 12.dp),
            ) {
                items(myChannels, key = { it.chatId }) { ch ->
                    Column(
                        modifier = Modifier
                            .width(156.dp)
                            .then(if (isTv && lastOpenedHomeTarget == "ch:${ch.chatId}") Modifier.focusRequester(restoreHomeFocus) else Modifier)
                            .tvFocusRing(RoundedCornerShape(if (isTv) 18.dp else 16.dp), 1.04f)
                            .clickable {
                                lastOpenedHomeTarget = "ch:${ch.chatId}"
                                vm.openOverlay(OverlayScreen.ChannelDetail(ch))
                            }
                            .padding(if (isTv) 6.dp else 0.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(st.channelCardDesign.ratio)
                                .clip(RoundedCornerShape(16.dp)),
                        ) {
                            LaunchedEffect(ch.chatId, ch.photoFileId) { vm.ensureChannelCover(ch) }
                            val photo = ch.photoFileId?.let { st.thumbsByFileId[it] }
                            val tmdbCover = if (photo == null && st.showTmdbChannelCover(ch.chatId)) st.channelCoversByChatId[ch.chatId]?.urlFor(st.channelCardDesign) else null
                            when {
                                photo != null -> AsyncImage(
                                    model = File(photo),
                                    contentDescription = ch.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                tmdbCover != null -> AsyncImage(
                                    model = tmdbCover,
                                    contentDescription = ch.title,
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                else -> ChannelGlowPlaceholder(Modifier.fillMaxSize())
                            }
                        }
                        Text(ch.title, color = Palette.Text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (st.showSeeAllCards) {
                    item {
                        Column(
                            modifier = Modifier
                                .width(156.dp)
                                .then(if (isTv && lastOpenedHomeTarget == "my_channels_all") Modifier.focusRequester(restoreHomeFocus) else Modifier)
                                .tvFocusRing(RoundedCornerShape(if (isTv) 18.dp else 16.dp), 1.04f)
                                .clickable {
                                    lastOpenedHomeTarget = "my_channels_all"
                                    vm.openOverlay(OverlayScreen.MyChannelsPicker)
                                }
                                .padding(if (isTv) 6.dp else 0.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(st.channelCardDesign.ratio)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Palette.Card),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Palette.CardElevated),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "See all", tint = Palette.Text)
                                }
                            }
                            Text("See all", color = Palette.Text, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // 3. Library carousel
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            var showReorderLibrary by remember { mutableStateOf(false) }
            val dlRecords by com.aetherstream.app.AetherApp.instance.downloadManager.records.collectAsState()
            val activeDl = dlRecords.count { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED }
            val doneDl = dlRecords.count { it.status == DownloadStatus.COMPLETED }
            val dlSub = when {
                activeDl > 0 -> "$activeDl downloading"
                doneDl > 0 -> "$doneDl offline"
                else -> "Offline videos"
            }
            val orderedLibrary = remember(visibleFolders, st.folderChatIds, st.libraryOrder, dlSub) {
                buildOrderedLibraryEntries(visibleFolders, st.folderChatIds, st.libraryOrder, dlSub)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(rowHeaderPad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Library", color = Palette.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "See all",
                    color = Palette.Muted,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .then(if (isTv && lastOpenedHomeTarget == "lib_all") Modifier.focusRequester(restoreHomeFocus) else Modifier)
                        .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(10.dp), 1.04f) else Modifier)
                        .clickable {
                            lastOpenedHomeTarget = "lib_all"
                            vm.openOverlay(OverlayScreen.LibraryGrid)
                        }
                        .padding(horizontal = if (isTv) 8.dp else 0.dp, vertical = if (isTv) 4.dp else 0.dp),
                )
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth().focusGroup(),
                contentPadding = rowContentPad,
                horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 12.dp),
            ) {
                items(orderedLibrary, key = { it.id }) { entry ->
                    LibraryTile(
                        title = entry.title,
                        icon = entry.icon,
                        tint = entry.tint,
                        subtitle = entry.subtitle,
                        focusRequester = if (isTv && lastOpenedHomeTarget == entry.focusKey) restoreHomeFocus else null,
                        onLongClick = { showReorderLibrary = true },
                    ) {
                        lastOpenedHomeTarget = entry.focusKey
                        when {
                            entry.id == "saved" -> vm.openSavedMessages()
                            entry.id == "downloads" -> vm.openOverlay(OverlayScreen.Downloads)
                            entry.folder != null -> vm.openOverlay(OverlayScreen.FolderChannels(entry.folder))
                        }
                    }
                }
            }
            if (showReorderLibrary) {
                ReorderLibraryDialog(
                    entries = orderedLibrary,
                    onMove = { from, to ->
                        val ids = orderedLibrary.map { it.id }.toMutableList()
                        val moved = ids.removeAt(from)
                        ids.add(to, moved)
                        vm.setLibraryOrder(ids)
                    },
                    onReset = { vm.resetLibraryOrder() },
                    onDismiss = { showReorderLibrary = false },
                )
            }
        }
        Spacer(Modifier.height(if (isTv) 48.dp else 104.dp))
    }
}

private fun extractMediaPartLabel(baseTitle: String, tag: String?, item: MediaItem): String? {
    val cleanTag = tag?.trim()?.takeIf { it.isNotBlank() }
    val isEpisode = cleanTag != null && Regex("""^S\d+E\d+$""", RegexOption.IGNORE_CASE).matches(cleanTag)
    if (isEpisode) return null
    val combined = "${item.meta.displayTitle} ${item.rawFileName}"
    val num = Regex("""(?i)\b(?:part|pt)[\s._-]*0*(\d{1,3})\b""").find(combined)?.groupValues?.get(1) ?: return null
    if (Regex("""(?i)\b(?:part|pt)[\s._-]*0*$num\b""").containsMatchIn(baseTitle)) return null
    return "Part $num"
}

private fun formatMediaLine1(baseTitle: String, tag: String?, item: MediaItem): String {
    val part = extractMediaPartLabel(baseTitle, tag, item)
    return if (part != null) "$baseTitle \u00B7 $part" else baseTitle
}

private val musicChannelUiRegex = Regex("""(?i)\b(music|songs?|mv|audio|beats|lyrical|jukebox|ost)\b""")
private val musicTitleUiRegex = Regex("""(?i)\b(video\s+song|official\s+(?:music\s+)?video|full\s+(?:video|song)|lyrical(?:\s+video)?|audio\s+song|music\s+video|\d+k\s+video|jukebox)\b""")
private val musicLabelNoiseRegex = Regex("""(?i)^(sun\s*pictures|t[\s-]?series|sony\s*music(?:\s*(?:india|south))?|zee\s*music(?:\s*company)?|saregama(?:\s*music)?|yrf|yash\s*raj\s*films|tips(?:\s*official)?|dharma\s*productions|red\s*chillies|think\s*music(?:\s*india)?|aditya\s*music|lahari\s*music|junglee\s*music|speed\s*records|desi\s*music\s*factory|vevo|official\s*(?:video|music\s*video|audio)|full\s*(?:video|song)|lyrical\s*video|4k\s*video|8k\s*video|hd\s*video)$""")

private fun cleanSongSegment(raw: String): String {
    var s = raw
        .replace(Regex("""(?i)\.(mp4|mkv|webm|mov|avi)$"""), "")
        .replace(Regex("""(?i)[\(\[]\s*(?:official\s*(?:music\s*)?video|video\s*song|full\s*(?:video|song)|lyrical(?:\s*video)?|audio|hd|4k|8k|uhd|1080p|720p)[^\)\]]*[\)\]]"""), "")
        .replace(Regex("""(?i)(?:\s*[-–—:]\s*|\s+)(?:official\s*(?:music\s*)?video|full\s*video\s*song|video\s*song|full\s*video|lyrical\s*video|lyrical|music\s*video|audio\s*song|\d+k\s*(?:ultra\s*hd\s*)?video|4k\s*uhd|1080p|2160p).*$"""), "")
        .replace(Regex("""\s+"""), " ")
        .trim(' ', '-', '–', '—', ':', '|', '.', ',')
    return s
}

private fun parseMusicVideoMeta(item: MediaItem, channelTitle: String = ""): Pair<String, String>? {
    val raw = item.meta.displayTitle.trim()
    if (raw.isBlank()) return null
    val looksMusic = musicChannelUiRegex.containsMatchIn(channelTitle) || musicTitleUiRegex.containsMatchIn(raw)
    if (!looksMusic) return null

    if (raw.contains('|')) {
        val parts = raw.split('|').map { it.trim() }.filter { it.isNotBlank() }
        if (parts.isNotEmpty()) {
            val song = cleanSongSegment(parts.first()).ifBlank { parts.first() }
            val meta = parts.drop(1)
                .map { it.trim(' ', '-', '–', '—', '.', ',') }
                .filter { seg ->
                    seg.isNotBlank() &&
                        !musicLabelNoiseRegex.matches(seg) &&
                        !Regex("""(?i)^(official|video\s*song|full\s*video|\d+k\s*video)$""").matches(seg)
                }
                .distinct()
                .joinToString(" \u00B7 ")
            return song to meta
        }
    }

    val dashParts = Regex("""\s+[-–—]\s+""").split(raw, 2)
    if (dashParts.size == 2) {
        val left = cleanSongSegment(dashParts[0])
        val right = cleanSongSegment(dashParts[1])
        if (left.isNotBlank() && right.isNotBlank()) {
            return left to right
        }
    }

    val cleaned = cleanSongSegment(raw)
    return if (cleaned.isNotBlank() && cleaned != raw) cleaned to "" else null
}

private fun resolveMediaTitle(st: MainUiState, item: MediaItem, includeEpisodeTag: Boolean = false): String {
    if (!st.showTmdbEpisodeTitle(item.chatId)) return item.meta.displayTitle
    val raw = st.episodeTitlesByKey[item.key]
    if (raw != null) {
        val tag = raw.substringBefore('\t').takeIf { it.isNotBlank() }
        val title = raw.substringAfter('\t', "").trim()
        if (title.isNotBlank()) {
            val base = formatMediaLine1(title, tag, item)
            if (!includeEpisodeTag) return base
            val sxeRegex = Regex("""(?i)\bS(\d{1,2})\s*[._-]?\s*E(\d{1,3})\b""")
            val sxeMatch = tag?.let { sxeRegex.find(it) }
                ?: sxeRegex.find(item.rawFileName)
                ?: sxeRegex.find(item.meta.displayTitle)
                ?: sxeRegex.find(item.caption)
            val epTag = sxeMatch?.let { m ->
                "S${m.groupValues[1].padStart(2, '0')}E${m.groupValues[2].padStart(2, '0')}"
            }
            return if (epTag != null && !base.startsWith(epTag, ignoreCase = true)) "$epTag \u00B7 $base" else base
        }
    }
    val chTitle = st.channels.firstOrNull { it.chatId == item.chatId }?.title.orEmpty()
    return parseMusicVideoMeta(item, chTitle)?.first ?: item.meta.displayTitle
}

private fun formatMediaMetaSubtitle(tag: String?, item: MediaItem, channelTitle: String = ""): String {
    val itemText = "${item.meta.displayTitle} ${item.rawFileName} ${item.caption}"
    val cleanTag = tag?.trim()?.takeIf { it.isNotBlank() }

    fun findRes(text: String): String? {
        val m = Regex("""(?i)\b(2160p|4k|uhd|1080p|720p|480p|360p)\b""").find(text)?.groupValues?.get(1)
        return when (m?.lowercase()) {
            "2160p", "4k", "uhd" -> "4K"
            null -> null
            else -> m.lowercase()
        }
    }

    fun findSource(text: String): String? = when {
        Regex("""(?i)\bremux\b""").containsMatchIn(text) -> "REMUX"
        Regex("""(?i)\bweb[\s._-]?dl\b""").containsMatchIn(text) -> "WEB-DL"
        Regex("""(?i)\bweb[\s._-]?rip\b""").containsMatchIn(text) -> "WEBRip"
        Regex("""(?i)\b(blu[\s._-]?ray|bdrip|brrip)\b""").containsMatchIn(text) -> "BluRay"
        Regex("""(?i)\bhdrip\b""").containsMatchIn(text) -> "HDRip"
        Regex("""(?i)\bdvdrip\b""").containsMatchIn(text) -> "DVDRip"
        Regex("""(?i)\bhdtv\b""").containsMatchIn(text) -> "HDTV"
        Regex("""(?i)\b(?:v\d+[\s._-]?)?(telesync|hd[\s._-]?ts)\b""").containsMatchIn(text) -> "Telesync"
        Regex("""(?i)\b(hd[\s._-]?tc|telecine)\b""").containsMatchIn(text) -> "HDTC"
        Regex("""(?i)\b(hdcam|camrip)\b""").containsMatchIn(text) -> "HDCAM"
        Regex("""(?i)\bpre[\s._-]?dvd\b""").containsMatchIn(text) -> "PreDVD"
        Regex("""(?i)\bs[\s._-]?print\b""").containsMatchIn(text) -> "S-Print"
        else -> null
    }

    val resLabel = findRes(itemText) ?: findRes(channelTitle)
    val sourceLabel = findSource(itemText) ?: findSource(channelTitle)

    val sizeLabel = when {
        item.sizeBytes >= 1_073_741_824L -> "%.1f GB".format(item.sizeBytes / 1_073_741_824.0)
        item.sizeBytes >= 1_048_576L -> "%d MB".format(item.sizeBytes / 1_048_576L)
        else -> null
    }

    return listOfNotNull(cleanTag, resLabel, sourceLabel, sizeLabel).joinToString(" \u00B7 ")
}

private data class LibraryEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val focusKey: String,
    val folder: TelegramFolder? = null,
)

private fun buildOrderedLibraryEntries(
    folders: List<TelegramFolder>,
    folderChatIds: Map<Int, List<Long>>,
    savedOrder: List<String>,
    downloadsSubtitle: String,
): List<LibraryEntry> {
    val folderTints = listOf(
        Palette.Purple,
        Color(0xFF10B981),
        Color(0xFFF59E0B),
        Color(0xFFEC4899),
        Color(0xFF06B6D4),
    )
    val base = buildList {
        add(
            LibraryEntry(
                id = "saved",
                title = "Saved",
                subtitle = "Saved Messages",
                icon = Icons.Rounded.Bookmark,
                tint = Palette.Accent,
                focusKey = "lib_saved",
            )
        )
        add(
            LibraryEntry(
                id = "downloads",
                title = "Downloads",
                subtitle = downloadsSubtitle,
                icon = Icons.Rounded.Download,
                tint = Color(0xFF10B981),
                focusKey = "lib_downloads",
            )
        )
        folders.forEachIndexed { idx, folder ->
            val count = folderChatIds[folder.id]?.size ?: 0
            val sub = if (count > 0) "$count ${if (count == 1) "channel" else "channels"}" else "Collection"
            add(
                LibraryEntry(
                    id = "folder:${folder.id}",
                    title = folder.title,
                    subtitle = sub,
                    icon = Icons.Rounded.Folder,
                    tint = folderTints[idx % folderTints.size],
                    focusKey = "lib_folder:${folder.id}",
                    folder = folder,
                )
            )
        }
    }
    if (savedOrder.isEmpty()) return base
    val rank = savedOrder.withIndex().associate { it.value to it.index }
    return base.sortedWith(compareBy { rank[it.id] ?: Int.MAX_VALUE })
}

@Composable
private fun ReorderLibraryDialog(
    entries: List<LibraryEntry>,
    onMove: (from: Int, to: Int) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0E1422))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(20.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Reorder Library",
                    color = Palette.Text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Reset",
                    color = Palette.Muted,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .tvFocusRing(RoundedCornerShape(8.dp), 1.04f)
                        .clickable { onReset() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(entries, key = { _, e -> e.id }) { idx, entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141C2F))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(entry.tint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                entry.icon,
                                contentDescription = null,
                                tint = entry.tint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                entry.title,
                                color = Palette.Text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                entry.subtitle,
                                color = Palette.Muted,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { if (idx > 0) onMove(idx, idx - 1) },
                            enabled = idx > 0,
                            modifier = Modifier.size(34.dp).tvFocusRing(CircleShape, 1.06f),
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Move up",
                                tint = if (idx > 0) Palette.Text else Palette.Muted.copy(alpha = 0.3f),
                            )
                        }
                        IconButton(
                            onClick = { if (idx < entries.lastIndex) onMove(idx, idx + 1) },
                            enabled = idx < entries.lastIndex,
                            modifier = Modifier.size(34.dp).tvFocusRing(CircleShape, 1.06f),
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Move down",
                                tint = if (idx < entries.lastIndex) Palette.Text else Palette.Muted.copy(alpha = 0.3f),
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    "Done",
                    color = Palette.Accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .tvFocusRing(RoundedCornerShape(10.dp), 1.04f)
                        .clickable { onDismiss() }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun LibraryTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    subtitle: String? = null,
    focusRequester: FocusRequester? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .size(168.dp, 106.dp)
            .tvFocusRing(shape, 1.04f)
            .clip(shape)
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        tint.copy(alpha = 0.24f),
                        Palette.Card.copy(alpha = 0.94f),
                        Color(0xFF0D111C),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        tint.copy(alpha = 0.50f),
                        Color.White.copy(alpha = 0.08f),
                    ),
                ),
                shape = shape,
            )
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        // Subtle tilted watermark icon in bottom-right for depth
        Icon(
            icon,
            contentDescription = null,
            tint = tint.copy(alpha = 0.13f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(72.dp)
                .graphicsLayer {
                    translationX = 24f
                    translationY = 20f
                    rotationZ = -14f
                },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(tint.copy(alpha = 0.22f))
                    .border(0.8.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    color = Palette.Text,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        color = Palette.Muted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun MandatoryChannelSetupScreen(isTv: Boolean, st: MainUiState, vm: AetherViewModel) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(st.channels, st.hiddenChannelIds, query) {
        val visible = st.channels.filter { it.chatId !in st.hiddenChannelIds }
        if (query.isBlank()) visible else visible.filter { it.title.contains(query, ignoreCase = true) }
    }
    val selectedCount = st.pinnedChannelIds.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = if (isTv) 32.dp else 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Select Channels", color = Palette.Text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Choose at least 1 channel to continue",
                    color = Palette.Muted,
                    fontSize = 13.sp,
                )
            }
            IconButton(
                onClick = vm::refreshChannels,
                modifier = Modifier.tvFocusRing(CircleShape, 1.04f),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Palette.Text)
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search your channels", color = Palette.Muted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Palette.Muted) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Palette.Card,
                unfocusedContainerColor = Palette.Card,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Palette.Text,
                unfocusedTextColor = Palette.Text,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(14.dp))

        if (st.isLoadingChannels && st.channels.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = Palette.PillWhite)
                    Text("Loading your Telegram channels...", color = Palette.Muted, fontSize = 13.sp)
                }
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No channels found", color = Palette.Muted)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (isTv) 4 else 2),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 14.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(filtered, key = { it.chatId }) { ch ->
                    val pinned = ch.chatId in st.pinnedChannelIds
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tvFocusRing(RoundedCornerShape(16.dp))
                            .clickable { vm.togglePinChannel(ch.chatId) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .then(if (pinned) Modifier.border(2.dp, Palette.PillWhite, RoundedCornerShape(16.dp)) else Modifier),
                        ) {
                            LaunchedEffect(ch.chatId, ch.photoFileId) { vm.ensureChannelCover(ch) }
                            val photo = ch.photoFileId?.let { st.thumbsByFileId[it] }
                            val tmdbCover = if (photo == null && st.showTmdbChannelCover(ch.chatId)) st.channelCoversByChatId[ch.chatId]?.urlFor(com.aetherstream.app.data.CardDesign.SQUARE) else null
                            when {
                                photo != null -> AsyncImage(File(photo), contentDescription = ch.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                tmdbCover != null -> AsyncImage(tmdbCover, contentDescription = ch.title, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                                else -> ChannelGlowPlaceholder(Modifier.fillMaxSize())
                            }
                            if (pinned) {
                                Box(
                                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp).clip(CircleShape).background(Palette.PillWhite),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Palette.PillDarkText, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Text(ch.title, color = Palette.Text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = vm::confirmChannelSetup,
            enabled = selectedCount > 0,
            colors = ButtonDefaults.buttonColors(
                containerColor = Palette.PillWhite,
                disabledContainerColor = Palette.CardElevated,
            ),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .tvFocusRing(RoundedCornerShape(26.dp)),
        ) {
            Text(
                text = if (selectedCount > 0) "Continue ($selectedCount selected)" else "Select at least 1 channel",
                color = if (selectedCount > 0) Palette.PillDarkText else Palette.Muted,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
private fun MyChannelsPickerScreen(isTv: Boolean, st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(st.channels, st.hiddenChannelIds, query) {
        val visible = st.channels.filter { it.chatId !in st.hiddenChannelIds }
        if (query.isBlank()) visible else visible.filter { it.title.contains(query, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize().background(Palette.Bg).statusBarsPadding().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search my channels", color = Palette.Muted) },
            leadingIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = if (isTv) Modifier.tvFocusRing(CircleShape, 1.04f) else Modifier,
                ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text) }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Palette.Card,
                unfocusedContainerColor = Palette.Card,
                focusedBorderColor = if (isTv) Palette.PillWhite else Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Palette.Text,
                unfocusedTextColor = Palette.Text,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        val firstPickerFocus = remember { FocusRequester() }
        val firstPickerChatId = filtered.firstOrNull()?.chatId
        var didAutoFocusPicker by remember { mutableStateOf(false) }
        LaunchedEffect(isTv, firstPickerChatId) {
            if (isTv && firstPickerChatId != null && !didAutoFocusPicker) {
                androidx.compose.runtime.withFrameNanos { }
                kotlinx.coroutines.delay(60)
                if (runCatching { firstPickerFocus.requestFocus() }.isSuccess) {
                    didAutoFocusPicker = true
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isTv) 4 else 2),
            contentPadding = if (isTv) PaddingValues(8.dp) else PaddingValues(0.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(filtered, key = { it.chatId }) { ch ->
                val pinned = ch.chatId in st.pinnedChannelIds
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tvFocusRing(RoundedCornerShape(18.dp), 1.04f)
                        .then(if (isTv && ch.chatId == firstPickerChatId) Modifier.focusRequester(firstPickerFocus) else Modifier)
                        .clickable { vm.togglePinChannel(ch.chatId) }
                        .padding(if (isTv) 6.dp else 0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp))) {
                        LaunchedEffect(ch.chatId, ch.photoFileId) { vm.ensureChannelCover(ch) }
                        val photo = ch.photoFileId?.let { st.thumbsByFileId[it] }
                        val tmdbCover = if (photo == null && st.showTmdbChannelCover(ch.chatId)) st.channelCoversByChatId[ch.chatId]?.urlFor(com.aetherstream.app.data.CardDesign.SQUARE) else null
                        when {
                            photo != null -> AsyncImage(File(photo), contentDescription = ch.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            tmdbCover != null -> AsyncImage(tmdbCover, contentDescription = ch.title, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                            else -> ChannelGlowPlaceholder(Modifier.fillMaxSize())
                        }
                        if (pinned) {
                            Box(
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp).clip(CircleShape).background(Palette.PillWhite),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Palette.PillDarkText, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Text(ch.title, color = Palette.Text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChannelDetailScreen(
    isTv: Boolean,
    channel: ChannelInfo,
    st: MainUiState,
    vm: AetherViewModel,
    onPlayQueue: (List<MediaItem>, Int) -> Unit,
    onBack: () -> Unit,
) {
    var localQuery by remember { mutableStateOf("") }
    var channelActionTarget by remember { mutableStateOf<Pair<List<MediaItem>, Int>?>(null) }
    var showPfpStudio by remember { mutableStateOf(false) }
    if (showPfpStudio) {
        ChannelPfpStudioDialog(
            isTv = isTv,
            channel = channel,
            vm = vm,
            onDismiss = { showPfpStudio = false },
        )
    }
    val channelCardSuppressUntil = remember { longArrayOf(0L) }
    channelActionTarget?.let { (q, idx) ->
        q.getOrNull(idx)?.let { mItem ->
            MediaActionDialog(
                item = mItem,
                onPlay = {
                    channelActionTarget = null
                    onPlayQueue(q, idx)
                },
                onOpenDownloads = {
                    channelActionTarget = null
                    vm.openOverlay(OverlayScreen.Downloads)
                },
                onDismiss = { channelActionTarget = null },
            )
        }
    }
    var filter by remember { mutableStateOf<MediaKind?>(null) }
    var sortMode by remember(channel.chatId) {
        mutableStateOf(
            com.aetherstream.app.data.ChannelSortMode.entries.firstOrNull {
                it.name == com.aetherstream.app.AetherApp.instance.prefs.getChannelSortMode(channel.chatId)
            } ?: com.aetherstream.app.data.ChannelSortMode.AUTO,
        )
    }

    val isAutoSeq = remember(st.openChannelMedia, channel.title) {
        com.aetherstream.app.data.MediaSequenceSorter.isSequential(st.openChannelMedia, channel.title)
    }

    val list = remember(st.openChannelMedia, localQuery, filter, sortMode, channel.title) {
        val filtered = st.openChannelMedia.filter { item ->
            (filter == null || item.kind == filter) &&
                (localQuery.isBlank() || item.meta.displayTitle.contains(localQuery, true) || item.caption.contains(localQuery, true))
        }
        com.aetherstream.app.data.MediaSequenceSorter.sort(filtered, sortMode, channel.title)
    }

    val sortLabel = when (sortMode) {
        com.aetherstream.app.data.ChannelSortMode.AUTO -> if (isAutoSeq) "Auto \u00B7 1\u21929" else "Auto \u00B7 New"
        else -> sortMode.shortLabel
    }

    val gridCols = if (isTv) {
        when (st.mediaCardDesign) {
            com.aetherstream.app.data.CardDesign.WIDE -> 3
            com.aetherstream.app.data.CardDesign.SQUARE -> 4
            com.aetherstream.app.data.CardDesign.PORTRAIT -> 5
        }
    } else {
        when (st.mediaCardDesign) {
            com.aetherstream.app.data.CardDesign.WIDE -> 1
            com.aetherstream.app.data.CardDesign.SQUARE, com.aetherstream.app.data.CardDesign.PORTRAIT -> 2
        }
    }

    val firstMediaFocus = remember { FocusRequester() }
    val firstMediaKey = list.firstOrNull()?.key
    var didAutoFocusMedia by remember(channel.chatId) { mutableStateOf(false) }
    LaunchedEffect(isTv, channel.chatId, firstMediaKey) {
        if (isTv && firstMediaKey != null && !didAutoFocusMedia) {
            androidx.compose.runtime.withFrameNanos { }
            delay(60)
            if (runCatching { firstMediaFocus.requestFocus() }.isSuccess) {
                didAutoFocusMedia = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
            .padding(horizontal = if (isTv) 24.dp else 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = if (isTv) Modifier.tvFocusRing(CircleShape, 1.04f) else Modifier,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text)
            }
            Text(
                channel.title,
                color = Palette.Text,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = { showPfpStudio = true },
                modifier = if (isTv) Modifier.tvFocusRing(CircleShape, 1.06f) else Modifier,
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = "Set TMDB Poster as Channel PFP",
                    tint = Palette.Text,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(18.dp), 1.04f) else Modifier)
                    .glassSurface(RoundedCornerShape(18.dp), tint = Palette.Card, borderWidth = 0.8.dp)
                    .clickable {
                        val all = com.aetherstream.app.data.ChannelSortMode.entries
                        val next = all[(all.indexOf(sortMode) + 1) % all.size]
                        sortMode = next
                        com.aetherstream.app.AetherApp.instance.prefs.setChannelSortMode(channel.chatId, next.name)
                    }
                    .padding(horizontal = 11.dp, vertical = 6.dp),
            ) {
                Text(sortLabel, color = Palette.Text, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
        }

        OutlinedTextField(
            value = localQuery,
            onValueChange = { localQuery = it },
            placeholder = { Text("Search", color = Palette.Muted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Palette.Muted) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Palette.Card,
                unfocusedContainerColor = Palette.Card,
                focusedBorderColor = if (isTv) Palette.PillWhite else Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Palette.Text,
                unfocusedTextColor = Palette.Text,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(if (isTv) 4.dp else 10.dp))
        LazyRow(
            contentPadding = if (isTv) PaddingValues(horizontal = 6.dp, vertical = 6.dp) else PaddingValues(0.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isTv) 12.dp else 8.dp),
        ) {
            val pills = listOf(null to "All", MediaKind.VIDEO to "Video", MediaKind.AUDIO to "Audio", MediaKind.IMAGE to "Image & GIF")
            items(pills) { (k, label) ->
                val sel = filter == k
                Box(
                    modifier = Modifier
                        .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(20.dp), 1.04f) else Modifier)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (sel) Palette.PillWhite else Palette.Card)
                        .clickable { filter = k }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(label, color = if (sel) Palette.PillDarkText else Palette.Text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Spacer(Modifier.height(if (isTv) 6.dp else 12.dp))

        if (st.isLoadingChannelMedia && list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Palette.PillWhite) }
        } else if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No media found in this channel", color = Palette.Muted) }
        } else {
            val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
            LaunchedEffect(gridState, channel.chatId, list.size, st.openChannelReachedEnd, st.isLoadingChannelMedia, st.isLoadingMoreChannelMedia) {
                snapshotFlow {
                    val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                    val total = gridState.layoutInfo.totalItemsCount
                    total > 0 && lastVisible >= total - 6
                }.distinctUntilChanged().collect { nearEnd ->
                    if (nearEnd && !st.openChannelReachedEnd && !st.isLoadingChannelMedia && !st.isLoadingMoreChannelMedia) {
                        vm.loadMoreOpenChannel(channel)
                    }
                }
            }

            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(gridCols),
                state = gridState,
                verticalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 16.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 12.dp),
                contentPadding = if (isTv) PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 28.dp) else PaddingValues(bottom = 28.dp),
                modifier = Modifier.weight(1f),
            ) {
                gridItemsIndexed(list, key = { _, it -> it.key }) { idx, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(18.dp), 1.04f) else Modifier)
                            .then(if (isTv && idx == 0) Modifier.focusRequester(firstMediaFocus) else Modifier)
                            .onPreviewKeyEvent { ev ->
                                if (isTv && (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter)) {
                                    if (ev.nativeKeyEvent.repeatCount > 0) return@onPreviewKeyEvent true
                                    val now = android.os.SystemClock.uptimeMillis()
                                    if (now < channelCardSuppressUntil[0]) {
                                        channelCardSuppressUntil[0] = now + 350L
                                        return@onPreviewKeyEvent true
                                    }
                                }
                                false
                            }
                            .combinedClickable(
                                onClick = {
                                    val now = android.os.SystemClock.uptimeMillis()
                                    if (now < channelCardSuppressUntil[0]) {
                                        channelCardSuppressUntil[0] = now + 350L
                                        return@combinedClickable
                                    }
                                    onPlayQueue(list, idx)
                                },
                                onLongClick = {
                                    val now = android.os.SystemClock.uptimeMillis()
                                    channelCardSuppressUntil[0] = now + 700L
                                    channelActionTarget = list to idx
                                },
                            )
                            .padding(if (isTv) 6.dp else 0.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(st.mediaCardDesign.ratio).clip(RoundedCornerShape(16.dp))) {
                            LaunchedEffect(item.key, item.thumbFileId, channel.photoFileId) {
                                vm.ensureMediaCover(item)
                                vm.ensureFileDownloaded(channel.photoFileId)
                            }
                            val thumb = item.thumbFileId?.let { st.thumbsByFileId[it] }
                            val tmdbCover = if (st.showTmdbMediaThumb(item.chatId)) st.mediaCoversByKey[item.key] else null
                            val chPhoto = if (vm.isDedicatedMediaChannel(channel.title)) {
                                channel.photoFileId?.let { st.thumbsByFileId[it] }
                            } else {
                                null
                            }
                            when {
                                tmdbCover != null -> AsyncImage(tmdbCover, contentDescription = item.meta.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                thumb != null -> AsyncImage(File(thumb), contentDescription = item.meta.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                chPhoto != null -> AsyncImage(File(chPhoto), contentDescription = item.meta.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                else -> VideoGlowPlaceholder(Modifier.fillMaxSize())
                            }
                            if (item.durationSec > 0) {
                                val h = item.durationSec / 3600
                                val m = (item.durationSec % 3600) / 60
                                val s = item.durationSec % 60
                                val dur = if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
                                Text(
                                    dur,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xAA000000))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            st.watchProgress.firstOrNull { it.key == item.key }?.let { wp ->
                                ThumbnailProgressBar(
                                    positionSec = wp.positionSec,
                                    durationSec = wp.durationSec,
                                    modifier = Modifier.align(Alignment.BottomStart),
                                )
                            }
                        }
                        val tmdbRaw = if (st.showTmdbEpisodeTitle(item.chatId)) st.episodeTitlesByKey[item.key] else null
                        val tmdbTag = tmdbRaw?.substringBefore('\t')?.takeIf { it.isNotBlank() }
                        val tmdbTitle = tmdbRaw?.substringAfter('\t', "")?.trim()?.takeIf { it.isNotBlank() }
                        if (tmdbTitle != null) {
                            val line1 = remember(tmdbTitle, tmdbTag, item.meta.displayTitle, item.rawFileName) {
                                formatMediaLine1(tmdbTitle, tmdbTag, item)
                            }
                            val metaSub = remember(tmdbTag, item.meta.displayTitle, item.rawFileName, item.caption, item.sizeBytes, channel.title) {
                                formatMediaMetaSubtitle(tmdbTag, item, channel.title)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = line1,
                                    color = Palette.Text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (metaSub.isNotBlank()) {
                                    Text(
                                        text = metaSub,
                                        color = Palette.Muted,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        } else {
                            val musicMeta = remember(item.key, item.meta.displayTitle, channel.title, st.tmdbEpisodeTitles, st.tmdbTitleOnlySelected, st.tmdbTitleIncludedChatIds, st.tmdbTitleExcludedChatIds) {
                                if (st.showTmdbEpisodeTitle(item.chatId)) parseMusicVideoMeta(item, channel.title) else null
                            }
                            if (musicMeta != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = musicMeta.first,
                                        color = Palette.Text,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (musicMeta.second.isNotBlank()) {
                                        Text(
                                            text = musicMeta.second,
                                            color = Palette.Muted,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .basicMarquee(
                                                    iterations = Int.MAX_VALUE,
                                                    velocity = 36.dp,
                                                ),
                                        )
                                    }
                                }
                            } else {
                                Text(item.meta.displayTitle, color = Palette.Text, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                if (st.isLoadingMoreChannelMedia) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Palette.PillWhite, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryGridScreen(st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var showReorderLibrary by remember { mutableStateOf(false) }
    val visibleFolders = remember(st.folders, st.hiddenFolderIds) {
        st.folders.filter { it.id !in st.hiddenFolderIds }
    }
    val dlRecords by com.aetherstream.app.AetherApp.instance.downloadManager.records.collectAsState()
    val doneDl = dlRecords.count { it.status == DownloadStatus.COMPLETED }
    val activeDl = dlRecords.count { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED }
    val dlSub = when {
        activeDl > 0 -> "$activeDl downloading"
        doneDl > 0 -> "$doneDl offline"
        else -> "Offline videos"
    }
    val orderedLibrary = remember(visibleFolders, st.folderChatIds, st.libraryOrder, dlSub) {
        buildOrderedLibraryEntries(visibleFolders, st.folderChatIds, st.libraryOrder, dlSub)
    }

    Column(modifier = Modifier.fillMaxSize().background(Palette.Bg).statusBarsPadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.tvFocusRing(CircleShape, 1.04f),
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text) }
            Text("Library", color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(12.dp))
        val firstLibraryFocus = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            delay(80)
            runCatching { firstLibraryFocus.requestFocus() }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().focusGroup(),
        ) {
            items(orderedLibrary.size, key = { orderedLibrary[it].id }) { idx ->
                val entry = orderedLibrary[idx]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (idx == 0) Modifier.focusRequester(firstLibraryFocus) else Modifier),
                    propagateMinConstraints = true,
                ) {
                    LibraryTile(entry.title, entry.icon, entry.tint, subtitle = entry.subtitle, onLongClick = { showReorderLibrary = true }) {
                        when {
                            entry.id == "saved" -> vm.openSavedMessages()
                            entry.id == "downloads" -> vm.openOverlay(OverlayScreen.Downloads)
                            entry.folder != null -> vm.openOverlay(OverlayScreen.FolderChannels(entry.folder))
                        }
                    }
                }
            }
        }
    }

    if (showReorderLibrary) {
        ReorderLibraryDialog(
            entries = orderedLibrary,
            onMove = { from, to ->
                val ids = orderedLibrary.map { it.id }.toMutableList()
                val moved = ids.removeAt(from)
                ids.add(to, moved)
                vm.setLibraryOrder(ids)
            },
            onReset = { vm.resetLibraryOrder() },
            onDismiss = { showReorderLibrary = false },
        )
    }
}

@Composable
private fun FolderChannelsScreen(isTv: Boolean, folder: TelegramFolder, st: MainUiState, vm: AetherViewModel, onBack: () -> Unit) {
    var q by remember { mutableStateOf("") }
    val ids = st.folderChatIds[folder.id].orEmpty().toSet()
    val channels = remember(st.channels, st.hiddenChannelIds, ids, q) {
        st.channels.filter { it.chatId !in st.hiddenChannelIds && (ids.isEmpty() || it.chatId in ids) && (q.isBlank() || it.title.contains(q, true)) }
    }
    val folderCols = if (isTv) {
        when (st.channelCardDesign) {
            com.aetherstream.app.data.CardDesign.PORTRAIT -> 5
            com.aetherstream.app.data.CardDesign.SQUARE -> 5
            com.aetherstream.app.data.CardDesign.WIDE -> 3
        }
    } else {
        2
    }

    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    val navScope = rememberCoroutineScope()
    val itemRequesters = remember(folder.id) { mutableMapOf<Long, FocusRequester>() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val topInsetPx = with(density) { 14.dp.toPx() }

    @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
    val topPinBringIntoViewSpec = remember(topInsetPx) {
        object : androidx.compose.foundation.gestures.BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                offset - topInsetPx
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
            .padding(horizontal = if (isTv) 22.dp else 16.dp, vertical = if (isTv) 12.dp else 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = if (isTv) Modifier.tvFocusRing(CircleShape, 1.04f) else Modifier,
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text) }
            Text(folder.title, color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = q,
            onValueChange = { q = it },
            placeholder = { Text("Search folder channels", color = Palette.Muted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Palette.Muted) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Palette.Card,
                unfocusedContainerColor = Palette.Card,
                focusedBorderColor = if (isTv) Palette.PillWhite else Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Palette.Text,
                unfocusedTextColor = Palette.Text,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        val firstFolderChatId = channels.firstOrNull()?.chatId
        var didAutoFocusFolder by remember(folder.id) { mutableStateOf(false) }
        LaunchedEffect(isTv, firstFolderChatId) {
            if (isTv && firstFolderChatId != null && !didAutoFocusFolder) {
                androidx.compose.runtime.withFrameNanos { }
                delay(60)
                val req = itemRequesters.getOrPut(firstFolderChatId) { FocusRequester() }
                if (runCatching { req.requestFocus() }.isSuccess) {
                    didAutoFocusFolder = true
                }
            }
        }
        Spacer(Modifier.height(if (isTv) 8.dp else 14.dp))

        @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides (
                if (isTv) topPinBringIntoViewSpec else androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
            ),
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(folderCols),
                state = gridState,
                contentPadding = if (isTv) PaddingValues(start = 8.dp, end = 8.dp, top = 14.dp, bottom = 120.dp) else PaddingValues(0.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 14.dp),
                modifier = Modifier.weight(1f),
            ) {
                gridItemsIndexed(channels, key = { _, it -> it.chatId }) { idx, ch ->
                    val req = remember(ch.chatId) { itemRequesters.getOrPut(ch.chatId) { FocusRequester() } }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isTv && idx >= folderCols) {
                                    Modifier.onPreviewKeyEvent { ev ->
                                        if (ev.type == KeyEventType.KeyDown && ev.key == Key.DirectionUp) {
                                            val targetIdx = idx - folderCols
                                            val targetCh = channels.getOrNull(targetIdx) ?: return@onPreviewKeyEvent false
                                            val targetRowStart = (targetIdx / folderCols) * folderCols
                                            navScope.launch {
                                                gridState.animateScrollToItem(targetRowStart)
                                                androidx.compose.runtime.withFrameNanos { }
                                                runCatching { itemRequesters[targetCh.chatId]?.requestFocus() }
                                            }
                                            true
                                        } else {
                                            false
                                        }
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(18.dp), 1.04f) else Modifier)
                            .then(if (isTv) Modifier.focusRequester(req) else Modifier)
                            .clickable { vm.openOverlay(OverlayScreen.ChannelDetail(ch)) }
                            .padding(if (isTv) 6.dp else 0.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(st.channelCardDesign.ratio).clip(RoundedCornerShape(16.dp))) {
                            LaunchedEffect(ch.chatId, ch.photoFileId) { vm.ensureChannelCover(ch) }
                            val photo = ch.photoFileId?.let { st.thumbsByFileId[it] }
                            val tmdbCover = if (photo == null && st.showTmdbChannelCover(ch.chatId)) st.channelCoversByChatId[ch.chatId]?.urlFor(st.channelCardDesign) else null
                            when {
                                photo != null -> AsyncImage(File(photo), contentDescription = ch.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                tmdbCover != null -> AsyncImage(tmdbCover, contentDescription = ch.title, contentScale = ContentScale.Crop, alignment = Alignment.TopCenter, modifier = Modifier.fillMaxSize())
                                else -> ChannelGlowPlaceholder(Modifier.fillMaxSize())
                            }
                        }
                        Text(ch.title, color = Palette.Text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}



@Composable
private fun SearchTabScreen(isTv: Boolean, st: MainUiState, vm: AetherViewModel, onPlayQueue: (List<MediaItem>, Int) -> Unit, primaryFocus: FocusRequester? = null) {
    val filtered = remember(st.searchResults, st.searchFilter, st.hiddenChannelIds) {
        st.searchResults.filter { it.chatId !in st.hiddenChannelIds && (st.searchFilter == null || it.kind == st.searchFilter) }
    }
    val matchedChats = remember(st.searchChannels, st.channels, st.searchQuery, st.hiddenChannelIds) {
        val q = st.searchQuery.trim()
        val local = if (q.isBlank()) emptyList() else st.channels.filter {
            it.chatId !in st.hiddenChannelIds && it.title.contains(q, ignoreCase = true)
        }
        (st.searchChannels + local)
            .distinctBy { it.chatId }
            .filter { it.chatId !in st.hiddenChannelIds }
    }

    val searchFocusRequester = remember(primaryFocus) { primaryFocus ?: FocusRequester() }
    val firstMediaResultFocus = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val hostView = LocalView.current
    var closingSearch by remember { mutableStateOf(false) }

    val hostActivity = remember(hostView) {
        generateSequence(hostView.context) { (it as? android.content.ContextWrapper)?.baseContext }
            .filterIsInstance<android.app.Activity>()
            .firstOrNull()
    }

    val closeSearch: () -> Unit = {
        closingSearch = true
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        hostActivity?.window?.let { win ->
            WindowCompat.getInsetsController(win, hostView).hide(WindowInsetsCompat.Type.ime())
        }
        val imm = hostView.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(hostView.windowToken, 0)
        vm.updateSearchQuery("")
        if (!vm.goBack()) vm.selectTab(AppTab.HOME)
    }

    LaunchedEffect(isTv, st.activeTab) {
        if (!isTv && st.activeTab == AppTab.SEARCH) {
            closingSearch = false
            focusManager.clearFocus(force = true)
            if (st.searchQuery.isNotBlank()) {
                keyboardController?.hide()
                return@LaunchedEffect
            }
            val imm = hostView.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            delay(140)
            repeat(4) { attempt ->
                if (closingSearch || st.activeTab != AppTab.SEARCH) return@LaunchedEffect
                runCatching { searchFocusRequester.requestFocus() }
                delay(60)
                if (closingSearch) return@LaunchedEffect
                keyboardController?.show()
                hostActivity?.window?.let { win ->
                    WindowCompat.getInsetsController(win, hostView).show(WindowInsetsCompat.Type.ime())
                }
                val target = hostView.findFocus() ?: hostView
                imm?.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT)
                delay(if (attempt == 0) 140 else 180)
                val imeVisible = ViewCompat.getRootWindowInsets(hostView)
                    ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                if (imeVisible) return@LaunchedEffect
            }
        } else if (isTv && st.activeTab == AppTab.SEARCH) {
            androidx.compose.runtime.withFrameNanos { }
            kotlinx.coroutines.delay(60)
            runCatching { searchFocusRequester.requestFocus() }
        } else if (!isTv) {
            closingSearch = true
            focusManager.clearFocus(force = true)
        }
    }
    val firstMediaKey = filtered.firstOrNull()?.key
    LaunchedEffect(isTv, st.activeTab, st.searchQuery, firstMediaKey) {
        if (isTv && st.activeTab == AppTab.SEARCH && st.searchQuery.isNotBlank() && firstMediaKey != null) {
            keyboardController?.hide()
            androidx.compose.runtime.withFrameNanos { }
            kotlinx.coroutines.delay(80)
            runCatching { firstMediaResultFocus.requestFocus() }
        }
    }
    if (!isTv) {
        androidx.activity.compose.BackHandler(enabled = st.activeTab == AppTab.SEARCH) { closeSearch() }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = if (isTv) 78.dp else 16.dp,
                end = if (isTv) 26.dp else 16.dp,
                top = if (isTv) 14.dp else 12.dp,
                bottom = if (isTv) 0.dp else 12.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(if (isTv) 8.dp else 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isTv) 10.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (!isTv) {
                IconButton(onClick = closeSearch) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text)
                }
            }
            OutlinedTextField(
                value = st.searchQuery,
                onValueChange = vm::updateSearchQuery,
                placeholder = {
                    Text(
                        "Search channels & media...",
                        color = Palette.Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Palette.Muted) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (st.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    vm.updateSearchQuery("")
                                    runCatching { searchFocusRequester.requestFocus() }
                                    if (!isTv) keyboardController?.show()
                                },
                                modifier = Modifier.tvFocusRing(CircleShape, 1.06f),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = Palette.Muted)
                            }
                        }
                        TextButton(
                            onClick = {
                                keyboardController?.hide()
                                vm.runSearch()
                            },
                            modifier = Modifier.tvFocusRing(RoundedCornerShape(16.dp), 1.04f),
                        ) { Text("Go", color = Palette.PillWhite) }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboardController?.hide()
                    vm.runSearch()
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Palette.Card,
                    unfocusedContainerColor = Palette.Card,
                    focusedBorderColor = Palette.PillWhite,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Palette.Text,
                    unfocusedTextColor = Palette.Text,
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(searchFocusRequester),
            )
        }
        val searchPills = listOf(null to "All", MediaKind.VIDEO to "Video", MediaKind.AUDIO to "Audio", MediaKind.IMAGE to "Image & GIF")
        if (!isTv) {
            LazyRow(
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(searchPills) { (k, label) ->
                    val sel = st.searchFilter == k
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (sel) Palette.PillWhite else Palette.Card)
                            .clickable { vm.setSearchFilter(k) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) { Text(label, color = if (sel) Palette.PillDarkText else Palette.Text, fontSize = 13.sp) }
                }
            }
        }

        if (st.isSearching && matchedChats.isEmpty() && filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Palette.PillWhite)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(if (isTv) 12.dp else 14.dp),
                contentPadding = PaddingValues(
                    start = if (isTv) 10.dp else 0.dp,
                    end = if (isTv) 10.dp else 0.dp,
                    top = if (isTv) 8.dp else 0.dp,
                    bottom = if (isTv) 48.dp else 108.dp,
                ),
                modifier = Modifier.weight(1f),
            ) {
                if (isTv) {
                    item(key = "tv_filter_pills") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(searchPills) { (k, label) ->
                                val sel = st.searchFilter == k
                                Box(
                                    modifier = Modifier
                                        .tvFocusRing(RoundedCornerShape(20.dp), 1.04f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (sel) Palette.PillWhite else Palette.Card)
                                        .clickable { vm.setSearchFilter(k) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                ) { Text(label, color = if (sel) Palette.PillDarkText else Palette.Text, fontSize = 12.5.sp) }
                            }
                        }
                    }
                }
                if (matchedChats.isNotEmpty()) {
                    item(key = "header_chats") {
                        Text(
                            "Channels, Groups & Chats",
                            color = Palette.Text,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    item(key = "row_chats") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(matchedChats, key = { "srch_ch_${it.chatId}" }) { ch ->
                                Column(
                                    modifier = Modifier
                                        .width(108.dp)
                                        .tvFocusRing(RoundedCornerShape(16.dp), 1.04f)
                                        .glassSurface(RoundedCornerShape(16.dp))
                                        .clickable { vm.openOverlay(OverlayScreen.ChannelDetail(ch)) }
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(Palette.CardElevated),
                                    ) {
                                        LaunchedEffect(ch.chatId, ch.photoFileId) { vm.ensureChannelCover(ch) }
                                        val photo = ch.photoFileId?.let { st.thumbsByFileId[it] }
                                        val tmdbCover = if (photo == null && st.showTmdbChannelCover(ch.chatId)) st.channelCoversByChatId[ch.chatId]?.urlFor(com.aetherstream.app.data.CardDesign.SQUARE) else null
                                        when {
                                            photo != null -> AsyncImage(
                                                model = File(photo),
                                                contentDescription = ch.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            tmdbCover != null -> AsyncImage(
                                                model = tmdbCover,
                                                contentDescription = ch.title,
                                                contentScale = ContentScale.Crop,
                                                alignment = Alignment.TopCenter,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            else -> ChannelGlowPlaceholder(Modifier.fillMaxSize())
                                        }
                                    }
                                    Text(
                                        ch.title,
                                        color = Palette.Text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        ch.subtitle,
                                        color = Palette.Muted,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                if (st.isSearching) {
                    item(key = "media_loading") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(color = Palette.PillWhite, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Searching all channels & chats...", color = Palette.Muted, fontSize = 13.sp)
                        }
                    }
                }

                if (filtered.isNotEmpty()) {
                    item(key = "header_media") {
                        Text(
                            "Media (${filtered.size})",
                            color = Palette.Text,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    val searchCols = if (isTv) {
                        when (st.mediaCardDesign) {
                            com.aetherstream.app.data.CardDesign.WIDE -> 4
                            com.aetherstream.app.data.CardDesign.SQUARE -> 5
                            com.aetherstream.app.data.CardDesign.PORTRAIT -> 6
                        }
                    } else 1
                    val mediaRows = filtered.chunked(searchCols)
                    itemsIndexed(mediaRows, key = { rIdx, row -> "srch_row_${rIdx}_${row.first().key}" }) { rowIdx, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (isTv) 14.dp else 0.dp),
                        ) {
                            rowItems.forEachIndexed { colIdx, item ->
                                val idx = rowIdx * searchCols + colIdx
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(if (isTv && idx == 0) Modifier.focusRequester(firstMediaResultFocus) else Modifier)
                                        .tvFocusRing(RoundedCornerShape(18.dp), 1.03f)
                                        .glassSurface(RoundedCornerShape(18.dp))
                                        .clickable { onPlayQueue(filtered, idx) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(st.mediaCardDesign.ratio)
                                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                                    ) {
                                        LaunchedEffect(item.key, item.thumbFileId) { vm.ensureMediaCover(item) }
                                        val thumb = item.thumbFileId?.let { st.thumbsByFileId[it] }
                                        val tmdbCover = if (st.showTmdbMediaThumb(item.chatId)) st.mediaCoversByKey[item.key] else null
                                        when {
                                            tmdbCover != null -> AsyncImage(
                                                model = tmdbCover,
                                                contentDescription = item.meta.displayTitle,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            thumb != null -> AsyncImage(
                                                model = File(thumb),
                                                contentDescription = item.meta.displayTitle,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            else -> VideoGlowPlaceholder(Modifier.fillMaxSize())
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99070B14)))),
                                        )
                                        if (item.durationSec > 0) {
                                            val h = item.durationSec / 3600
                                            val m = (item.durationSec % 3600) / 60
                                            val s = item.durationSec % 60
                                            val dur = if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
                                            Text(
                                                dur,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(10.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xB3000000))
                                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(if (isTv) 8.dp else 10.dp)
                                                .size(if (isTv) 28.dp else 34.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xCCFFFFFF)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.Black, modifier = Modifier.size(if (isTv) 17.dp else 20.dp))
                                        }
                                        st.watchProgress.firstOrNull { it.key == item.key }?.let { wp ->
                                            ThumbnailProgressBar(
                                                positionSec = wp.positionSec,
                                                durationSec = wp.durationSec,
                                                modifier = Modifier.align(Alignment.BottomStart),
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.padding(
                                            horizontal = if (isTv) 10.dp else 14.dp,
                                            vertical = if (isTv) 8.dp else 12.dp,
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(if (isTv) 4.dp else 6.dp),
                                    ) {
                                        Text(
                                            resolveMediaTitle(st, item),
                                            color = Palette.Text,
                                            fontSize = if (isTv) 12.5.sp else 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = if (isTv) 1 else 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                item.channelTitle,
                                                color = Palette.Muted,
                                                fontSize = if (isTv) 11.sp else 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (st.badgesMode != "Never") {
                                                item.meta.quality?.let { BadgePill(it) }
                                                if (item.meta.sizeLabel.isNotBlank()) BadgePill(item.meta.sizeLabel, Palette.Green)
                                            }
                                        }
                                    }
                                }
                            }
                            repeat(searchCols - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else if (!st.isSearching && st.searchQuery.isNotBlank() && matchedChats.isEmpty()) {
                    item(key = "no_results") {
                        Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                            Text("No results found", color = Palette.Muted, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun ProfileTabScreen(isTv: Boolean, st: MainUiState, vm: AetherViewModel, primaryFocus: FocusRequester? = null) {
    val avatar = st.userProfile.photoFileId?.let { st.thumbsByFileId[it] }
    val channelsFocus = remember(primaryFocus) { primaryFocus ?: FocusRequester() }
    val libraryFocus  = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    var lastProfileTarget by remember { mutableStateOf("My Channels") }
    LaunchedEffect(Unit) {
        if (st.overlay == OverlayScreen.None && st.pendingPinTarget == null) {
            androidx.compose.runtime.withFrameNanos { }
            kotlinx.coroutines.delay(60)
            runCatching { channelsFocus.requestFocus() }
        }
    }
    var prevProfileOverlay by remember { mutableStateOf(st.overlay) }
    var prevPinTarget by remember { mutableStateOf(st.pendingPinTarget) }
    LaunchedEffect(st.overlay, st.pendingPinTarget) {
        val returnedFromOverlay = prevProfileOverlay != OverlayScreen.None && st.overlay == OverlayScreen.None
        val returnedFromPin = prevPinTarget != null && st.pendingPinTarget == null && st.overlay == OverlayScreen.None
        prevProfileOverlay = st.overlay
        prevPinTarget = st.pendingPinTarget
        if (returnedFromOverlay || returnedFromPin) {
            val target = when (lastProfileTarget) {
                "Library"  -> libraryFocus
                "Settings" -> settingsFocus
                else       -> channelsFocus
            }
            androidx.compose.runtime.withFrameNanos { }
            kotlinx.coroutines.delay(60)
            runCatching { target.requestFocus() }
            kotlinx.coroutines.delay(140)
            runCatching { target.requestFocus() }
        }
    }

    if (isTv) {
        val jioGrad = remember { Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED))) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF10182B),
                        0.38f to Color(0xFF0A0D14),
                        1.0f to Color(0xFF0A0D14),
                    ),
                )
                .padding(start = 88.dp, end = 40.dp, top = 36.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            // Top My Space Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(jioGrad)
                            .border(2.dp, Color(0x55FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (avatar != null) {
                            AsyncImage(File(avatar), contentDescription = "Avatar", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "My Space",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            st.userProfile.displayName.ifBlank { "Telegram User" },
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(
                        "Channels" to st.channels.size.toString(),
                        "Folders" to st.folders.size.toString(),
                        "Watching" to st.watchProgress.size.toString(),
                    ).forEach { (lbl, count) ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x18FFFFFF))
                                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(count, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(lbl, color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                }
            }

            // Large JioHotstar-style horizontal action tiles
            Row(
                modifier = Modifier.fillMaxWidth().focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                data class TvSpaceTile(
                    val title: String,
                    val desc: String,
                    val icon: androidx.compose.ui.graphics.vector.ImageVector,
                    val tint: Color,
                    val req: FocusRequester,
                    val onClick: () -> Unit,
                )
                val tiles = listOf(
                    TvSpaceTile(
                        title = "My Channels",
                        desc = "${st.pinnedChannelIds.size} pinned on Home • ${st.channels.size} total",
                        icon = Icons.Rounded.Tv,
                        tint = Color(0xFF3B82F6),
                        req = channelsFocus,
                    ) {
                        lastProfileTarget = "My Channels"
                        vm.openOverlay(OverlayScreen.MyChannelsPicker)
                    },
                    TvSpaceTile(
                        title = "Library",
                        desc = "Saved Messages & ${st.folders.size} Telegram folders",
                        icon = Icons.Rounded.List,
                        tint = Color(0xFF8B5CF6),
                        req = libraryFocus,
                    ) {
                        lastProfileTarget = "Library"
                        vm.openOverlay(OverlayScreen.LibraryGrid)
                    },
                    TvSpaceTile(
                        title = "Settings",
                        desc = "Playback, Appearance, Storage & Account",
                        icon = Icons.Rounded.Settings,
                        tint = Color(0xFF10B981),
                        req = settingsFocus,
                    ) {
                        lastProfileTarget = "Settings"
                        vm.openOverlay(OverlayScreen.SettingsRoot)
                    },
                )
                tiles.forEach { t ->
                    var focused by remember { mutableStateOf(false) }
                    val scale by animateFloatAsState(if (focused) 1.04f else 1f, tween(130), label = "spTile_${t.title}")
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(176.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (focused) Color.White else Color(0xFF141A29))
                            .border(
                                width = if (focused) 2.dp else 1.dp,
                                color = if (focused) Color.White else Color(0x26FFFFFF),
                                shape = RoundedCornerShape(18.dp),
                            )
                            .onFocusChanged { focused = it.isFocused }
                            .focusRequester(t.req)
                            .clickable(onClick = t.onClick)
                            .padding(22.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (focused) Color(0xFF0A0D14) else t.tint.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(t.icon, contentDescription = null, tint = if (focused) Color.White else t.tint, modifier = Modifier.size(24.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                t.title,
                                color = if (focused) Color(0xFF0A0D14) else Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                t.desc,
                                color = if (focused) Color(0xFF334155) else Color(0xFF94A3B8),
                                fontSize = 12.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(104.dp))
        Box(
            modifier = Modifier.size(84.dp).clip(CircleShape).background(Palette.CardElevated),
            contentAlignment = Alignment.Center,
        ) {
            if (avatar != null) {
                AsyncImage(File(avatar), contentDescription = "Avatar", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = Palette.Text, modifier = Modifier.size(42.dp))
            }
        }
        Text(st.userProfile.displayName, color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)

        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(22.dp))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ProfileMenuRow("My Channels", Icons.Rounded.Tv, focusRequester = channelsFocus) {
                lastProfileTarget = "My Channels"
                vm.openOverlay(OverlayScreen.MyChannelsPicker)
            }
            ProfileMenuRow("Library", Icons.Rounded.List, focusRequester = libraryFocus) {
                lastProfileTarget = "Library"
                vm.openOverlay(OverlayScreen.LibraryGrid)
            }
            ProfileMenuRow("Settings", Icons.Rounded.Settings, focusRequester = settingsFocus) {
                lastProfileTarget = "Settings"
                vm.openOverlay(OverlayScreen.SettingsRoot)
            }
        }
    }
}

@Composable
private fun PostLoginBackupPromptScreen(st: MainUiState, vm: AetherViewModel) {
    val context = LocalContext.current
    val importLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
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

    AetherGlassBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(RoundedCornerShape(24.dp), tint = Palette.Card)
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Palette.Accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        tint = Palette.Accent,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Text(
                    text = "Restore a Backup?",
                    color = Palette.Text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )

                Text(
                    text = "Restore your pinned channels, settings, subtitle styles, and Continue Watching from Telegram Saved Messages or a local backup file.",
                    color = Palette.Muted,
                    fontSize = 13.sp,
                )

                st.backupStatus?.let { msg ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSurface(RoundedCornerShape(14.dp), tint = Palette.CardElevated)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(msg, color = Palette.Text, fontSize = 12.5.sp)
                    }
                }

                if (st.isBackupBusy) {
                    CircularProgressIndicator(
                        color = Palette.PillWhite,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { if (!st.isBackupBusy) vm.restoreFromSavedMessages() },
                        enabled = !st.isBackupBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .tvFocusRing(RoundedCornerShape(16.dp)),
                    ) {
                        Icon(
                            Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = Palette.PillDarkText,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Restore from Saved Messages",
                            color = Palette.PillDarkText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .glassSurface(RoundedCornerShape(16.dp), tint = Palette.CardElevated)
                            .tvFocusRing(RoundedCornerShape(16.dp))
                            .clickable(enabled = !st.isBackupBusy) {
                                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Palette.Text,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Import Local Backup (.json)",
                            color = Palette.Text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    TextButton(
                        onClick = { vm.dismissPostLoginBackupPrompt() },
                        enabled = !st.isBackupBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .tvFocusRing(RoundedCornerShape(14.dp)),
                    ) {
                        Text(
                            "Skip & Set Up Manually",
                            color = Palette.Muted,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    label: String,
    icon: ImageVector,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusRing(RoundedCornerShape(14.dp), 1.0f)
            .clip(RoundedCornerShape(14.dp))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = Palette.Text, modifier = Modifier.size(22.dp))
        Text(label, color = Palette.Text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}




@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MediaActionDialog(
    item: MediaItem,
    onPlay: () -> Unit,
    onOpenDownloads: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val dm = com.aetherstream.app.AetherApp.instance.downloadManager
    val records by dm.records.collectAsState()
    val existing = records.firstOrNull { it.key == item.key }
    val sizeStr = if (item.sizeBytes > 0L) dm.formatBytes(item.sizeBytes) else ""
    val dialogOpenSuppressUntil = remember { longArrayOf(android.os.SystemClock.uptimeMillis() + 750L) }
    val dialogLastCenterKeyMs = remember { longArrayOf(android.os.SystemClock.uptimeMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.CardElevated,
        shape = RoundedCornerShape(22.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    item.meta.displayTitle,
                    color = Palette.Text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val sub = listOf(item.channelTitle, sizeStr).filter { it.isNotBlank() }.joinToString(" • ")
                if (sub.isNotBlank()) {
                    Text(sub, color = Palette.Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.onPreviewKeyEvent { ev ->
                    if (ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter) {
                        val now = android.os.SystemClock.uptimeMillis()
                        val gap = now - dialogLastCenterKeyMs[0]
                        dialogLastCenterKeyMs[0] = now
                        if (ev.nativeKeyEvent.repeatCount > 0 || gap < 140L || now < dialogOpenSuppressUntil[0]) {
                            dialogOpenSuppressUntil[0] = now + 350L
                            return@onPreviewKeyEvent true
                        }
                    }
                    false
                },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                @Composable
                fun ActionRow(label: String, subtitle: String?, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color = Palette.Text, onClick: () -> Unit) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tvFocusRing(RoundedCornerShape(14.dp), 1.03f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Palette.Card)
                            .clickable {
                                val now = android.os.SystemClock.uptimeMillis()
                                if (now < dialogOpenSuppressUntil[0]) {
                                    dialogOpenSuppressUntil[0] = now + 350L
                                    return@clickable
                                }
                                onClick()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, color = Palette.Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            if (!subtitle.isNullOrBlank()) {
                                Text(subtitle, color = Palette.Muted, fontSize = 11.5.sp)
                            }
                        }
                    }
                }

                ActionRow(
                    label = if (existing?.status == DownloadStatus.COMPLETED) "Play Offline" else "Play Now",
                    subtitle = if (existing?.status == DownloadStatus.COMPLETED) "Saved locally on device" else "Stream from Telegram",
                    icon = Icons.Rounded.PlayArrow,
                    tint = Color(0xFF3B82F6),
                    onClick = onPlay,
                )

                when (existing?.status) {
                    DownloadStatus.COMPLETED -> {
                        ActionRow(
                            label = "Manage in Downloads",
                            subtitle = "Export to Downloads/Aether Stream or delete",
                            icon = Icons.Rounded.Download,
                            tint = Color(0xFF10B981),
                            onClick = onOpenDownloads,
                        )
                        ActionRow(
                            label = "Delete Offline Copy",
                            subtitle = "Free ${dm.formatBytes(existing.totalBytes)}",
                            icon = Icons.Rounded.Delete,
                            tint = Color(0xFFF87171),
                            onClick = {
                                dm.cancelAndDelete(item.key)
                                Toast.makeText(ctx, "Deleted offline download", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            },
                        )
                    }
                    DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED, DownloadStatus.PAUSED, DownloadStatus.PAUSED_FOR_STREAM -> {
                        val pct = (existing.progressFraction * 100f).toInt()
                        ActionRow(
                            label = "View in Downloads ($pct%)",
                            subtitle = existing.status.name.lowercase().replace('_', ' '),
                            icon = Icons.Rounded.Download,
                            tint = Color(0xFF10B981),
                            onClick = onOpenDownloads,
                        )
                    }
                    else -> {
                        ActionRow(
                            label = "Download for Offline",
                            subtitle = if (sizeStr.isNotBlank()) "Save privately ($sizeStr)" else "Save privately in app",
                            icon = Icons.Rounded.Download,
                            tint = Color(0xFF10B981),
                            onClick = {
                                val res = dm.enqueue(item)
                                res.onSuccess {
                                    Toast.makeText(ctx, "Added to Downloads", Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                }.onFailure { err ->
                                    Toast.makeText(ctx, err.message ?: "Cannot start download", Toast.LENGTH_LONG).show()
                                }
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = Palette.Muted) }
        },
    )
}

@Composable
private fun DownloadsScreen(
    isTv: Boolean,
    st: MainUiState,
    vm: AetherViewModel,
    onPlayQueue: (List<MediaItem>, Int) -> Unit,
    onBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val dm = com.aetherstream.app.AetherApp.instance.downloadManager
    val records by dm.records.collectAsState()
    val scope = rememberCoroutineScope()
    var exportingKey by remember { mutableStateOf<String?>(null) }

    val activeList = remember(records) { records.filter { it.status != DownloadStatus.COMPLETED } }
    val completedList = remember(records) { records.filter { it.status == DownloadStatus.COMPLETED } }
    val usedBytes = remember(records) { dm.getTotalDownloadedBytes() }
    val freeBytes = remember(records) { dm.getFreeStorageBytes() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
            .padding(horizontal = if (isTv) 32.dp else 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.tvFocusRing(CircleShape, 1.04f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.Text)
                }
                Column {
                    Text("Downloads", color = Palette.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${dm.formatBytes(usedBytes)} saved • ${dm.formatBytes(freeBytes)} free",
                        color = Palette.Muted,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (records.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = Palette.Muted, modifier = Modifier.size(44.dp))
                    Text("No offline downloads yet", color = Palette.Text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Long-press any movie on Home or in a Channel to download it.",
                        color = Palette.Muted,
                        fontSize = 13.sp,
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 36.dp),
                modifier = Modifier.fillMaxSize().focusGroup(),
            ) {
                if (activeList.isNotEmpty()) {
                    item(key = "hdr_active") {
                        Text("Active & Queued (${activeList.size})", color = Palette.Muted, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                    items(activeList, key = { "act_${it.key}" }) { rec ->
                        val pct = (rec.progressFraction * 100f).toInt()
                        val statusText = when (rec.status) {
                            DownloadStatus.DOWNLOADING -> "Downloading • $pct% (${dm.formatBytes(rec.downloadedBytes)} / ${dm.formatBytes(rec.totalBytes)})"
                            DownloadStatus.QUEUED -> "Queued • waiting in line"
                            DownloadStatus.PAUSED -> "Paused • $pct%"
                            DownloadStatus.PAUSED_FOR_STREAM -> "Paused while streaming • $pct%"
                            DownloadStatus.FAILED -> rec.errorMessage ?: "Download failed"
                            DownloadStatus.COMPLETED -> "Completed"
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSurface(RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(rec.title, color = Palette.Text, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                statusText,
                                color = if (rec.status == DownloadStatus.FAILED) Color(0xFFFCA5A5) else Palette.Muted,
                                fontSize = 12.sp,
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0x2AFFFFFF)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(rec.progressFraction)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFF10B981)),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val isPausedOrFailed = rec.status == DownloadStatus.PAUSED || rec.status == DownloadStatus.FAILED
                                Row(
                                    modifier = Modifier
                                        .tvFocusRing(RoundedCornerShape(12.dp), 1.04f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Palette.CardElevated)
                                        .clickable { if (isPausedOrFailed) dm.resume(rec.key) else dm.pause(rec.key) }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        if (isPausedOrFailed) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = null,
                                        tint = Palette.Text,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(if (isPausedOrFailed) "Resume" else "Pause", color = Palette.Text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(
                                    modifier = Modifier
                                        .tvFocusRing(RoundedCornerShape(12.dp), 1.04f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x26EF4444))
                                        .clickable { dm.cancelAndDelete(rec.key) }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
                                    Text("Cancel", color = Color(0xFFFCA5A5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                if (completedList.isNotEmpty()) {
                    item(key = "hdr_done") {
                        Spacer(Modifier.height(4.dp))
                        Text("Downloaded (${completedList.size})", color = Palette.Muted, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                    val completedItems = completedList.map { it.toMediaItem() }
                    itemsIndexed(completedList, key = { _, it -> "done_${it.key}" }) { idx, rec ->
                        val isExporting = exportingKey == rec.key
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSurface(RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Palette.Card),
                                ) {
                                    val thumb = rec.thumbFileId?.let { st.thumbsByFileId[it] }
                                    val cover = if (rec.key.substringBefore('_').toLongOrNull()?.let { st.showTmdbMediaThumb(it) } ?: st.tmdbMediaThumbnails) st.mediaCoversByKey[rec.key] else null
                                    when {
                                        cover != null -> AsyncImage(cover, contentDescription = rec.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                        thumb != null -> AsyncImage(File(thumb), contentDescription = rec.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                        else -> VideoGlowPlaceholder(Modifier.fillMaxSize())
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(rec.title, color = Palette.Text, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    val exportedTag = if (!rec.exportedPublicName.isNullOrBlank()) " • In Downloads/Aether Stream" else ""
                                    Text(
                                        "${dm.formatBytes(rec.totalBytes)} • Offline Ready$exportedTag",
                                        color = Color(0xFF34D399),
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().focusGroup(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .tvFocusRing(RoundedCornerShape(12.dp), 1.04f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Palette.PillWhite)
                                        .clickable { onPlayQueue(completedItems, idx) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Palette.PillDarkText, modifier = Modifier.size(16.dp))
                                    Text("Play", color = Palette.PillDarkText, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }

                                Row(
                                    modifier = Modifier
                                        .tvFocusRing(RoundedCornerShape(12.dp), 1.04f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Palette.CardElevated)
                                        .clickable(enabled = !isExporting) {
                                            exportingKey = rec.key
                                            scope.launch {
                                                val res = dm.exportToPublicDownloads(rec.key)
                                                exportingKey = null
                                                res.onSuccess { dest ->
                                                    Toast.makeText(ctx, "Saved to $dest", Toast.LENGTH_LONG).show()
                                                }.onFailure { err ->
                                                    Toast.makeText(ctx, err.message ?: "Export failed", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (isExporting) {
                                        CircularProgressIndicator(color = Palette.Text, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                                    } else {
                                        Icon(Icons.Rounded.Share, contentDescription = null, tint = Palette.Text, modifier = Modifier.size(15.dp))
                                    }
                                    Text(
                                        if (isExporting) "Saving..." else "Save to Public",
                                        color = Palette.Text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .tvFocusRing(RoundedCornerShape(12.dp), 1.04f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x26EF4444))
                                        .clickable {
                                            dm.cancelAndDelete(rec.key)
                                            Toast.makeText(ctx, "Deleted offline movie", Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(15.dp))
                                    Text("Delete", color = Color(0xFFFCA5A5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelPfpStudioDialog(
    isTv: Boolean,
    channel: ChannelInfo,
    vm: AetherViewModel,
    onDismiss: () -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember(channel.chatId) { mutableStateOf(vm.cleanChannelTitleForSearch(channel.title)) }
    var results by remember { mutableStateOf<List<com.aetherstream.app.tmdb.TmdbTitle>>(emptyList()) }
    var selected by remember { mutableStateOf<com.aetherstream.app.tmdb.TmdbTitle?>(null) }
    var posterOptions by remember { mutableStateOf<List<com.aetherstream.app.tmdb.TmdbPosterOption>>(emptyList()) }
    var selectedPosterPath by remember { mutableStateOf<String?>(null) }
    var isLoadingPosters by remember { mutableStateOf(false) }
    var edgeStyle by remember { mutableStateOf(PfpEdgeStyle.FEATHERED) }
    var rawPoster by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var previewBmp by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var isRendering by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var statusError by remember { mutableStateOf<String?>(null) }
    val detectedSeason = remember(channel.title, query) {
        vm.extractSeasonNumber(query) ?: vm.extractSeasonNumber(channel.title)
    }

    fun runSearch() {
        val q = query.trim()
        if (q.isBlank()) return
        scope.launch {
            isSearching = true
            statusError = null
            val list = vm.searchTmdbPostersForChannel(q)
            results = list
            selected = list.firstOrNull()
            if (list.isEmpty()) {
                posterOptions = emptyList()
                selectedPosterPath = null
                statusError = "No TMDB posters found for \"$q\""
            }
            isSearching = false
        }
    }

    LaunchedEffect(channel.chatId) { runSearch() }

    LaunchedEffect(selected?.id, selected?.mediaType) {
        val item = selected
        if (item == null) {
            posterOptions = emptyList()
            selectedPosterPath = null
            return@LaunchedEffect
        }
        selectedPosterPath = item.posterPath
        posterOptions = emptyList()
        isLoadingPosters = true
        val opts = vm.getTmdbPosterOptions(item)
        posterOptions = opts
        val seasonMatch = detectedSeason?.let { sn -> opts.firstOrNull { it.seasonNumber == sn } }
        selectedPosterPath = seasonMatch?.posterPath ?: opts.firstOrNull()?.posterPath ?: item.posterPath
        isLoadingPosters = false
    }

    LaunchedEffect(selectedPosterPath) {
        val path = selectedPosterPath
        if (path.isNullOrBlank()) {
            rawPoster = null
            previewBmp = null
            return@LaunchedEffect
        }
        isRendering = true
        rawPoster = ChannelPfpGenerator.fetchPosterBitmap(path)
        isRendering = false
    }

    LaunchedEffect(rawPoster, edgeStyle) {
        val src = rawPoster ?: run {
            previewBmp = null
            return@LaunchedEffect
        }
        isRendering = true
        previewBmp = ChannelPfpGenerator.buildSquarePfp(src, edgeStyle)
        isRendering = false
    }

    AlertDialog(
        onDismissRequest = { if (!isUploading) onDismiss() },
        containerColor = Palette.CardElevated,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Channel Poster PFP", color = Palette.Text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    "1:1 blurred-side square • zero crop in 2:3 cards",
                    color = Palette.Muted,
                    fontSize = 12.sp,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search TMDB title...", color = Palette.Muted, fontSize = 12.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Palette.Card,
                            unfocusedContainerColor = Palette.Card,
                            focusedBorderColor = Palette.PillWhite,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Palette.Text,
                            unfocusedTextColor = Palette.Text,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { runSearch() },
                        modifier = Modifier
                            .then(if (isTv) Modifier.tvFocusRing(CircleShape, 1.06f) else Modifier)
                            .clip(CircleShape)
                            .background(Palette.Card),
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Palette.Text)
                    }
                }

                // Live 1:1 Square Preview
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Palette.Card),
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = previewBmp
                    when {
                        isSearching || isRendering -> CircularProgressIndicator(color = Palette.PillWhite, modifier = Modifier.size(28.dp))
                        bmp != null -> androidx.compose.foundation.Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "1:1 PFP Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        else -> Text(statusError ?: "Select a poster", color = Palette.Muted, fontSize = 12.sp)
                    }
                }

                // Feathered vs Crisp toggle
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Palette.Card)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PfpEdgeStyle.entries.forEach { st ->
                        val active = edgeStyle == st
                        Box(
                            modifier = Modifier
                                .then(if (isTv) Modifier.tvFocusRing(CircleShape, 1.04f) else Modifier)
                                .clip(CircleShape)
                                .background(if (active) Palette.PillWhite else Color.Transparent)
                                .clickable { edgeStyle = st }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                st.label,
                                color = if (active) Palette.PillDarkText else Palette.Muted,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }

                // Season & Alternate covers for selected title
                if (posterOptions.size > 1) {
                    Text(
                        if (selected?.isTv == true) "Seasons & Covers" else "Alternate Covers",
                        color = Palette.Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(posterOptions, key = { it.posterPath }) { opt ->
                            val isSel = selectedPosterPath == opt.posterPath
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .aspectRatio(2f / 3f)
                                    .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(10.dp), 1.05f) else Modifier)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (isSel) 2.dp else 0.dp,
                                        color = if (isSel) Palette.PillWhite else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable { selectedPosterPath = opt.posterPath },
                            ) {
                                AsyncImage(
                                    model = "https://image.tmdb.org/t/p/w185${opt.posterPath}",
                                    contentDescription = opt.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.72f))
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        opt.label,
                                        color = Color.White,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                } else if (isLoadingPosters) {
                    Text("Loading season covers...", color = Palette.Muted, fontSize = 11.sp)
                }

                // Poster picker strip
                if (results.size > 1) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(results.take(10), key = { "${it.mediaType}_${it.id}" }) { item ->
                            val isSel = selected?.id == item.id && selected?.mediaType == item.mediaType
                            Box(
                                modifier = Modifier
                                    .width(58.dp)
                                    .aspectRatio(2f / 3f)
                                    .then(if (isTv) Modifier.tvFocusRing(RoundedCornerShape(10.dp), 1.05f) else Modifier)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (isSel) 2.dp else 0.dp,
                                        color = if (isSel) Palette.PillWhite else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable { selected = item },
                            ) {
                                AsyncImage(
                                    model = "https://image.tmdb.org/t/p/w185${item.posterPath}",
                                    contentDescription = item.displayTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }

                if (statusError != null && previewBmp != null) {
                    Text(statusError.orEmpty(), color = Color(0xFFFCA5A5), fontSize = 11.5.sp)
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isUploading, onClick = onDismiss) {
                Text("Cancel", color = Palette.Muted)
            }
        },
        confirmButton = {
            Button(
                enabled = previewBmp != null && !isUploading && !isRendering,
                colors = ButtonDefaults.buttonColors(containerColor = Palette.PillWhite),
                shape = RoundedCornerShape(18.dp),
                onClick = {
                    val bmp = previewBmp ?: return@Button
                    scope.launch {
                        isUploading = true
                        statusError = null
                        val file = ChannelPfpGenerator.savePfpToCache(ctx, channel.chatId, bmp)
                        val res = vm.uploadChannelPfp(channel.chatId, file.absolutePath)
                        isUploading = false
                        res.onSuccess {
                            Toast.makeText(ctx, "Channel PFP updated on Telegram", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        }.onFailure { err ->
                            statusError = err.message ?: "Failed to update channel PFP"
                        }
                    }
                },
            ) {
                if (isUploading) {
                    CircularProgressIndicator(color = Palette.PillDarkText, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                } else {
                    Text("Set as PFP", color = Palette.PillDarkText, fontWeight = FontWeight.Bold)
                }
            }
        },
    )
}