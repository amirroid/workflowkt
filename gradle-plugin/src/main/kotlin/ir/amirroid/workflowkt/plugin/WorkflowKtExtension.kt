package ir.amirroid.workflowkt.plugin

class WorkflowKtExtension {
    internal val actions = mutableMapOf<String, String>()

    fun registerAction(
        key: String,
        implementationClass: String
    ) {
        require(key.isNotBlank()) { "Action key must not be blank" }
        require(implementationClass.isNotBlank()) { "Implementation class must not be blank" }

        actions[key] = implementationClass
    }
}