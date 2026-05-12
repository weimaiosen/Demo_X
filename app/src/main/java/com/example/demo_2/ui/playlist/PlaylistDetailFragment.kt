package com.example.demo_2.ui.playlist

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demo_2.R
import com.example.demo_2.adapter.SongAdapter
import com.example.demo_2.core.player.PlayerController
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.SongEntity
import com.example.demo_2.data.repository.FavoritePlaylistRepository
import com.example.demo_2.data.repository.PlaylistRepository
import com.example.demo_2.databinding.FragmentPlaylistDetailBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlaylistDetailFragment : Fragment(R.layout.fragment_playlist_detail) {

    private var _binding: FragmentPlaylistDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: PlaylistDetailViewModel
    private lateinit var adapter: SongAdapter

    private var playlistId: Int = -1

    private lateinit var favoriteRepo: FavoritePlaylistRepository
    private lateinit var playlistRepo: PlaylistRepository

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentPlaylistDetailBinding.bind(view)

        playlistId = arguments?.getInt("playlistId") ?: return

        val db = AppDatabase.getDatabase(requireContext())
        playlistRepo = PlaylistRepository(db.playlistDao())
        favoriteRepo = FavoritePlaylistRepository(db.favoritePlaylistDao())

        vm = ViewModelProvider(
            this,
            PlaylistDetailViewModelFactory(playlistRepo, favoriteRepo)
        )[PlaylistDetailViewModel::class.java]

        initRecycler()
        initBackButton()
        observeState()

        val userId = SessionManager.getUserId(requireContext())
        vm.load(playlistId, userId)
    }


    // Recycler
    private fun initRecycler() {

        adapter = SongAdapter(

            onPlay = { song, index ->
                PlayerController.play(
                    requireContext(),
                    song,
                    vm.state.value.songs,
                    index
                )
            },

            onMore = { song ->
                com.example.demo_2.ui.common.SongDialogHelper.showAddToPlaylistDialog(
                    requireContext(),
                    viewLifecycleOwner.lifecycleScope,
                    playlistRepo,
                    song
                )
            },

            onLongClick = { song ->
                showSongMenu(song)
            },

            isFavorite = { song ->
                vm.favorites.value.contains(song.id)
            },

            onFavorite = { song ->

                viewLifecycleOwner.lifecycleScope.launch {

                    val userId = SessionManager.getUserId(requireContext())
                    val playlists = favoriteRepo.getAll(userId).first()

                    val isFav = playlists.any { playlist ->
                        favoriteRepo.containsSong(playlist.id, song.id)
                    }

                    if (isFav) {


                        //  取消收藏

                        playlists.forEach { playlist ->
                            favoriteRepo.removeSongFromFavoritePlaylist(
                                playlist.id,
                                song.id
                            )
                        }

                        toast("已取消收藏")

                    } else {


                        //  收藏

                        com.example.demo_2.ui.common.SongDialogHelper.showAddToFavoritePlaylistDialog(
                            requireContext(),
                            viewLifecycleOwner.lifecycleScope,
                            favoriteRepo,
                            song
                        ) {
                            // 收藏成功后的回调，可以在这里做一些刷新操作
                            refreshItem(song)
                        }
                    }

                    refreshItem(song)
                }
            }
        )

        binding.recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerView.adapter = adapter
    }

    // =========================
    // UI刷新
    // =========================
    private fun refreshItem(song: SongEntity) {
        val index = vm.state.value.songs.indexOfFirst { it.id == song.id }
        if (index != -1) adapter.notifyItemChanged(index)
    }

    private fun toast(msg: String) {
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    // 返回
    private fun initBackButton() {
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    // 数据
    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            vm.state.collect { state ->
                binding.tvTitle.text = state.playlist?.name ?: "歌单"
                adapter.submitList(state.songs)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            vm.favorites.collect {
                adapter.notifyDataSetChanged()
            }
        }
    }
    // 删除
    private fun showSongMenu(song: SongEntity) {

        AlertDialog.Builder(requireContext())
            .setTitle(song.title)
            .setItems(arrayOf("从歌单删除")) { _, _ ->
                vm.removeSong(playlistId, song.id)
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}