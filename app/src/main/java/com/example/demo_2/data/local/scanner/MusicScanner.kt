package com.example.demo_2.data.local.scanner

import android.content.Context
import android.provider.MediaStore
import com.example.demo_2.data.local.entity.SongEntity

object MusicScanner {

    fun scanLocalMusic(context: Context): List<SongEntity> {

        val list = mutableListOf<SongEntity>()

        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION
        )

        val cursor = context.contentResolver.query(
            uri,
            projection,
            null,
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )

        cursor?.use {

            val idIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val dataIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val durationIndex = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            while (it.moveToNext()) {

                val mediaId = it.getLong(idIndex)
                val title = it.getString(titleIndex) ?: "Unknown"
                val artist = it.getString(artistIndex) ?: "Unknown"
                val path = it.getString(dataIndex) ?: ""
                val duration = it.getLong(durationIndex)

                list.add(
                    SongEntity(
                        title = title,
                        artist = artist,
                        playPath = path,
                        cover = "",
                        duration = duration,
                        isLocal = true,
                        mediaId = mediaId
                    )
                )
            }
        }

        return list
    }
}