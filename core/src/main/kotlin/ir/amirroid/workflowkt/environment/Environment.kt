package ir.amirroid.workflowkt.environment

interface Environment {
    fun toMap(): Map<String, String>

    operator fun get(key: String): String?
    fun require(key: String): String


    fun getBoolean(key: String, default: Boolean? = null): Boolean? =
        get(key)?.toBooleanStrictOrNull() ?: default

    fun getInt(key: String, default: Int? = null): Int? =
        get(key)?.toIntOrNull() ?: default

    fun getLong(key: String, default: Long? = null): Long? =
        get(key)?.toLongOrNull() ?: default

    fun getDouble(key: String, default: Double? = null): Double? =
        get(key)?.toDoubleOrNull() ?: default


    fun requireBoolean(key: String): Boolean = getBoolean(key)
        ?: error("Required boolean environment variable '$key' is missing or invalid")

    fun requireInt(key: String): Int = getInt(key)
        ?: error("Required int environment variable '$key' is missing or invalid")

    fun requireLong(key: String): Long = getLong(key)
        ?: error("Required long environment variable '$key' is missing or invalid")

    fun requireDouble(key: String): Double = getDouble(key)
        ?: error("Required double environment variable '$key' is missing or invalid")
}