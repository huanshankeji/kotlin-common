package com.huanshankeji.vertx.ext.web

import io.vertx.ext.web.RoutingContext
import kotlin.coroutines.cancellation.CancellationException

/**
 * Rethrows [CancellationException] and sends other failures from [block] to [RoutingContext.fail].
 *
 * Both regular and suspending callers can use this function. Because [block] is
 * [inlined](https://kotlinlang.org/spec/asynchronous-programming-with-coroutines.html),
 * a suspending caller can call suspend functions inside it.
 *
 * Even synchronous callbacks can signal cancellation. This helper has no access to the
 * caller's job, so it leaves cancellation handling to the caller. For HTTP coroutine
 * handlers, [com.huanshankeji.vertx.kotlin.coroutines.ext.web.launchChecked] distinguishes
 * handler cancellation from cancellation of an operation within the handler.
 */
inline fun RoutingContext.checkedRun(block: () -> Unit): Unit =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        fail(t)
    }
