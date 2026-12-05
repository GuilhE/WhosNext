package com.whosnext.app

import com.whosnext.app.viewmodel.TimerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

internal actual fun platformModule() = module {
    viewModel { TimerViewModel() }
    viewModel(named("NoStateRestore")) { TimerViewModel(false) }
}