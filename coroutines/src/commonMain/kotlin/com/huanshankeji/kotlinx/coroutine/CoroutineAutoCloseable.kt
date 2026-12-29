package com.huanshankeji.kotlinx.coroutine

import com.huanshankeji.ExperimentalApi
import com.huanshankeji.kotlin.use
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

private const val COROUTINE_AUTO_CLOSEABLE_DEPRECATION_MESSAGE =
    "Use Arrow Resource to register suspending cleanup when acquiring the resource " +
            "(https://arrow-kt.io/learn/coroutines/resource-safety/)."

/**
 * A resource whose [close] operation can suspend. As a functional interface, it accepts a
 * cleanup lambda directly, without a separate factory function like [AutoCloseable].
 *
 * For new code, register cleanup at acquisition with [Arrow Resource](https://arrow-kt.io/learn/coroutines/resource-safety/).
 * See also the [discussion of resource ownership during cancellation](https://github.com/Kotlin/kotlinx.coroutines/issues/1191).
 *
 * @see AutoCloseable
 */
@Deprecated(COROUTINE_AUTO_CLOSEABLE_DEPRECATION_MESSAGE)
@ExperimentalApi
fun interface CoroutineAutoCloseable {
    suspend fun close()
}

/**
 * Runs [block] with the receiver, then closes it if non-null. Only [CoroutineAutoCloseable.close]
 * runs in [NonCancellable] so caller cancellation cannot interrupt cleanup.
 *
 * If [block] succeeds, a close failure propagates to the caller. If both fail, the exception
 * from [block] remains primary and the close failure is added as a suppressed exception.
 */
@Deprecated(COROUTINE_AUTO_CLOSEABLE_DEPRECATION_MESSAGE)
@Suppress("DEPRECATION")
suspend inline fun <T : CoroutineAutoCloseable?, R> T.use(block: (T) -> R): R =
    use(block) {
        this?.let { resource -> withContext(NonCancellable) { resource.close() } }
    }
