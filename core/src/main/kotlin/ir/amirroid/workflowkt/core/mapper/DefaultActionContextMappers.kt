package ir.amirroid.workflowkt.core.mapper

internal object DefaultActionContextMappers {
    val all: List<ActionContextMapper<*>> = listOf(
        IssueContextMapper(),
        ScheduleContextMapper(),
        PullRequestActionMapper(),
        WorkflowDispatchContextMapper(),
        PushContextMapper(),
        ReleaseContextMapper(),
        CreateContextMapper()
    )
}