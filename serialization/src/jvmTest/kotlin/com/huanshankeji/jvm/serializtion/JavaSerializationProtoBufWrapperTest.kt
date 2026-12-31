package com.huanshankeji.jvm.serializtion

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.protobuf.ProtoBuf
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals

class JavaSerializationProtoBufWrapperTest {
    @OptIn(ExperimentalSerializationApi::class)
    private class Wrapper(value: String) : JavaSerializationProtoBufWrapper<String>(value) {
        override val format get() = ProtoBuf
        override val serializer get() = String.serializer()
    }

    @Test
    fun roundTripsConsecutiveObjects() {
        val values = listOf(Wrapper("abc".repeat(1024)), Wrapper(""))
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { values.forEach(it::writeObject) }
        ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).use { input ->
            values.forEach { assertEquals(it, input.readObject()) }
        }
    }
}