package com.example.demo_2.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.databinding.ItemSongBinding

class SongAdapter(

    private val onPlay: (SongEntity, Int) -> Unit,
    private val onMore: (SongEntity) -> Unit,
    private val onLongClick: (SongEntity) -> Unit,

    // ⭐新增
    private val isFavorite: (SongEntity) -> Boolean,
    private val onFavorite: (SongEntity) -> Unit

) : RecyclerView.Adapter<SongAdapter.VH>() {

    private val list = mutableListOf<SongEntity>()
    private var currentIndex = -1

    fun submitList(newList: List<SongEntity>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    class VH(val binding: ItemSongBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = list[position]

        holder.binding.tvIndex.text = (position + 1).toString()
        holder.binding.tvTitle.text = item.title
        holder.binding.tvArtist.text = "${item.artist} - ${item.album}"

        // =========================
        // 播放高亮
        // =========================
        val isPlaying = position == currentIndex
        holder.binding.tvIndex.setTextColor(
            if (isPlaying) 0xFFE91E63.toInt() else 0x88888888.toInt()
        )
        holder.binding.tvTitle.setTextColor(
            if (isPlaying) 0xFFE91E63.toInt() else 0xFFFFFFFF.toInt()
        )

        holder.itemView.setOnClickListener {
            onPlay(item, position)
        }

        holder.binding.btnMore.setOnClickListener {
            onMore(item)
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(item)
            true
        }

        // =========================
        // ⭐ 收藏逻辑（红色星星）
        // =========================
        val fav = isFavorite(item)

        holder.binding.btnFavorite.setImageResource(
            if (fav)
                android.R.drawable.btn_star_big_on
            else
                android.R.drawable.btn_star_big_off
        )

        holder.binding.btnFavorite.setColorFilter(
            if (fav)
                android.graphics.Color.RED
            else
                android.graphics.Color.GRAY
        )

        holder.binding.btnFavorite.setOnClickListener {
            onFavorite(item)
        }
    }

    override fun getItemCount() = list.size
}