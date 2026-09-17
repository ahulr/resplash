package com.codemybrainsout.imageviewer.mvi

interface MviState<S : MviState<S>> {
    val loading: Boolean
    fun withLoading(loading: Boolean): S
}