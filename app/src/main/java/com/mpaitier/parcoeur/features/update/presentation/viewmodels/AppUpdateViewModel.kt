package com.mpaitier.parcoeur.features.update.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.BuildConfig
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.update.domain.entities.UpdateStatus
import com.mpaitier.parcoeur.features.update.domain.usecases.CheckAppUpdateUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Whether a newer version of the app exists, checked at launch and each time
// the app comes back to the foreground
class AppUpdateViewModel(private val checkAppUpdate: CheckAppUpdateUseCase) : ViewModel() {
    // null until the first check ends
    private val _status = MutableStateFlow<UpdateStatus?>(null)
    val status: StateFlow<UpdateStatus?> = _status.asStateFlow()

    // "Later" closes the offer of an optional update until the app is closed
    private val _offerDismissed = MutableStateFlow(false)
    val offerDismissed: StateFlow<Boolean> = _offerDismissed.asStateFlow()

    private var checking: Job? = null

    init {
        check()
    }

    fun check() {
        if (checking?.isActive == true) return
        checking = viewModelScope.launch {
            val result = checkAppUpdate()
            // A failed check later on keeps what was already known
            if (result != UpdateStatus.Unknown || _status.value == null) _status.value = result
        }
    }

    fun dismissOffer() {
        _offerDismissed.value = true
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AppUpdateViewModel(
                    checkAppUpdate = CheckAppUpdateUseCase(AppContainer.appVersionRepository, BuildConfig.VERSION_CODE)
                )
            }
        }
    }
}
