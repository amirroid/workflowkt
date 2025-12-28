package ir.amirroid.workflowkt.plugin.exception

/**
 * Exception representing a failure during workflow execution.
 *
 * @param message Optional error message describing the failure.
 */
class WorkflowFailureException(
    message: String? = null,
) : Exception(message)