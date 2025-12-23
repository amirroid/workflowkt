package ir.amirroid.workflowkt.models


import ir.amirroid.workflowkt.serializer.SerializedTimestamp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PullRequest(
    val additions: Int,
    val assignee: Assignee,
    val assignees: List<Assignee>,
    @SerialName("author_association")
    val authorAssociation: String,
    val base: Base,
    val body: String?,
    @SerialName("changed_files")
    val changedFiles: Int,
    @SerialName("closed_at")
    val closedAt: SerializedTimestamp?,
    val comments: Int,
    @SerialName("comments_url")
    val commentsUrl: String,
    val commits: Int,
    @SerialName("commits_url")
    val commitsUrl: String,
    @SerialName("created_at")
    val createdAt: String,
    val deletions: Int,
    @SerialName("diff_url")
    val diffUrl: String,
    val draft: Boolean,
    val head: Head,
    @SerialName("html_url")
    val htmlUrl: String,
    val id: Long,
    @SerialName("issue_url")
    val issueUrl: String,
    val labels: List<Label>,
    @SerialName("_links")
    val links: Links,
    val locked: Boolean,
    @SerialName("maintainer_can_modify")
    val maintainerCanModify: Boolean,
    @SerialName("merge_commit_sha")
    val mergeCommitSha: String?,
    @SerialName("mergeable_state")
    val mergeableState: String,
    val merged: Boolean,
    @SerialName("merged_at")
    val mergedAt: SerializedTimestamp?,
    val milestone: Milestone,
    @SerialName("node_id")
    val nodeId: String,
    val number: Int,
    @SerialName("patch_url")
    val patchUrl: String,
    @SerialName("requested_reviewers")
    val requestedReviewers: List<RequestedReviewer>,
    @SerialName("review_comment_url")
    val reviewCommentUrl: String,
    @SerialName("review_comments")
    val reviewComments: Int,
    @SerialName("review_comments_url")
    val reviewCommentsUrl: String,
    val state: String,
    @SerialName("statuses_url")
    val statusesUrl: String,
    val title: String,
    @SerialName("updated_at")
    val updatedAt: String,
    val url: String,
    val user: User
) {
    @Serializable
    data class Assignee(
        @SerialName("avatar_url")
        val avatarUrl: String,
        @SerialName("events_url")
        val eventsUrl: String,
        @SerialName("followers_url")
        val followersUrl: String,
        @SerialName("following_url")
        val followingUrl: String,
        @SerialName("gists_url")
        val gistsUrl: String,
        @SerialName("gravatar_id")
        val gravatarId: String,
        @SerialName("html_url")
        val htmlUrl: String,
        val id: Int,
        val login: String,
        @SerialName("node_id")
        val nodeId: String,
        @SerialName("organizations_url")
        val organizationsUrl: String,
        @SerialName("received_events_url")
        val receivedEventsUrl: String,
        @SerialName("repos_url")
        val reposUrl: String,
        @SerialName("site_admin")
        val siteAdmin: Boolean,
        @SerialName("starred_url")
        val starredUrl: String,
        @SerialName("subscriptions_url")
        val subscriptionsUrl: String,
        val type: String,
        val url: String,
        @SerialName("user_view_type")
        val userViewType: String
    )

    @Serializable
    data class Base(
        val label: String,
        val ref: String,
        val repo: Repository,
        val sha: String,
        val user: User
    )

    @Serializable
    data class Head(
        val label: String,
        val ref: String,
        val repo: Repository,
        val sha: String,
        val user: User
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
    data class Links(
        val comments: Link,
        val commits: Link,
        val html: Link,
        val issue: Link,
        @SerialName("review_comment")
        val reviewComment: Link,
        @SerialName("review_comments")
        val reviewComments: Link,
        val self: Link,
        val statuses: Link
    ) {
        @Serializable
        data class Link(
            val href: String
        )
    }

    @Serializable
    data class Milestone(
        @SerialName("closed_at")
        val closedAt: SerializedTimestamp?,
        @SerialName("closed_issues")
        val closedIssues: Int,
        @SerialName("created_at")
        val createdAt: String,
        val creator: Creator,
        val description: String?,
        @SerialName("html_url")
        val htmlUrl: String,
        val id: Int,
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
        val updatedAt: String,
        val url: String
    ) {
        @Serializable
        data class Creator(
            @SerialName("avatar_url")
            val avatarUrl: String,
            @SerialName("events_url")
            val eventsUrl: String,
            @SerialName("followers_url")
            val followersUrl: String,
            @SerialName("following_url")
            val followingUrl: String,
            @SerialName("gists_url")
            val gistsUrl: String,
            @SerialName("gravatar_id")
            val gravatarId: String,
            @SerialName("html_url")
            val htmlUrl: String,
            val id: Int,
            val login: String,
            @SerialName("node_id")
            val nodeId: String,
            @SerialName("organizations_url")
            val organizationsUrl: String,
            @SerialName("received_events_url")
            val receivedEventsUrl: String,
            @SerialName("repos_url")
            val reposUrl: String,
            @SerialName("site_admin")
            val siteAdmin: Boolean,
            @SerialName("starred_url")
            val starredUrl: String,
            @SerialName("subscriptions_url")
            val subscriptionsUrl: String,
            val type: String,
            val url: String,
            @SerialName("user_view_type")
            val userViewType: String
        )
    }

    @Serializable
    data class RequestedReviewer(
        @SerialName("avatar_url")
        val avatarUrl: String,
        @SerialName("events_url")
        val eventsUrl: String,
        @SerialName("followers_url")
        val followersUrl: String,
        @SerialName("following_url")
        val followingUrl: String,
        @SerialName("gists_url")
        val gistsUrl: String,
        @SerialName("gravatar_id")
        val gravatarId: String,
        @SerialName("html_url")
        val htmlUrl: String,
        val id: Int,
        val login: String,
        @SerialName("node_id")
        val nodeId: String,
        @SerialName("organizations_url")
        val organizationsUrl: String,
        @SerialName("received_events_url")
        val receivedEventsUrl: String,
        @SerialName("repos_url")
        val reposUrl: String,
        @SerialName("site_admin")
        val siteAdmin: Boolean,
        @SerialName("starred_url")
        val starredUrl: String,
        @SerialName("subscriptions_url")
        val subscriptionsUrl: String,
        val type: String,
        val url: String,
        @SerialName("user_view_type")
        val userViewType: String
    )
}