package ir.amirroid.workflowkt.environment

class FakeEnvironment(
    private val values: Map<String, String>
) : GithubEnvironment {
    override fun toMap(): Map<String, String> = values

    override fun get(key: String): String? = values[key]

    override fun require(key: String): String =
        values[key] ?: error("Required environment variable '$key' is missing (fake env)")
}