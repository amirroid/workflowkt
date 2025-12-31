package ir.amirroid.workflowkt.models.common

import ir.amirroid.workflowkt.serializer.SerializedTimestamp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Milestone(
    @SerialName("closed_at")
    val closedAt: SerializedTimestamp?,
    @SerialName("closed_issues")
    val closedIssues: Int,
    @SerialName("created_at")
    val createdAt: SerializedTimestamp,
    val creator: User,
    val description: String?,
    @SerialName("html_url")
    val htmlUrl: String,
    val id: Int,
//        @SerialName("due_on")
//        val dueOn: Any?,
    @SerialName("labels_url")
    val labelsUrl: String,
    @SerialName("node_id")
    val nodeId: String,
    val number: Int,
    @SerialName("open_issues")
    val openIssues: Int,
    val state: String,
    val title: String,
    @SerialName("updated_at")
    val updatedAt: SerializedTimestamp,
    val url: String
)