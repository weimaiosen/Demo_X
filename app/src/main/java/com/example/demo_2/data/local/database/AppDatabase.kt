package com.example.demo_2.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.demo_2.data.local.dao.*
import com.example.demo_2.data.local.entity.*

@Database(
    entities = [

        // 歌曲
        SongEntity::class,

        // 用户
        UserEntity::class,

        // 普通歌单
        PlaylistEntity::class,

        // 普通歌单-歌曲关联
        PlaylistSongCrossRef::class,

        // 收藏
        FavoriteEntity::class,

        // 最近播放
        RecentPlayEntity::class,

        //  收藏歌单
        FavoritePlaylistEntity::class,

        //  收藏歌单-歌曲关联表
        FavoritePlaylistSongCrossRef::class
    ],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun songDao(): SongDao
    abstract fun userDao(): UserDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentPlayDao(): RecentPlayDao
    abstract fun favoritePlaylistDao(): FavoritePlaylistDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "music_db"
                )
                    //
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}