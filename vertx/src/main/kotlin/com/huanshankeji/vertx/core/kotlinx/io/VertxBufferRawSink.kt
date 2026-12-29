package com.huanshankeji.vertx.core.kotlinx.io

import kotlinx.io.RawSink
import kotlinx.io.Sink
import kotlinx.io.buffered
import kotlinx.io.readByteArray
import io.vertx.core.buffer.Buffer as VertxBuffer
import kotlinx.io.Buffer as KotlinxIoBuffer

/**
 * Appends bytes to [vertxBuffer] in memory. Neither flushing nor closing sends the buffer.
 * Use [toSink] for a buffered encoder such as kotlinx.serialization's `Json.encodeToSink`.
 */
@JvmInline
value class VertxBufferRawSink(val vertxBuffer: VertxBuffer) : RawSink {
    override fun write(source: KotlinxIoBuffer, byteCount: Long) {
        vertxBuffer.appendBytes(source.readByteArray(byteCount.toIntOrThrow()))
    }

    override fun flush() {}

    override fun close() {}
}

/** Adapts this in-memory buffer for a writer that accepts a [RawSink]. */
fun VertxBuffer.toRawSink(): RawSink =
    VertxBufferRawSink(this)

/**
 * Returns a buffered sink for small payloads such as JSON responses. Close the sink with `use`
 * to flush all bytes into this buffer before passing it to `response.end(buffer)`.
 */
fun VertxBuffer.toSink(): Sink =
    toRawSink().buffered()
