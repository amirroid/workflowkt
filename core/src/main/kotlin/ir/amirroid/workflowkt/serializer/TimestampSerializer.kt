package ir.amirroid.workflowkt.serializer

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.longOrNull
import java.time.Instant

internal object TimestampSerializer : KSerializer<Instant> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("Timestamp", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Instant) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): Instant {
        val jsonDecoder = decoder as? JsonDecoder
            ?: error("TimestampSerializer works only with JSON")

        val element = jsonDecoder.decodeJsonElement() as JsonPrimitive

        return when {
            element.isString -> {
                Instant.parse(element.content)
            }

            element.longOrNull != null -> {
                Instant.ofEpochSecond(element.long)
            }

            else -> {
                error("Unsupported timestamp format: $element")
            }
        }
    }
}

internal typealias SerializedTimestamp = @Serializable(with = TimestampSerializer::class) Instant