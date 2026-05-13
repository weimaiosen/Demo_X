package com.example.demo_2.core.player

import com.example.demo_2.data.local.entity.SongEntity

data class PlayerState(

    val isPlaying: Boolean = false,

    // 👉 loading = 初始加载 / 切歌加载
    val isLoading: Boolean = false,

    // 👉 buffering = 播放中卡顿缓冲（更真实播放器状态）
    val isBuffering: Boolean = false,

    val error: String? = null,

    val currentSong: SongEntity? = null,

    val playlist: List<SongEntity> = emptyList(),

    val currentIndex: Int = -1,

    val currentPosition: Int = 0,

    val duration: Int = 0,

    val playbackMode: PlaybackMode = PlaybackMode.LOOP
)