package ir.amirroid.workflowkt.utils.extensions

import ir.amirroid.workflowkt.utils.parsers.parseJsonElement
import ir.amirroid.workflowkt.utils.parsers.parseJsonElementNullable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive

internal fun JsonObject.getOrThrow(key: String): JsonElement {
    return get(key) ?: error("Missing required field '$key'.")
}

internal inline fun <reified T> JsonObject.findObject(key: String): T? =
    parseJsonElementNullable(get(key))

internal inline fun <reified T> JsonObject.requiredObject(key: String): T =
    parseJsonElement(getOrThrow(key))

internal fun JsonObject.requiredString(key: String): String =
    getOrThrow(key).jsonPrimitive.content

internal fun JsonObject.findString(key: String): String? =
    getOrThrow(key).jsonPrimitive.contentOrNull

internal fun JsonObject.requiredInt(key: String): Int =
    getOrThrow(key).jsonPrimitive.int

internal fun JsonObject.requiredBoolean(key: String): Boolean =
    getOrThrow(key).jsonPrimitive.boolean