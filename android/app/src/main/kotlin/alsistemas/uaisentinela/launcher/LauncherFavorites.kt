package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import org.json.JSONArray

/** Lista ordenada de componentes, privada ao launcher; não depende de Flutter. */
internal class LauncherFavorites(context: Context) {
    private val prefs = context.getSharedPreferences("launcher_home", Context.MODE_PRIVATE)

    fun pageCount() = LauncherPagePolicy.count(prefs.getInt("page_count", 1))
    fun page() = LauncherPagePolicy.selected(prefs.getInt("selected_page", 0), pageCount())
    fun selectPage(index: Int): Boolean {
        if (index !in 0 until pageCount() || index == page()) return false
        prefs.edit().putInt("selected_page", index).apply()
        return true
    }
    fun addPage(): Boolean {
        val count = pageCount()
        if (count >= LauncherPagePolicy.MAX_PAGES) return false
        // New page never overwrites the legacy page or resurrects deleted shortcuts.
        prefs.edit().remove(LauncherPagePolicy.key(count)).putInt("page_count", count + 1)
            .putInt("selected_page", count).apply()
        return true
    }
    fun removeLastPage(): Boolean {
        val count = pageCount()
        if (count <= 1) return false
        val key = LauncherPagePolicy.key(count - 1)
        val empty = runCatching { JSONArray(prefs.getString(key, "[]") ?: "[]").length() == 0 }.getOrDefault(false)
        if (!LauncherPagePolicy.canRemoveLast(count, empty)) return false
        prefs.edit().remove(key).putInt("page_count", count - 1)
            .putInt("selected_page", LauncherPagePolicy.selected(page(), count - 1)).apply()
        return true
    }
    fun transfer(component: ComponentName, target: Int, move: Boolean): Boolean {
        val source = page()
        if (target !in 0 until pageCount() || target == source) return false
        val next = LauncherPagePolicy.transfer(components(source), components(target), component, MAX_FAVORITES, move) ?: return false
        val edit = prefs.edit().putString(LauncherPagePolicy.key(target), encode(next.second))
        if (move) edit.putString(LauncherPagePolicy.key(source), encode(next.first))
        edit.apply()
        return true
    }
    private fun encode(values: List<ComponentName>) = JSONArray().apply { values.forEach { put(it.flattenToString()) } }.toString()
    fun components(index: Int = page()): List<ComponentName> = runCatching {
        val raw = JSONArray(prefs.getString(LauncherPagePolicy.key(index), "[]") ?: "[]")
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
        prefs.edit().putString(LauncherPagePolicy.key(page()), raw.toString()).apply()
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
        prefs.edit().putString(LauncherPagePolicy.key(page()), raw.toString()).apply()
        return true
    }

    fun place(component: ComponentName, anchor: ComponentName?): Boolean {
        val next = LauncherOrder.place(components(), component, anchor, MAX_FAVORITES) ?: return false
        val raw = JSONArray()
        next.forEach { raw.put(it.flattenToString()) }
        prefs.edit().putString(LauncherPagePolicy.key(page()), raw.toString()).apply()
        return true
    }

    companion object { const val MAX_FAVORITES = 24 }
}
