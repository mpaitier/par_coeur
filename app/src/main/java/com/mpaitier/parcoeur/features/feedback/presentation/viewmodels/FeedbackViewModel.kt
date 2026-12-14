package com.mpaitier.parcoeur.features.feedback.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.auth.domain.usecases.ObserveCurrentUserUseCase
import com.mpaitier.parcoeur.features.feedback.domain.entities.FeedbackType
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_LENGTH
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_SUBJECT_LENGTH
import com.mpaitier.parcoeur.features.feedback.domain.usecases.SendFeedbackUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedbackUiState(
    val type: FeedbackType = FeedbackType.BUG,
    val subject: String = "",
    val message: String = "",
    // The address of the account goes with the feedback only when this is checked
    val allowContact: Boolean = false,
    val sent: Boolean = false,
    val failed: Boolean = false
)

class FeedbackViewModel(
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val sendFeedbackUseCase: SendFeedbackUseCase,
    val appVersion: String
) : ViewModel() {
    private val _state = MutableStateFlow(FeedbackUiState())
    val state: StateFlow<FeedbackUiState> = _state.asStateFlow()

    // Address of the account, shown next to the consent box
    val email: StateFlow<String?> = observeCurrentUserUseCase()
        .map { user -> user?.email?.takeIf { it.isNotBlank() } }
        .stateInViewModel(viewModelScope, null)

    fun onTypeChange(type: FeedbackType) = _state.update { it.copy(type = type) }

    fun onSubjectChange(subject: String) = _state.update {
        it.copy(subject = subject.take(MAX_FEEDBACK_SUBJECT_LENGTH), sent = false, failed = false)
    }

    fun onMessageChange(message: String) = _state.update {
        it.copy(message = message.take(MAX_FEEDBACK_LENGTH), sent = false, failed = false)
    }

    fun onAllowContactChange(allow: Boolean) = _state.update { it.copy(allowContact = allow) }

    // Saved in the Firestore cache right away, sent once online
    fun send() {
        val current = _state.value
        val contact = email.value.takeIf { current.allowContact }
        viewModelScope.launch {
            val sent = sendFeedbackUseCase(current.type, current.subject, current.message, contact)
            _state.update {
                if (sent) FeedbackUiState(type = it.type, sent = true) else it.copy(failed = true)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FeedbackViewModel(
                    observeCurrentUserUseCase = ObserveCurrentUserUseCase(AppContainer.authRepository),
                    sendFeedbackUseCase = SendFeedbackUseCase(AppContainer.feedbackRepository, AppContainer.deviceInfo),
                    appVersion = AppContainer.deviceInfo.appVersion
                )
            }
        }
    }
}
