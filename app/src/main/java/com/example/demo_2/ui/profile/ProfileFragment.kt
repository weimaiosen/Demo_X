package com.example.demo_2.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.demo_2.R
import com.example.demo_2.data.local.database.AppDatabase
import com.example.demo_2.data.repository.*
import com.example.demo_2.databinding.FragmentProfileBinding
import com.example.demo_2.ui.login.LoginActivity
import kotlinx.coroutines.launch
class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: ProfileViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentProfileBinding.bind(view)

        val db = AppDatabase.getDatabase(requireContext())

        vm = ViewModelProvider(
            this,
            ProfileViewModelFactory(
                UserRepository(db.userDao()),
                FavoritePlaylistRepository(db.favoritePlaylistDao()), //  新收藏系统
                PlaylistRepository(db.playlistDao()),
                RecentPlayRepository(db.recentPlayDao())
            )
        )[ProfileViewModel::class.java]

        vm.load(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                vm.state.collect { s ->
                    binding.tvUsername.text = if (s.isLogin) s.username else "未登录"
                    binding.tvUserId.text = if (s.isLogin) "ID: ${s.userId}" else "ID: --"

                    binding.tvFavoriteCount.text = "${s.favoriteCount}"
                    binding.tvPlaylistCount.text = "${s.playlistCount}"
                    binding.tvRecentCount.text = "${s.recentCount}"

                    binding.btnLogout.visibility =
                        if (s.isLogin) View.VISIBLE else View.GONE
                }
            }
        }

        // 点击事件
        binding.layoutRecent.setOnClickListener {
            (activity as? com.example.demo_2.MainActivity)?.switchToTab(2)
        }

        binding.layoutFavorite.setOnClickListener {
            (activity as? com.example.demo_2.MainActivity)?.switchToTab(1)
        }

        binding.layoutPlaylist.setOnClickListener {
            (activity as? com.example.demo_2.MainActivity)?.switchToTab(0)
        }

        binding.menuAbout.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("关于我们")
                .setMessage("音乐播放器 Demo\nVersion 1.0.0")
                .setPositiveButton("确定", null)
                .show()
        }

        binding.btnLogout.setOnClickListener {

            vm.logout(requireContext())

            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}