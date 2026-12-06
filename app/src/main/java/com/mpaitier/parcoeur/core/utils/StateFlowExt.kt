package com.mpaitier.parcoeur.core.utils

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L

// Turns a flow into the StateFlow exposed by a ViewModel.
// The upstream flow stays active 5 s after the screen stops collecting,
// so a rotation does not restart it.
fun <T> Flow<T>.stateInViewModel(scope: CoroutineScope, initialValue: T): StateFlow<T> =
    stateIn(scope = scope, started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), initialValue = initialValue)
