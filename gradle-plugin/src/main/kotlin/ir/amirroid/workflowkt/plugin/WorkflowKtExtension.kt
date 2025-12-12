package ir.amirroid.workflowkt.plugin


/**
 * Extension for configuring WorkflowKt actions.
 *
 * Allows registration of GithubAction implementations that can be executed via the runWorkflowKt task.
 *
 * Example usage in build.gradle.kts:
 * ```
 * workflowkt {
 *     registerAction("hello", "com.example.HelloWorldAction")
 *     registerAction("deploy", "com.example.DeployAction")
 * }
 * ```
 */
open class WorkflowKtExtension {

    /**
     * Internal map of action keys to their fully qualified class names.
     * All classes must extend GithubAction.
     */
    private val actions: MutableMap<String, String> = mutableMapOf()

    /**
     * Registers a GithubAction implementation with a unique key.
     *
     * @param key Unique identifier for the action (used with --key parameter)
     * @param implementationClass Fully qualified class name that extends GithubAction
     * @throws IllegalArgumentException if key or implementationClass is blank
     * @throws IllegalArgumentException if key is already registered
     */
    fun registerAction(key: String, implementationClass: String) {
        require(key.isNotBlank()) {
            "Action key must not be blank"
        }
        require(implementationClass.isNotBlank()) {
            "Implementation class must not be blank"
        }
        require(!actions.containsKey(key)) {
            "Action with key '$key' is already registered with class '${actions[key]}'"
        }

        actions[key] = implementationClass
    }

    /**
     * Returns all registered actions as a map.
     *
     * @return Map of action keys to their implementation class names
     */
    internal fun getRegisteredActions(): Map<String, String> = actions.toMap()
}