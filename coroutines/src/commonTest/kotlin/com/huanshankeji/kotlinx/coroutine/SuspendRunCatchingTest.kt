package com.huanshankeji.kotlinx.coroutine

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import kotlin.test.*

// The tests below were written by Codex and have not been carefully reviewed by a human developer.
class SuspendRunCatchingTest {
    @Test
    fun returnsSuccessAfterSuspension() = runTest {
        val result = suspendRunCatching {
            yield()
            42
        }
        assertEquals(42, result.getOrThrow())
    }

    @Test
    fun preservesOrdinaryFailure() = runTest {
        val failure = IllegalStateException()
        assertSame(failure, suspendRunCatching { throw failure }.exceptionOrNull())
    }

    @Test
    fun rethrowsCancellationOfAwaitedOperation() = runTest {
        val deferred = CompletableDeferred<Unit>()
        deferred.cancel()
        assertFailsWith<CancellationException> { suspendRunCatching { deferred.await() } }
        assertTrue(isActive)
    }

    @Test
    fun rethrowsTimeoutAfterSuspension() = runTest {
        assertFailsWith<TimeoutCancellationException> {
            suspendRunCatching { withTimeout(1) { awaitCancellation() } }
        }
        assertTrue(isActive)
    }
}
