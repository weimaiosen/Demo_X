package com.example.demo_2.ui.player

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.animation.LinearInterpolator
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.demo_2.databinding.ActivityNowPlayingBinding
import kotlinx.coroutines.launch

class NowPlayingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNowPlayingBinding

    private var rotateAnim: ObjectAnimator? = null
    private var lastPlayingState = false

    //  统一入口ViewModel
    private val viewModel: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNowPlayingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root2) { view, insets ->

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
        binding.btnBack.setOnClickListener { finish() }

        initRotate()

        // 观察播放器状态
        lifecycleScope.launch {
            viewModel.playerState.collect { state ->

                binding.tvTitle.text = state.currentSong?.title ?: "暂无歌曲"
                binding.tvArtist.text = (state.currentSong?.artist ?: "未知歌手") + " >"

                // 切换播放暂停按钮图标 (网易云风格图标)
                binding.btnPlay.setImageResource(
                    if (state.isPlaying) android.R.drawable.ic_media_pause 
                    else android.R.drawable.ic_media_play
                )

                val duration = state.duration.coerceAtLeast(1)
                binding.seekBar.max = duration
                binding.seekBar.progress = state.currentPosition.coerceIn(0, duration)
                
                // 更新时间文本
                binding.tvCurrentTime.text = formatTime(state.currentPosition.toLong())
                binding.tvTotalTime.text = formatTime(state.duration.toLong())

                // 动画控制
                if (state.isPlaying != lastPlayingState) {
                    if (state.isPlaying) startRotate()
                    else pauseRotate()
                    lastPlayingState = state.isPlaying
                }
            }
        }


        binding.btnPlay.setOnClickListener {
            val state = viewModel.playerState.value
            if (state.isPlaying) viewModel.pause()
            else viewModel.resume()
        }

        binding.btnNext.setOnClickListener {
            viewModel.next()
        }

        binding.btnPrev.setOnClickListener {
            viewModel.previous()
        }

        binding.seekBar.setOnSeekBarChangeListener(
            object : android.widget.SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: android.widget.SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        viewModel.seekTo(progress)
                    }
                }

                override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
            }
        )
    }


    private fun initRotate() {
        rotateAnim = ObjectAnimator.ofFloat(binding.ivCover, "rotation", 0f, 360f).apply {
            duration = 12000L
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.RESTART
            interpolator = LinearInterpolator()
        }
    }

    private fun startRotate() {
        if (rotateAnim?.isStarted != true) rotateAnim?.start()
        else rotateAnim?.resume()
    }

    private fun pauseRotate() {
        rotateAnim?.pause()
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        rotateAnim?.cancel()
        rotateAnim = null
    }
}