package com.huanshankeji.vertx.core.okio

import com.huanshankeji.vertx.WRITE_STREAM_SINK_DEPRECATION_MESSAGE
import io.vertx.core.buffer.Buffer
import io.vertx.core.streams.WriteStream
import io.vertx.kotlin.coroutines.coAwait
import kotlinx.coroutines.runBlocking
import okio.Sink
import okio.Timeout
import okio.buffer

/**
 * Writes block the calling thread. Never use this adapter on a Vert.x event loop.
 * A worker verticle can also deadlock if the write callback is queued behind the current handler.
 * A worker may only use this sink if the stream allows writes from that thread and callbacks
 * can run independently.
 *
 * On an event-loop HTTP/1 server, strict thread mode rejects both write and end from an
 * `executeBlocking` worker. If encoding is expensive, build a buffer on the worker and send it
 * from the original request context. See [VertxBufferSink] for in-memory encoding.
 *
 * Closing starts [WriteStream.end] without awaiting completion or reporting asynchronous failures.
 */
@Deprecated(WRITE_STREAM_SINK_DEPRECATION_MESSAGE)
@JvmInline
value class VertxBufferWriteStreamSink(val writeStream: WriteStream<Buffer>) : Sink {
    override fun write(source: okio.Buffer, byteCount: Long) {
        // This can deadlock if the write needs the blocked event loop to complete.
        runBlocking {
            writeStream.write(Buffer.buffer(source.readByteArray(byteCount))).coAwait()
        }
    }

    override fun flush() {}

    //private val timeout = Timeout()
    override fun timeout(): Timeout =
        Timeout.NONE //timeout

    override fun close() {
        /* Awaiting end() would surface failures, but runBlocking could deadlock even on an empty
           stream if completion needs this thread. It would also leave repeated close() calls unsafe
           for streams that reject a second end(). Keep the deprecated adapter's existing behavior.
           Call end().coAwait() directly instead of using this Sink when completion matters. */
        writeStream.end()
    }
}

/** Returns a blocking [VertxBufferWriteStreamSink]. The stream must allow writes from this thread. */
@Deprecated(WRITE_STREAM_SINK_DEPRECATION_MESSAGE)
@Suppress("DEPRECATION")
fun WriteStream<Buffer>.toSink(): Sink =
    VertxBufferWriteStreamSink(this)

/** Flush or close can trigger a blocking write. The write must be able to complete independently of the caller. */
@Deprecated(WRITE_STREAM_SINK_DEPRECATION_MESSAGE)
@Suppress("DEPRECATION")
fun WriteStream<Buffer>.toBufferedSink(): Sink =
    toSink().buffer()
