package com.huanshankeji.vertx.ext.web

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class RoutingContextTest : RoutingContextBaseTest() {
    @Test
    fun `test checkedRun`() = runTest {
        testChecked {
            checkedRun { throw it }
        }
    }

    // The tests below were written by Codex and have not been carefully reviewed by a human developer.
    @Test
    fun `checkedRun propagates cancellation to its caller`() = runTest {
        testWithoutRoutingFailure { ctx ->
            val cancellation = CancellationException()
            assertSame(cancellation, assertFailsWith<CancellationException> {
                ctx.checkedRun { throw cancellation }
            })
        }
    }
}