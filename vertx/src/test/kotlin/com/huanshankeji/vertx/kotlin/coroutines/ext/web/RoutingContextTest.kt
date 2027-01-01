package com.huanshankeji.vertx.kotlin.coroutines.ext.web

import com.huanshankeji.vertx.ext.web.RoutingContextBaseTest
import io.vertx.ext.web.RoutingContext
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RoutingContextTest : RoutingContextBaseTest() {
    @Test
    fun `test launchChecked`() = runTest {
        testChecked {
            launchChecked(this) { throw it }
        }
    }

    // The tests below were written by Codex and have not been carefully reviewed by a human developer.
    @Test
    fun `cancelling the launched job leaves its parent active and does not fail the request`() = runTest {
        testWithoutRoutingFailure { ctx ->
            val job = launchChecked(ctx, start = CoroutineStart.UNDISPATCHED) { awaitCancellation() }
            job.cancelAndJoin()
            assertTrue(isActive)
        }
    }

    // The tests below were written by Codex and have not been carefully reviewed by a human developer.
    @Test
    fun `cancelling the handler scope does not fail the request`() = runTest {
        val parent = Job(coroutineContext.job)
        val scope = this + parent
        val started = CompletableDeferred<RoutingContext>()
        val failure = testRoute(200, afterSend = {
            val ctx = started.await()
            parent.cancelAndJoin()
            // The test owns the response once the handler has stopped.
            if (!ctx.response().ended()) ctx.end().coAwait()
        }) {
            checkedCoroutineHandler(scope) {
                started.complete(it)
                awaitCancellation()
            }
        }
        assertNull(failure)
    }

    // The tests below were written by Codex and have not been carefully reviewed by a human developer.
    @Test
    fun `a failed data request cancels its sibling and the router receives the original failure`() = runTest {
        val cancelled = CompletableDeferred<Unit>()
        val failure = testRoute(500) {
            checkedCoroutineHandler(this@runTest) {
                coroutineScope {
                    val pending = async(start = CoroutineStart.UNDISPATCHED) {
                        try {
                            awaitCancellation()
                        } catch (e: CancellationException) {
                            cancelled.complete(Unit)
                            throw e
                        }
                    }
                    val failing = async { throw IOException("data source failed") }
                    awaitAll(pending, failing)
                }
            }
        }
        assertTrue(cancelled.isCompleted)
        assertEquals("data source failed", assertIs<IOException>(failure).message)
    }

    // The tests below were written by Codex and have not been carefully reviewed by a human developer.
    @Test
    fun `an operation timeout in an active handler fails the request`() = runTest {
        val failure = testRoute(500) {
            checkedCoroutineHandler(this@runTest) {
                withTimeout(1) { awaitCancellation() }
            }
        }
        assertIs<TimeoutCancellationException>(failure)
    }
}