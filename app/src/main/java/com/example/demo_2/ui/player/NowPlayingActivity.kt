package com.example.demo_2.ui.player

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.animation.LinearInterpolator
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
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

        binding.btnBack.setOnClickListener { finish() }

        initRotate()

        // 观察播放器状态
        lifecycleScope.launch {
            viewModel.playerState.collect { state ->

                binding.tvTitle.text = state.currentSong?.title ?: "暂无歌曲"
                binding.tvArtist.text = state.currentSong?.artist ?: ""

                binding.btnPlay.text =
                    if (state.isPlaying) "⏸" else "▶"

                val duration = state.duration.coerceAtLeast(1)

                binding.seekBar.max = duration
                binding.seekBar.progress =
                    state.currentPosition.coerceIn(0, duration)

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

    override fun onDestroy() {
        super.onDestroy()
        rotateAnim?.cancel()
        rotateAnim = null
    }
}