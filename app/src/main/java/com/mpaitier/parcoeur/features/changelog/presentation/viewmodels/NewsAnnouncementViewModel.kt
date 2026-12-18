package com.mpaitier.parcoeur.features.changelog.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.BuildConfig
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.changelog.domain.usecases.MarkNewsAnnouncedUseCase
import com.mpaitier.parcoeur.features.changelog.domain.usecases.ShouldAnnounceNewsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// The window that points to the news of this version, once per phone
class NewsAnnouncementViewModel(
    shouldAnnounceNews: ShouldAnnounceNewsUseCase,
    private val markNewsAnnounced: MarkNewsAnnouncedUseCase
) : ViewModel() {
    private val _visible = MutableStateFlow(shouldAnnounceNews())
    val visible: StateFlow<Boolean> = _visible.asStateFlow()

    fun dismiss() {
        markNewsAnnounced()
        _visible.value = false
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.newsAnnouncementRepository
                NewsAnnouncementViewModel(
                    shouldAnnounceNews = ShouldAnnounceNewsUseCase(repository, BuildConfig.VERSION_NAME),
                    markNewsAnnounced = MarkNewsAnnouncedUseCase(repository, BuildConfig.VERSION_NAME)
                )
            }
        }
    }
}
