package ir.amirroid.workflowkt.utils.parsers

import ir.amirroid.workflowkt.config.WorkflowKtConfig
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

internal inline fun <reified T> parseJsonElementNullable(element: JsonElement?): T? {
    return element?.let {
        WorkflowKtConfig.json.decodeFromJsonElement<T>(it)
    }
}

internal inline fun <reified T> parseJsonElement(element: JsonElement): T {
    return WorkflowKtConfig.json.decodeFromJsonElement<T>(element)
}