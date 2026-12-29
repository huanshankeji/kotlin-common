package com.huanshankeji.kotlinx.coroutine

import com.huanshankeji.ExperimentalApi
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.selects.select

@ExperimentalApi
suspend fun <T> awaitAny(vararg deferreds: Deferred<T>): T {
    require(deferreds.isNotEmpty())
    return select { deferreds.forEach { it.onAwait { it } } }
}

@ExperimentalApi
suspend fun <T> Collection<Deferred<T>>.awaitAny(): T {
    require(isNotEmpty())
    return select { forEach { it.onAwait { it } } }
}

/**
 * Waits for any deferred to complete and returns its value or throws its exception.
 * If several are already complete, the first in iteration order wins.
 *
 * Only pass deferreds the caller owns. On success, failure or caller cancellation,
 * this function requests cancellation of every unfinished deferred in the initial snapshot
 * without waiting for cancellation to finish. Use [awaitAny] for shared deferreds.
 *
 * For [scoped racing](https://arrow-kt.io/learn/coroutines/racing/), start the work inside
 * the race. Cancelling a coroutine waiting in [Deferred.await] does not itself cancel the deferred.
 *
 * @throws IllegalArgumentException if the collection is empty.
 */
@Deprecated(
    "Start competing operations inside Arrow Fx raceN or the experimental racing DSL with raceOrFail. " +
            "Use awaitAny for shared deferreds."
)
@ExperimentalApi
suspend fun <T> Collection<Deferred<T>>.awaitAnyAndCancelOthers(): T {
    // Waiting and cleanup must use the same inputs even if the collection changes while suspended.
    val deferreds = toList()
    try {
        return deferreds.awaitAny()
    } finally {
        deferreds.forEach { if (!it.isCompleted) it.cancel() }
    }
}

@ExperimentalApi
suspend fun joinAny(vararg jobs: Job) {
    require(jobs.isNotEmpty())
    select { jobs.forEach { it.onJoin { } } }
}

@ExperimentalApi
suspend fun Collection<Job>.joinAny() {
    require(isNotEmpty())
    select { forEach { it.onJoin { } } }
}
