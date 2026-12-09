package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.AppDiagnostics
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/** Lista ordenada de componentes, privada ao launcher; não depende de Flutter. */
internal class LauncherFavorites(context: Context) {
    private val prefs = context.getSharedPreferences("launcher_home", Context.MODE_PRIVATE)

    private fun cellsKey(index: Int) = "${LauncherPagePolicy.key(index)}_cells_v1"

    fun slots(index: Int = page()): List<ComponentName?> {
        val stored = runCatching {
            val raw = JSONArray(prefs.getString(cellsKey(index), "[]") ?: "[]")
            (0 until minOf(raw.length(), MAX_FAVORITES)).map {
                if (raw.isNull(it)) null else ComponentName.unflattenFromString(raw.optString(it))
            }
        }.getOrDefault(emptyList())
        return LauncherCellPolicy.restore(components(index), stored, MAX_FAVORITES)
    }

    internal fun writeSlots(edit: SharedPreferences.Editor, index: Int, next: List<ComponentName?>) {
        val raw = JSONArray().apply { next.forEach { put(it?.flattenToString() ?: org.json.JSONObject.NULL) } }
        edit.putString(cellsKey(index), raw.toString())
            .putString(LauncherPagePolicy.key(index), encode(next.filterNotNull()))
    }

    private fun saveSlots(next: List<ComponentName?>) {
        val edit = prefs.edit()
        writeSlots(edit, page(), next)
        edit.apply()
    }

    fun sentinelaMigrationDone() = runCatching {
        prefs.getBoolean(LauncherDrawerFolderPolicy.HOME_MIGRATION, false)
    }.getOrDefault(false)

    fun installSentinelaFolder(marker: ComponentName, blocked: (Int) -> Set<Int>,
                              preferred: LauncherDrawerFolderPolicy.Placement?, columns: Int): Boolean {
        if (sentinelaMigrationDone()) return false
        // Do not let fallback decoding replace a damaged or inconsistent page.
        val readable = (0 until pageCount()).all { index -> runCatching {
            val members = JSONArray(prefs.getString(LauncherPagePolicy.key(index), "[]") ?: "[]")
            val cells = JSONArray(prefs.getString(cellsKey(index), "[]") ?: "[]")
            val keys = (0 until members.length()).map { ComponentName.unflattenFromString(members.getString(it)) }
            val placed = (0 until cells.length()).filterNot { cells.isNull(it) }
                .map { ComponentName.unflattenFromString(cells.getString(it)) }
            keys.size <= MAX_FAVORITES && cells.length() <= MAX_FAVORITES &&
                keys.none { it == null } && keys.distinct().size == keys.size &&
                placed.none { it == null || it !in keys } && placed.distinct().size == placed.size
        }.getOrDefault(false) }
        if (!readable) return false
        val pages = (0 until pageCount()).map { slots(it) }
        if (pages.any { marker in it }) {
            prefs.edit().putBoolean(LauncherDrawerFolderPolicy.HOME_MIGRATION, true).apply()
            return false
        }
        val candidates = if (pages.size < LauncherPagePolicy.MAX_PAGES &&
            !prefs.contains(LauncherPagePolicy.key(pages.size)) && !prefs.contains(cellsKey(pages.size)))
            pages + listOf(List<ComponentName?>(MAX_FAVORITES) { null }) else pages
        val target = LauncherDrawerFolderPolicy.placement(candidates, blocked, preferred, columns) ?: return false
        val next = candidates[target.page].toMutableList().apply { set(target.slot, marker) }
        val edit = prefs.edit().putBoolean(LauncherDrawerFolderPolicy.HOME_MIGRATION, true)
        if (target.page == pages.size) edit.putInt("page_count", pages.size + 1)
        writeSlots(edit, target.page, next)
        // The marker and the one-time flag must become visible in one transaction.
        return edit.commit()
    }

    fun placeAt(component: ComponentName, position: Int): Boolean {
        val next = LauncherCellPolicy.drop(slots(), component, position) ?: return false
        saveSlots(next)
        return slots() == next
    }

