package com.whosnext.app.viewmodel

import com.whosnext.app.viewmodel.core.ViewModelDisposable
import kotlinx.coroutines.flow.StateFlow

interface TimerViewModelProtocol : ViewModelDisposable {
    /**
     * [TimerUiState] flow to observe ui state changes
     */
    val uiState: StateFlow<TimerUiState>

    fun settingTime()

    fun setTime(seconds: Int)

    fun start()

    fun pause()

    fun stop()

    fun reset()
}
