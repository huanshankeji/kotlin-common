package com.huanshankeji.vertx.kotlin.coroutines.ext.web

import io.vertx.ext.web.Route
import io.vertx.ext.web.RoutingContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Like [Route.handler] but with a suspend function as [requestHandler].
 */
context(coroutineScope: CoroutineScope, route: Route)
fun coroutineHandler(requestHandler: suspend (RoutingContext) -> Unit): Route =
    route.handler { coroutineScope.launch(Dispatchers.Unconfined) { requestHandler(it) } }

/**
 * Like [coroutineHandler], with the failure and cancellation handling of [launchChecked].
 */
context(coroutineScope: CoroutineScope, route: Route)
fun checkedCoroutineHandler(requestHandler: suspend (RoutingContext) -> Unit): Route =
    route.handler { ctx -> coroutineScope.launchChecked(ctx, Dispatchers.Unconfined) { requestHandler(ctx) } }
