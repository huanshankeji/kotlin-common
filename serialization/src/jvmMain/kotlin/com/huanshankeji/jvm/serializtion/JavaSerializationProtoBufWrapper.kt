package com.huanshankeji.jvm.serializtion

import kotlinx.serialization.BinaryFormat
import kotlinx.serialization.KSerializer
import java.io.IOException
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.io.Serializable

/**
 * Adapts any [BinaryFormat] to Java object streams. The class name is retained for serialized data.
 * Implement [format] and [serializer] with getters, as subclass fields are restored after [readObject].
 */
abstract class JavaSerializationProtoBufWrapper<T>(value: T) : Serializable {
    var _value: T? = value

    @Suppress("UNCHECKED_CAST")
    val value: T get() = _value as T

    abstract val format: BinaryFormat
    abstract val serializer: KSerializer<T>

    @Throws(IOException::class)
    private fun writeObject(oos: ObjectOutputStream) {
        oos.write(format.encodeToByteArray(serializer, value))
    }

    @Throws(ClassNotFoundException::class, IOException::class)
    private fun readObject(ois: ObjectInputStream) {
        _value = format.decodeFromByteArray(serializer, ois.readAllBytes())
    }


    override fun equals(other: Any?): Boolean =
        if (other is JavaSerializationProtoBufWrapper<*>)
            value == other.value
        else
            false

    override fun hashCode(): Int {
        return value.hashCode()
    }

    override fun toString(): String {
        return value.toString()
    }
}

typealias ToWrapper<T> = T.() -> JavaSerializationProtoBufWrapper<T>
