package ir.amirroid.workflowkt.models


import ir.amirroid.workflowkt.serializer.SerializedTimestamp
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Commit(
    val author: Author,
    val committer: Committer,
    val distinct: Boolean,
    val id: String,
    val message: String,
    val timestamp: SerializedTimestamp,
    @SerialName("tree_id")
    val treeId: String,
    val url: String
) {
    @Serializable
    data class Author(
        val email: String,
        val name: String,
        val username: String
    )

    @Serializable
    data class Committer(
        val email: String,
        val name: String,
        val username: String
    )
}