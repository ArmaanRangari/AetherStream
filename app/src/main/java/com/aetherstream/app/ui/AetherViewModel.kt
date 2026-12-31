package com.aetherstream.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aetherstream.app.AetherApp
import com.aetherstream.app.data.CardDesign
import com.aetherstream.app.data.ChannelInfo
import com.aetherstream.app.data.MediaItem
import com.aetherstream.app.data.MediaKind
import com.aetherstream.app.data.SavedCollection
import com.aetherstream.app.data.StorageBreakdown
import com.aetherstream.app.data.TelegramFolder
import com.aetherstream.app.data.UserProfile
import com.aetherstream.app.data.WatchProgress
import com.aetherstream.app.tdlib.TgAuthState
import com.aetherstream.app.tmdb.TmdbDetailResponse
import com.aetherstream.app.tmdb.TmdbTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppTab(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    EXPLORE("Explore"),
    PROFILE("Profile"),
}

sealed class OverlayScreen {
    object None : OverlayScreen()
    object MyChannelsPicker : OverlayScreen()
    data class ChannelDetail(val channel: ChannelInfo) : OverlayScreen()
    object LibraryGrid : OverlayScreen()
    object Downloads : OverlayScreen()
    data class FolderChannels(val folder: TelegramFolder) : OverlayScreen()
    data class TmdbDetail(val detail: TmdbDetailResponse, val isTv: Boolean) : OverlayScreen()
    object SettingsRoot : OverlayScreen()
    object SettingsPlayback : OverlayScreen()
    object SettingsAppearance : OverlayScreen()
    object SettingsContentControls : OverlayScreen()
    object SettingsStorage : OverlayScreen()
    object SettingsBackup : OverlayScreen()
    object SettingsAccount : OverlayScreen()
    object SettingsAbout : OverlayScreen()
}

data class ChannelCoverArt(
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
) {
    fun urlFor(design: CardDesign): String? = when (design) {
        CardDesign.WIDE -> backdropUrl ?: posterUrl
        CardDesign.PORTRAIT, CardDesign.SQUARE -> posterUrl ?: backdropUrl
    }
}

data class MainUiState(
    val activeTab: AppTab = AppTab.HOME,
    val overlay: OverlayScreen = OverlayScreen.None,
    val overlayBackStack: List<OverlayScreen> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val channels: List<ChannelInfo> = emptyList(),
    val pinnedChannelIds: Set<Long> = emptySet(),
    val isChannelSetupComplete: Boolean = false,
    val folders: List<TelegramFolder> = emptyList(),
    val folderChatIds: Map<Int, List<Long>> = emptyMap(),
    val recentMedia: List<MediaItem> = emptyList(),
    val openChannelMedia: List<MediaItem> = emptyList(),
    val openChannelNextFromId: Long = 0L,
    val openChannelReachedEnd: Boolean = false,
    val isLoadingChannels: Boolean = false,
    val isLoadingChannelMedia: Boolean = false,
    val isLoadingMoreChannelMedia: Boolean = false,
    val thumbsByFileId: Map<Int, String> = emptyMap(),
    val mediaCoversByKey: Map<String, String> = emptyMap(),
    val episodeTitlesByKey: Map<String, String> = emptyMap(),
    val channelCoversByChatId: Map<Long, ChannelCoverArt> = emptyMap(),
    val watchProgress: List<WatchProgress> = emptyList(),
    val searchQuery: String = "",
    val searchFilter: MediaKind? = null,
    val searchResults: List<MediaItem> = emptyList(),
    val searchChannels: List<ChannelInfo> = emptyList(),
    val isSearching: Boolean = false,
    val discoverTab: String = "All",
    val trendingAll: List<TmdbTitle> = emptyList(),
    val popularMovies: List<TmdbTitle> = emptyList(),
    val popularShows: List<TmdbTitle> = emptyList(),
    val topRatedMovies: List<TmdbTitle> = emptyList(),
    val topRatedShows: List<TmdbTitle> = emptyList(),
    val upcomingMovies: List<TmdbTitle> = emptyList(),
    val discoverItems: List<TmdbTitle> = emptyList(),
    val tmdbSearchQuery: String = "",
    val isLoadingDiscover: Boolean = false,
    val tmdbApiKey: String = "",
    val mediaCardDesign: CardDesign = CardDesign.WIDE,
    val channelCardDesign: CardDesign = CardDesign.PORTRAIT,
    val libraryOrder: List<String> = emptyList(),
    val tmdbChannelCovers: Boolean = true,
    val tmdbMediaThumbnails: Boolean = true,
    val tmdbEpisodeTitles: Boolean = true,
    val tmdbCoverOnlySelected: Boolean = false,
    val tmdbCoverExcludedChatIds: Set<Long> = emptySet(),
    val tmdbCoverIncludedChatIds: Set<Long> = emptySet(),
    val tmdbThumbOnlySelected: Boolean = false,
    val tmdbThumbExcludedChatIds: Set<Long> = emptySet(),
    val tmdbThumbIncludedChatIds: Set<Long> = emptySet(),
    val tmdbTitleOnlySelected: Boolean = false,
    val tmdbTitleExcludedChatIds: Set<Long> = emptySet(),
    val tmdbTitleIncludedChatIds: Set<Long> = emptySet(),
    val showSeeAllCards: Boolean = true,
    val badgesMode: String = "Search only",
    val contentControlsEnabled: Boolean = false,
    val hasPin: Boolean = false,
    val lockedScreens: Set<String> = emptySet(),
    val lockedChannelIds: Set<Long> = emptySet(),
    val lockedFolderIds: Set<Int> = emptySet(),
    val hiddenChannelIds: Set<Long> = emptySet(),
    val hiddenFolderIds: Set<Int> = emptySet(),
    val unlockedThisSession: Set<String> = emptySet(),
    val pendingPinTarget: String? = null,
    val pendingPinAction: (() -> Unit)? = null,
    val pinError: String? = null,
    val hwDecode: Boolean = true,
    val autoPlayNext: Boolean = true,
    val seamlessNext: Boolean = false,
    val showSkipButtons: Boolean = true,
    val rememberLoop: Boolean = false,
    val doubleTapSeek: Boolean = true,
    val swipeBrightness: Boolean = false,
    val swipeVolume: Boolean = false,
    val holdForSpeed: Boolean = true,
    val doubleBackToExit: Boolean = false,
    val storage: StorageBreakdown = StorageBreakdown(),
    val isClearingCache: Boolean = false,
    val isBackupBusy: Boolean = false,
    val backupStatus: String? = null,
    val showPostLoginBackupPrompt: Boolean = false,
)

class AetherViewModel : ViewModel() {
    private val app = AetherApp.instance
    val authState: StateFlow<TgAuthState> = app.tdlib.authState

