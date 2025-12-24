package ir.amirroid.workflowkt.enviroment

import kotlinx.serialization.json.Json

object WorkflowKtEnvironment {
    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
}