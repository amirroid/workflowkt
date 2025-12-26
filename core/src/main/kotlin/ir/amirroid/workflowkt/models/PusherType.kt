package ir.amirroid.workflowkt.models

enum class PusherType {
    USER,
    DEPLOY_KEY;

    companion object {
        fun from(value: String) = when (value.lowercase()) {
            "user" -> USER
            "deploy_key" -> DEPLOY_KEY
            else -> throw IllegalArgumentException("Unknown pusher_type: $value")
        }
    }
}
