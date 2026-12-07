package alsistemas.uaisentinela.launcher

/** Shared JSON contract; Flutter is the only writer. No Android dependencies. */
internal object SharedAppearancePolicy {
    fun theme(value: String?): String = value?.takeIf { it in listOf("system", "light", "dark") } ?: "system"
    fun accent(value: String?): String = value?.takeIf { it in listOf("turquoise", "blue", "purple", "orange") } ?: "turquoise"
    fun dark(value: String?, systemDark: Boolean): Boolean = when (theme(value)) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    fun primary(value: String?, dark: Boolean): Int = when (accent(value)) {
        "blue" -> if (dark) 0xFF16B8FF.toInt() else 0xFF006FA8.toInt()
        "purple" -> if (dark) 0xFFD0BCFF.toInt() else 0xFF6545B0.toInt()
        "orange" -> if (dark) 0xFFFFB84D.toInt() else 0xFF965000.toInt()
        else -> if (dark) 0xFF53DCC8.toInt() else 0xFF006B60.toInt()
    }
}
