package com.whosnext.app.viewmodel

import com.rickclephas.kmp.observableviewmodel.MutableStateFlow
import com.rickclephas.kmp.observableviewmodel.coroutineScope
import com.whosnext.app.fsm.TimerState
import com.whosnext.app.fsm.TimerStateMachine
import com.whosnext.app.viewmodel.core.KMPObservableViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/**
 * @param stateRestoreEnabled if true (default) will enable Ui State and FSM State restoration
 */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
class TimerViewModel(stateRestoreEnabled: Boolean = true) : KMPObservableViewModel(), TimerViewModelProtocol {

    private val _uiState = MutableStateFlow(viewModelScope, TimerUiState().settingTimer())
    private val savedStateContainer: TimerSavedStateContainer? =
        if (stateRestoreEnabled) {
            viewModelScope.coroutineScope.savedStateContainer(_uiState) { state ->
                _uiState.update { state }
            }
        } else null

    private var lastInt: Int = 0
    private val randomInts = mutableSetOf<Int>()
    private val stateMachine = TimerStateMachine(stateRestoreEnabled,
        onTransition = { effect ->
            when (effect) {
                is TimerState.SideEffect.SetTimer -> _uiState.update { it.settingTimer() }
                is TimerState.SideEffect.TimerReady -> _uiState.update { it.setTime(effect.value) }
                is TimerState.SideEffect.StartCountDown -> play()
                is TimerState.SideEffect.Restarting -> restartAnimation()
                is TimerState.SideEffect.Pause -> _uiState.update { it.pause() }
                is TimerState.SideEffect.Stop -> _uiState.update { it.stop() }
                is TimerState.SideEffect.Reset -> {
                    _uiState.update { it.reset() }
                    clearSavedStates()
                }
            }
        },
        onRestored = {
            savedStateContainer?.restoreState()
        }
    )

    override val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    init {
        if (!stateRestoreEnabled) {
            clearSavedStates()
        }
    }

    private fun clearSavedStates() {
        savedStateContainer?.clearState()
        stateMachine.clearSavedState()
    }

    private fun restartAnimation() {
        viewModelScope.coroutineScope.launch {
            if (randomInts.isEmpty()) {
                var temp = listOf(1, 2, 3, 4, 5, 6).shuffled()
                while (temp.first() == lastInt) {
                    temp = temp.shuffled()
                }
                randomInts.addAll(temp)
            }
            _uiState.update { state ->
                state.restart(
                    randomInts
                        .first { int -> int != state.backgroundIndex }
                        .also {
                            randomInts.remove(it)
                            if (randomInts.isEmpty()) {
                                lastInt = it
                            }
                        }
                )
            }
            delay(RESTART_DELAY)
            stateMachine.transitionOn(TimerState.Event.OnStart)
        }
    }

    private fun play() {
        viewModelScope.coroutineScope.launch {
            try {
                @Suppress("SENSELESS_COMPARISON")
                /**
                 * Sometimes ViewModel restores faster than FSM, this try-catch block insures it wont crash.
                 * Recovering state in some targets will throw a [RuntimeException] but for some reason it will not hit the catch block.
                 * This will force it
                 */
                if(stateMachine == null) throw RuntimeException()

                while (stateMachine.currentState() == TimerState.State.CountingDown) {
                    with(uiState.value) {
                        if (progress == 100f) {
                            stateMachine.transitionOn(TimerState.Event.OnFinish)
                            return@launch
                        } else {
                            val e = elapsed + 0.1f
                            _uiState.update {
                                it.play().copy(progress = normalize(e, 0f, value.toFloat(), 0f, 100f), elapsed = e)
                            }
                        }
                        delay(STEP_DELAY)
                    }
                }
            } catch (ignore: RuntimeException) {
                delay(10)
                play()
            }
        }
    }

    /**
     * Sends [TimerState.Event.OnSetTimer] event to FSM
     */
    override fun settingTime() {
        stateMachine.transitionOn(TimerState.Event.OnSetTimer)
    }

    /**
     * Sends [TimerState.Event.OnTimerSet] event to FSM
     * @param seconds
     */
    override fun setTime(seconds: Int) {
        stateMachine.transitionOn(TimerState.Event.OnTimerSet(seconds))
    }

    /**
     * Sends [TimerState.Event.OnStart] event to FSM
     */
    override fun start() {
        stateMachine.transitionOn(TimerState.Event.OnStart)
    }

    /**
     * Sends [TimerState.Event.OnPause] event to FSM
     */
    override fun pause() {
        stateMachine.transitionOn(TimerState.Event.OnPause)
    }

    /**
     * Sends [TimerState.Event.OnStop] event to FSM
     */
    override fun stop() {
        stateMachine.transitionOn(TimerState.Event.OnStop)
    }

    /**
     * Sends [TimerState.Event.OnReset] event to FSM
     */
    override fun reset() {
        stateMachine.transitionOn(TimerState.Event.OnReset)
    }

    companion object {
        private const val RESTART_DELAY: Long = 3000L
        private const val STEP_DELAY: Long = 100L
    }
}
