package ir.amirroid.workflowkt.config

import kotlinx.serialization.json.Json

internal object WorkflowKtConfig {
    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
}