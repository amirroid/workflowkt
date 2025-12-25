package ir.amirroid.workflowkt.core.mapper

object DefaultActionContextMappers {
    val all: List<ActionContextMapper<*>>
        get() = listOf(
            IssueContextMapper(),
            ScheduleContextMapper(),
            PullRequestActionMapper(),
        )
}