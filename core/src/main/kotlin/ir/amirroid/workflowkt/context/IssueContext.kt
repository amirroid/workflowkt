package ir.amirroid.workflowkt.context

data class IssueContext(
    override val repository: String,
    override val actor: String,
    override val eventName: String,
    val issueNumber: Int,
    val title: String,
    val body: String?,
    val labels: List<String>
) : ActionContext
