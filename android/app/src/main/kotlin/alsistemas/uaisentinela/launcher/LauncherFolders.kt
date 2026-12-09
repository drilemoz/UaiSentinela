package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal class LauncherFolders(context: Context) {
    private val favorites = LauncherFavorites(context)
    private val prefs = context.getSharedPreferences("launcher_home", Context.MODE_PRIVATE)

    fun all(): List<LauncherFolder> = runCatching {
        val raw = JSONArray(prefs.getString("folders", "[]") ?: "[]")
        val result = mutableListOf<LauncherFolder>()
        for (i in 0 until raw.length()) {
            if (result.size >= LauncherFolderPolicy.MAX_FOLDERS) break
            val item = raw.optJSONObject(i) ?: continue
            val id = item.optString("id")
            val name = LauncherFolderPolicy.validName(item.optString("name")) ?: continue
            if (id.isBlank() || result.any { it.id == id || it.name.equals(name, true) }) continue
            val members = item.optJSONArray("members") ?: JSONArray()
            val keys = (0 until members.length()).mapNotNull {
                ComponentName.unflattenFromString(members.optString(it))?.flattenToString()
            }.distinct().take(LauncherFolderPolicy.MAX_MEMBERS)
            result.add(LauncherFolder(id, name, keys))
        }
        result.toList()
    }.getOrDefault(emptyList())

    private fun encode(next: List<LauncherFolder>): String {
        val raw = JSONArray()
        next.forEach { folder ->
            val members = JSONArray()
            folder.members.forEach { members.put(it) }
            raw.put(JSONObject().put("id", folder.id).put("name", folder.name).put("members", members))
        }
        return raw.toString()
    }

    private fun save(next: List<LauncherFolder>?): Boolean {
        if (next == null) return false
        prefs.edit().putString("folders", encode(next)).apply()
        return true
    }

    fun create(name: String, member: ComponentName? = null) = save(LauncherFolderPolicy.create(all(), UUID.randomUUID().toString(), name, member?.flattenToString()))
    fun rename(id: String, name: String) = save(LauncherFolderPolicy.rename(all(), id, name))
    fun add(id: String, member: ComponentName) = save(LauncherFolderPolicy.add(all(), id, member.flattenToString()))
    fun remove(id: String, member: String) = save(LauncherFolderPolicy.remove(all(), id, member))
    fun marker(id: String): ComponentName = ComponentName(LauncherWorkspaceFolderPolicy.PACKAGE, LauncherWorkspaceFolderPolicy.token(id).substringAfter('/'))

    fun placedIds(): Set<String> {
        val placed = (0 until favorites.pageCount()).flatMap { favorites.components(it) }.toSet()
        return all().filter { marker(it.id) in placed }.map { it.id }.toSet()
    }

    /** One preference transaction publishes the members and the corresponding slot together. */
    fun createOnWorkspace(page: Int, source: ComponentName, target: ComponentName, position: Int): Boolean {
        if (page != favorites.page() || source.packageName == LauncherWorkspaceFolderPolicy.PACKAGE ||
            target.packageName == LauncherWorkspaceFolderPolicy.PACKAGE) return false
        val current = all()
        val id = UUID.randomUUID().toString().replace("-", "")
        val plan = LauncherWorkspaceFolderPolicy.create(favorites.slots(page), source, target, position, marker(id)) ?: return false
        val created = LauncherFolderPolicy.create(current, id, LauncherWorkspaceFolderPolicy.nextName(current)) ?: return false
        val next = created.map { if (it.id == id) it.copy(members = plan.members.map(ComponentName::flattenToString)) else it }
        val edit = prefs.edit().putString("folders", encode(next))
        favorites.writeSlots(edit, page, plan.slots)
        edit.apply()
        return favorites.slots(page) == plan.slots && all() == next
    }

    fun addFromWorkspace(page: Int, source: ComponentName, id: String, position: Int): Boolean {
        if (page != favorites.page() || source.packageName == LauncherWorkspaceFolderPolicy.PACKAGE) return false
        val plan = LauncherWorkspaceFolderPolicy.add(favorites.slots(page), source, marker(id), position) ?: return false
        val next = LauncherFolderPolicy.add(all(), id, source.flattenToString()) ?: return false
        val edit = prefs.edit().putString("folders", encode(next))
        favorites.writeSlots(edit, page, plan)
        edit.apply()
        return favorites.slots(page) == plan && all() == next
    }

    fun delete(id: String): Boolean {
        val edit = prefs.edit().putString("folders", encode(LauncherFolderPolicy.delete(all(), id)))
        for (page in 0 until favorites.pageCount()) {
            val slots = favorites.slots(page)
            if (marker(id) in slots) favorites.writeSlots(edit, page, slots.map { if (it == marker(id)) null else it })
        }
        edit.apply()
        return all().none { it.id == id }
    }
    fun reorder(id: String, expected: List<String>, member: String, position: Int) =
        save(LauncherFolderPolicy.reorder(all(), id, expected, member, position))
    fun move(id: String, offset: Int) = save(LauncherFolderPolicy.move(all(), id, offset))
}
