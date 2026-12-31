package com.aetherstream.app.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aetherstream.app.data.MediaItem

object PlayerQueue {
    var items: List<MediaItem> by mutableStateOf(emptyList())
    var currentIndex: Int by mutableIntStateOf(0)
    var episodeTitlesByKey: Map<String, String> by mutableStateOf(emptyMap())
}