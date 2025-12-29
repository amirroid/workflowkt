package ir.amirroid.workflowkt.environment

internal class GithubActionEnvironment : Environment, GithubEnvironment {
    private val env: Map<String, String> by lazy {
        System.getenv()
    }

    override fun toMap(): Map<String, String> = env

    override operator fun get(key: String): String? =
        env[key]

    override fun require(key: String): String =
        get(key) ?: error("Required environment variable '$key' is not set")
}