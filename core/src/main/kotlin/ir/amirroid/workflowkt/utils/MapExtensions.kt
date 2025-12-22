package ir.amirroid.workflowkt.utils

internal inline fun <reified T> Map<String, Any?>.getValueAs(
    key: String,
    default: T? = null
): T {
    val value = this[key] ?: default
    @Suppress("UNCHECKED_CAST")
    return value as? T ?: throw IllegalArgumentException(
        "Key '$key' is required and must be of type ${T::class.simpleName}"
    )
}

internal inline fun <reified T> Map<String, Any?>.getValueAsNullable(
    key: String,
    default: T? = null
): T? {
    val value = this[key] ?: return default
    @Suppress("UNCHECKED_CAST")
    return value as? T ?: throw IllegalArgumentException(
        "Key '$key' must be of type ${T::class.simpleName}, but was ${value::class.simpleName}"
    )
}