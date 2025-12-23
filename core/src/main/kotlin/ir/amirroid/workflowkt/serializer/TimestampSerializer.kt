package ir.amirroid.workflowkt.serializer

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

object TimestampSerializer : KSerializer<Instant> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("Timestamp", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Instant) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): Instant {
        val str = decoder.decodeString()
        val odt = OffsetDateTime.parse(str, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        return odt.toInstant()
    }
}

typealias SerializedTimestamp = @Serializable(with = TimestampSerializer::class) Instant