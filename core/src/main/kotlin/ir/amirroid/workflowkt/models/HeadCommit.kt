package ir.amirroid.workflowkt.models


import ir.amirroid.workflowkt.models.common.Actor
import ir.amirroid.workflowkt.serializer.SerializedTimestamp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HeadCommit(
    val author: Actor,
    val committer: Actor,
    val distinct: Boolean,
    val id: String,
    val message: String,
    val timestamp: SerializedTimestamp,
    @SerialName("tree_id")
    val treeId: String,
    val url: String
)