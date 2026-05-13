package com.example.demo_2.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.demo_2.data.local.entity.PlaylistWithCount
import com.example.demo_2.databinding.ItemPlaylistBinding

class PlaylistAdapter(
    private val onClick: (PlaylistWithCount) -> Unit,
    private val onEdit: (PlaylistWithCount) -> Unit,
    private val onDelete: (PlaylistWithCount) -> Unit
) : ListAdapter<PlaylistWithCount, PlaylistAdapter.VH>(Diff) {

    class VH(val binding: ItemPlaylistBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPlaylistBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {

        val item = getItem(position)

        holder.binding.tvName.text = item.playlist.name
        holder.binding.tvCount.text = "${item.songCount} 首"

        //  点击进入歌单
        holder.itemView.setOnClickListener {
            onClick(item)
        }

        //  点击右侧按钮：弹操作菜单
        holder.binding.btnMore.setOnClickListener { view ->

            val popup = PopupMenu(view.context, view)
            popup.menu.add("编辑")
            popup.menu.add("删除")

            popup.setOnMenuItemClickListener {

                when (it.title) {

                    "编辑" -> onEdit(item)

                    "删除" -> onDelete(item)
                }
                true
            }

            popup.show()
        }
    }

    object Diff : DiffUtil.ItemCallback<PlaylistWithCount>() {

        override fun areItemsTheSame(oldItem: PlaylistWithCount, newItem: PlaylistWithCount) =
            oldItem.playlist.id == newItem.playlist.id

        override fun areContentsTheSame(oldItem: PlaylistWithCount, newItem: PlaylistWithCount) =
            oldItem == newItem
    }
}