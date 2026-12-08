package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal class LauncherFolders(context: Context) {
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

    private fun save(next: List<LauncherFolder>?): Boolean {
        if (next == null) return false
        val raw = JSONArray()
        next.forEach { folder ->
            val members = JSONArray()
            folder.members.forEach { members.put(it) }
            raw.put(JSONObject().put("id", folder.id).put("name", folder.name).put("members", members))
        }
        prefs.edit().putString("folders", raw.toString()).apply()
        return true
    }

    fun create(name: String, member: ComponentName? = null) = save(LauncherFolderPolicy.create(all(), UUID.randomUUID().toString(), name, member?.flattenToString()))
    fun rename(id: String, name: String) = save(LauncherFolderPolicy.rename(all(), id, name))
    fun add(id: String, member: ComponentName) = save(LauncherFolderPolicy.add(all(), id, member.flattenToString()))
    fun remove(id: String, member: String) = save(LauncherFolderPolicy.remove(all(), id, member))
    fun delete(id: String) = save(LauncherFolderPolicy.delete(all(), id))
    fun reorder(id: String, expected: List<String>, member: String, position: Int) =
        save(LauncherFolderPolicy.reorder(all(), id, expected, member, position))
    fun move(id: String, offset: Int) = save(LauncherFolderPolicy.move(all(), id, offset))
}
