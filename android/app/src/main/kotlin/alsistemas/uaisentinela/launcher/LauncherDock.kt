package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import org.json.JSONArray

/** Dock independente dos favoritos; não altera a lista já existente. */
internal class LauncherDock(context: Context) {
    private val prefs = context.getSharedPreferences("launcher_home", Context.MODE_PRIVATE)

    fun components(): List<ComponentName> = runCatching {
        val raw = JSONArray(prefs.getString("dock", "[]") ?: "[]")
        (0 until raw.length()).mapNotNull { ComponentName.unflattenFromString(raw.optString(it)) }
            .distinct().take(MAX_DOCK)
    }.getOrDefault(emptyList())

    private fun save(values: List<ComponentName>) {
        val raw = JSONArray()
        values.forEach { raw.put(it.flattenToString()) }
        prefs.edit().putString("dock", raw.toString()).apply()
    }

    /** Repeated removal never pins an app again. */
    fun remove(component: ComponentName): Boolean {
        save(components().filterNot { it == component })
        return component !in components()
    }

    fun toggle(component: ComponentName): Boolean {
        val values = components().toMutableList()
        if (!values.remove(component)) {
            if (values.size >= MAX_DOCK) return false
            values.add(component)
        }
        save(values)
        return true
    }

    fun move(component: ComponentName, offset: Int): Boolean {
        val values = components().toMutableList()
        val index = values.indexOf(component)
        val target = index + offset
        if (index < 0 || target !in values.indices) return false
        values.add(target, values.removeAt(index))
        save(values)
        return true
    }

    fun needsSeed(): Boolean = !prefs.contains("dock")

    fun seedIfUnconfigured(candidates: List<ComponentName>) {
        if (prefs.contains("dock")) return
        val defaults = LauncherNamePolicy.seed(components(), false, candidates, MAX_DOCK)
        if (defaults.isNotEmpty()) save(defaults)
    }

    fun clear() = save(emptyList())

    fun place(component: ComponentName, anchor: ComponentName?): Boolean {
        val next = LauncherOrder.place(components(), component, anchor, MAX_DOCK) ?: return false
        save(next)
        return components() == next
    }

    companion object { const val MAX_DOCK = 4 }
}
