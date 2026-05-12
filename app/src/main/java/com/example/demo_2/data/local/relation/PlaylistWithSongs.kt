package com.example.demo_2.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.demo_2.data.local.entity.PlaylistEntity
import com.example.demo_2.data.local.entity.PlaylistSongCrossRef
import com.example.demo_2.data.local.entity.SongEntity

data class PlaylistWithSongs(

    @Embedded
    val playlist: PlaylistEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PlaylistSongCrossRef::class,
            parentColumn = "playlistId",
            entityColumn = "songId"
        )
    )
    val songs: List<SongEntity>
)