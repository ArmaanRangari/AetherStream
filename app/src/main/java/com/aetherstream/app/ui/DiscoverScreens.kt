package com.aetherstream.app.ui
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.widthIn
import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.delay
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.aetherstream.app.tmdb.TmdbDetailResponse
import com.aetherstream.app.tmdb.TmdbTitle
import java.io.File

private class ExploreFocusRestore(
    val getLastKey: () -> String?,
    val setLastKey: (String) -> Unit,
    val requester: FocusRequester,
)

private val LocalExploreRestore = androidx.compose.runtime.staticCompositionLocalOf<ExploreFocusRestore?> { null }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExploreTabScreen(isTv: Boolean, st: MainUiState, vm: AetherViewModel, primaryFocus: FocusRequester? = null) {
    var searchOpen by remember { mutableStateOf(false) }
    var justClosedSearch by remember { mutableStateOf(false) }
    val activeSub = when (st.discoverTab) {
        "Highlights", "Best Of" -> st.discoverTab
        else -> "Explore"
    }

    if (searchOpen) {
        ExploreSearchOverlay(
            isTv = isTv,
            st = st,
            vm = vm,
            onClose = {
                searchOpen = false
                justClosedSearch = true
                vm.searchTmdb("")
            },
        )
        return
    }

    val heroList = when (activeSub) {
        "Highlights" -> (st.upcomingMovies.take(4) + st.topRatedMovies.take(4)).distinctBy { it.id }
        "Best Of" -> (st.topRatedMovies.take(5) + st.topRatedShows.take(3)).distinctBy { it.id }
        else -> st.trendingAll.take(10).ifEmpty { st.popularMovies.take(10) }
    }

    val scrollState = rememberScrollState()
    val avatarPath = st.userProfile.photoFileId?.let { st.thumbsByFileId[it] }
    val searchBtnFocus = remember { FocusRequester() }
    val heroCtaFocus = remember(primaryFocus) { primaryFocus ?: FocusRequester() }
    var heroCtaFocused by remember { mutableStateOf(false) }
    var searchBtnFocused by remember { mutableStateOf(false) }
    var focusedHeroThumbIdx by remember { mutableIntStateOf(-1) }
    val heroFocusFlags = remember { booleanArrayOf(false, false, false) }
    val defaultBringIntoView = LocalBringIntoViewSpec.current
    val tvVerticalBringIntoView = remember(isTv, defaultBringIntoView, scrollState) {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
                if (isTv && (heroFocusFlags[0] || heroFocusFlags[1] || heroFocusFlags[2])) {
                    return -scrollState.value.toFloat()
                }
                return defaultBringIntoView.calculateScrollDistance(offset, size, containerSize)
            }
        }
    }
    var didAutoFocusExplore by remember { mutableStateOf(false) }
    LaunchedEffect(isTv, heroList.isNotEmpty()) {
        if (isTv && heroList.isNotEmpty() && !didAutoFocusExplore) {
            androidx.compose.runtime.withFrameNanos { }
            delay(80)
            if (runCatching { heroCtaFocus.requestFocus() }.isSuccess) {
                didAutoFocusExplore = true
            }
        }
    }
    var lastOpenedExploreKey by remember { mutableStateOf<String?>(null) }
    val restoreExploreFocus = remember { FocusRequester() }
    val exploreRestore = remember {
        ExploreFocusRestore(
            getLastKey = { lastOpenedExploreKey },
            setLastKey = { lastOpenedExploreKey = it },
            requester = restoreExploreFocus,
        )
    }
    var prevExploreOverlay by remember { mutableStateOf(st.overlay) }
    LaunchedEffect(st.overlay) {
        val returned = prevExploreOverlay != OverlayScreen.None && st.overlay == OverlayScreen.None
        prevExploreOverlay = st.overlay
        if (isTv && returned) {
            val target = when (lastOpenedExploreKey) {
                null, "hero" -> heroCtaFocus
                "search" -> searchBtnFocus
                else -> restoreExploreFocus
            }
            androidx.compose.runtime.withFrameNanos { }
            delay(60)
            runCatching { target.requestFocus() }
            delay(140)
            runCatching { target.requestFocus() }
        }
    }
    LaunchedEffect(isTv, justClosedSearch) {
        if (isTv && justClosedSearch) {
            justClosedSearch = false
            androidx.compose.runtime.withFrameNanos { }
            delay(60)
            runCatching { searchBtnFocus.requestFocus() }
        }
    }
    LaunchedEffect(isTv, heroCtaFocused, searchBtnFocused) {
        if (isTv && heroCtaFocused) lastOpenedExploreKey = "hero"
        else if (isTv && searchBtnFocused) lastOpenedExploreKey = "search"
    }
    // Hero vertical pinning is handled natively by tvVerticalBringIntoView (zero frame-fighting flicker)

    androidx.compose.runtime.CompositionLocalProvider(
        LocalExploreRestore provides exploreRestore,
        LocalBringIntoViewSpec provides tvVerticalBringIntoView,
    ) {
    Box(modifier = Modifier.fillMaxSize().background(if (isTv) Color(0xFF0A0D14) else Color(0xFF000000))) {
        if (st.isLoadingDiscover && heroList.isEmpty() && st.popularMovies.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (heroList.isEmpty() && st.popularMovies.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Unable to load Explore", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Check internet/DNS or retry", color = Palette.Muted, fontSize = 13.sp)
                    Button(
                        onClick = { vm.loadDiscover("All") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.tvFocusRing(RoundedCornerShape(22.dp), 1.04f),
                    ) { Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold) }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
            ) {
                // Full-bleed tall Hero Pager
                if (heroList.isNotEmpty()) {
                    if (isTv) {
                        val tvHeroItems = heroList
                        var tvHeroIndex by remember(activeSub, tvHeroItems.size) { mutableIntStateOf(0) }
                        val thumbListState = androidx.compose.foundation.lazy.rememberLazyListState()
                        val activeThumbFocus = remember { FocusRequester() }
                        LaunchedEffect(tvHeroItems.size, activeSub, focusedHeroThumbIdx) {
                            if (tvHeroItems.size <= 1 || focusedHeroThumbIdx >= 0) return@LaunchedEffect
                            while (true) {
                                delay(5500L)
                                tvHeroIndex = (tvHeroIndex + 1) % tvHeroItems.size
                            }
                        }
                        val safeIdx = tvHeroIndex.coerceIn(0, tvHeroItems.lastIndex)
                        LaunchedEffect(safeIdx) {
                            runCatching { thumbListState.animateScrollToItem((safeIdx - 2).coerceAtLeast(0)) }
                        }
                        val item = tvHeroItems[safeIdx]

                        val jioHeroGrad = remember { Brush.horizontalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF7C3AED))) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(420.dp),
                        ) {
                            androidx.compose.animation.Crossfade(
                                targetState = item,
                                label = "tvHeroBackdrop",
                                modifier = Modifier.fillMaxSize(),
                            ) { heroItem ->
                                val bgPath = heroItem.backdropPath ?: heroItem.posterPath
                                if (!bgPath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = "https://image.tmdb.org/t/p/w1280$bgPath",
                                        contentDescription = heroItem.displayTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            // JioHotstar cinema left & bottom scrims fading into #0A0D14
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            0.0f to Color(0xF50A0D14),
                                            0.38f to Color(0xB30A0D14),
                                            0.68f to Color(0x260A0D14),
                                            1.0f to Color(0x180A0D14),
                                        ),
                                    ),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color(0x440A0D14),
                                            0.30f to Color.Transparent,
                                            0.68f to Color(0x780A0D14),
                                            0.90f to Color(0xF00A0D14),
                                            1.0f to Color(0xFF0A0D14),
                                        ),
                                    ),
                            )

                            // Bottom-left: metadata, big title, overview, and JioHotstar gradient CTA + Search pill
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 88.dp, end = 36.dp, bottom = 26.dp)
                                    .widthIn(max = 520.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0x33FFFFFF))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = when (activeSub) {
                                                "Highlights" -> "#${safeIdx + 1} HIGHLIGHT"
                                                "Best Of" -> "#${safeIdx + 1} TOP RATED"
                                                else -> "#${safeIdx + 1} TRENDING"
                                            },
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.7.sp,
                                        )
                                    }
                                    val typeStr = if (item.isTv) "SERIES" else "MOVIE"
                                    val metaLine = if (item.displayYear.isNotBlank()) "$typeStr \u2022 ${item.displayYear}" else typeStr
                                    Text(metaLine, color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    if (item.voteAverage > 0.0) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(13.dp))
                                            Text("%.1f".format(item.voteAverage), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Text(
                                    text = item.displayTitle,
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    lineHeight = 36.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                if (!item.overview.isNullOrBlank()) {
                                    Text(
                                        text = item.overview,
                                        color = Color(0xFFC2CAD8),
                                        fontSize = 13.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 18.sp,
                                    )
                                }

                                Spacer(Modifier.height(4.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .focusRequester(heroCtaFocus)
                                            .focusProperties { right = searchBtnFocus }
                                            .onFocusChanged {
                                                heroFocusFlags[0] = it.isFocused
                                                heroCtaFocused = it.isFocused
                                            }
                                            .graphicsLayer {
                                                val s = if (heroCtaFocused) 1.06f else 1f
                                                scaleX = s
                                                scaleY = s
                                            }
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (heroCtaFocused) Brush.horizontalGradient(listOf(Color.White, Color.White)) else jioHeroGrad)
                                            .border(
                                                width = if (heroCtaFocused) 2.dp else 0.dp,
                                                color = if (heroCtaFocused) Color.White else Color.Transparent,
                                                shape = RoundedCornerShape(10.dp),
                                            )
                                            .clickable { vm.openTmdbTitle(item) }
                                            .padding(horizontal = 22.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        val ctaFg = if (heroCtaFocused) Color(0xFF0A0D14) else Color.White
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ctaFg, modifier = Modifier.size(20.dp))
                                        Text("View Details", color = ctaFg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Row(
                                        modifier = Modifier
                                            .focusRequester(searchBtnFocus)
                                            .focusProperties {
                                                left = heroCtaFocus
                                                if (tvHeroItems.isNotEmpty()) right = activeThumbFocus
                                            }
                                            .onFocusChanged {
                                                heroFocusFlags[1] = it.isFocused
                                                searchBtnFocused = it.isFocused
                                            }
                                            .graphicsLayer {
                                                val s = if (searchBtnFocused) 1.05f else 1f
                                                scaleX = s
                                                scaleY = s
                                            }
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (searchBtnFocused) Color.White else Color(0x28FFFFFF))
                                            .border(1.dp, if (searchBtnFocused) Color.White else Color(0x38FFFFFF), RoundedCornerShape(10.dp))
                                            .clickable { searchOpen = true }
                                            .padding(horizontal = 16.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        val sFg = if (searchBtnFocused) Color(0xFF0A0D14) else Color.White
                                        Icon(Icons.Rounded.Search, contentDescription = "Search TMDB", tint = sFg, modifier = Modifier.size(18.dp))
                                        Text("Search TMDB", color = sFg, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            // Bottom-right scrollable 10-card thumbnail strip (restore default spec for horizontal scroll)
                            androidx.compose.runtime.CompositionLocalProvider(LocalBringIntoViewSpec provides defaultBringIntoView) {
                                LazyRow(
                                    state = thumbListState,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 32.dp, bottom = 24.dp)
                                        .width(368.dp)
                                        .focusGroup(),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    itemsIndexed(
                                        tvHeroItems,
                                        key = { idx, it -> "hero_th_${idx}_${it.mediaType}_${it.id}" },
                                    ) { idx, hItem ->
                                        val isSel = idx == safeIdx
                                        val isThumbFocused = focusedHeroThumbIdx == idx
                                        val thumbPath = hItem.backdropPath ?: hItem.posterPath
                                        Box(
                                            modifier = Modifier
                                                .size(width = 64.dp, height = 38.dp)
                                                .then(if (isSel) Modifier.focusRequester(activeThumbFocus) else Modifier)
                                                .focusProperties {
                                                    if (idx == 0) left = searchBtnFocus
                                                    if (idx == tvHeroItems.lastIndex) right = FocusRequester.Cancel
                                                }
                                                .graphicsLayer {
                                                    val s = if (isThumbFocused) 1.12f else if (isSel) 1.05f else 1f
                                                    scaleX = s
                                                    scaleY = s
                                                }
                                                .clip(RoundedCornerShape(7.dp))
                                                .border(
                                                    width = if (isThumbFocused || isSel) 2.dp else 1.dp,
                                                    color = if (isThumbFocused || isSel) Color.White else Color(0x44FFFFFF),
                                                    shape = RoundedCornerShape(7.dp),
                                                )
                                                .background(Color(0xFF141A29))
                                                .onFocusChanged {
                                                    if (it.isFocused) {
                                                        heroFocusFlags[2] = true
                                                        focusedHeroThumbIdx = idx
                                                        tvHeroIndex = idx
                                                    } else if (focusedHeroThumbIdx == idx) {
                                                        heroFocusFlags[2] = false
                                                        focusedHeroThumbIdx = -1
                                                    }
                                                }
                                                .clickable { vm.openTmdbTitle(hItem) },
                                        ) {
                                            if (!thumbPath.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = "https://image.tmdb.org/t/p/w300$thumbPath",
                                                    contentDescription = hItem.displayTitle,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer { alpha = if (isSel || isThumbFocused) 1f else 0.55f },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    } else {
                    val pager = rememberPagerState(pageCount = { heroList.size })
                    LaunchedEffect(pager, heroList.size, activeSub) {
                        if (heroList.size <= 1) return@LaunchedEffect
                        while (true) {
                            delay(4500L)
                            if (!pager.isScrollInProgress && !(isTv && heroCtaFocused)) {
                                val next = (pager.currentPage + 1) % heroList.size
                                pager.animateScrollToPage(next)
                            }
                        }
                    }
                    LaunchedEffect(isTv, heroCtaFocused, pager.currentPage) {
                        if (isTv && heroCtaFocused) {
                            delay(40)
                            scrollState.animateScrollTo(0)
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(if (isTv) 295.dp else 540.dp)) {
                        HorizontalPager(
                            state = pager,
                            modifier = Modifier.fillMaxSize(),
                        ) { page ->
                            val item = heroList[page]
                            val imgPath = if (isTv) (item.backdropPath ?: item.posterPath) else (item.posterPath ?: item.backdropPath)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(if (!isTv) Modifier.clickable { vm.openTmdbTitle(item) } else Modifier),
                            ) {
                                if (!imgPath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = "https://image.tmdb.org/t/p/w780$imgPath",
                                        contentDescription = item.displayTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                // Top & Bottom smooth gradient into pure black
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                0.0f to Color(0xAA000000),
                                                0.22f to Color(0x18000000),
                                                0.55f to Color(0x44000000),
                                                0.82f to Color(0xE6000000),
                                                1.0f to Color(0xFF000000),
                                            ),
                                        ),
                                )

                                // #1 TRENDING & Rating pills below header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .statusBarsPadding()
                                        .padding(top = if (isTv) 14.dp else 66.dp, start = 18.dp, end = 18.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color(0x99121620))
                                            .border(0.75.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFF4D6D)))
                                        Text(
                                            text = when (activeSub) {
                                                "Highlights" -> "#${page + 1} HIGHLIGHT"
                                                "Best Of" -> "#${page + 1} TOP RATED"
                                                else -> "#${page + 1} TRENDING"
                                            },
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp,
                                        )
                                    }

                                    if (item.voteAverage > 0.0) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(Color(0x99121620))
                                                .border(0.75.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(13.dp))
                                            Text("%.1f".format(item.voteAverage), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                // Bottom-left title, overview, and View Details CTA
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    val typeStr = if (item.isTv) "SERIES" else "MOVIE"
                                    val metaLine = if (item.displayYear.isNotBlank()) "$typeStr  •  ${item.displayYear}" else typeStr
                                    Text(
                                        text = metaLine,
                                        color = Color(0xFFD1D5DB),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp,
                                    )
                                    Text(
                                        text = item.displayTitle,
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 32.sp,
                                    )
                                    if (!item.overview.isNullOrBlank()) {
                                        Text(
                                            text = item.overview,
                                            color = Color(0xFFB8C0CC),
                                            fontSize = 13.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 18.sp,
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    var btnFocused by remember { mutableStateOf(false) }
                                    Row(
                                        modifier = Modifier
                                            .then(
                                                if (isTv && page == pager.currentPage) {
                                                    Modifier
                                                        .focusRequester(heroCtaFocus)
                                                        .focusProperties { up = searchBtnFocus }
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .onFocusChanged {
                                                btnFocused = it.isFocused
                                                if (page == pager.currentPage) heroCtaFocused = it.isFocused
                                            }
                                            .graphicsLayer {
                                                val s = if (isTv && btnFocused) 1.07f else 1f
                                                scaleX = s
                                                scaleY = s
                                            }
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(if (isTv && btnFocused) Palette.Accent else Color.White)
                                            .then(
                                                if (isTv && btnFocused) {
                                                    Modifier.border(2.5.dp, Color.White, RoundedCornerShape(24.dp))
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .clickable { vm.openTmdbTitle(item) }
                                            .padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        val ctaFg = if (isTv && btnFocused) Color.White else Color.Black
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ctaFg, modifier = Modifier.size(18.dp))
                                        Text("View Details", color = ctaFg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Centered dot pager indicator
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 18.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(heroList.size) { i ->
                            val active = i == pager.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(if (active) 20.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) Color.White else Color(0x55FFFFFF)),
                            )
                        }
                    }
                    }
                }
                /* tvExploreRowsInset */
                Column(modifier = Modifier.fillMaxWidth().padding(start = if (isTv) 76.dp else 0.dp)) {


                // Clean Poster Rails
                Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                    when (activeSub) {
                        "Highlights" -> {
                            if (st.upcomingMovies.isNotEmpty()) ExploreRail("Upcoming Movies", st.upcomingMovies, isTv, vm::openTmdbTitle)
                            if (st.trendingAll.isNotEmpty()) ExploreRail("Trending This Week", st.trendingAll, isTv, vm::openTmdbTitle)
                            if (st.popularShows.isNotEmpty()) ExploreRail("Popular TV Shows", st.popularShows, isTv, vm::openTmdbTitle)
                        }
                        "Best Of" -> {
                            if (st.topRatedMovies.isNotEmpty()) ExploreRail("Best Of Movies", st.topRatedMovies, isTv, vm::openTmdbTitle)
                            if (st.topRatedShows.isNotEmpty()) ExploreRail("Best Of Series", st.topRatedShows, isTv, vm::openTmdbTitle)
                            if (st.popularMovies.isNotEmpty()) ExploreRail("Fan Favorites", st.popularMovies, isTv, vm::openTmdbTitle)
                        }
                        else -> {
                            if (st.popularMovies.isNotEmpty()) ExploreRail("Popular Movies", st.popularMovies, isTv, vm::openTmdbTitle)
                            val nextWatch = (st.popularShows.take(6) + st.topRatedMovies.take(6)).distinctBy { it.id }
                            if (nextWatch.isNotEmpty()) ExploreRail("Your Next Watch", nextWatch, isTv, vm::openTmdbTitle)
                            if (st.popularShows.isNotEmpty()) ExploreRail("Popular TV Shows", st.popularShows, isTv, vm::openTmdbTitle)
                            if (st.topRatedMovies.isNotEmpty()) ExploreRail("Top Rated Movies", st.topRatedMovies, isTv, vm::openTmdbTitle)
                            if (st.upcomingMovies.isNotEmpty()) ExploreRail("Upcoming Movies", st.upcomingMovies, isTv, vm::openTmdbTitle)
                        }
                    }
                }

                Spacer(Modifier.height(if (isTv) 80.dp else 168.dp))
            
                }
            }
        }

        // Floating transparent top header OVER the hero (phone only; TV uses in-flow header above hero)
        if (!isTv) Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color(0x99000000), Color.Transparent)),
                )
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Explore", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Movies, series & stars", color = Color(0xFFB8C0CC), fontSize = 11.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x66121620))
                        .border(0.75.dp, Color(0x33FFFFFF), CircleShape)
                        .tvFocusRing(CircleShape)
                        .clickable { searchOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1F273B))
                        .border(1.dp, Color(0x44FFFFFF), CircleShape)
                        .tvFocusRing(CircleShape)
                        .clickable { vm.selectTab(AppTab.PROFILE) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (avatarPath != null) {
                        AsyncImage(File(avatarPath), contentDescription = "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Swipeable floating sub-nav pill (Explore | Highlights | Best Of) above bottom bar
        if (!isTv) {
            ExploreSubNavBar(
                activeSub = activeSub,
                onSelect = vm::selectExploreFilter,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 80.dp),
            )
        }
    }
    }
}

@Composable
private fun ExploreSubNavBar(
    activeSub: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember {
        listOf(
            "Explore" to Icons.Rounded.Explore,
            "Highlights" to Icons.Rounded.AutoAwesome,
            "Best Of" to Icons.Rounded.EmojiEvents,
        )
    }
    val selectedIndex = items.indexOfFirst { it.first == activeSub }.coerceAtLeast(0)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var innerWidthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragHoverIndex by remember { mutableIntStateOf(selectedIndex) }
    val pillX = remember { Animatable(0f) }

    val slotWidthPx = if (innerWidthPx > 0f) innerWidthPx / items.size else 0f
    LaunchedEffect(selectedIndex, slotWidthPx) {
        if (!isDragging && slotWidthPx > 0f) {
            pillX.animateTo(
                targetValue = selectedIndex * slotWidthPx,
                animationSpec = spring(stiffness = 780f, dampingRatio = 0.84f),
            )
        }
    }
    val pillScale by animateFloatAsState(
        targetValue = if (isDragging) 1.05f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.75f),
        label = "subNavScale",
    )

    Box(
        modifier = modifier
            .width(284.dp)
            .height(40.dp)
            .glassFloatingBar(RoundedCornerShape(22.dp))
            .padding(3.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged {
                    val w = it.width.toFloat()
                    if (w > 0f && innerWidthPx == 0f) {
                        scope.launch { pillX.snapTo(currentSelectedIndex * (w / items.size)) }
                    }
                    innerWidthPx = w
                }
                .pointerInput(items.size) {
                    detectTapGestures { offset ->
                        val sw = if (innerWidthPx > 0f) innerWidthPx / items.size else return@detectTapGestures
                        val idx = (offset.x / sw).toInt().coerceIn(0, items.lastIndex)
                        if (idx != currentSelectedIndex) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        currentOnSelect(items[idx].first)
                    }
                }
                .pointerInput(items.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val sw = if (innerWidthPx > 0f) innerWidthPx / items.size else return@detectHorizontalDragGestures
                            val maxX = (innerWidthPx - sw).coerceAtLeast(0f)
                            isDragging = true
                            scope.launch { pillX.snapTo((offset.x - sw / 2f).coerceIn(0f, maxX)) }
                            val idx = (offset.x / sw).toInt().coerceIn(0, items.lastIndex)
                            dragHoverIndex = idx
                            if (idx != currentSelectedIndex) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val sw = if (innerWidthPx > 0f) innerWidthPx / items.size else return@detectHorizontalDragGestures
                            val maxX = (innerWidthPx - sw).coerceAtLeast(0f)
                            scope.launch { pillX.snapTo((change.position.x - sw / 2f).coerceIn(0f, maxX)) }
                            val idx = (change.position.x / sw).toInt().coerceIn(0, items.lastIndex)
                            if (idx != dragHoverIndex) {
                                dragHoverIndex = idx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            val sw = if (innerWidthPx > 0f) innerWidthPx / items.size else 0f
                            val targetIdx = dragHoverIndex.coerceIn(0, items.lastIndex)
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
                                currentOnSelect(items[targetIdx].first)
                            }
                        },
                        onDragCancel = {
                            val sw = if (innerWidthPx > 0f) innerWidthPx / items.size else 0f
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
                            shape = RoundedCornerShape(18.dp),
                            tint = if (isDragging) Color(0x47FFFFFF) else Color(0x2EFFFFFF),
                            borderWidth = if (isDragging) 1.dp else 0.75.dp,
                        ),
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { idx, (label, icon) ->
                    val active = if (isDragging) idx == dragHoverIndex else idx == selectedIndex
                    Row(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (active) Color.White else Palette.Muted,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            label,
                            color = if (active) Color.White else Palette.Muted,
                            fontSize = 11.5.sp,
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
private fun ExploreSearchOverlay(
    isTv: Boolean,
    st: MainUiState,
    vm: AetherViewModel,
    onClose: () -> Unit,
) {
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val hostView = LocalView.current
    var closingExploreSearch by remember { mutableStateOf(false) }

    val closeExploreSearch: () -> Unit = {
        closingExploreSearch = true
        keyboardController?.hide()
        val imm = hostView.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(hostView.windowToken, 0)
        onClose()
    }

    LaunchedEffect(isTv) {
        if (!isTv) {
            val imm = hostView.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            delay(220)
            repeat(3) { attempt ->
                if (closingExploreSearch) return@LaunchedEffect
                runCatching { searchFocusRequester.requestFocus() }
                keyboardController?.show()
                val target = hostView.findFocus() ?: hostView
                imm?.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT)
                delay(if (attempt == 0) 140 else 180)
                val imeVisible = ViewCompat.getRootWindowInsets(hostView)
                    ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                if (imeVisible) return@LaunchedEffect
            }
        } else {
            delay(120)
            if (!closingExploreSearch) {
                runCatching { searchFocusRequester.requestFocus() }
            }
        }
    }
    androidx.activity.compose.BackHandler { closeExploreSearch() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isTv) Color(0xFF0A0D14) else Color(0xFF000000))
            .statusBarsPadding()
            .padding(
                start = if (isTv) 88.dp else 16.dp,
                end = if (isTv) 36.dp else 16.dp,
                top = if (isTv) 20.dp else 10.dp,
                bottom = 10.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = st.tmdbSearchQuery,
            onValueChange = vm::searchTmdb,
            placeholder = {
                Text(
                    "Search movies & shows...",
                    color = Palette.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                IconButton(
                    onClick = closeExploreSearch,
                    modifier = Modifier.tvFocusRing(CircleShape, 1.04f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            trailingIcon = {
                if (st.tmdbSearchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { vm.searchTmdb("") },
                        modifier = Modifier.tvFocusRing(CircleShape, 1.04f),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Palette.Muted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF141824),
                unfocusedContainerColor = Color(0xFF141824),
                focusedBorderColor = if (isTv) Palette.PillWhite else Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(searchFocusRequester),
        )

        if (st.isLoadingDiscover && st.discoverItems.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            val list = if (st.tmdbSearchQuery.trim().length >= 2) st.discoverItems else st.trendingAll
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (isTv) 5 else 3),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isTv) 14.dp else 10.dp),
                contentPadding = if (isTv) PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 100.dp) else PaddingValues(bottom = 100.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(list, key = { "srch_${it.mediaType}_${it.id}" }) { item ->
                    ExplorePosterCard(item, Modifier.fillMaxWidth()) { vm.openTmdbTitle(item) }
                }
            }
        }
    }
}

@Composable
private fun ExploreRail(
    title: String,
    items: List<TmdbTitle>,
    isTv: Boolean,
    onSelect: (TmdbTitle) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = if (isTv) 12.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(20.dp))
        }
        val restore = LocalExploreRestore.current
        LazyRow(
            modifier = Modifier.fillMaxWidth().focusGroup(),
            contentPadding = if (isTv) PaddingValues(horizontal = 12.dp, vertical = 10.dp) else PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 10.dp),
        ) {
            items(items, key = { "${title}_${it.id}" }) { item ->
                val itemKey = "${title}_${item.id}"
                val isRestoreTarget = isTv && restore != null && restore.getLastKey() == itemKey
                ExplorePosterCard(
                    item = item,
                    modifier = Modifier.width(if (isTv) 140.dp else 118.dp),
                    focusRequester = if (isRestoreTarget) restore?.requester else null,
                ) {
                    restore?.setLastKey(itemKey)
                    onSelect(item)
                }
            }
        }
    }
}

