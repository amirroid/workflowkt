package ir.amirroid.workflowkt.models

import kotlinx.serialization.Serializable

@Serializable
data class Change(
    val from: String
)

typealias Changes = Map<String, Change>