package com.huanshankeji.vertx.ext.web

import com.huanshankeji.kotlin.use
import com.huanshankeji.net.LOCALHOST
import com.huanshankeji.vertx.VertxBaseTest
import io.vertx.ext.web.Route
import io.vertx.ext.web.Router
import io.vertx.ext.web.RoutingContext
import io.vertx.ext.web.client.WebClient
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.coroutines.CompletableDeferred
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/* Consider getting the vertx-web tests dependency to resolve correctly and extending WebTestBase.
See io.vertx.ext.web.impl.RoutingContextImplTest in vertx-web test for a reference. */

abstract class RoutingContextBaseTest : VertxBaseTest() {
    companion object {
        const val IN_LAUNCH_CHECKED_MESSAGE = "in launchChecked"
    }

    // Codex updated this existing helper. A human developer has not carefully reviewed the changes.
    protected suspend fun testChecked(failWithThrowable: RoutingContext.(Throwable) -> Unit) {
        val expected = Throwable(IN_LAUNCH_CHECKED_MESSAGE)
        val failure = testRoute(500) {
            handler { it.failWithThrowable(expected) }
        }
        assertSame(expected, failure)
    }

    // The tests below were written by Codex and have not been carefully reviewed by a human developer.
    protected suspend fun testWithoutRoutingFailure(block: suspend (RoutingContext) -> Unit) {
        val request = CompletableDeferred<RoutingContext>()
        val failure = testRoute(200, afterSend = {
            val ctx = request.await()
            block(ctx)
            if (!ctx.response().ended()) ctx.end().coAwait()
        }) {
            handler { request.complete(it) }
        }
        assertNull(failure)
    }

    // The tests below were written by Codex and have not been carefully reviewed by a human developer.
    protected suspend fun testRoute(
        expectedStatus: Int,
        afterSend: suspend () -> Unit = {},
        configure: Route.() -> Unit
    ): Throwable? {
        //val mutex = Mutex()
        val failure = AtomicReference<Throwable>()
        val httpServer = vertx.createHttpServer().requestHandler(Router.router(vertx).apply {
            route().apply(configure).failureHandler {
                failure.set(it.failure())
                it.next()
            }
        }).listen(0).coAwait()

        httpServer.use({
            val port = httpServer.actualPort()
            WebClient.create(vertx).use({
                val response = it.get(port, LOCALHOST, "").send()
                afterSend()
                assertEquals(expectedStatus, response.coAwait().statusCode())
            }, { close() })
        }, { close().coAwait() })
        return failure.get()
    }
}