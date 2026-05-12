package com.example.demo_2.data.local.entity

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "song_table")
data class SongEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // 歌曲名
    val title: String,

    // 歌手
    val artist: String,

//播放入口
    val playPath: String,

    // 封面
    val cover: String,

    // 专辑
    val album: String = "",

    // 时长
    val duration: Long = 0L,

    // 播放次数
    val playCount: Int = 0,

    // 导入时间
    val createTime: Long = System.currentTimeMillis(),

    // 是否本地音乐
    val isLocal: Boolean = true,
    val mediaId: Long = 0L)
    : Parcelable