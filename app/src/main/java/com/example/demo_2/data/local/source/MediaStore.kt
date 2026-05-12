package com.example.demo_2.data.local.source

import android.content.ContentResolver
import android.content.Context
import android.provider.MediaStore
import com.example.demo_2.data.local.entity.SongEntity

object MediaStore {

    fun loadLocalSongs(context: Context): List<SongEntity> {

        val list = mutableListOf<SongEntity>()

        val resolver: ContentResolver = context.contentResolver

        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC}!=0"

        val cursor = resolver.query(
            uri,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )

        cursor?.use {

            val idIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val pathIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

            while (it.moveToNext()) {

                val id = it.getLong(idIndex).toInt()
                val title = it.getString(titleIndex) ?: "Unknown"
                val artist = it.getString(artistIndex) ?: "Unknown"
                val path = it.getString(pathIndex) ?: ""

                list.add(
                    SongEntity(
                        id = id,
                        title = title,
                        artist = artist,
                     playPath = path,
                          // 本地播放
                        cover = ""             // 封面
                    )
                )
            }
        }

        return list
    }
}