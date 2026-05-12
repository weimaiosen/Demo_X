package com.example.demo_2.core.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object PlayerManager {

    private val _state = MutableStateFlow(PlayerState())

    val playerState: StateFlow<PlayerState> = _state

    fun updateState(newState: PlayerState) {
        _state.value = newState
    }

    fun currentState(): PlayerState = _state.value
}