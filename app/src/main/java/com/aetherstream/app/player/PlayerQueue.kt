package com.aetherstream.app.player

import com.aetherstream.app.data.MediaItem

object PlayerQueue {
    var items: List<MediaItem> = emptyList()
    var currentIndex: Int = 0
}
