package com.example.demo_2.ui.recent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.demo_2.data.repository.*

class RecentViewModelFactory(
    private val repo: RecentPlayRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(RecentViewModel::class.java)) {
            return RecentViewModel(repo) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}