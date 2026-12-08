package alsistemas.uaisentinela.launcher

/** Validated, portable descriptors. Image bytes are private local files, never embedded in JSON backups. */
internal object LauncherIconOverridePolicy {
    const val IMAGE_SIZE = 512
    const val MAX_IMAGE_BYTES = 1_200_000
    const val MAX_SOURCE_DIMENSION = 16384
    const val MAX_SOURCE_PIXELS = 64_000_000L
    const val REQUEST_IMAGE = 7462
    private val digest = Regex("[a-f0-9]{64}")
    // A module without customization stays synchronous; a pack mapping may override it.
    fun useLocalModuleIcon(individual: Boolean, choice: String?, pack: String): Boolean =
        !individual || choice == "original" || (choice == null && pack.isEmpty())
    fun key(component: String) = "icon:$component"
    private fun component(value: String): Boolean {
        if (!LauncherBackupPolicy.component(value)) return false
        val parts = value.split('/')
        fun identifier(part: String) = part.isNotEmpty() && (part.first().isLetter() || part.first() in "_$") && part.all { it.isLetterOrDigit() || it in "_$" }
        return parts[0].split('.').all(::identifier) && parts[1].removePrefix(".").split('.').all(::identifier)
    }
    fun validKey(key: String): Boolean = key.startsWith("icon:") && component(key.removePrefix("icon:"))
    fun valid(value: String): Boolean {
        val parts = value.split(':')
        return when {
            value == "original" -> true
            parts.size == 2 && parts[0] == "app" -> component(parts[1])
            parts.size == 3 && parts[0] == "pack" -> parts[1].isNotEmpty() && LauncherGridPolicy.validPack(parts[1]) && component(parts[2])
            parts.size == 2 && parts[0] == "image" -> digest.matches(parts[1])
            else -> false
        }
    }
    fun sourceSize(width: Int, height: Int): Pair<Int, Int>? {
        if (width !in 1..MAX_SOURCE_DIMENSION || height !in 1..MAX_SOURCE_DIMENSION || width.toLong()*height > MAX_SOURCE_PIXELS) return null
        val largest = maxOf(width,height)
        if (largest <= IMAGE_SIZE) return width to height
        return maxOf(1, (width.toLong()*IMAGE_SIZE/largest).toInt()) to maxOf(1, (height.toLong()*IMAGE_SIZE/largest).toInt())
    }
}
