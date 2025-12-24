package ir.amirroid.workflowkt.utils.parsers

import ir.amirroid.workflowkt.enviroment.WorkflowKtEnvironment
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

inline fun <reified T> parseJsonElementNullable(element: JsonElement?): T? {
    return element?.let {
        WorkflowKtEnvironment.json.decodeFromJsonElement<T>(it)
    }
}

inline fun <reified T> parseJsonElement(element: JsonElement): T {
    return WorkflowKtEnvironment.json.decodeFromJsonElement<T>(element)
}