package com.example.demo_2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.demo_2.adapter.MainViewPagerAdapter
import com.example.demo_2.core.player.PlayerController
import com.example.demo_2.core.player.PlayerManager
import com.example.demo_2.databinding.ActivityMainBinding
import com.example.demo_2.ui.favorite.FavoriteFragment
import com.example.demo_2.ui.login.LoginActivity
import com.example.demo_2.ui.player.NowPlayingActivity
import com.example.demo_2.ui.playlist.PlaylistFragment
import com.example.demo_2.ui.profile.ProfileFragment
import com.example.demo_2.ui.recent.RecentFragment
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val fragments by lazy {
        listOf(
            PlaylistFragment(),
            FavoriteFragment(),
             RecentFragment(),
            ProfileFragment()
                )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        initViewPager()
        requestPermission()
        observePlayer()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root1) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                0,
                bars.top,
                0,
                bars.bottom
            )

            insets
        }
        binding.btnPlay.setOnClickListener {

            val state = PlayerManager.currentState()

            if (state.isPlaying) {
                PlayerController.pause(this)
            } else {
                PlayerController.resume(this)
            }
        }
        binding.miniPlayer.setOnClickListener {
            intent=Intent(this,NowPlayingActivity::class.java)
            startActivity(intent)
        }


    }


    private fun observePlayer() {

        lifecycleScope.launch {

            PlayerManager.playerState.collectLatest { state ->

                // 🎵 歌曲名
                binding.tvSongName.text =
                    state.currentSong?.title ?: "未播放音乐"

                // ▶️ 按钮状态
                val icon = if (state.isPlaying)
                    android.R.drawable.ic_media_pause
                else
                    android.R.drawable.ic_media_play

                binding.btnPlay.setImageResource(icon)
            }
        }
    }
    fun switchToTab(position: Int) {
        binding.viewPager.currentItem = position
    }

    private fun initViewPager() {

        val adapter = MainViewPagerAdapter(this, fragments)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->

            tab.text = when (position) {
                0 -> "歌单"
                1 -> "收藏"
                2->"最近"
                else -> "个人中心"
            }
        }.attach()
    }





    private fun requestPermission() {

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.READ_MEDIA_AUDIO), 100)
        } else {
            requestPermissions(arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE), 100)
        }
    }
}