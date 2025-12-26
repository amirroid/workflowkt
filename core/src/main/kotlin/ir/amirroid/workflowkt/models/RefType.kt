package ir.amirroid.workflowkt.models

enum class RefType {
    BRANCH,
    TAG;

    companion object {
        fun from(value: String): RefType =
            valueOf(value.uppercase())
    }
}