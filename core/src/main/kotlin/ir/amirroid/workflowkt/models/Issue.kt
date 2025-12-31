package ir.amirroid.workflowkt.models


import ir.amirroid.workflowkt.models.common.Assignee
import ir.amirroid.workflowkt.models.common.Milestone
import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.models.common.UserAssociation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ir.amirroid.workflowkt.serializer.SerializedTimestamp

@Serializable
data class Issue(
//    @SerialName("active_lock_reason")
//    val activeLockReason: Any?,
    val assignee: Assignee?,
    val assignees: List<Assignee>,
    @SerialName("author_association")
    val authorAssociation: UserAssociation,
    val body: String?,
    @SerialName("closed_at")
    val closedAt: SerializedTimestamp?,
    val comments: Int,
    @SerialName("comments_url")
    val commentsUrl: String,
    @SerialName("created_at")
    val createdAt: SerializedTimestamp,
    @SerialName("events_url")
    val eventsUrl: String,
    @SerialName("html_url")
    val htmlUrl: String,
    val id: Long,
    @SerialName("issue_dependencies_summary")
    val issueDependenciesSummary: IssueDependenciesSummary,
    val labels: List<Label>,
    @SerialName("labels_url")
    val labelsUrl: String,
    val locked: Boolean,
    val milestone: Milestone?,
    @SerialName("node_id")
    val nodeId: String,
    val number: Int,
//    @SerialName("performed_via_github_app")
//    val performedViaGithubApp: Any?,
    val reactions: Reactions,
    @SerialName("repository_url")
    val repositoryUrl: String,
    val state: String,
    @SerialName("state_reason")
    val stateReason: String?,
    @SerialName("sub_issues_summary")
    val subIssuesSummary: SubIssuesSummary,
    @SerialName("timeline_url")
    val timelineUrl: String,
    val title: String,
    @SerialName("updated_at")
    val updatedAt: SerializedTimestamp,
    val url: String,
    val user: User
) {
    @Serializable
    data class IssueDependenciesSummary(
        @SerialName("blocked_by")
        val blockedBy: Int,
        val blocking: Int,
        @SerialName("total_blocked_by")
        val totalBlockedBy: Int,
        @SerialName("total_blocking")
        val totalBlocking: Int
    )

    @Serializable
    data class Label(
        val color: String,
        val default: Boolean,
        val description: String,
        val id: Long,
        val name: String,
        @SerialName("node_id")
        val nodeId: String,
        val url: String
    )

    @Serializable
    data class Reactions(
        val confused: Int,
        val eyes: Int,
        val heart: Int,
        val hooray: Int,
        val laugh: Int,
        val rocket: Int,
        @SerialName("total_count")
        val totalCount: Int,
        val url: String,
        @SerialName("+1")
        val p1: Int,
        @SerialName("-1")
        val m1: Int
    )

    @Serializable
    data class SubIssuesSummary(
        val completed: Int,
        @SerialName("percent_completed")
        val percentCompleted: Int,
        val total: Int
    )
}