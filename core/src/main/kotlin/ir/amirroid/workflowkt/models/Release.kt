package ir.amirroid.workflowkt.models


import ir.amirroid.workflowkt.models.common.User
import ir.amirroid.workflowkt.serializer.SerializedTimestamp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Release(
    val assets: List<Asset>,
    @SerialName("assets_url")
    val assetsUrl: String,
    val author: User,
    val body: String,
    @SerialName("created_at")
    val createdAt: SerializedTimestamp,
    val draft: Boolean,
    @SerialName("html_url")
    val htmlUrl: String,
    val id: Int,
    val immutable: Boolean,
    val name: String,
    @SerialName("node_id")
    val nodeId: String,
    val prerelease: Boolean,
    @SerialName("published_at")
    val publishedAt: SerializedTimestamp,
    @SerialName("tag_name")
    val tagName: String,
    @SerialName("tarball_url")
    val tarballUrl: String,
    @SerialName("target_commitish")
    val targetCommitish: String,
    @SerialName("updated_at")
    val updatedAt: SerializedTimestamp,
    @SerialName("upload_url")
    val uploadUrl: String,
    val url: String,
    @SerialName("zipball_url")
    val zipballUrl: String
) {
    @Serializable
    data class Asset(
        @SerialName("browser_download_url")
        val browserDownloadUrl: String,
        @SerialName("content_type")
        val contentType: String,
        @SerialName("created_at")
        val createdAt: SerializedTimestamp,
        val digest: String,
        @SerialName("download_count")
        val downloadCount: Int,
        val id: Int,
        val label: String?,
        val name: String,
        @SerialName("node_id")
        val nodeId: String,
        val size: Int,
        val state: String,
        @SerialName("updated_at")
        val updatedAt: SerializedTimestamp,
        val uploader: User,
        val url: String
    )
}