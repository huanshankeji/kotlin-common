# Vert.x extensions

## Encoding JSON responses on a Vert.x event loop

For small responses, write directly into a Vert.x `Buffer` to avoid creating an intermediate JSON string.
The [TechEmpower benchmark](https://github.com/TechEmpower/FrameworkBenchmarks/blob/57d92fbec6f8fd7431bc77326dd0484e60c96e20/frameworks/Kotlin/vertx-web-kotlinx/common/src/main/kotlin/CommonVerticle.kt#L133-L163)
uses this pattern for a greeting, a database row and lists of queried or updated rows.
Encoding and copying run synchronously in memory. Closing the buffered sink with `use` flushes the last bytes
into the buffer. The subsequent `end` starts asynchronous I/O and `coAwait` suspends until it completes.

For kotlinx-io, use `kotlinx-serialization-json-io` with the `Buffer.toSink()` extension.

```kotlin
import com.huanshankeji.vertx.core.kotlinx.io.toSink
import io.vertx.core.buffer.Buffer
import io.vertx.core.http.HttpServerResponse
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.io.encodeToSink

@OptIn(ExperimentalSerializationApi::class)
suspend fun <T> HttpServerResponse.endJson(serializer: SerializationStrategy<T>, value: T) {
    val body = Buffer.buffer()
    body.toSink().use { Json.encodeToSink(serializer, value, it) }
    putHeader("Content-Type", "application/json")
    end(body).coAwait()
}
```

For Okio, use `kotlinx-serialization-json-okio`, import `com.huanshankeji.vertx.core.okio.toBufferedSink`
and `kotlinx.serialization.json.okio.encodeToBufferedSink`, and replace the encoding line with
`body.toBufferedSink().use { Json.encodeToBufferedSink(serializer, value, it) }`.

## Migrating from the deprecated stream sinks

These adapters can connect a synchronous encoder to a `WriteStream<Buffer>` when the stream accepts
writes from a dedicated blocking thread and completes them independently. Each write uses `runBlocking`.
Buffered sinks can trigger a write during flush or close. The underlying sink's `close()` discards the
future from `end()`, so it can miss asynchronous failures. It also calls `end()` again on repeated close,
which an HTTP response can reject.

### HTTP responses and worker threads

Keep response operations on the original request context. If encoding is expensive, build the buffer
inside [`executeBlocking`](https://vertx.io/docs/apidocs/io/vertx/core/Context.html#executeBlocking(java.util.concurrent.Callable))
and send it when the result returns to that context.

* With [strict thread mode](https://vertx.io/docs/apidocs/io/vertx/core/http/HttpServerOptions.html#setStrictThreadMode(boolean))
  disabled (the default), an event-loop HTTP/1.1 server can accept `write` and `end` from an
  `executeBlocking` worker. Enabling it rejects both calls from that worker. The
  [TechEmpower server](https://github.com/TechEmpower/FrameworkBenchmarks/blob/57d92fbec6f8fd7431bc77326dd0484e60c96e20/frameworks/Kotlin/vertx-web-kotlinx/common/src/main/kotlin/CommonVerticle.kt#L82-L104)
  enables it by default.
* A worker verticle runs its own handlers in order. Blocking its handler can prevent a queued
  completion callback from running, even after the underlying write succeeds. The same deadlock
  can occur on an event loop.
* HTTP framing is a separate requirement. Before the first HTTP/1.1 `write`, set the content length
  or enable chunked encoding. Vert.x 5.0.5 and 5.0.7 reject an unframed first write. Vert.x 5.2.5
  enables chunking automatically in this case. For a complete buffer, `end(body)` handles framing.

### Streaming with bounded memory

For a sequence of small records, encode one record at a time, include the separators required by the
format, and call `response.write(chunk).coAwait()` before producing the next chunk. Finish with
`response.end().coAwait()`. This lets a slow client slow down the producer without blocking a thread.

For a single large value, [`Json.encodeToSink`](https://kotlinlang.org/api/kotlinx.serialization/kotlinx-serialization-json-io/kotlinx.serialization.json.io/encode-to-sink.html)
and [`RawSink.write`](https://kotlinlang.org/api/kotlinx-io/kotlinx-io-core/kotlinx.io/-raw-sink/write.html)
are synchronous. A suspending wrapper around the call cannot pause the encoder when a buffer fills.
To stream such a value without blocking or buffering it all, the encoder must be able to suspend or
return control between chunks. A suspending serialization API paired with an asynchronous sink is one
option. An incremental encoder that yields bounded chunks to a coroutine is another.
See the [kotlinx-io asynchronous API discussion](https://github.com/Kotlin/kotlinx-io/issues/163).
