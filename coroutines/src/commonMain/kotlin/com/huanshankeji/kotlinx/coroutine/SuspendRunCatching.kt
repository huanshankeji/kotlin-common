package com.huanshankeji.kotlinx.coroutine

import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching], but rethrows every [CancellationException], including timeouts
 * and cancellation of an awaited operation even when the caller is still active.
 */
suspend inline fun <R> suspendRunCatching(block: () -> R): Result<R> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        Result.failure(t)
    }
