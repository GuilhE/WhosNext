package com.whosnext.app

import com.whosnext.app.viewmodel.TimerViewModel
import com.whosnext.app.viewmodel.TimerViewModelProtocol
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

internal actual fun platformModule() = module {
    factory { TimerViewModel() }
    factory(named("NoStateRestore")) { TimerViewModel(false) }
}

object KmpInstancesProvider {
    fun initKoin() {
        if (KoinPlatform.getKoinOrNull() == null) {
            DependencyInjection.initKoin()
        }
    }

    fun timerViewModel(): TimerViewModelProtocol = KoinPlatform.getKoin().get<TimerViewModel>()

    fun timerViewModelWithoutStateRestore(): TimerViewModelProtocol = KoinPlatform.getKoin().get<TimerViewModel>(named("NoStateRestore"))
}
