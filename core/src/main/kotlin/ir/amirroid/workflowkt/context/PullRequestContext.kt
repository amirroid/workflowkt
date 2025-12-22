package ir.amirroid.workflowkt.context

data class PullRequestContext(
    override val repository: String,
    override val actor: String,
    override val eventName: String,
    val prNumber: Int,
    val sourceBranch: String,
    val targetBranch: String,
    val title: String,
    val body: String?,
    val merged: Boolean?,
    val labels: List<String>
) : ActionContext