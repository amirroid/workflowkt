package ir.amirroid.workflowkt.models

data class Issue(
    val issueNumber: Int,
    val title: String,
    val body: String?,
    val labels: List<String>
)