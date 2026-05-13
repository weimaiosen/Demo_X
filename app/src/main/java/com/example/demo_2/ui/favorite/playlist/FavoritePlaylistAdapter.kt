package com.example.demo_2.ui.favorite.playlist

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.demo_2.R
import com.example.demo_2.data.local.entity.FavoritePlaylistWithCount
import com.example.demo_2.databinding.ItemFavoritePlaylistBinding

class FavoritePlaylistAdapter(
    private val onClick: (FavoritePlaylistWithCount) -> Unit,
     private val onFunctionClick: (FavoritePlaylistWithCount) -> Unit,
) : RecyclerView.Adapter<FavoritePlaylistAdapter.VH>() {

    private val list = mutableListOf<FavoritePlaylistWithCount>()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<FavoritePlaylistWithCount>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    class VH(val binding: ItemFavoritePlaylistBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFavoritePlaylistBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = list[position]

        holder.binding.tvName.text = item.playlist.name
        holder.binding.tvCount.text = "${item.songCount} 首"

        holder.binding.btnFunction.setOnClickListener {
            onFunctionClick(item)
        }

        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }

    override fun getItemCount() = list.size
}