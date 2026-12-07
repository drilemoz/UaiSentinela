package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import org.json.JSONArray

/** Lista ordenada de componentes, privada ao launcher; não depende de Flutter. */
internal class LauncherFavorites(context: Context) {
    private val prefs = context.getSharedPreferences("launcher_home", Context.MODE_PRIVATE)

    fun components(): List<ComponentName> = runCatching {
        val raw = JSONArray(prefs.getString("favorites", "[]") ?: "[]")
        (0 until raw.length()).mapNotNull { ComponentName.unflattenFromString(raw.optString(it)) }
            .distinct().take(MAX_FAVORITES)
    }.getOrDefault(emptyList())

    fun contains(component: ComponentName) = component in components()

    /** Remoção sempre disponível; novos itens entram no final, até o limite. */
    fun toggle(component: ComponentName): Boolean {
        val values = components().toMutableList()
        if (!values.remove(component)) {
            if (values.size >= MAX_FAVORITES) return false
            values.add(component)
        }
        val raw = JSONArray()
        values.forEach { raw.put(it.flattenToString()) }
        prefs.edit().putString("favorites", raw.toString()).apply()
        return true
    }

    fun move(component: ComponentName, offset: Int): Boolean {
        val values = components().toMutableList()
        val index = values.indexOf(component)
        val target = index + offset
        if (index < 0 || target !in values.indices) return false
        values.add(target, values.removeAt(index))
        val raw = JSONArray()
        values.forEach { raw.put(it.flattenToString()) }
        prefs.edit().putString("favorites", raw.toString()).apply()
        return true
    }

    fun place(component: ComponentName, anchor: ComponentName?): Boolean {
        val next = LauncherOrder.place(components(), component, anchor, MAX_FAVORITES) ?: return false
        val raw = JSONArray()
        next.forEach { raw.put(it.flattenToString()) }
        prefs.edit().putString("favorites", raw.toString()).apply()
        return true
    }

    companion object { const val MAX_FAVORITES = 24 }
}
