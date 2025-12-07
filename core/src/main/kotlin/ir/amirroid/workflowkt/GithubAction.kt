package ir.amirroid.workflowkt

abstract class GithubAction {
    abstract fun run()

    sealed interface ActionResult {

    }
}