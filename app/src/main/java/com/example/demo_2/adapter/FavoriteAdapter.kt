package com.example.demo_2.ui.favorite

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.demo_2.data.local.entity.FavoriteEntity
import com.example.demo_2.databinding.ItemFavoriteBinding

class FavoriteAdapter :
    RecyclerView.Adapter<FavoriteAdapter.VH>() {

    private val list = mutableListOf<FavoriteEntity>()

    class VH(val binding: ItemFavoriteBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFavoriteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = list[position]

        holder.binding.tvSongId.text = "歌曲ID: ${item.songId}"
        holder.binding.tvTime.text = item.createTime.toString()
    }

    override fun getItemCount() = list.size
}