@Composable
private fun ExplorePosterCard(
    item: TmdbTitle,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .tvFocusRing(RoundedCornerShape(12.dp))
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF141824)),
            contentAlignment = Alignment.Center,
        ) {
            if (!item.posterPath.isNullOrBlank()) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w342${item.posterPath}",
                    contentDescription = item.displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Icons.Rounded.Movie, contentDescription = null, tint = Palette.Muted, modifier = Modifier.size(28.dp))
            }
        }
        Text(
            item.displayTitle,
            color = Color(0xFFE5E7EB),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.sp,
        )
    }
}

@Composable
fun MediaDetailScreen(
    detail: TmdbDetailResponse,
    isTvShow: Boolean,
    isTvDevice: Boolean = false,
    onBack: () -> Unit,
    onSearchChannels: () -> Unit,
    onOpenSimilar: (TmdbTitle) -> Unit,
) {
    val context = LocalContext.current
    val matchPct = (detail.voteAverage * 10).toInt().coerceIn(0, 100)
    val studioWithLogos = detail.productionCompanies.filter { !it.logoPath.isNullOrBlank() }
    val openTrailer = {
        detail.trailerYoutubeKey?.let { key ->
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$key")))
        }
    }
    val openTmdb = {
        val seg = if (isTvShow) "tv" else "movie"
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.themoviedb.org/$seg/${detail.id}")))
    }

    if (isTvDevice) {
        val scrollState = rememberScrollState()
        val primaryActionFocus = remember { FocusRequester() }
        var heroHasFocus by remember { mutableStateOf(false) }

        // Only scroll when a focused item is actually off-screen; prevents TV pivot-scroll flicker on hero buttons
        @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
        val noPivotBringIntoViewSpec = remember {
            object : androidx.compose.foundation.gestures.BringIntoViewSpec {
                override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
                    val trailingEdge = offset + size
                    return when {
                        offset >= 0f && trailingEdge <= containerSize -> 0f
                        offset < 0f && trailingEdge > containerSize -> 0f
                        kotlin.math.abs(offset) < kotlin.math.abs(trailingEdge - containerSize) -> offset
                        else -> trailingEdge - containerSize
                    }
                }
            }
        }

        LaunchedEffect(detail.id) {
            scrollState.scrollTo(0)
            androidx.compose.runtime.withFrameNanos { }
            delay(60)
            runCatching { primaryActionFocus.requestFocus() }
        }

        // Smoothly reveal the full top hero when returning UP from More Like This / Cast
        LaunchedEffect(heroHasFocus) {
            if (heroHasFocus && scrollState.value > 0) {
                scrollState.animateScrollTo(0)
            }
        }

        @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides noPivotBringIntoViewSpec,
        ) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B0E17))) {
            val bgPath = detail.backdropPath ?: detail.posterPath
            if (!bgPath.isNullOrBlank()) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w1280$bgPath",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.42f,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x660B0E17), Color(0xCC0B0E17), Color(0xFF0B0E17)),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xE60B0E17), Color(0x990B0E17), Color(0x330B0E17)),
                            ),
                        ),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 42.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Compact widescreen hero sized to fit completely above the fold on 540dp TV
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .width(185.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Palette.Card)
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!detail.posterPath.isNullOrBlank()) {
                            AsyncImage(
                                model = "https://image.tmdb.org/t/p/w500${detail.posterPath}",
                                contentDescription = detail.displayTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(Icons.Rounded.Movie, contentDescription = null, tint = Palette.Muted, modifier = Modifier.size(44.dp))
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (studioWithLogos.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                studioWithLogos.take(2).forEach { comp ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(Color.White.copy(alpha = 0.94f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        AsyncImage(
                                            model = "https://image.tmdb.org/t/p/w185${comp.logoPath}",
                                            contentDescription = comp.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.height(14.dp).width(54.dp),
                                        )
                                    }
                                }
                            }
                        }

                        val logoPath = detail.bestLogoPath
                        if (!logoPath.isNullOrBlank()) {
                            AsyncImage(
                                model = "https://image.tmdb.org/t/p/w500$logoPath",
                                contentDescription = detail.displayTitle,
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.CenterStart,
                                modifier = Modifier.fillMaxWidth(0.58f).heightIn(min = 36.dp, max = 58.dp),
                            )
                        } else {
                            Text(
                                detail.displayTitle,
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (matchPct > 0) {
                                Text("$matchPct% Match", color = Color(0xFF4ADE80), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            if (detail.voteAverage > 0.0) {
                                Text(
                                    "\u2605 ${"%.1f".format(detail.voteAverage)}",
                                    color = Color(0xFFF5C518),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            if (detail.displayYear.isNotBlank()) {
                                Text(detail.displayYear, color = Color(0xFFD1D5DB), fontSize = 13.sp)
                            }
                            detail.certification?.let { cert ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF23293A))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(cert, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            detail.formattedRuntime?.let { rt ->
                                Text(rt, color = Color(0xFFD1D5DB), fontSize = 13.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .border(1.dp, Color(0x88FFFFFF), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Text("HD", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Box(
                                modifier = Modifier
                                    .border(1.dp, Color(0x88FFFFFF), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Text("5.1", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (!detail.tagline.isNullOrBlank()) {
                            Text(
                                detail.tagline,
                                color = Color(0xFFF3F4F6),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (!detail.overview.isNullOrBlank()) {
                            Text(
                                detail.overview,
                                color = Color(0xFFD1D5DB),
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (detail.genres.isNotEmpty() || detail.directors.isNotBlank()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                detail.genres.take(4).forEach { g ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0x33FFFFFF))
                                            .padding(horizontal = 10.dp, vertical = 3.dp),
                                    ) {
                                        Text(g.name, color = Color.White, fontSize = 11.sp)
                                    }
                                }
                                if (detail.directors.isNotBlank()) {
                                    Text(
                                        "Dir. ${detail.directors}",
                                        color = Palette.Muted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier
                                .onFocusChanged { heroHasFocus = it.hasFocus }
                                .focusGroup()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier
                                    .tvFocusRing(RoundedCornerShape(12.dp), 1.05f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Palette.Accent)
                                    .focusRequester(primaryActionFocus)
                                    .clickable(onClick = onSearchChannels)
                                    .padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                Text("Search Channels", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }

                            val hasTrailer = detail.trailerYoutubeKey != null
                            Row(
                                modifier = Modifier
                                    .tvFocusRing(RoundedCornerShape(12.dp), 1.05f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (hasTrailer) Color(0xFF1F273B) else Color(0xFF161B29))
                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                                    .clickable(enabled = hasTrailer) { openTrailer() }
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (hasTrailer) Color.White else Palette.Muted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    if (hasTrailer) "Watch Trailer" else "No Trailer",
                                    color = if (hasTrailer) Color.White else Palette.Muted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .tvFocusRing(RoundedCornerShape(12.dp), 1.05f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1F273B))
                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                                    .clickable(onClick = openTmdb)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text("TMDB", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                if (detail.similar.results.isNotEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("More Like This", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().focusGroup(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(detail.similar.results.take(14), key = { "sim_${it.id}" }) { sim ->
                                val tagged = if (sim.mediaType == null) sim.copy(mediaType = if (isTvShow) "tv" else "movie") else sim
                                ExplorePosterCard(tagged, Modifier.width(128.dp)) { onOpenSimilar(tagged) }
                            }
                        }
                    }
                }

                if (detail.credits.cast.isNotEmpty()) {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Cast", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(detail.credits.cast.take(15), key = { it.id }) { actor ->
                                Column(
                                    modifier = Modifier.width(96.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(96.dp, 120.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Palette.Card),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (!actor.profilePath.isNullOrBlank()) {
                                            AsyncImage(
                                                model = "https://image.tmdb.org/t/p/w185${actor.profilePath}",
                                                contentDescription = actor.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else {
                                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Palette.Muted)
                                        }
                                    }
                                    Text(
                                        actor.name,
                                        color = Palette.Text,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
        }
        return
    }

    // Phone layout (preserved)
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B0E17))) {
        val bgPath = detail.backdropPath ?: detail.posterPath
        if (!bgPath.isNullOrBlank()) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w780$bgPath",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.28f,
                modifier = Modifier.fillMaxWidth().height(420.dp),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .background(Brush.verticalGradient(listOf(Color(0x440B0E17), Color(0xFF0B0E17)))),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0x55FFFFFF)),
                ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White) }

                IconButton(
                    onClick = openTmdb,
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0x55FFFFFF)),
                ) { Icon(Icons.Rounded.OpenInNew, contentDescription = "Open TMDB", tint = Color.White) }
            }

            Spacer(Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .width(180.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Palette.Card)
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
                    .clickable(enabled = detail.trailerYoutubeKey != null) { openTrailer() },
            ) {
                if (!detail.posterPath.isNullOrBlank()) {
                    AsyncImage(
                        model = "https://image.tmdb.org/t/p/w500${detail.posterPath}",
                        contentDescription = detail.displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (detail.trailerYoutubeKey != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE50914)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Trailer", tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            val logoPath = detail.bestLogoPath
            if (!logoPath.isNullOrBlank()) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w500$logoPath",
                    contentDescription = detail.displayTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.78f).heightIn(min = 48.dp, max = 92.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(detail.displayTitle, color = Palette.Muted, fontSize = 15.sp, textAlign = TextAlign.Center)
            } else {
                Text(detail.displayTitle, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }

            if (studioWithLogos.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    studioWithLogos.take(3).forEach { comp ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            AsyncImage(
                                model = "https://image.tmdb.org/t/p/w185${comp.logoPath}",
                                contentDescription = comp.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.height(16.dp).width(54.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (matchPct > 0) Text("$matchPct% Match", color = Color(0xFF4ADE80), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (detail.displayYear.isNotBlank()) Text(detail.displayYear, color = Palette.Muted, fontSize = 14.sp)
                detail.certification?.let { cert ->
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF23293A)).padding(horizontal = 6.dp, vertical = 2.dp),
                    ) { Text(cert, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                }
                detail.formattedRuntime?.let { rt -> Text(rt, color = Palette.Muted, fontSize = 14.sp) }
                Box(modifier = Modifier.border(1.dp, Palette.Muted, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                    Text("HD", color = Palette.Text, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(modifier = Modifier.border(1.dp, Palette.Muted, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                    Text("5.1", color = Palette.Text, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { openTrailer() },
                enabled = detail.trailerYoutubeKey != null,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, disabledContainerColor = Color(0xFF28324A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (detail.trailerYoutubeKey != null) "Watch Trailer" else "Trailer Unavailable",
                    color = if (detail.trailerYoutubeKey != null) Color.Black else Palette.Muted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onSearchChannels,
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Search", color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0D253F))
                        .border(1.dp, Color(0xFF01B4E4), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) { Text("TMDB  $matchPct%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF2A2411))
                        .border(1.dp, Color(0xFFF5C518), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) { Text("\u2605  ${"%.1f".format(detail.voteAverage)}", color = Color(0xFFF5C518), fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                if (detail.voteCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Palette.Card)
                            .border(1.dp, Palette.Border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) { Text("${detail.voteCount} votes", color = Palette.Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                }
            }

            Spacer(Modifier.height(18.dp))

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!detail.tagline.isNullOrBlank()) Text(detail.tagline, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (!detail.overview.isNullOrBlank()) Text(detail.overview, color = Palette.Muted, fontSize = 14.sp, lineHeight = 20.sp)
                if (detail.genres.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(detail.genres) { g ->
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Palette.CardElevated).padding(horizontal = 12.dp, vertical = 6.dp),
                            ) { Text(g.name, color = Palette.Text, fontSize = 12.sp) }
                        }
                    }
                }
                if (detail.directors.isNotBlank()) Text("Directed by ${detail.directors}", color = Palette.Text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            if (detail.credits.cast.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cast", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(detail.credits.cast.take(15), key = { it.id }) { actor ->
                            Column(modifier = Modifier.width(86.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(
                                    modifier = Modifier.size(86.dp, 108.dp).clip(RoundedCornerShape(14.dp)).background(Palette.Card),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (!actor.profilePath.isNullOrBlank()) {
                                        AsyncImage(
                                            model = "https://image.tmdb.org/t/p/w185${actor.profilePath}",
                                            contentDescription = actor.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = Palette.Muted)
                                    }
                                }
                                Text(actor.name, color = Palette.Text, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            if (detail.similar.results.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("More Like This", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(detail.similar.results.take(12), key = { "sim_${it.id}" }) { sim ->
                            val tagged = if (sim.mediaType == null) sim.copy(mediaType = if (isTvShow) "tv" else "movie") else sim
                            ExplorePosterCard(tagged, Modifier.width(120.dp)) { onOpenSimilar(tagged) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(36.dp))
        }
    }
}
