package com.mpaitier.parcoeur.features.moderation.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.moderation.domain.entities.BlockedUser
import com.mpaitier.parcoeur.features.moderation.domain.usecases.GetBlockedUsersUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.UnblockAuthorUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BlockedUsersViewModel(
    getBlockedUsersUseCase: GetBlockedUsersUseCase,
    private val unblockAuthorUseCase: UnblockAuthorUseCase
) : ViewModel() {
    val blockedUsers: StateFlow<List<BlockedUser>> =
        getBlockedUsersUseCase().stateInViewModel(viewModelScope, emptyList())

    fun unblock(userId: String) {
        viewModelScope.launch { unblockAuthorUseCase(userId) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                BlockedUsersViewModel(
                    getBlockedUsersUseCase = GetBlockedUsersUseCase(AppContainer.blockRepository),
                    unblockAuthorUseCase = UnblockAuthorUseCase(AppContainer.blockRepository)
                )
            }
        }
    }
}
