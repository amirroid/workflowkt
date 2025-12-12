package ir.amirroid.workflowkt.samples

class App {
    val greeting: String
        get() {
            return "Hello World!"
        }
}

fun main() {
    println(App().greeting)
    PrintHelloWorldGithubAction()
}