    private fun readInt(key: String, fallback: Int): Int = try { prefs.getInt(key, fallback) }
        catch (error: ClassCastException) { AppDiagnostics.launcherFailure("pagePreference", error); fallback }
    fun pageCount() = LauncherPagePolicy.count(readInt("page_count", 1))
    fun page() = LauncherPagePolicy.selected(readInt("selected_page", 0), pageCount())
    fun selectPage(index: Int): Boolean {
        if (index !in 0 until pageCount() || index == page()) return false
        prefs.edit().putInt("selected_page", index).apply()
        return true
    }
    fun addPage(): Boolean {
        val count = pageCount()
        if (count >= LauncherPagePolicy.MAX_PAGES) return false
        // New page never overwrites the legacy page or resurrects deleted shortcuts.
        prefs.edit().remove(LauncherPagePolicy.key(count)).remove(cellsKey(count)).putInt("page_count", count + 1)
            .putInt("selected_page", count).apply()
        return true
    }
    fun removeLastPage(): Boolean {
        val count = pageCount()
        if (count <= 1) return false
        val key = LauncherPagePolicy.key(count - 1)
        val empty = isPageEmpty(count - 1)
        if (!LauncherPagePolicy.canRemoveLast(count, empty)) return false
        prefs.edit().remove(key).remove(cellsKey(count - 1)).putInt("page_count", count - 1)
            .putInt("selected_page", LauncherPagePolicy.selected(page(), count - 1)).apply()
        return true
    }
    fun loopPages(): Boolean = runCatching { prefs.getBoolean("loop_pages", false) }.getOrDefault(false)
    fun setLoopPages(enabled: Boolean) { prefs.edit().putBoolean("loop_pages", enabled).apply() }

    /** Reject malformed data as well as non-empty pages; never silently delete shortcuts. */
    fun isPageEmpty(index: Int): Boolean = runCatching {
        val members = JSONArray(prefs.getString(LauncherPagePolicy.key(index), "[]") ?: "[]")
        val cells = JSONArray(prefs.getString(cellsKey(index), "[]") ?: "[]")
        members.length() == 0 && (0 until cells.length()).all { cells.isNull(it) }
    }.getOrDefault(false)

    fun removePage(index: Int): Boolean {
        val count = pageCount()
        if (!LauncherPagePolicy.canRemove(index, count, isPageEmpty(index))) return false
        val order = LauncherPagePolicy.removeOrder(count, index) ?: return false
        return applyPageOrder(order)
    }

    fun movePage(from: Int, to: Int): Boolean {
        val order = LauncherPagePolicy.moveOrder(pageCount(), from, to) ?: return false
        return applyPageOrder(order)
    }

    /** Snapshot both preference keys before touching any index, including holes and legacy lists. */
    private fun applyPageOrder(order: List<Int>): Boolean {
        val oldCount = pageCount()
        val selected = page()
        val snapshot = runCatching {
            order.map { index -> prefs.getString(LauncherPagePolicy.key(index), null) to prefs.getString(cellsKey(index), null) }
        }.getOrNull() ?: return false
        val edit = prefs.edit()
        for (index in 1 until oldCount) edit.remove(LauncherPagePolicy.key(index)).remove(cellsKey(index))
        for (index in 1 until order.size) {
            val (members, cells) = snapshot[index]
            if (members != null) edit.putString(LauncherPagePolicy.key(index), members)
            if (cells != null) edit.putString(cellsKey(index), cells)
        }
        edit.putInt("page_count", order.size)
            .putInt("selected_page", LauncherPagePolicy.remapSelection(order, selected)).apply()
        return true
    }

    fun transfer(component: ComponentName, target: Int, move: Boolean): Boolean {
        val source = page()
        if (target !in 0 until pageCount() || target == source) return false
        val next = LauncherPagePolicy.transfer(components(source), components(target), component, MAX_FAVORITES, move) ?: return false
        val edit = prefs.edit()
        writeSlots(edit, target, LauncherCellPolicy.restore(next.second, slots(target), MAX_FAVORITES))
        if (move) writeSlots(edit, source, LauncherCellPolicy.restore(next.first, slots(source), MAX_FAVORITES))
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

    /** Idempotent removal; never re-add a shortcut when a menu action is repeated. */
    fun remove(component: ComponentName): Boolean {
        val values = components().filterNot { it == component }
        saveSlots(LauncherCellPolicy.restore(values, slots(), MAX_FAVORITES))
        return !contains(component)
    }

    /** Remoção deixa a célula livre; novos itens ocupam a primeira vaga. */
    fun toggle(component: ComponentName): Boolean {
        val values = components().toMutableList()
        if (!values.remove(component)) {
            if (values.size >= MAX_FAVORITES) return false
            values.add(component)
        }
        saveSlots(LauncherCellPolicy.restore(values, slots(), MAX_FAVORITES))
        return true
    }

    fun move(component: ComponentName, offset: Int): Boolean {
        val values = components().toMutableList()
        val index = values.indexOf(component)
        val target = index + offset
        if (index < 0 || target !in values.indices) return false
        values.add(target, values.removeAt(index))
        saveSlots(LauncherCellPolicy.reorder(slots(), values, MAX_FAVORITES))
        return true
    }

    fun place(component: ComponentName, anchor: ComponentName?): Boolean {
        val next = LauncherOrder.place(components(), component, anchor, MAX_FAVORITES) ?: return false
        val updated = if (anchor == null && component !in components()) LauncherCellPolicy.restore(next, slots(), MAX_FAVORITES)
            else LauncherCellPolicy.reorder(slots(), next, MAX_FAVORITES)
        saveSlots(updated)
        return slots() == updated
    }

    companion object { const val MAX_FAVORITES = 24 }
}
