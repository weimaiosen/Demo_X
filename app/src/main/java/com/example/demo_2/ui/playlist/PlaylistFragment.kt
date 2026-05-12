package com.example.demo_2.ui.playlist

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demo_2.R
import com.example.demo_2.adapter.PlaylistAdapter
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.PlaylistEntity
import com.example.demo_2.data.repository.PlaylistRepository
import com.example.demo_2.databinding.FragmentPlaylistBinding
import kotlinx.coroutines.launch

class PlaylistFragment : Fragment(R.layout.fragment_playlist) {

    private var _binding: FragmentPlaylistBinding? = null
    private val binding get() = _binding!!

    private lateinit var repo: PlaylistRepository
    private lateinit var adapter: PlaylistAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentPlaylistBinding.bind(view)

        val dao = AppDatabase.getDatabase(requireContext()).playlistDao()
        repo = PlaylistRepository(dao)

        initRecycler()
        observeData()
        initCreateButton()
    }


    // Recycler
    private fun initRecycler() {

        adapter = PlaylistAdapter(
            onClick = { playlist ->
                openPlaylistDetail(playlist)
            },
            onEdit = { playlist ->
                showEditDialog(playlist)
            },
            onDelete = { playlist ->
                deletePlaylist(playlist)
            }
        )

        binding.recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerView.adapter = adapter
    }
    private fun openPlaylistDetail(playlist: PlaylistEntity) {

        binding.detailContainer.visibility = View.VISIBLE

        val fragment = PlaylistDetailFragment().apply {
            arguments = Bundle().apply {
                putInt("playlistId", playlist.id)
            }
        }

        childFragmentManager.beginTransaction()
            .replace(R.id.detailContainer, fragment)
            .addToBackStack(null)   // ⭐⭐⭐ 必须加这个
            .commit()
    }
    // 删除歌单
    private fun deletePlaylist(playlist: PlaylistEntity) {

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("删除歌单")
            .setMessage("确定删除：${playlist.name} ?")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    repo.deletePlaylist(playlist)
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    // 编辑歌单
    private fun showEditDialog(playlist: PlaylistEntity) {

        val input = android.widget.EditText(requireContext())
        input.setText(playlist.name)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("编辑歌单名称")
            .setView(input)
            .setPositiveButton("保存") { _, _ ->
                lifecycleScope.launch {
                    repo.updatePlaylist(
                        playlist.copy(name = input.text.toString())
                    )
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    // 数据监听
    private fun observeData() {
        val userId = com.example.demo_2.core.session.SessionManager.getUserId(requireContext())
        lifecycleScope.launch {
            repo.getAllPlaylists(userId).collect {
                adapter.submitList(it)
            }
        }
    }

    // 新建歌单
    private fun initCreateButton() {

        binding.btnAddPlaylist.setOnClickListener {

            val input = android.widget.EditText(requireContext()).apply {
                hint = "请输入歌单名称"
            }

            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("新建歌单")
                .setView(input)
                .setNegativeButton("取消", null)
                .setPositiveButton("确定") { _, _ ->

                    val name = input.text.toString().trim()

                    if (name.isEmpty()) {
                        android.widget.Toast.makeText(
                            requireContext(),
                            "歌单名称不能为空",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    lifecycleScope.launch {
                        val userId = com.example.demo_2.core.session.SessionManager.getUserId(requireContext())
                        repo.insertPlaylist(
                            PlaylistEntity(
                                name = name,
                                userId = userId
                            )
                        )
                    }
                }
                .show()
        }
    }
    // 回到页面时清理 detail
    override fun onResume() {
        super.onResume()

        binding.detailContainer.visibility = View.GONE
        childFragmentManager.popBackStackImmediate(null, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}