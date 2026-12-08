package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.AtomicFile
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest

internal class LauncherIconOverrides(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("launcher_names", Context.MODE_PRIVATE)
    private val directory = File(app.filesDir, "launcher_icons")
    fun get(component: ComponentName): String? = runCatching {
        prefs.getString(LauncherIconOverridePolicy.key(component.flattenToString()), null)
    }.getOrNull()?.takeIf(LauncherIconOverridePolicy::valid)
    private fun hash(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 255) }
    private fun file(component: ComponentName, value: String): File? {
        if (!value.startsWith("image:") || !LauncherIconOverridePolicy.valid(value)) return null
        return File(directory, hash(component.flattenToString().toByteArray(Charsets.UTF_8)) + "-" + value.removePrefix("image:") + ".png")
    }
    fun set(component: ComponentName, value: String?): Boolean {
        val key = LauncherIconOverridePolicy.key(component.flattenToString())
        if (!LauncherIconOverridePolicy.validKey(key) || (value != null && !LauncherIconOverridePolicy.valid(value))) return false
        val old = get(component)
        val edit = prefs.edit()
        if (value == null) edit.remove(key) else edit.putString(key, value)
        edit.apply()
        if (old != null && old != value) file(component, old)?.let { runCatching { AtomicFile(it).delete() } }
        return true
    }
    /** Decode only the user-selected URI on a worker; bounded output, first frame for animated images. */
    fun decode(uri: Uri): ByteArray = ImageDecoder.decodeBitmap(ImageDecoder.createSource(app.contentResolver, uri)) { decoder, info, _ ->
        val size = LauncherIconOverridePolicy.sourceSize(info.size.width, info.size.height) ?: error("Dimensões de imagem não suportadas")
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        if (size.first != info.size.width || size.second != info.size.height) decoder.setTargetSize(size.first, size.second)
    }.let { bitmap ->
        try {
            ByteArrayOutputStream().use { output ->
                require(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                output.toByteArray().also { require(it.size in 1..LauncherIconOverridePolicy.MAX_IMAGE_BYTES) }
            }
        } finally { bitmap.recycle() }
    }
    /** Install only after the Activity has accepted the result. The previous image stays valid on write failure. */
    fun install(component: ComponentName, bytes: ByteArray): Boolean = runCatching {
        require(bytes.size in 1..LauncherIconOverridePolicy.MAX_IMAGE_BYTES)
        val value = "image:" + hash(bytes)
        val path = checkNotNull(file(component, value))
        require(directory.isDirectory || directory.mkdirs())
        val atomic = AtomicFile(path)
        val stream = atomic.startWrite()
        try { stream.write(bytes); atomic.finishWrite(stream) }
        catch (error: Exception) { atomic.failWrite(stream); throw error }
        set(component, value)
    }.getOrDefault(false)
    fun image(component: ComponentName, value: String): Drawable? = runCatching {
        val path = file(component, value) ?: return null
        if (path.length() !in 1L..LauncherIconOverridePolicy.MAX_IMAGE_BYTES.toLong()) return null
        val bytes = AtomicFile(path).readFully()
        if (bytes.size > LauncherIconOverridePolicy.MAX_IMAGE_BYTES || hash(bytes) != value.removePrefix("image:")) return null
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inScaled = false }) ?: return null
        bitmap.density = Bitmap.DENSITY_NONE
        BitmapDrawable(app.resources, bitmap).apply { setFilterBitmap(true) }
    }.getOrNull()
}
