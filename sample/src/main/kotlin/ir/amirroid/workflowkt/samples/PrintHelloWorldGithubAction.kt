package ir.amirroid.workflowkt.samples

import ir.amirroid.workflowkt.GithubAction

class PrintHelloWorldGithubAction : GithubAction() {
    override fun run() {
        println("Hello World!")
    }
}