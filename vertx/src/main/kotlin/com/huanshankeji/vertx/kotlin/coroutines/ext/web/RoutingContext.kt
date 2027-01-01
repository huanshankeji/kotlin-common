package com.huanshankeji.vertx.kotlin.coroutines.ext.web

import io.vertx.ext.web.RoutingContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Like [launch], but sends failures from [block] to [RoutingContext.fail] on [ctx].
 * Cancellation of the handler itself propagates without failing the request. A cancelled or
 * timed-out operation inside a still-active handler is a routing failure.
 */
inline fun CoroutineScope.launchChecked(
    ctx: RoutingContext,
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    crossinline block: suspend CoroutineScope.() -> Unit
) =
    launch(context, start) {
        try {
            block()
        } catch (e: CancellationException) {
            /*
             * Propagate cancellation of this handler. If only an awaited operation was cancelled
             * or timed out, the handler still owes the client a response. Rethrowing here would
             * silently cancel the launch and leave the request unanswered.
             * https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/launch.html
             * https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/-deferred/await.html
             */
            ensureActive()
            ctx.fail(e)
        } catch (t: Throwable) {
            ctx.fail(t)
        }
    }
