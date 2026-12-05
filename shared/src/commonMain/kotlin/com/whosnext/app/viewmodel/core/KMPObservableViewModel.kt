@file:OptIn(ExperimentalObjCRefinement::class)

package com.whosnext.app.viewmodel.core

import com.rickclephas.kmp.observableviewmodel.InternalKMPObservableViewModelApi
import com.rickclephas.kmp.observableviewmodel.ViewModel
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

@HiddenFromObjC
open class KMPObservableViewModel : ViewModel(), ViewModelDisposable {
    @OptIn(InternalKMPObservableViewModelApi::class)
    override fun dispose() = clear()
}
