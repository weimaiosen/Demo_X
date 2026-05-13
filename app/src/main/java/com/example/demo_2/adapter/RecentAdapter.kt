package com.example.demo_2.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.databinding.ItemRecentBinding

class RecentAdapter(
    private val onClick: (SongEntity) -> Unit,
    private val onMore: (SongEntity) -> Unit
) : RecyclerView.Adapter<RecentAdapter.VH>() {

    private val list = mutableListOf<SongEntity>()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<SongEntity>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    class VH(val binding: ItemRecentBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRecentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]

        holder.binding.tvIndex.text = (position + 1).toString()
        holder.binding.tvTitle.text = item.title
        holder.binding.tvArtist.text = item.artist

        holder.itemView.setOnClickListener {
            onClick(item)
        }

        holder.binding.btnMore.setOnClickListener {
            onMore(item)
        }
    }

    override fun getItemCount() = list.size
}