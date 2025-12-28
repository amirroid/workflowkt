package ir.amirroid.workflowkt

/**
 * Represents the result of executing an action in the workflow.
 *
 * This sealed interface has two possible outcomes:
 *
 * - [Success]: Indicates the action completed successfully.
 *   - `result`: An optional map of key-value pairs representing output values.
 *     Can be null if the action produces no output.
 *
 * - [Failure]: Indicates the action failed.
 *   - `reason`: An optional string describing why the action failed.
 *     Can be null if no specific reason is provided.
 *
 */
sealed interface ActionResult {
    data class Success(val result: Map<String, String>? = null) : ActionResult
    data class Failure(val reason: String? = null) : ActionResult
}