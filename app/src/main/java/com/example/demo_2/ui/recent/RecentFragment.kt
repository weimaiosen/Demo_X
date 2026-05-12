package com.example.demo_2.ui.recent

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demo_2.R
import com.example.demo_2.adapter.RecentAdapter
import com.example.demo_2.core.player.PlayerController
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.repository.RecentPlayRepository
import com.example.demo_2.databinding.FragmentRecentBinding
import com.example.demo_2.ui.player.NowPlayingActivity
import com.example.demo_2.ui.recent.RecentViewModelFactory
import kotlinx.coroutines.launch

class RecentFragment : Fragment(R.layout.fragment_recent) {

    private var _binding: FragmentRecentBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: RecentViewModel
    private lateinit var adapter: RecentAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentRecentBinding.bind(view)

        val db = AppDatabase.getDatabase(requireContext())

        vm = ViewModelProvider(
            this,
            RecentViewModelFactory(
                RecentPlayRepository(db.recentPlayDao())
            )
        )[RecentViewModel::class.java]

        //  点击播放：传递完整 SongEntity
        adapter = RecentAdapter(
            onClick = { song ->
                PlayerController.play(
                    requireContext(),
                    song,
                    vm.state.value, // 当前显示的最近播放列表作为播放队列
                    vm.state.value.indexOf(song)
                )
                startActivity(Intent(requireContext(), NowPlayingActivity::class.java))
            },
            onMore = { song ->
                com.example.demo_2.ui.common.SongDialogHelper.showAddToPlaylistDialog(
                    requireContext(),
                    viewLifecycleOwner.lifecycleScope,
                    com.example.demo_2.data.repository.PlaylistRepository(
                        AppDatabase.getDatabase(requireContext()).playlistDao()
                    ),
                    song
                )
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // 绑定返回键
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // 绑定清空按钮
        binding.btnClear.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("清空记录")
                .setMessage("确定要清空最近播放记录吗？")
                .setPositiveButton("确定") { _, _ -> vm.clear(requireContext()) }
                .setNegativeButton("取消", null)
                .show()
        }

        vm.load(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            vm.state.collect { songs ->
                adapter.submitList(songs)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}