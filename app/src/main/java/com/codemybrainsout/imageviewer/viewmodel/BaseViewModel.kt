package com.codemybrainsout.imageviewer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Base class for all screen ViewModels, sharing the loading flag and the
 * one-shot error stream that every screen renders.
 */
abstract class BaseViewModel : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val error: SharedFlow<String> = _error.asSharedFlow()

    protected fun showLoading() {
        _loading.value = true
    }

    protected fun hideLoading() {
        _loading.value = false
    }

    /**
     * Runs [block] in [viewModelScope], reporting failures through [error].
     * Cancellation is re-thrown so ViewModel teardown is never swallowed.
     */
    protected fun launchSafely(
        loading: Boolean = false,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            if (loading) showLoading()
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e)
                _error.emit(e.message ?: e.toString())
            } finally {
                if (loading) hideLoading()
            }
        }
    }
}