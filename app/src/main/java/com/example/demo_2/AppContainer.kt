package com.example.demo_2

import android.content.Context
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.repository.SongRepository

class AppContainer(
    context: Context
) {

    private val database =
        AppDatabase.getDatabase(context)

    val songRepository =
        SongRepository(database.songDao())
}