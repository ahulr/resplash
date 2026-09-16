package com.codemybrainsout.imageviewer.view.base

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Created by ahulr on 09-06-2017.
 */
interface BasePresenter

/**
 * Base presenter that owns a [CoroutineScope] bound to the Android main thread,
 * replacing the RxJava subscriptions of the Java implementation.
 */
abstract class BaseCoroutinePresenter : BasePresenter {

    private val job = SupervisorJob()

    protected val scope = CoroutineScope(job + Dispatchers.Main.immediate)

    fun destroy() {
        job.cancel()
    }
}
