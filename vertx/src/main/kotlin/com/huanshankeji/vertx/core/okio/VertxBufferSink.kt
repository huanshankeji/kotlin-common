package com.huanshankeji.vertx.core.okio

import okio.Buffer
import okio.Sink
import okio.Timeout
import okio.buffer
import io.vertx.core.buffer.Buffer as VertxBuffer

/**
 * Appends bytes to [vertxBuffer] in memory. Neither flushing nor closing sends the buffer.
 * Use [toBufferedSink] for a buffered encoder such as kotlinx.serialization's `Json.encodeToBufferedSink`.
 */
@JvmInline
value class VertxBufferSink(val vertxBuffer: VertxBuffer) : Sink {
    override fun write(source: Buffer, byteCount: Long) {
        vertxBuffer.appendBytes(source.readByteArray(byteCount))
    }

    override fun flush() {}

    override fun timeout(): Timeout =
        Timeout.NONE //timeout

    override fun close() {}
}

/** Adapts this in-memory buffer for a writer that accepts a [Sink]. */
fun VertxBuffer.toSink(): Sink =
    VertxBufferSink(this)

/**
 * Returns a buffered sink for small payloads such as JSON responses. Close the sink with `use`
 * to flush all bytes into this buffer before passing it to `response.end(buffer)`.
 */
fun VertxBuffer.toBufferedSink() =
    toSink().buffer()
