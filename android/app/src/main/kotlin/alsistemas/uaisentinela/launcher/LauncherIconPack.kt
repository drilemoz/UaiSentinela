package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.drawable.Drawable
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

/** Read static resources only; never instantiate another application's code. */
internal class LauncherIconPack(context: Context, private val packageName: String) {
    private val resources: Resources? = if (packageName.isEmpty()) null else runCatching {
        context.packageManager.getResourcesForApplication(packageName)
    }.getOrNull()
    private val mapping = HashMap<String, String>()
    private var loaded = false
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
            else res.assets.open("appfilter.xml").use { input ->
                val parser = XmlPullParserFactory.newInstance().newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
                parser.setInput(input, "UTF-8")
                parse(parser)
            }
        }
    }
    fun drawable(component: ComponentName): Drawable? = runCatching {
        if (!loaded) load()
        val res = resources ?: return null
        val name = mapping[component.flattenToString()] ?: return null
        val id = res.getIdentifier(name, "drawable", packageName).takeIf { it != 0 }
            ?: res.getIdentifier(name, "mipmap", packageName)
        if (id == 0) null else res.getDrawable(id, null)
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
