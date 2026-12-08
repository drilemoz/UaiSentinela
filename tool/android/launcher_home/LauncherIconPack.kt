package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.TypedValue
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

/** Read static resources only; never instantiate another application's code. */
internal class LauncherIconPack(context: Context, private val packageName: String) {
    private val ownPackage = context.packageName
    private val resources: Resources? = if (packageName.isEmpty()) null else runCatching {
        context.packageManager.getResourcesForApplication(packageName)
    }.getOrNull()
    private val mapping = HashMap<String, String>()
    private var loaded = false
    private var packageMapping = emptyMap<String, String>()
    private fun load() {
        loaded = true
        val res = resources ?: return
        fun parse(parser: XmlPullParser) {
            var events = 0
            while (parser.eventType != XmlPullParser.END_DOCUMENT && events++ < 200000 && mapping.size < 30000) {
                if (parser.eventType == XmlPullParser.START_TAG && parser.name == "item") {
                    val key = parser.getAttributeValue(null, "component").orEmpty().removePrefix("ComponentInfo{").removeSuffix("}")
                    val drawable = parser.getAttributeValue(null, "drawable").orEmpty()
                    val component = ComponentName.unflattenFromString(key)
                    if (component != null && drawable.length in 1..128 && drawable.all { it.isLetterOrDigit() || it == '_' }) {
                        mapping[component.flattenToString()] = drawable
                    }
                }
                parser.next()
            }
        }
        runCatching {
            val id = res.getIdentifier("appfilter", "xml", packageName)
            if (id != 0) res.getXml(id).use { parse(it) }
        }
        if (mapping.isEmpty()) runCatching {
            res.assets.open("appfilter.xml").use { input ->
                val parser = XmlPullParserFactory.newInstance().newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
                parser.setInput(input, "UTF-8")
                parse(parser)
            }
        }
        packageMapping = LauncherCatalogRestorePolicy.packageFallback(mapping)
    }
    private fun resourceId(name: String): Int {
        val res = resources ?: return 0
        return res.getIdentifier(name, "drawable", packageName).takeIf { it != 0 }
            ?: res.getIdentifier(name, "mipmap", packageName)
    }
    /** Exact mapping wins; no ambiguous per-package substitution. */
    private fun match(component: ComponentName): String? {
        if (!loaded) load()
        mapping[component.flattenToString()]?.let { return it }
        // Synthetic module tiles must never inherit the main app's icon by package.
        if (LauncherModuleTiles.resolve(ownPackage, component) != null) return null
        return packageMapping[component.packageName]
    }
    fun counts(components: List<ComponentName>): Triple<Int, Int, Int> {
        if (!loaded) load()
        var exact = 0; var fallback = 0
        components.forEach { component ->
            val name = match(component)
            if (name != null && resourceId(name) != 0) {
                if (mapping.containsKey(component.flattenToString())) exact++ else fallback++
            }
        }
        return Triple(exact, fallback, components.size - exact - fallback)
    }
    fun drawable(component: ComponentName, pixels: Int): Drawable? = runCatching {
        if (!loaded) load()
        val res = resources ?: return null
        val name = match(component) ?: return null
        val id = resourceId(name)
        if (id == 0) null else rawBitmap(res, id, pixels) ?: res.getDrawable(id, null)
    }.getOrNull()
    /** Read the selected PNG/WebP/JPEG resource at its encoded resolution. XML,
     * adaptive and nine-patch resources retain Android's normal drawable semantics. */
    private fun rawBitmap(res: Resources, id: Int, pixels: Int): Drawable? = runCatching {
        val value = TypedValue()
        res.getValue(id, value, true)
        val path = value.string?.toString()?.lowercase(java.util.Locale.ROOT).orEmpty()
        if (path.endsWith(".9.png") || !(path.endsWith(".png") || path.endsWith(".webp") || path.endsWith(".jpg") || path.endsWith(".jpeg"))) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true; inScaled = false }
        res.openRawResource(id).use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inSampleSize = LauncherIconRasterPolicy.sampleSize(bounds.outWidth, bounds.outHeight, pixels)
        }
        val bitmap = res.openRawResource(id).use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        bitmap.density = Bitmap.DENSITY_NONE
        BitmapDrawable(res, bitmap).apply { setFilterBitmap(true) }
    }.getOrNull()
    companion object {
        private val actions = listOf("org.adw.launcher.THEMES", "com.novalauncher.THEME", "com.teslacoilsw.launcher.THEME", "com.anddoes.launcher.THEME")
        fun installed(context: Context): List<Pair<String, String>> {
            val pm = context.packageManager
            return actions.flatMap { action ->
                runCatching { pm.queryIntentActivities(Intent(action), 0) }.getOrDefault(emptyList())
            }.mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (!LauncherGridPolicy.validPack(pkg)) return@mapNotNull null
                pkg to runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
            }.distinctBy { it.first }.sortedBy { it.second.lowercase(java.util.Locale.ROOT) }
        }
    }
}
