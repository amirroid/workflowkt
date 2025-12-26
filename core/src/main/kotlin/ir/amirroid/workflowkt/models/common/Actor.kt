package ir.amirroid.workflowkt.models.common

import kotlinx.serialization.Serializable

@Serializable
data class Actor(
    val name: String,
    val email: String,
    val username: String? = null
)
