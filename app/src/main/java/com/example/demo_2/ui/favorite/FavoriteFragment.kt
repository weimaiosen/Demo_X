package com.example.demo_2.ui.favorite

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.demo_2.R
import com.example.demo_2.core.session.SessionManager
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.local.entity.FavoritePlaylistEntity
import com.example.demo_2.data.local.entity.FavoritePlaylistWithCount
import com.example.demo_2.data.repository.FavoritePlaylistRepository
import com.example.demo_2.databinding.FragmentFavoriteBinding
import com.example.demo_2.ui.favorite.playlist.FavoritePlaylistAdapter
import com.example.demo_2.ui.favorite.playlist.FavoritePlaylistDetailFragment
import com.example.demo_2.ui.favorite.playlist.FavoritePlaylistViewModel
import com.example.demo_2.ui.favorite.playlist.FavoritePlaylistViewModelFactory
import kotlinx.coroutines.launch

class FavoriteFragment : Fragment(R.layout.fragment_favorite) {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: FavoritePlaylistAdapter
    private lateinit var vm: FavoritePlaylistViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentFavoriteBinding.bind(view)

        val db = AppDatabase.getDatabase(requireContext())

        vm = ViewModelProvider(
            this,
            FavoritePlaylistViewModelFactory(
                FavoritePlaylistRepository(db.favoritePlaylistDao())
            )
        )[FavoritePlaylistViewModel::class.java]

        initRecycler()
        observeData()
        initAddButton()

        vm.load(SessionManager.getUserId(requireContext()))
    }
    // Recycler
    private fun initRecycler() {

        adapter = FavoritePlaylistAdapter(
            onClick = { openPlaylist(it.playlist.id) },
            onFunctionClick = { showMenu(it.playlist) }
        )

        binding.recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerView.adapter = adapter
    }


    private fun observeData() {

        viewLifecycleOwner.lifecycleScope.launch {

            vm.state.collect { state ->
                adapter.submitList(state.list)
            }
        }
    }

    // 添加歌单
    private fun initAddButton() {

        binding.btnAdd.setOnClickListener {
            showCreateDialog()
        }
    }

    private fun showCreateDialog() {

        val input = EditText(requireContext())

        AlertDialog.Builder(requireContext())
            .setTitle("新建收藏歌单")
            .setView(input)
            .setPositiveButton("确定") { _, _ ->

                val name = input.text.toString().trim()

                if (name.isNotEmpty()) {
                    vm.create(
                        SessionManager.getUserId(requireContext()),
                        name
                    )
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    // 菜单（重命名/删除）
    private fun showMenu(item: FavoritePlaylistEntity) {

        AlertDialog.Builder(requireContext())
            .setTitle(item.name)
            .setItems(arrayOf("重命名", "删除")) { _, which ->

                when (which) {

                    0 -> {
                        val input = EditText(requireContext())
                        input.setText(item.name)

                        AlertDialog.Builder(requireContext())
                            .setTitle("重命名")
                            .setView(input)
                            .setPositiveButton("保存") { _, _ ->

                                val newName = input.text.toString().trim()

                                if (newName.isNotEmpty()) {
                                    vm.rename(item, newName)
                                }
                            }
                            .setNegativeButton("取消", null)
                            .show()
                    }

                    1 -> vm.delete(item)
                }
            }
            .show()
    }

    // 打开详情（保留）
    private fun openPlaylist(id: Int) {

        val fragment = FavoritePlaylistDetailFragment().apply {
            arguments = Bundle().apply {
                putInt("playlistId", id)
            }
        }

        binding.detailContainer.visibility = View.VISIBLE

        childFragmentManager.beginTransaction()
            .replace(R.id.detailContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}