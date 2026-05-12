package com.example.demo_2.ui.favorite.playlist

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demo_2.R
import com.example.demo_2.adapter.SongAdapter
import com.example.demo_2.core.player.PlayerController
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.data.repository.FavoritePlaylistRepository
import com.example.demo_2.databinding.FragmentPlaylistDetailBinding
import kotlinx.coroutines.launch

class FavoritePlaylistDetailFragment :
    Fragment(R.layout.fragment_playlist_detail) {

    private var _binding: FragmentPlaylistDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: FavoritePlaylistViewModel
    private lateinit var adapter: SongAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentPlaylistDetailBinding.bind(view)

        val playlistId = arguments?.getInt("playlistId") ?: return

        val repo = FavoritePlaylistRepository(
            AppDatabase.getDatabase(requireContext()).favoritePlaylistDao()
        )

        vm = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return FavoritePlaylistViewModel(repo) as T
                }
            }
        )[FavoritePlaylistViewModel::class.java]

        initRecycler(playlistId)
        observeState()
        btnBack() // ✅ 返回按钮必须保留
        vm.observe(playlistId)
    }

    // =========================
    // Recycler（完整功能保留）
    // =========================
    private fun initRecycler(playlistId: Int) {

        adapter = SongAdapter(

            // ▶ 播放
            onPlay = { song, index ->
                PlayerController.play(
                    requireContext(),
                    song,
                    vm.state.value.songs,
                    index
                )
            },

            // ▶ 更多按钮（恢复）
            onMore = { song ->
                showMenu(song, playlistId)
            },

            // ▶ 长按（恢复）
            onLongClick = { song ->
                showMenu(song, playlistId)
            },

            // ▶ 收藏页默认 true
            isFavorite = { true },

            // ▶ 收藏/取消收藏（Flow控制）
            onFavorite = { song ->
                vm.toggle(song.id, playlistId)
            }
        )

        binding.recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerView.adapter = adapter
    }

    // =========================
    // 菜单（你原本“跳转/操作入口”恢复）
    // =========================
    private fun showMenu(song: SongEntity, playlistId: Int) {

        AlertDialog.Builder(requireContext())
            .setTitle(song.title)
            .setItems(arrayOf("取消收藏", "播放")) { _, which ->

                when (which) {

                    0 -> vm.toggle(song.id, playlistId)

                    1 -> PlayerController.play(
                        requireContext(),
                        song,
                        vm.state.value.songs,
                        vm.state.value.songs.indexOf(song)
                    )
                }
            }
            .show()
    }

    // =========================
    // Flow监听（自动刷新UI）
    // =========================
    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            vm.state.collect { state ->
                adapter.submitList(state.songs)
            }
        }
    }

    // =========================
    // 返回按钮（你问的这个 ✔ 保留）
    // =========================
    private fun btnBack() {
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}