    private val _state = MutableStateFlow(
        MainUiState(
            pinnedChannelIds = app.prefs.getPinnedChannelIds(),
            isChannelSetupComplete = app.prefs.getPinnedChannelIds().isNotEmpty(),
            showPostLoginBackupPrompt = app.prefs.getPinnedChannelIds().isEmpty(),
            watchProgress = app.prefs.getWatchProgressList(),
            tmdbApiKey = app.prefs.tmdbApiKey,
            mediaCardDesign = app.prefs.mediaCardDesign,
            channelCardDesign = app.prefs.channelCardDesign,
            showSeeAllCards = app.prefs.showSeeAllCards,
            badgesMode = app.prefs.badgesMode,
            contentControlsEnabled = app.prefs.contentControlsEnabled,
            hasPin = app.prefs.pinCode.length == 6,
            lockedScreens = app.prefs.getLockedScreens(),
            lockedChannelIds = app.prefs.getLockedChannelIds(),
            lockedFolderIds = app.prefs.getLockedFolderIds(),
            hiddenChannelIds = app.prefs.getHiddenChannelIds(),
            hiddenFolderIds = app.prefs.getHiddenFolderIds(),
            hwDecode = app.prefs.hwDecode,
            autoPlayNext = app.prefs.autoPlayNext,
            seamlessNext = app.prefs.seamlessNext,
            showSkipButtons = app.prefs.showSkipButtons,
            rememberLoop = app.prefs.rememberLoop,
            doubleTapSeek = app.prefs.doubleTapSeek,
            swipeBrightness = app.prefs.swipeBrightness,
            swipeVolume = app.prefs.swipeVolume,
            holdForSpeed = app.prefs.holdForSpeed,
            doubleBackToExit = app.prefs.doubleBackToExit,
            libraryOrder = app.prefs.libraryOrder,
            tmdbChannelCovers = app.prefs.tmdbChannelCovers,
            tmdbMediaThumbnails = app.prefs.tmdbMediaThumbnails,
            tmdbEpisodeTitles = app.prefs.tmdbEpisodeTitles,
            tmdbCoverOnlySelected = app.prefs.tmdbCoverOnlySelected,
            tmdbCoverExcludedChatIds = app.prefs.tmdbCoverExcludedChatIds,
            tmdbCoverIncludedChatIds = app.prefs.tmdbCoverIncludedChatIds,
            tmdbThumbOnlySelected = app.prefs.tmdbThumbOnlySelected,
            tmdbThumbExcludedChatIds = app.prefs.tmdbThumbExcludedChatIds,
            tmdbThumbIncludedChatIds = app.prefs.tmdbThumbIncludedChatIds,
            tmdbTitleOnlySelected = app.prefs.tmdbTitleOnlySelected,
            tmdbTitleExcludedChatIds = app.prefs.tmdbTitleExcludedChatIds,
            tmdbTitleIncludedChatIds = app.prefs.tmdbTitleIncludedChatIds,
        ),
    )
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    init {
        val cachedThumbs = loadThumbCache()
        if (cachedThumbs.isNotEmpty()) { _state.update { it.copy(thumbsByFileId = cachedThumbs + it.thumbsByFileId) } }
        val cachedCovers = loadMediaCoverCache()
        if (cachedCovers.isNotEmpty()) { _state.update { it.copy(mediaCoversByKey = cachedCovers + it.mediaCoversByKey) } }
        val cachedEpTitles = loadEpisodeTitleCache()
        if (cachedEpTitles.isNotEmpty()) { _state.update { it.copy(episodeTitlesByKey = cachedEpTitles + it.episodeTitlesByKey) } }
        viewModelScope.launch {
            app.tdlib.authState.collect { st ->
                if (st is TgAuthState.Ready) {
                    loadInitialData()
                }
            }
        }
        viewModelScope.launch {
            app.tdlib.chatFolders.collect { fList ->
                _state.update { it.copy(folders = fList) }
            }
        }
        loadDiscover("All")
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val me = app.tdlib.getMe()
            _state.update { it.copy(userProfile = me) }
            me.photoFileId?.let { prefetchFileIds(listOf(it)) }
            refreshChannels()
            if (!app.streamProxy.hasActiveStreams()) {
                app.cacheManager.pruneOrphanedStreamCache()
            }
            refreshStorage()
        }
    }

    private fun requireUnlockOrRun(lockKey: String, forceCheck: Boolean = false, action: () -> Unit) {
        val st = _state.value
        val shouldLock = st.contentControlsEnabled &&
            st.hasPin &&
            lockKey !in st.unlockedThisSession &&
            (forceCheck || lockKey in st.lockedScreens)
        if (shouldLock) {
            _state.update { it.copy(pendingPinTarget = lockKey, pendingPinAction = action, pinError = null) }
        } else {
            action()
        }
    }

    fun setLibraryOrder(order: List<String>) {
        val clean = order.distinct()
        app.prefs.libraryOrder = clean
        _state.update { it.copy(libraryOrder = clean) }
    }

    fun setTmdbChannelCovers(enabled: Boolean) {
        app.prefs.tmdbChannelCovers = enabled
        _state.update { it.copy(tmdbChannelCovers = enabled) }
    }

    fun setTmdbMediaThumbnails(enabled: Boolean) {
        app.prefs.tmdbMediaThumbnails = enabled
        _state.update { it.copy(tmdbMediaThumbnails = enabled) }
    }

    fun setTmdbEpisodeTitles(enabled: Boolean) {
        app.prefs.tmdbEpisodeTitles = enabled
        _state.update { it.copy(tmdbEpisodeTitles = enabled) }
    }

    fun setTmdbOnlySelectedChats(feature: TmdbFeature, onlySelected: Boolean) {
        when (feature) {
            TmdbFeature.COVERS -> {
                app.prefs.tmdbCoverOnlySelected = onlySelected
                _state.update { it.copy(tmdbCoverOnlySelected = onlySelected) }
            }
            TmdbFeature.THUMBS -> {
                app.prefs.tmdbThumbOnlySelected = onlySelected
                _state.update { it.copy(tmdbThumbOnlySelected = onlySelected) }
            }
            TmdbFeature.TITLES -> {
                app.prefs.tmdbTitleOnlySelected = onlySelected
                _state.update { it.copy(tmdbTitleOnlySelected = onlySelected) }
            }
        }
    }

    fun toggleTmdbChatSelection(feature: TmdbFeature, chatId: Long) {
        val st = _state.value
        when (feature) {
            TmdbFeature.COVERS -> if (st.tmdbCoverOnlySelected) {
                val next = if (chatId in st.tmdbCoverIncludedChatIds) st.tmdbCoverIncludedChatIds - chatId else st.tmdbCoverIncludedChatIds + chatId
                app.prefs.tmdbCoverIncludedChatIds = next
                _state.update { it.copy(tmdbCoverIncludedChatIds = next) }
            } else {
                val next = if (chatId in st.tmdbCoverExcludedChatIds) st.tmdbCoverExcludedChatIds - chatId else st.tmdbCoverExcludedChatIds + chatId
                app.prefs.tmdbCoverExcludedChatIds = next
                _state.update { it.copy(tmdbCoverExcludedChatIds = next) }
            }
            TmdbFeature.THUMBS -> if (st.tmdbThumbOnlySelected) {
                val next = if (chatId in st.tmdbThumbIncludedChatIds) st.tmdbThumbIncludedChatIds - chatId else st.tmdbThumbIncludedChatIds + chatId
                app.prefs.tmdbThumbIncludedChatIds = next
                _state.update { it.copy(tmdbThumbIncludedChatIds = next) }
            } else {
                val next = if (chatId in st.tmdbThumbExcludedChatIds) st.tmdbThumbExcludedChatIds - chatId else st.tmdbThumbExcludedChatIds + chatId
                app.prefs.tmdbThumbExcludedChatIds = next
                _state.update { it.copy(tmdbThumbExcludedChatIds = next) }
            }
            TmdbFeature.TITLES -> if (st.tmdbTitleOnlySelected) {
                val next = if (chatId in st.tmdbTitleIncludedChatIds) st.tmdbTitleIncludedChatIds - chatId else st.tmdbTitleIncludedChatIds + chatId
                app.prefs.tmdbTitleIncludedChatIds = next
                _state.update { it.copy(tmdbTitleIncludedChatIds = next) }
            } else {
                val next = if (chatId in st.tmdbTitleExcludedChatIds) st.tmdbTitleExcludedChatIds - chatId else st.tmdbTitleExcludedChatIds + chatId
                app.prefs.tmdbTitleExcludedChatIds = next
                _state.update { it.copy(tmdbTitleExcludedChatIds = next) }
            }
        }
    }

    fun clearTmdbChatSelection(feature: TmdbFeature) {
        val st = _state.value
        when (feature) {
            TmdbFeature.COVERS -> if (st.tmdbCoverOnlySelected) {
                app.prefs.tmdbCoverIncludedChatIds = emptySet()
                _state.update { it.copy(tmdbCoverIncludedChatIds = emptySet()) }
            } else {
                app.prefs.tmdbCoverExcludedChatIds = emptySet()
                _state.update { it.copy(tmdbCoverExcludedChatIds = emptySet()) }
            }
            TmdbFeature.THUMBS -> if (st.tmdbThumbOnlySelected) {
                app.prefs.tmdbThumbIncludedChatIds = emptySet()
                _state.update { it.copy(tmdbThumbIncludedChatIds = emptySet()) }
            } else {
                app.prefs.tmdbThumbExcludedChatIds = emptySet()
                _state.update { it.copy(tmdbThumbExcludedChatIds = emptySet()) }
            }
            TmdbFeature.TITLES -> if (st.tmdbTitleOnlySelected) {
                app.prefs.tmdbTitleIncludedChatIds = emptySet()
                _state.update { it.copy(tmdbTitleIncludedChatIds = emptySet()) }
            } else {
                app.prefs.tmdbTitleExcludedChatIds = emptySet()
                _state.update { it.copy(tmdbTitleExcludedChatIds = emptySet()) }
            }
        }
    }

    fun resetLibraryOrder() {
        app.prefs.libraryOrder = emptyList()
        _state.update { it.copy(libraryOrder = emptyList()) }
    }

    fun requestMediaPlay(item: MediaItem, onAllowed: () -> Unit) {
        val st = _state.value
        val inSameChannel = st.overlay is OverlayScreen.ChannelDetail && st.overlay.channel.chatId == item.chatId
        if (item.chatId in st.lockedChannelIds && !inSameChannel) {
            requireUnlockOrRun("play:${item.chatId}", forceCheck = true, action = onAllowed)
        } else {
            onAllowed()
        }
    }

    fun submitPinForGate(entered: String) {
        if (entered == app.prefs.pinCode) {
            val target = _state.value.pendingPinTarget
            val act = _state.value.pendingPinAction
            val persistTarget = target != null && !target.startsWith("play:")
            _state.update {
                it.copy(
                    unlockedThisSession = if (persistTarget) it.unlockedThisSession + target!! else it.unlockedThisSession,
                    pendingPinTarget = null,
                    pendingPinAction = null,
                    pinError = null,
                )
            }
            act?.invoke()
        } else {
            _state.update { it.copy(pinError = "Incorrect PIN") }
        }
    }

    fun cancelPinGate() {
        _state.update { it.copy(pendingPinTarget = null, pendingPinAction = null, pinError = null) }
    }

    fun selectTab(tab: AppTab) {
        tmdbSearchReturnTarget = null // tabSwitch
        val cur = _state.value
        if (cur.activeTab == tab && cur.overlay == OverlayScreen.None) return
        val lockKey = when (tab) {
            AppTab.SEARCH -> "Search"
            AppTab.EXPLORE -> "Explore"
            else -> null
        }
        val go = {
            _state.update {
                it.copy(
                    activeTab = tab,
                    overlay = OverlayScreen.None,
                    overlayBackStack = emptyList(),
                    unlockedThisSession = if (lockKey != null) setOf(lockKey) else emptySet(),
                )
            }
            if (tab == AppTab.EXPLORE && _state.value.trendingAll.isEmpty()) loadDiscover(_state.value.discoverTab)
        }
        if (lockKey != null) requireUnlockOrRun(lockKey, action = go) else go()
    }

    fun openOverlay(screen: OverlayScreen) {
        val st = _state.value
        val lockSpec: Pair<String, Boolean>? = when (screen) {
            OverlayScreen.MyChannelsPicker -> "My Channels" to false
            OverlayScreen.LibraryGrid -> "Library" to false
            OverlayScreen.SettingsPlayback -> "Settings – Playback" to false
            OverlayScreen.SettingsAppearance -> "Settings – Appearance" to false
            OverlayScreen.SettingsContentControls -> "Settings – Content Controls" to true
            is OverlayScreen.ChannelDetail ->
                if (screen.channel.chatId in st.lockedChannelIds) "channel:${screen.channel.chatId}" to true else null
            is OverlayScreen.FolderChannels ->
                if (screen.folder.id in st.lockedFolderIds) "folder:${screen.folder.id}" to true else null
            else -> null
        }
        val go = {
            _state.update { stCur ->
                val newStack = if (stCur.overlay != OverlayScreen.None && stCur.overlay != screen) {
                    stCur.overlayBackStack + stCur.overlay
                } else {
                    stCur.overlayBackStack
                }
                stCur.copy(overlay = screen, overlayBackStack = newStack)
            }
            when (screen) {
                is OverlayScreen.ChannelDetail -> loadOpenChannelMedia(screen.channel, append = false)
                is OverlayScreen.FolderChannels -> loadFolderChats(screen.folder)
                OverlayScreen.SettingsStorage -> refreshStorage()
                else -> {}
            }
        }
        if (lockSpec != null) requireUnlockOrRun(lockSpec.first, forceCheck = lockSpec.second, action = go) else go()
    }

    private var tmdbSearchReturnTarget: Triple<AppTab, OverlayScreen, List<OverlayScreen>>? = null

    fun goBack(): Boolean {
        val cur = _state.value
        val ov = cur.overlay
        if (ov == OverlayScreen.None) {
            val ret = tmdbSearchReturnTarget
            if (cur.activeTab == AppTab.SEARCH && ret != null) {
                tmdbSearchReturnTarget = null
                _state.update {
                    it.copy(
                        activeTab = ret.first,
                        overlay = ret.second,
                        overlayBackStack = ret.third,
                    )
                }
                return true
            }
            return false
        }
        val popped = cur.overlayBackStack.lastOrNull()
        val remainingStack = if (popped != null) cur.overlayBackStack.dropLast(1) else emptyList()
        val next = popped ?: when (ov) {
            OverlayScreen.SettingsPlayback,
            OverlayScreen.SettingsAppearance,
            OverlayScreen.SettingsContentControls,
            OverlayScreen.SettingsStorage,
            OverlayScreen.SettingsBackup,
            OverlayScreen.SettingsAccount,
            OverlayScreen.SettingsAbout,
            -> OverlayScreen.SettingsRoot
            else -> OverlayScreen.None
        }
        val activeTabKey = when (cur.activeTab) {
            AppTab.SEARCH -> "Search"
            AppTab.EXPLORE -> "Explore"
            else -> null
        }
        val keepUnlocked = when {
            next != OverlayScreen.None -> cur.unlockedThisSession
            activeTabKey != null && activeTabKey in cur.unlockedThisSession -> setOf(activeTabKey)
            else -> emptySet()
        }
        if (ov == OverlayScreen.MyChannelsPicker) {
            if (cur.pinnedChannelIds.isEmpty()) {
                _state.update {
                    it.copy(
                        overlay = OverlayScreen.None,
                        overlayBackStack = emptyList(),
                        isChannelSetupComplete = false,
                        unlockedThisSession = emptySet(),
                    )
                }
                return true
            }
            refreshRecentMedia()
        }
        _state.update { it.copy(overlay = next, overlayBackStack = remainingStack, unlockedThisSession = keepUnlocked) }
        return true
    }

    fun startSession(apiIdText: String, apiHash: String) {
        val id = apiIdText.trim().toIntOrNull() ?: 0
        if (id > 0 && apiHash.isNotBlank()) {
            app.prefs.apiId = id
            app.prefs.apiHash = apiHash.trim()
        }
        app.tdlib.start(id, apiHash)
    }

    fun submitPhone(p: String) = app.tdlib.submitPhone(p)
    fun requestQr() = app.tdlib.requestQr()
    fun submitCode(c: String) = app.tdlib.submitCode(c)
    fun submitPassword(pw: String) = app.tdlib.submitPassword(pw)
    fun logOut() {
        app.prefs.setPinnedChannelIds(emptySet())
        app.tdlib.logOut()
        _state.update {
            it.copy(
                channels = emptyList(),
                pinnedChannelIds = emptySet(),
                isChannelSetupComplete = false,
                showPostLoginBackupPrompt = true,
                backupStatus = null,
                recentMedia = emptyList(),
                overlay = OverlayScreen.None,
                overlayBackStack = emptyList(),
            )
        }
    }

    fun confirmChannelSetup() {
        if (_state.value.pinnedChannelIds.isEmpty()) return
        _state.update { it.copy(isChannelSetupComplete = true) }
        refreshRecentMedia()
    }

    fun refreshRecentMedia() {
        viewModelScope.launch {
            val st = _state.value
            val active = st.channels.filter { it.chatId in st.pinnedChannelIds && it.chatId !in st.hiddenChannelIds }
            if (active.isEmpty()) {
                _state.update { it.copy(recentMedia = emptyList()) }
                return@launch
            }
            val allRecent = LinkedHashMap<String, MediaItem>()
            for (ch in active) {
                val page = app.tdlib.loadChannelMediaPage(
                    chatId = ch.chatId,
                    channelTitle = ch.title,
                    fromMessageId = 0L,
                    targetCount = 25,
                    maxRounds = 6,
                )
                page.items.forEach { allRecent[it.key] = it }
                val sorted = allRecent.values.sortedByDescending { it.dateEpochSec }
                _state.update { it.copy(recentMedia = sorted) }
                prefetchFileIds(page.items.mapNotNull { it.thumbFileId })
                prefetchTmdbCovers(page.items.take(15))
            }
        }
    }

    fun refreshChannels() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingChannels = true) }
            val list = app.tdlib.loadChannels(500)
            _state.update { it.copy(channels = list, isLoadingChannels = false) }
            prefetchFileIds(list.mapNotNull { it.photoFileId }.take(40))

            if (_state.value.pinnedChannelIds.isNotEmpty()) {
                refreshRecentMedia()
            }
        }
    }

    fun togglePinChannel(chatId: Long) {
        val next = _state.value.pinnedChannelIds.toMutableSet()
        if (!next.add(chatId)) next.remove(chatId)
        app.prefs.setPinnedChannelIds(next)
        _state.update { it.copy(pinnedChannelIds = next) }
    }

    private fun loadOpenChannelMedia(ch: ChannelInfo, append: Boolean) {
        val snap = _state.value
        if (append && (snap.isLoadingChannelMedia || snap.isLoadingMoreChannelMedia || snap.openChannelReachedEnd)) {
            return
        }
        viewModelScope.launch {
            if (append) {
                _state.update { it.copy(isLoadingMoreChannelMedia = true) }
            } else {
                _state.update {
                    it.copy(
                        openChannelMedia = emptyList(),
                        openChannelNextFromId = 0L,
                        openChannelReachedEnd = false,
                        isLoadingChannelMedia = true,
                        isLoadingMoreChannelMedia = false,
                    )
                }
            }
            val fromId = if (append) _state.value.openChannelNextFromId else 0L
            val page = app.tdlib.loadChannelMediaPage(
                chatId = ch.chatId,
                channelTitle = ch.title,
                fromMessageId = fromId,
                targetCount = 30,
                maxRounds = 8,
            )
            _state.update { st ->
                val merged = if (append) (st.openChannelMedia + page.items).distinctBy { it.key } else page.items
                st.copy(
                    openChannelMedia = merged,
                    openChannelNextFromId = page.nextFromMessageId,
                    openChannelReachedEnd = page.reachedEnd,
                    isLoadingChannelMedia = false,
                    isLoadingMoreChannelMedia = false,
                )
            }
            prefetchFileIds(page.items.mapNotNull { it.thumbFileId })
            prefetchTmdbCovers(page.items.take(20))
        }
    }

    fun loadMoreOpenChannel(ch: ChannelInfo) = loadOpenChannelMedia(ch, append = true)

    fun openSavedMessages() {
        val meId = _state.value.userProfile.userId
        val saved = _state.value.channels.firstOrNull { it.chatId == meId }
            ?: ChannelInfo(chatId = meId, title = "Saved Messages", subtitle = "Saved", isChannel = false)
        if (saved.chatId != 0L) openOverlay(OverlayScreen.ChannelDetail(saved))
    }

    private fun loadFolderChats(folder: TelegramFolder) {
        viewModelScope.launch {
            val ids = app.tdlib.loadFolderChatIds(folder.id)
            _state.update { it.copy(folderChatIds = it.folderChatIds + (folder.id to ids)) }
            val idSet = ids.toSet()
            val photoIds = _state.value.channels
                .filter { idSet.isEmpty() || it.chatId in idSet }
                .mapNotNull { it.photoFileId }
            prefetchFileIds(photoIds)
        }
    }

    private val inFlightFiles = java.util.Collections.synchronizedSet(mutableSetOf<Int>())
    private val inFlightCovers = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    private val verifiedFileIds = java.util.concurrent.ConcurrentHashMap.newKeySet<Int>()

    fun ensureFileDownloaded(fileId: Int?) {
        if (fileId == null || fileId <= 0) return
        if (verifiedFileIds.contains(fileId) && _state.value.thumbsByFileId.containsKey(fileId)) return
        if (!inFlightFiles.add(fileId)) return
        viewModelScope.launch {
            try {
                val path = app.tdlib.downloadSmallFile(fileId)
                verifiedFileIds.add(fileId)
                if (path != null) {
                    if (_state.value.thumbsByFileId[fileId] != path) {
                        _state.update { it.copy(thumbsByFileId = it.thumbsByFileId + (fileId to path)) }
                        scheduleSaveThumbCache()
                    }
                } else if (_state.value.thumbsByFileId.containsKey(fileId)) {
                    _state.update { it.copy(thumbsByFileId = it.thumbsByFileId - fileId) }
                    scheduleSaveThumbCache()
                }
            } finally {
                inFlightFiles.remove(fileId)
            }
        }
    }

    private fun prefetchFileIds(ids: List<Int>) {
        for (fid in ids.distinct()) {
            ensureFileDownloaded(fid)
        }
    }

    private val tmdbCoverQueryCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val tmdbCoverInFlight = java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.Deferred<String?>>()
    private data class TmdbResolvedShow(val id: Int, val isTv: Boolean, val defaultUrl: String, val title: String = "", val year: String = "")
    private val tmdbShowMatchCache = java.util.concurrent.ConcurrentHashMap<String, TmdbResolvedShow>()
    private val tmdbShowMatchInFlight = java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.Deferred<TmdbResolvedShow?>>()
    private val tmdbSeasonCache = java.util.concurrent.ConcurrentHashMap<String, com.aetherstream.app.tmdb.TmdbSeasonDetailResponse>()
    private val tmdbSeasonInFlight = java.util.concurrent.ConcurrentHashMap<String, kotlinx.coroutines.Deferred<com.aetherstream.app.tmdb.TmdbSeasonDetailResponse?>>()
    private val thumbCacheFile get() = java.io.File(app.filesDir, "thumbs_cache.json")
    private var saveThumbCacheJob: kotlinx.coroutines.Job? = null

    private fun loadThumbCache(): Map<Int, String> = runCatching {
        if (!thumbCacheFile.exists()) return emptyMap()
        val obj = org.json.JSONObject(thumbCacheFile.readText())
        val out = LinkedHashMap<Int, String>(obj.length())
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val id = k.toIntOrNull() ?: continue
            val path = obj.optString(k, "")
            if (path.isNotBlank() && java.io.File(path).exists()) out[id] = path
        }
        out
    }.getOrDefault(emptyMap())

    private fun scheduleSaveThumbCache() {
        saveThumbCacheJob?.cancel()
        saveThumbCacheJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(600)
            runCatching {
                val snap = _state.value.thumbsByFileId
                val trimmed = if (snap.size > 3000) snap.entries.toList().takeLast(3000) else snap.entries.toList()
                val obj = org.json.JSONObject()
                for ((k, v) in trimmed) obj.put(k.toString(), v)
                val tmp = java.io.File(app.filesDir, "thumbs_cache.json.tmp")
                tmp.writeText(obj.toString())
                if (!tmp.renameTo(thumbCacheFile)) {
                    tmp.copyTo(thumbCacheFile, overwrite = true)
                    tmp.delete()
                }
            }
        }
    }

    private val episodeTitleCacheFile get() = java.io.File(app.filesDir, "episode_titles_cache.json")
    private var saveEpisodeTitleCacheJob: kotlinx.coroutines.Job? = null

    private fun loadEpisodeTitleCache(): Map<String, String> = runCatching {
        if (!episodeTitleCacheFile.exists()) return emptyMap()
        val obj = org.json.JSONObject(episodeTitleCacheFile.readText())
        val out = LinkedHashMap<String, String>(obj.length())
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optString(k, "")
            if (v.isNotBlank()) out[k] = v
        }
        out
    }.getOrDefault(emptyMap())

    private fun scheduleSaveEpisodeTitleCache() {
        saveEpisodeTitleCacheJob?.cancel()
        saveEpisodeTitleCacheJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(600)
            runCatching {
                val snap = _state.value.episodeTitlesByKey
                val trimmed = if (snap.size > 2500) snap.entries.toList().takeLast(2500) else snap.entries.toList()
                val obj = org.json.JSONObject()
                for ((k, v) in trimmed) obj.put(k, v)
                val tmp = java.io.File(app.filesDir, "episode_titles_cache.json.tmp")
                tmp.writeText(obj.toString())
                if (!tmp.renameTo(episodeTitleCacheFile)) {
                    tmp.copyTo(episodeTitleCacheFile, overwrite = true)
                    tmp.delete()
                }
            }
        }
    }

    private val mediaCoverCacheFile get() = java.io.File(app.filesDir, "media_covers_cache.json")
    private var saveMediaCoverCacheJob: kotlinx.coroutines.Job? = null

    private fun loadMediaCoverCache(): Map<String, String> = runCatching {
        if (!mediaCoverCacheFile.exists()) return emptyMap()
        val obj = org.json.JSONObject(mediaCoverCacheFile.readText())
        val out = LinkedHashMap<String, String>(obj.length())
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optString(k, "")
            if (v.isNotBlank()) out[k] = v
        }
        out
    }.getOrDefault(emptyMap())

    private fun scheduleSaveMediaCoverCache() {
        saveMediaCoverCacheJob?.cancel()
        saveMediaCoverCacheJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(600)
            runCatching {
                val snap = _state.value.mediaCoversByKey
                val trimmed = if (snap.size > 2500) snap.entries.toList().takeLast(2500) else snap.entries.toList()
                val obj = org.json.JSONObject()
                for ((k, v) in trimmed) obj.put(k, v)
                val tmp = java.io.File(app.filesDir, "media_covers_cache.json.tmp")
                tmp.writeText(obj.toString())
                if (!tmp.renameTo(mediaCoverCacheFile)) {
                    tmp.copyTo(mediaCoverCacheFile, overwrite = true)
                    tmp.delete()
                }
            }
        }
    }

    private fun extractSeasonEpisode(rawTitle: String, rawFileName: String, channelTitle: String): Pair<Int?, Int?> {
        val primary = "$rawTitle $rawFileName".replace('_', ' ')
        val seRegex = Regex("""(?i)\b(?:S0?(\d{1,2})[\s._-]*E(?:P)?0?(\d{1,3})|Season[\s._-]*0?(\d{1,2})[\s._-]*(?:Episode|Ep)[\s._-]*0?(\d{1,3})|(\d{1,2})x0?(\d{1,3}))\b""")
        seRegex.find(primary)?.let { m ->
            val s = (m.groupValues[1].ifBlank { m.groupValues[3] }.ifBlank { m.groupValues[5] }).toIntOrNull()
            val e = (m.groupValues[2].ifBlank { m.groupValues[4] }.ifBlank { m.groupValues[6] }).toIntOrNull()
            if (s != null && e != null) return s to e
        }
        val season = extractSeasonNumber(rawTitle)
            ?: extractSeasonNumber(rawFileName)
            ?: extractSeasonNumber(channelTitle)
        val epRegex = Regex("""(?i)(?:\b(?:episode|ep)[\s._-]*0?(\d{1,3})\b|\bE0?(\d{1,3})\b)""")
        val epMatch = epRegex.find(primary)
        val episode = epMatch?.let { (it.groupValues[1].ifBlank { it.groupValues[2] }).toIntOrNull() }
        return season to episode
    }

    private val nonTmdbChannelRegex = Regex(
        "(?i)\\b(music|songs?|audio|mp3|mv|status|reels?|shorts?|clips?|memes?|edits?|wallpapers?|saved\\s*messages?|downloads?)\\b",
    )
    private val genericChannelNames = setOf(
        "movies", "movie", "films", "film", "series", "shows", "tv", "tv shows", "web series",
        "anime", "videos", "video", "cinema", "bollywood", "hollywood", "tollywood", "south",
        "hindi", "english", "dual audio", "4k", "1080p", "720p", "hd", "saved", "saved messages",
        "library", "collection", "downloads", "all", "new", "latest", "movies parts",
    )
    private val musicTitleRegex = Regex(
        "(?i)\\b(official\\s*(music\\s*)?video|video\\s*songs?|lyrical|lyric\\s*video|full\\s*song|jukebox|8k\\s*video|4k\\s*video\\s*song|ft\\.?|feat\\.?)\\b",
    )

    fun isDedicatedMediaChannel(channelTitle: String): Boolean {
        val norm = channelTitle.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()
        return norm.length >= 2 &&
            norm !in genericChannelNames &&
            !nonTmdbChannelRegex.containsMatchIn(channelTitle)
    }

    private fun cleanTmdbTitle(raw: String, stripPartMarkers: Boolean): String {
        var s = raw
            .replace(Regex("^[^A-Za-z0-9\\[\\(]+"), "")
            .replace(Regex("^(?:\\[[^\\]]{1,40}\\]|\\([^\\)]{1,40}\\))\\s*"), "")
            .replace(Regex("^[^A-Za-z0-9]+"), "")
            .replace('_', ' ')
            .replace(Regex("(?<!\\d)\\.(?!\\d)|\\.(?=[A-Za-z])|(?<=[A-Za-z])\\."), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        // Strip SxxExx / Season / Episode
        s = s
            .replace(Regex("\\bS\\d{1,2}(?:[\\s._-]*E(?:p(?:isode)?)?[\\s._-]*\\d{1,4})?\\b.*$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\b(Season|Episode|Ep)[\\s._-]*\\d+.*$", RegexOption.IGNORE_CASE), "")

        // Strip release year ONLY when preceded by at least 2 title chars (preserves titles like "1984" or "2012")
        val yearCut = Regex("(?<=.{2})[\\s._\\-\\(\\[]+\\b(19[2-9]\\d|20[0-3]\\d)\\b.*$").find(s)
        if (yearCut != null) {
            s = s.substring(0, yearCut.range.first)
        }

        s = s.replace(
            Regex("\\b(4320p|8K|2160p|4K|1440p|1080p|720p|480p|10bit|REMASTERED|WEB[- ]?DL|WEBRip|HDRip|BluRay|AMZN|NF|UNCUT|Dual Audio|Full\\s+Hindi\\s+Movie|Full\\s+Movie|Hindi|English|Tamil|Telugu|Malayalam|ORG)\\b.*$", RegexOption.IGNORE_CASE),
            "",
        )

        if (stripPartMarkers) {
            s = s
                .replace(Regex("\\b(Part|Pt|Chapter|Ch|Vol|Volume|Disc|Disk|CD)[\\s._-]*\\d+.*$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("[\\s._-]+\\d{2,4}$"), "")
        }

        // Drop trailing pipes/credits (e.g. "Song | Artist")
        s = s.substringBefore('|')
        return s.replace(Regex("[\\s._\\-:\\(\\[\\{]+$"), "").trim()
    }

    private val attemptedChannelCovers = java.util.Collections.synchronizedSet(HashSet<Long>())

    fun cleanChannelTitleForSearch(raw: String): String = cleanTmdbTitle(raw, stripPartMarkers = true).ifBlank { raw.trim() }

    fun extractSeasonNumber(raw: String): Int? {
        val m = Regex("""(?i)\b(?:season\s*0?(\d{1,2})|s0?(\d{1,2})(?:\b|e\d))""").find(raw) ?: return null
        return (m.groupValues[1].ifBlank { m.groupValues[2] }).toIntOrNull()
    }

    suspend fun searchTmdbPostersForChannel(query: String): List<TmdbTitle> {
        val key = app.prefs.tmdbApiKey
        if (key.isBlank() || query.isBlank()) return emptyList()
        val stripped = query.replace(Regex("""(?i)\b(?:season\s*\d{1,2}|s\d{1,2})\b"""), "").trim()
        val q = stripped.ifBlank { query.trim() }
        return app.tmdb.searchMulti(key, q).filter { !it.posterPath.isNullOrBlank() }
    }

    suspend fun getTmdbPosterOptions(title: TmdbTitle): List<com.aetherstream.app.tmdb.TmdbPosterOption> {
        val key = app.prefs.tmdbApiKey
        if (key.isBlank()) {
            val p = title.posterPath ?: return emptyList()
            return listOf(com.aetherstream.app.tmdb.TmdbPosterOption("Main", p))
        }
        return app.tmdb.getPosterOptions(key, title.id, title.isTv, title.posterPath)
    }

    suspend fun uploadChannelPfp(chatId: Long, localFilePath: String): Result<Unit> {
        val res = app.tdlib.setChatPhoto(chatId, localFilePath)
        if (res.isSuccess) {
            refreshChannels()
        }
        return res
    }

    fun ensureChannelCover(channel: ChannelInfo) {
        if (channel.photoFileId != null) {
            ensureFileDownloaded(channel.photoFileId)
            return
        }
        val key = app.prefs.tmdbApiKey
        if (key.isBlank()) return
        if (_state.value.channelCoversByChatId.containsKey(channel.chatId)) return
        if (!attemptedChannelCovers.add(channel.chatId)) return
        if (!isDedicatedMediaChannel(channel.title)) return

        viewModelScope.launch {
            try {
                fun normExact(s: String): String =
                    s.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

                fun normNoArticle(s: String): String =
                    normExact(s).removePrefix("the ").removePrefix("a ").removePrefix("an ").trim()

                val rawTitle = channel.title
                val yearHint = Regex("\\b(19[2-9]\\d|20[0-3]\\d)\\b").find(rawTitle)?.groupValues?.getOrNull(1)
                val primary = cleanTmdbTitle(rawTitle, stripPartMarkers = false)
                val stripped = cleanTmdbTitle(rawTitle, stripPartMarkers = true)
                val candidates = linkedSetOf<String>().apply {
                    primary.takeIf { it.length >= 2 }?.let { add(it) }
                    stripped.takeIf { it.length >= 2 }?.let { add(it) }
                }
                if (candidates.isEmpty()) return@launch

                for (cand in candidates) {
                    val candNorm = normExact(cand)
                    val candNoArt = normNoArticle(cand)
                    val candCompact = candNorm.replace(" ", "")
                    if (candNorm.length < 2) continue

                    val results = app.tmdb.searchMulti(key, cand)
                    val exactMatches = results.filter { r ->
                        if (r.posterPath.isNullOrBlank() && r.backdropPath.isNullOrBlank()) return@filter false
                        val rNorm = normExact(r.displayTitle)
                        val rNoArt = normNoArticle(r.displayTitle)
                        rNorm == candNorm ||
                            (candNoArt.length >= 3 && rNoArt == candNoArt) ||
                            (candCompact.length >= 4 && rNorm.replace(" ", "") == candCompact)
                    }

                    val picked = exactMatches.firstOrNull { yearHint != null && it.displayYear == yearHint }
                        ?: exactMatches.maxByOrNull { it.voteAverage }

                    if (picked != null) {
                        val art = ChannelCoverArt(
                            posterUrl = picked.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                            backdropUrl = picked.backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" },
                        )
                        _state.update { it.copy(channelCoversByChatId = it.channelCoversByChatId + (channel.chatId to art)) }
                        return@launch
                    }
                }
            } catch (_: Throwable) {
            }
        }
    }

    private val ytHttpClient: okhttp3.OkHttpClient by lazy {
        okhttp3.OkHttpClient.Builder()
            .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }
    private val ytThumbQueryCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val musicChannelNameRegex = Regex("(?i)\\b(music|songs?|mv|audio|beats|lyrical|jukebox|ost)\\b")

    private suspend fun resolveYouTubeThumb(item: MediaItem): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val rawCombined = "${item.caption} ${item.rawFileName} ${item.meta.displayTitle}"
            val directId = Regex("""(?:youtube\.com/watch\?v=|youtu\.be/|youtube\.com/shorts/)([A-Za-z0-9_-]{11})""")
                .find(rawCombined)?.groupValues?.get(1)
                ?: Regex("""\[([A-Za-z0-9_-]{11})\]""").find(item.rawFileName)?.groupValues?.get(1)

            val query = item.meta.displayTitle
                .replace(Regex("""(?i)\.(mp4|mkv|webm|mov|avi)$"""), "")
                .replace(Regex("""(?i)\b(2160p|1080p|720p|480p|web[\s._-]?dl|webrip|bluray|x26[45]|h\.?26[45]|hevc)\b.*$"""), "")
                .replace(Regex("""\s+"""), " ")
                .trim()
                .take(100)

            val cacheKey = directId ?: query.lowercase()
            if (cacheKey.isBlank()) return@withContext null
            ytThumbQueryCache[cacheKey]?.let { return@withContext it }

            val videoId = directId ?: run {
                val encoded = java.net.URLEncoder.encode(query, "UTF-8")
                val req = okhttp3.Request.Builder()
                    .url("https://www.youtube.com/results?search_query=$encoded")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .build()
                ytHttpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@run null
                    val html = resp.body?.string().orEmpty()
                    Regex(""""videoId":"([A-Za-z0-9_-]{11})"""").find(html)?.groupValues?.get(1)
                }
            } ?: return@withContext null

            val candidates = listOf(
                "https://i.ytimg.com/vi/$videoId/maxresdefault.jpg",
                "https://i.ytimg.com/vi/$videoId/hq720.jpg",
                "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            )
            var bestUrl = candidates.last()
            for (u in candidates.dropLast(1)) {
                val ok = runCatching {
                    val head = okhttp3.Request.Builder().url(u).head().build()
                    ytHttpClient.newCall(head).execute().use { it.isSuccessful }
                }.getOrDefault(false)
                if (ok) {
                    bestUrl = u
                    break
                }
            }
            ytThumbQueryCache[cacheKey] = bestUrl
            bestUrl
        } catch (_: Throwable) {
            null
        }
    }

    fun ensureMediaCover(item: MediaItem) {
        if (item.thumbFileId != null) {
            ensureFileDownloaded(item.thumbFileId)
        }
        val key = app.prefs.tmdbApiKey
        if (key.isBlank()) return
        val hasCover = _state.value.mediaCoversByKey.containsKey(item.key)
        val hasTitle = _state.value.episodeTitlesByKey.containsKey(item.key)
        if (hasCover && hasTitle) return
        if (!inFlightCovers.add(item.key)) return
        viewModelScope.launch {
            try {
                val channelTitle = _state.value.channels.firstOrNull { it.chatId == item.chatId }?.title.orEmpty()
                val rawTitle = item.meta.displayTitle
                val combinedMeta = "$rawTitle ${item.rawFileName} $channelTitle".replace('_', ' ')
                val looksLikeTv = Regex("(?i)\\b(S\\d{1,2}[\\s._-]*E\\d{1,3}|S\\d{1,2}|Season[\\s._-]*\\d+|Episode[\\s._-]*\\d+)\\b").containsMatchIn(combinedMeta)

                // Music videos: fetch 16:9 thumbnail from YouTube instead of TMDB
                val isMusicItem = musicChannelNameRegex.containsMatchIn(channelTitle) || musicTitleRegex.containsMatchIn(rawTitle)
                if (isMusicItem) {
                    if (!hasCover) {
                        val ytUrl = resolveYouTubeThumb(item)
                        if (ytUrl != null) {
                            _state.update { it.copy(mediaCoversByKey = it.mediaCoversByKey + (item.key to ytUrl)) }
                            scheduleSaveMediaCoverCache()
                        }
                    }
                    return@launch
                }
                if (nonTmdbChannelRegex.containsMatchIn(channelTitle)) return@launch
                if (!looksLikeTv && item.durationSec in 1..900 && item.thumbFileId != null) return@launch

                fun normTitle(s: String): String =
                    s.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

                val filePrimary = cleanTmdbTitle(rawTitle, stripPartMarkers = false)
                val fileStripped = cleanTmdbTitle(rawTitle, stripPartMarkers = true)
                val channelClean = cleanTmdbTitle(channelTitle, stripPartMarkers = true)
                val channelNorm = normTitle(channelClean)
                val isGenericChannel = channelNorm.isBlank() ||
                    channelNorm in genericChannelNames ||
                    nonTmdbChannelRegex.containsMatchIn(channelTitle)

                val fileNorm = normTitle(fileStripped)
                val fileTokens = fileNorm.split(' ').filter { it.length >= 3 }.toSet()
                val chanTokens = channelNorm.split(' ').filter { it.length >= 3 }.toSet()
                val allowChannelFallback = !isGenericChannel && (
                    fileNorm.length < 2 ||
                        (fileTokens.isNotEmpty() && fileTokens.any { it in chanTokens })
                    )

                val baseBeforeSubtitle = Regex("\\s+[-:–—]\\s+").split(filePrimary, 2)
                    .firstOrNull()?.trim().orEmpty()
                val candidates = linkedSetOf<String>().apply {
                    filePrimary.takeIf { it.length >= 2 }?.let { add(it) }
                    fileStripped.takeIf { it.length >= 2 }?.let { add(it) }
                    if (baseBeforeSubtitle.length >= 3 && baseBeforeSubtitle != filePrimary) {
                        add(baseBeforeSubtitle)
                    }
                    if (allowChannelFallback && channelClean.length >= 2) {
                        add(channelClean)
                    }
                }
                if (candidates.isEmpty()) return@launch

                val yearRegex = Regex("(?<!\\d)(19[2-9]\\d|20[0-3]\\d)(?![\\dpPkK])")
                val fileYears = yearRegex.findAll(rawTitle).map { it.groupValues[1] }.toList()
                val targetYear = when {
                    fileYears.size >= 2 -> fileYears[1] // e.g. "1984 1984" -> 2nd is release year
                    fileYears.size == 1 && normTitle(filePrimary) != fileYears[0] -> fileYears[0]
                    else -> yearRegex.find(item.rawFileName)?.groupValues?.get(1)
                        ?: if (allowChannelFallback) yearRegex.find(channelTitle)?.groupValues?.get(1) else null
                }

                val (seasonNum, episodeNum) = extractSeasonEpisode(rawTitle, item.rawFileName, channelTitle)
                var resolvedMatch: TmdbResolvedShow? = null
                for (q in candidates) {
                    val cacheKey = "${q.lowercase()}|${targetYear.orEmpty()}|$looksLikeTv"
                    val cached = tmdbShowMatchCache[cacheKey]
                    if (cached != null) {
                        resolvedMatch = cached
                        break
                    }

                    val deferred = tmdbShowMatchInFlight.computeIfAbsent(cacheKey) {
                        viewModelScope.async {
                            try {
                                val qNorm = normTitle(q)
                                val qWords = qNorm.split(' ').filter { it.isNotBlank() }.toSet()
                                val results = app.tmdb.searchMulti(key, q)
                                    .filter { it.mediaType != "person" && (!it.backdropPath.isNullOrBlank() || !it.posterPath.isNullOrBlank()) }

                                val scored = results.mapNotNull { cand ->
                                    val cNorm = normTitle(cand.displayTitle)
                                    val cWords = cNorm.split(' ').filter { it.isNotBlank() }.toSet()

                                    // Strict year check: allow 2-year festival-premiere gap only on exact title match
                                    val cYear = cand.displayYear
                                    val yearScore = if (targetYear != null && cYear.length == 4) {
                                        val diff = kotlin.math.abs((cYear.toIntOrNull() ?: 0) - (targetYear.toIntOrNull() ?: 0))
                                        when {
                                            diff == 0 -> 120
                                            diff == 1 -> 45
                                            diff == 2 && cNorm == qNorm -> 20
                                            else -> return@mapNotNull null
                                        }
                                    } else {
                                        0
                                    }

                                    // Strict title match check
                                    val titleScore = when {
                                        cNorm == qNorm -> 120
                                        qNorm.length >= 4 && (cNorm.startsWith("$qNorm ") || qNorm.startsWith("$cNorm ")) -> 65
                                        qWords.isNotEmpty() && cWords.isNotEmpty() -> {
                                            val overlap = qWords.count { it in cWords }
                                            val ratio = overlap.toDouble() / maxOf(qWords.size, cWords.size)
                                            if (ratio >= 0.65) (ratio * 80).toInt() else return@mapNotNull null
                                        }
                                        else -> return@mapNotNull null
                                    }

                                    val typeScore = if (cand.isTv == looksLikeTv) 25 else -15
                                    val backdropBonus = if (!cand.backdropPath.isNullOrBlank()) 5 else 0
                                    val total = titleScore + yearScore + typeScore + backdropBonus + cand.voteAverage.toInt().coerceIn(0, 10)
                                    cand to total
                                }

                                val best = scored.maxByOrNull { it.second }
                                val minAccept = if (targetYear != null) 140 else 95
                                val hit = if (best != null && best.second >= minAccept) best.first else null
                                val path = hit?.backdropPath ?: hit?.posterPath
                                if (hit != null && !path.isNullOrBlank()) {
                                    TmdbResolvedShow(
                                        id = hit.id,
                                        isTv = hit.isTv,
                                        defaultUrl = "https://image.tmdb.org/t/p/w780$path",
                                        title = hit.displayTitle.trim(),
                                        year = hit.displayYear.trim(),
                                    ).also { tmdbShowMatchCache[cacheKey] = it }
                                } else {
                                    null
                                }
                            } catch (_: Throwable) {
                                null
                            } finally {
                                tmdbShowMatchInFlight.remove(cacheKey)
                            }
                        }
                    }

                    val match = deferred.await()
                    if (match != null) {
                        resolvedMatch = match
                        break
                    }
                }

                var resolvedUrl: String? = resolvedMatch?.defaultUrl
                var savedTitle = false
                if (resolvedMatch != null && resolvedMatch.isTv && seasonNum != null) {
                    val sKey = "${resolvedMatch.id}|$seasonNum"
                    val seasonDetail = tmdbSeasonCache[sKey] ?: tmdbSeasonInFlight.computeIfAbsent(sKey) {
                        viewModelScope.async {
                            try {
                                app.tmdb.getSeasonDetails(key, resolvedMatch.id, seasonNum)
                                    ?.also { tmdbSeasonCache[sKey] = it }
                            } catch (_: Throwable) {
                                null
                            } finally {
                                tmdbSeasonInFlight.remove(sKey)
                            }
                        }
                    }.await()

                    if (seasonDetail != null) {
                        val epObj = episodeNum?.let { ep ->
                            seasonDetail.episodes.firstOrNull { it.episodeNumber == ep }
                        }
                        val epStill = epObj?.stillPath
                        resolvedUrl = when {
                            !epStill.isNullOrBlank() -> "https://image.tmdb.org/t/p/w780$epStill"
                            !seasonDetail.posterPath.isNullOrBlank() -> "https://image.tmdb.org/t/p/w500${seasonDetail.posterPath}"
                            else -> resolvedMatch.defaultUrl
                        }
                        if (episodeNum != null) {
                            val code = "S%02dE%02d".format(seasonNum, episodeNum)
                            val epName = epObj?.name?.trim().orEmpty().ifBlank { resolvedMatch.title }
                            if (epName.isNotBlank()) {
                                _state.update { it.copy(episodeTitlesByKey = it.episodeTitlesByKey + (item.key to "$code\t$epName")) }
                                scheduleSaveEpisodeTitleCache()
                                savedTitle = true
                            }
                        }
                    }
                }
                if (!savedTitle && resolvedMatch != null && resolvedMatch.title.isNotBlank()) {
                    val tag = when {
                        seasonNum != null && episodeNum != null -> "S%02dE%02d".format(seasonNum, episodeNum)
                        resolvedMatch.year.isNotBlank() -> resolvedMatch.year
                        else -> targetYear.orEmpty()
                    }
                    _state.update { it.copy(episodeTitlesByKey = it.episodeTitlesByKey + (item.key to "$tag\t${resolvedMatch.title}")) }
                    scheduleSaveEpisodeTitleCache()
                }

                if (resolvedUrl != null) {
                    _state.update { it.copy(mediaCoversByKey = it.mediaCoversByKey + (item.key to resolvedUrl)) }
                    scheduleSaveMediaCoverCache()
                }
            } finally {
                inFlightCovers.remove(item.key)
            }
        }
    }
    private fun prefetchTmdbCovers(items: List<MediaItem>) {
        items.forEach { ensureMediaCover(it) }
    }

    fun updateSearchQuery(q: String) {
        val clean = q.trim()
        _state.update { st ->
            val localMatches = if (clean.isBlank()) {
                emptyList()
            } else {
                st.channels.filter {
                    it.chatId !in st.hiddenChannelIds && it.title.contains(clean, ignoreCase = true)
                }
            }
            st.copy(
                searchQuery = q,
                searchChannels = localMatches,
                searchResults = if (clean.isBlank()) emptyList() else st.searchResults,
                isSearching = if (clean.isBlank()) false else st.isSearching,
            )
        }
    }

    fun setSearchFilter(k: MediaKind?) = _state.update { it.copy(searchFilter = k) }

    fun runSearch(explicitQuery: String? = null, fallbackQuery: String? = null) {
        val q = (explicitQuery ?: _state.value.searchQuery).trim()
        if (q.isBlank()) return
        val fb = fallbackQuery?.trim()?.takeIf { it.isNotBlank() && !it.equals(q, ignoreCase = true) }
        val initLocal = _state.value.channels.filter {
            it.chatId !in _state.value.hiddenChannelIds && it.title.contains(q, ignoreCase = true)
        }
        _state.update { it.copy(searchQuery = q, searchChannels = initLocal, isSearching = true) }
        viewModelScope.launch {
            suspend fun executeQuery(query: String, localHits: List<ChannelInfo>): Pair<List<MediaItem>, List<ChannelInfo>> {
                val st = _state.value
                val channelsById = st.channels.associateBy { it.chatId }
                val (media, remote) = coroutineScope {
                    val mediaDef = async {
                        app.tdlib.searchAllMedia(
                            query = query,
                            channelsById = channelsById,
                            hiddenChannelIds = st.hiddenChannelIds,
                        )
                    }
                    val chatsDef = async {
                        app.tdlib.searchChats(
                            query = query,
                            hiddenChannelIds = st.hiddenChannelIds,
                        )
                    }
                    mediaDef.await() to chatsDef.await()
                }
                val merged = (localHits + remote)
                    .distinctBy { it.chatId }
                    .filter { it.chatId !in _state.value.hiddenChannelIds }
                return media to merged
            }

            var activeQuery = q
            var (foundMedia, mergedChats) = executeQuery(q, initLocal)
            if (foundMedia.isEmpty() && mergedChats.isEmpty() && fb != null) {
                activeQuery = fb
                val fbLocal = _state.value.channels.filter {
                    it.chatId !in _state.value.hiddenChannelIds && it.title.contains(fb, ignoreCase = true)
                }
                val (fbMedia, fbChats) = executeQuery(fb, fbLocal)
                foundMedia = fbMedia
                mergedChats = fbChats
            }

            _state.update {
                it.copy(
                    searchQuery = activeQuery,
                    searchResults = foundMedia,
                    searchChannels = mergedChats,
                    isSearching = false,
                )
            }
            prefetchFileIds(mergedChats.mapNotNull { it.photoFileId }.take(20))
            prefetchFileIds(foundMedia.mapNotNull { it.thumbFileId }.take(20))
            prefetchTmdbCovers(foundMedia.take(25))
        }
    }
    fun selectExploreFilter(pill: String) {
        _state.update { it.copy(discoverTab = pill) }
        if (_state.value.trendingAll.isEmpty()) loadDiscover(pill)
    }

    fun loadDiscover(tab: String = "All") {
        _state.update { it.copy(discoverTab = tab) }
        val key = app.prefs.tmdbApiKey
        if (key.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingDiscover = true) }
            coroutineScope {
                val trAll = async { app.tmdb.getTrending(key, "all") }
                val popM = async { app.tmdb.getPopular(key, "movie") }
                val popTv = async { app.tmdb.getPopular(key, "tv") }
                val topM = async { app.tmdb.getTopRated(key, "movie") }
                val topTv = async { app.tmdb.getTopRated(key, "tv") }
                val upM = async { app.tmdb.getUpcoming(key) }
                _state.update {
                    it.copy(
                        trendingAll = trAll.await(),
                        popularMovies = popM.await(),
                        popularShows = popTv.await(),
                        topRatedMovies = topM.await(),
                        topRatedShows = topTv.await(),
                        upcomingMovies = upM.await(),
                        isLoadingDiscover = false,
                    )
                }
            }
        }
    }

    fun searchTmdb(query: String) {
        _state.update { it.copy(tmdbSearchQuery = query) }
        val key = app.prefs.tmdbApiKey
        if (key.isBlank()) return
        if (query.trim().length < 2) {
            loadDiscover(_state.value.discoverTab)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoadingDiscover = true) }
            val res = app.tmdb.searchMulti(key, query)
            _state.update { it.copy(discoverItems = res, isLoadingDiscover = false) }
        }
    }

    fun openTmdbTitle(title: TmdbTitle) {
        val key = app.prefs.tmdbApiKey
        if (key.isBlank()) return
        viewModelScope.launch {
            val detail = app.tmdb.getDetails(key, title.id, title.isTv) ?: return@launch
            _state.update { stCur ->
                val newStack = if (stCur.overlay != OverlayScreen.None) {
                    stCur.overlayBackStack + stCur.overlay
                } else {
                    stCur.overlayBackStack
                }
                stCur.copy(overlay = OverlayScreen.TmdbDetail(detail, title.isTv), overlayBackStack = newStack)
            }
        }
    }

    fun searchFromTmdb(detail: TmdbDetailResponse, isTv: Boolean) {
        val name = detail.title ?: detail.name ?: return
        val cleanTitle = name.replace(Regex("[^\\p{L}\\p{N} ]"), " ").replace(Regex("\\s+"), " ").trim()
        if (cleanTitle.isBlank()) return
        val year = (detail.releaseDate ?: detail.firstAirDate).orEmpty().take(4)
        val primaryQuery = if (!isTv && year.length == 4) "$cleanTitle $year" else cleanTitle
        val fallbackQuery = if (!isTv && year.length == 4) cleanTitle else null
        val cur = _state.value
        tmdbSearchReturnTarget = Triple(cur.activeTab, cur.overlay, cur.overlayBackStack)
        _state.update { it.copy(overlay = OverlayScreen.None, overlayBackStack = emptyList(), activeTab = AppTab.SEARCH, searchQuery = primaryQuery) }
        runSearch(primaryQuery, fallbackQuery)
    }

    // Settings mutations
    fun setHwDecode(v: Boolean) { app.prefs.hwDecode = v; _state.update { it.copy(hwDecode = v) } }
    fun setAutoPlayNext(v: Boolean) { app.prefs.autoPlayNext = v; _state.update { it.copy(autoPlayNext = v) } }
    fun setSeamlessNext(v: Boolean) { app.prefs.seamlessNext = v; _state.update { it.copy(seamlessNext = v) } }
    fun setShowSkipButtons(v: Boolean) { app.prefs.showSkipButtons = v; _state.update { it.copy(showSkipButtons = v) } }
    fun setRememberLoop(v: Boolean) { app.prefs.rememberLoop = v; _state.update { it.copy(rememberLoop = v) } }
    fun setGestures(dtap: Boolean, bright: Boolean, vol: Boolean, holdSpeed: Boolean = app.prefs.holdForSpeed) {
        app.prefs.doubleTapSeek = dtap; app.prefs.swipeBrightness = bright; app.prefs.swipeVolume = vol; app.prefs.holdForSpeed = holdSpeed
        _state.update { it.copy(doubleTapSeek = dtap, swipeBrightness = bright, swipeVolume = vol, holdForSpeed = holdSpeed) }
    }
    fun setDoubleBackToExit(v: Boolean) { app.prefs.doubleBackToExit = v; _state.update { it.copy(doubleBackToExit = v) } }

    fun saveTmdbKey(k: String) { app.prefs.tmdbApiKey = k; _state.update { it.copy(tmdbApiKey = app.prefs.tmdbApiKey) }; loadDiscover(_state.value.discoverTab) }

    fun setMediaCardDesign(d: CardDesign) { app.prefs.mediaCardDesign = d; _state.update { it.copy(mediaCardDesign = d) } }

    fun markWatchProgressWatched(keys: Set<String>) {
        if (keys.isEmpty()) return
        app.prefs.removeWatchProgressKeys(keys)
        _state.update { it.copy(watchProgress = app.prefs.getWatchProgressList()) }
    }
    fun setChannelCardDesign(d: CardDesign) { app.prefs.channelCardDesign = d; _state.update { it.copy(channelCardDesign = d) } }
    fun setShowSeeAll(v: Boolean) { app.prefs.showSeeAllCards = v; _state.update { it.copy(showSeeAllCards = v) } }
    fun setBadgesMode(m: String) { app.prefs.badgesMode = m; _state.update { it.copy(badgesMode = m) } }

    fun setContentControlsEnabled(v: Boolean) { app.prefs.contentControlsEnabled = v; _state.update { it.copy(contentControlsEnabled = v) } }
    fun savePin(pin: String) { app.prefs.pinCode = pin; _state.update { it.copy(hasPin = pin.length == 6, contentControlsEnabled = pin.length == 6) } }
    fun setLockedScreens(s: Set<String>) { app.prefs.setLockedScreens(s); _state.update { it.copy(lockedScreens = s) } }
    fun setLockedChannelIds(ids: Set<Long>) {
        app.prefs.setLockedChannelIds(ids)
        _state.update { it.copy(lockedChannelIds = ids, unlockedThisSession = it.unlockedThisSession.filterNot { k -> k.startsWith("channel:") }.toSet()) }
    }
    fun setLockedFolderIds(ids: Set<Int>) {
        app.prefs.setLockedFolderIds(ids)
        _state.update { it.copy(lockedFolderIds = ids, unlockedThisSession = it.unlockedThisSession.filterNot { k -> k.startsWith("folder:") }.toSet()) }
    }
    fun setHiddenChannelIds(ids: Set<Long>) {
        app.prefs.setHiddenChannelIds(ids)
        _state.update { st ->
            st.copy(
                hiddenChannelIds = ids,
                recentMedia = st.recentMedia.filter { it.chatId !in ids },
                searchResults = st.searchResults.filter { it.chatId !in ids },
            )
        }
        refreshRecentMedia()
    }
    fun setHiddenFolderIds(ids: Set<Int>) {
        app.prefs.setHiddenFolderIds(ids)
        _state.update { it.copy(hiddenFolderIds = ids) }
    }

    fun refreshWatchProgress() {
        _state.update { it.copy(watchProgress = app.prefs.getWatchProgressList()) }
    }

    fun refreshStorage() {
        viewModelScope.launch {
            app.cacheManager.enforceStreamCachePolicy()
            val b = app.cacheManager.getBreakdown()
            _state.update { it.copy(storage = b) }
        }
    }

    fun clearStorage(videos: Boolean, docs: Boolean, thumbs: Boolean, other: Boolean, clearWatch: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isClearingCache = true) }
            if (clearWatch) {
                app.prefs.clearWatchProgress()
                _state.update { it.copy(watchProgress = emptyList()) }
            }
            val b = app.cacheManager.clearCategory(videos, docs, thumbs, other)
            _state.update { st ->
                st.copy(
                    storage = b,
                    thumbsByFileId = if (thumbs) emptyMap() else st.thumbsByFileId,
                    isClearingCache = false,
                )
            }
            if (thumbs) {
                _state.value.userProfile.photoFileId?.let { prefetchFileIds(listOf(it)) }
            }
        }
    }

    fun exportBackupJson(): String = app.prefs.exportBackupJson()

    fun setBackupStatus(msg: String?) {
        _state.update { it.copy(backupStatus = msg) }
    }

    fun dismissPostLoginBackupPrompt() {
        _state.update { it.copy(showPostLoginBackupPrompt = false, backupStatus = null) }
    }

    private fun applyRestoredState() {
        val pinned = app.prefs.getPinnedChannelIds()
        _state.update {
            it.copy(
                pinnedChannelIds = pinned,
                isChannelSetupComplete = pinned.isNotEmpty() || it.isChannelSetupComplete,
                showPostLoginBackupPrompt = false,
                watchProgress = app.prefs.getWatchProgressList(),
                tmdbApiKey = app.prefs.tmdbApiKey,
                mediaCardDesign = app.prefs.mediaCardDesign,
                channelCardDesign = app.prefs.channelCardDesign,
                showSeeAllCards = app.prefs.showSeeAllCards,
                badgesMode = app.prefs.badgesMode,
                contentControlsEnabled = app.prefs.contentControlsEnabled,
                hasPin = app.prefs.pinCode.length == 6,
                lockedScreens = app.prefs.getLockedScreens(),
                lockedChannelIds = app.prefs.getLockedChannelIds(),
                lockedFolderIds = app.prefs.getLockedFolderIds(),
                hiddenChannelIds = app.prefs.getHiddenChannelIds(),
                hiddenFolderIds = app.prefs.getHiddenFolderIds(),
                hwDecode = app.prefs.hwDecode,
                autoPlayNext = app.prefs.autoPlayNext,
                seamlessNext = app.prefs.seamlessNext,
                showSkipButtons = app.prefs.showSkipButtons,
                rememberLoop = app.prefs.rememberLoop,
                doubleTapSeek = app.prefs.doubleTapSeek,
                swipeBrightness = app.prefs.swipeBrightness,
                swipeVolume = app.prefs.swipeVolume,
                holdForSpeed = app.prefs.holdForSpeed,
                doubleBackToExit = app.prefs.doubleBackToExit,
            libraryOrder = app.prefs.libraryOrder,
            tmdbChannelCovers = app.prefs.tmdbChannelCovers,
            tmdbMediaThumbnails = app.prefs.tmdbMediaThumbnails,
            tmdbEpisodeTitles = app.prefs.tmdbEpisodeTitles,
            tmdbCoverOnlySelected = app.prefs.tmdbCoverOnlySelected,
            tmdbCoverExcludedChatIds = app.prefs.tmdbCoverExcludedChatIds,
            tmdbCoverIncludedChatIds = app.prefs.tmdbCoverIncludedChatIds,
            tmdbThumbOnlySelected = app.prefs.tmdbThumbOnlySelected,
            tmdbThumbExcludedChatIds = app.prefs.tmdbThumbExcludedChatIds,
            tmdbThumbIncludedChatIds = app.prefs.tmdbThumbIncludedChatIds,
            tmdbTitleOnlySelected = app.prefs.tmdbTitleOnlySelected,
            tmdbTitleExcludedChatIds = app.prefs.tmdbTitleExcludedChatIds,
            tmdbTitleIncludedChatIds = app.prefs.tmdbTitleIncludedChatIds,
            )
        }
        refreshRecentMedia()
    }

    fun importBackupJson(raw: String, sourceLabel: String = "file") {
        viewModelScope.launch {
            _state.update { it.copy(isBackupBusy = true, backupStatus = "Restoring from $sourceLabel...") }
            val res = runCatching { app.prefs.importBackupJson(raw) }
            res.onSuccess { data ->
                applyRestoredState()
                _state.update {
                    it.copy(
                        isBackupBusy = false,
                        backupStatus = "Restored ${data.pinnedChannelIds.size} channels, ${data.watchProgress.size} continue-watching items & all settings.",
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isBackupBusy = false,
                        backupStatus = "Restore failed: ${err.message ?: "Invalid backup JSON"}",
                    )
                }
            }
        }
    }

    fun backupToSavedMessages() {
        viewModelScope.launch {
            if (!app.tdlib.isReady()) {
                _state.update { it.copy(backupStatus = "Telegram is not connected yet.") }
                return@launch
            }
            _state.update { it.copy(isBackupBusy = true, backupStatus = "Uploading backup to Saved Messages...") }
            val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val meId = _state.value.userProfile.userId.takeIf { it != 0L }
                        ?: app.tdlib.getMe().userId
                    if (meId == 0L) error("Could not resolve Telegram user ID.")

                    val chat = app.tdlib.send(
                        org.drinkless.tdlib.TdApi.CreatePrivateChat().apply {
                            userId = meId
                            force = false
                        },
                        10_000L,
                    ) as? org.drinkless.tdlib.TdApi.Chat
                    val chatId = chat?.id ?: meId

                    val dir = java.io.File(app.cacheDir, "backup_upload").apply { mkdirs() }
                    dir.listFiles()?.forEach { runCatching { it.delete() } }

                    val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US)
                        .format(java.util.Date())
                    val outFile = java.io.File(dir, "aetherstream_backup_$stamp.json")
                    val payload = app.prefs.exportBackupJson()
                    outFile.writeText(payload, Charsets.UTF_8)

                    val docContent = org.drinkless.tdlib.TdApi.InputMessageDocument().apply {
                        document = org.drinkless.tdlib.TdApi.InputDocument().apply {
                            document = org.drinkless.tdlib.TdApi.InputFileLocal().apply {
                                path = outFile.absolutePath
                            }
                            disableContentTypeDetection = true
                        }
                        caption = org.drinkless.tdlib.TdApi.FormattedText().apply {
                            text = "#AetherStreamBackup\nAetherStream Encrypted Backup"
                        }
                    }
                    val sent = app.tdlib.send(
                        org.drinkless.tdlib.TdApi.SendMessage().apply {
                            this.chatId = chatId
                            inputMessageContent = docContent
                        },
                        15_000L,
                    )
                    if (sent == null || sent is org.drinkless.tdlib.TdApi.Error) {
                        val msg = (sent as? org.drinkless.tdlib.TdApi.Error)?.message ?: "Upload failed"
                        error(msg)
                    }
                    outFile.name
                }
            }
            result.onSuccess { name ->
                _state.update {
                    it.copy(
                        isBackupBusy = false,
                        backupStatus = "Uploaded $name to Telegram Saved Messages.",
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isBackupBusy = false,
                        backupStatus = "Telegram backup failed: ${err.message ?: "Unknown error"}",
                    )
                }
            }
        }
    }

    fun restoreFromSavedMessages() {
        viewModelScope.launch {
            if (!app.tdlib.isReady()) {
                _state.update { it.copy(backupStatus = "Telegram is not connected yet.") }
                return@launch
            }
            _state.update { it.copy(isBackupBusy = true, backupStatus = "Searching Saved Messages for latest backup...") }
            val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val meId = _state.value.userProfile.userId.takeIf { it != 0L }
                        ?: app.tdlib.getMe().userId
                    if (meId == 0L) error("Could not resolve Telegram user ID.")

                    val chat = app.tdlib.send(
                        org.drinkless.tdlib.TdApi.CreatePrivateChat().apply {
                            userId = meId
                            force = false
                        },
                        10_000L,
                    ) as? org.drinkless.tdlib.TdApi.Chat
                    val chatId = chat?.id ?: meId

                    var foundFileId = 0
                    var foundName = ""
                    var fromId = 0L
                    for (page in 0 until 3) {
                        val history = app.tdlib.send(
                            org.drinkless.tdlib.TdApi.GetChatHistory().apply {
                                this.chatId = chatId
                                fromMessageId = fromId
                                offset = 0
                                limit = 40
                                onlyLocal = false
                            },
                            12_000L,
                        ) as? org.drinkless.tdlib.TdApi.Messages ?: break
                        val msgs = history.messages
                        if (msgs.isEmpty()) break

                        for (m in msgs) {
                            val doc = m.content as? org.drinkless.tdlib.TdApi.MessageDocument ?: continue
                            val fname = doc.document?.fileName.orEmpty()
                            val cap = doc.caption?.text.orEmpty()
                            val matches = (fname.startsWith("aetherstream_backup", ignoreCase = true) && fname.endsWith(".json", ignoreCase = true)) ||
                                (cap.contains("#AetherStreamBackup", ignoreCase = true) && fname.endsWith(".json", ignoreCase = true))
                            if (matches) {
                                foundFileId = doc.document?.document?.id ?: 0
                                foundName = fname
                                break
                            }
                        }
                        if (foundFileId != 0) break
                        fromId = msgs.last().id
                    }

                    if (foundFileId == 0) error("No Aether Stream backup found in Saved Messages.")

                    val downloaded = app.tdlib.send(
                        org.drinkless.tdlib.TdApi.DownloadFile(foundFileId, 32, 0L, 0L, true),
                        20_000L,
                    ) as? org.drinkless.tdlib.TdApi.File
                    val path = downloaded?.local?.path.orEmpty()
                    if (path.isBlank() || !java.io.File(path).exists()) {
                        error("Failed to download $foundName from Telegram.")
                    }
                    foundName to java.io.File(path).readText(Charsets.UTF_8)
                }
            }
            result.onSuccess { (fname, raw) ->
                val parsed = runCatching { app.prefs.importBackupJson(raw) }
                parsed.onSuccess { data ->
                    applyRestoredState()
                    _state.update {
                        it.copy(
                            isBackupBusy = false,
                            backupStatus = "Restored $fname (${data.pinnedChannelIds.size} channels, ${data.watchProgress.size} progress & all settings).",
                        )
                    }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isBackupBusy = false,
                            backupStatus = "Backup file invalid: ${err.message}",
                        )
                    }
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isBackupBusy = false,
                        backupStatus = err.message ?: "Restore from Saved Messages failed.",
                    )
                }
            }
        }
    }
}

enum class TmdbFeature(val label: String) {
    COVERS("Channel covers"),
    THUMBS("Media thumbnails"),
    TITLES("Media titles"),
}

fun MainUiState.showTmdbChannelCover(chatId: Long): Boolean =
    tmdbChannelCovers && if (tmdbCoverOnlySelected) chatId in tmdbCoverIncludedChatIds else chatId !in tmdbCoverExcludedChatIds

fun MainUiState.showTmdbMediaThumb(chatId: Long): Boolean =
    tmdbMediaThumbnails && if (tmdbThumbOnlySelected) chatId in tmdbThumbIncludedChatIds else chatId !in tmdbThumbExcludedChatIds

fun MainUiState.showTmdbEpisodeTitle(chatId: Long): Boolean =
    tmdbEpisodeTitles && if (tmdbTitleOnlySelected) chatId in tmdbTitleIncludedChatIds else chatId !in tmdbTitleExcludedChatIds