package ir.amirroid.workflowkt.utils.extensions

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

fun JsonObject.getOrThrow(key: String): JsonElement {
    return get(key) ?: error("Missing required field '$key'.")
}