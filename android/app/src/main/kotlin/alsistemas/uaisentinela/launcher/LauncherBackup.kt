package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

/** Explicit, portable backup of local launcher preferences. External widget IDs are device-bound. */
internal class LauncherBackup(private val activity: Activity, private val restored: () -> Unit) {
    companion object { private const val EXPORT = 43101; private const val IMPORT = 43102 }
    private val worker = Executors.newSingleThreadExecutor()
    private var busy = false
    private var closed = false
    private val store = LauncherBackupStore(activity)
    private fun notify(message: String) = Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
    fun close() { closed = true; worker.shutdownNow() }
    fun show() {
        if (busy) return
        AlertDialog.Builder(activity).setTitle("Backup e restauração")
            .setMessage("Salve a organização, nomes e preferências do launcher em um arquivo JSON. O arquivo contém nomes de componentes dos apps, mas não contém senhas, chaves ou dados do Sentinela. Widgets externos e papel de parede não são copiados.")
            .setPositiveButton("Exportar") { _, _ -> pick(true) }
            .setNeutralButton("Importar") { _, _ -> pick(false) }
            .setNegativeButton("Fechar", null).show()
    }
    private fun pick(export: Boolean) {
        val intent = Intent(if (export) Intent.ACTION_CREATE_DOCUMENT else Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = if (export) "application/json" else "*/*"
            if (export) putExtra(Intent.EXTRA_TITLE, "UaiSentinela-launcher.json")
        }
        runCatching { activity.startActivityForResult(intent, if (export) EXPORT else IMPORT) }.onFailure { notify("Seletor de documentos indisponível") }
    }
    private fun read(uri: Uri): JSONObject {
        val bytes = activity.contentResolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream(); val buf = ByteArray(8192)
            while (true) {
                val n = input.read(buf); if (n < 0) break
                require(out.size() + n <= LauncherBackupPolicy.MAX_BYTES)
                out.write(buf, 0, n)
            }
            out.toByteArray()
        } ?: error("Arquivo indisponível")
        return store.decode(bytes.toString(Charsets.UTF_8))
    }
    private fun restore(sections: JSONObject) {
        try { store.restoreSections(sections); notify("Organização restaurada") }
        catch (error: Exception) { notify(error.message ?: "Falha ao restaurar HOME") }
        restored()
    }
    fun onResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != EXPORT && requestCode != IMPORT) return false
        val uri = data?.data
        if (resultCode != Activity.RESULT_OK || uri == null || closed || busy) return true
        if (requestCode == EXPORT) {
            val bytes = runCatching { store.export().toByteArray(Charsets.UTF_8).also { require(it.size <= LauncherBackupPolicy.MAX_BYTES) } }.getOrNull()
            if (bytes == null) { notify("Configuração não pôde ser exportada"); return true }
            busy = true
            worker.execute {
                val ok = runCatching { activity.contentResolver.openOutputStream(uri,"wt")?.use { it.write(bytes) } ?: error("Arquivo indisponível") }.isSuccess
                activity.runOnUiThread { if (!closed && !activity.isFinishing) { busy = false; notify(if (ok) "Backup exportado" else "Falha ao exportar") } }
            }
        } else {
            busy = true
            worker.execute {
                val sections = runCatching { read(uri) }.getOrNull()
                activity.runOnUiThread {
                    if (!closed && !activity.isFinishing) {
                        busy = false
                        if (sections == null) notify("Backup inválido ou incompatível; nada foi alterado")
                        else AlertDialog.Builder(activity).setTitle("Restaurar organização?")
                            .setMessage("As preferências atuais do launcher serão substituídas. Apps instalados, dados do Sentinela e widgets externos serão preservados.")
                            .setPositiveButton("Restaurar") { _, _ -> restore(sections) }.setNegativeButton("Cancelar", null).show()
                    }
                }
            }
        }
        return true
    }
}

/** Shared storage engine; both backup formats use exactly the same allowlist and parser. */
internal class LauncherBackupStore(private val context: Context) {
    companion object {
        // Activities share a process; force one HOME rebuild after an explicit restore.
        var revision: Long = 0L
            private set
    }
    private fun prefs(section: String) = context.getSharedPreferences(section, Context.MODE_PRIVATE)
    fun decode(raw: String): JSONObject {
        require(raw.toByteArray(Charsets.UTF_8).size <= LauncherBackupPolicy.MAX_BYTES)
        return validate(JSONObject(raw))
    }
    fun export(): String = snapshot().let { root ->
        validate(root)
        root.toString().also { require(it.toByteArray(Charsets.UTF_8).size <= LauncherBackupPolicy.MAX_BYTES) }
    }
    // Called on the main thread by both Activities, so ordinary HOME edits cannot interleave.
    fun restore(raw: String) = restoreSections(decode(raw))
    fun restoreSections(sections: JSONObject) {
        val before = snapshot().getJSONObject("sections")
        try {
            LauncherBackupPolicy.sections.forEach { require(replace(it, sections.getJSONObject(it))) }
            if (sections.getJSONObject("launcher_appearance").has("dockBackground")) {
                require(prefs("launcher_appearance").edit().putBoolean("dock_transparency_v434", true).commit())
            }
        } catch (error: Exception) {
            val rollback = LauncherBackupPolicy.sections.map { runCatching { replace(it, before.getJSONObject(it)) }.getOrDefault(false) }.all { it }
            throw IllegalStateException(if (rollback) "Falha ao restaurar HOME; preferências anteriores recuperadas" else "Falha ao restaurar HOME e recuperar preferências; confira a organização", error)
        } finally { revision++ }
    }
    fun snapshot(): JSONObject = JSONObject().apply {
        put("schema", LauncherBackupPolicy.SCHEMA)
        put("format", "uaisentinela-launcher")
        val sections = JSONObject()
        LauncherBackupPolicy.sections.forEach { section ->
            val values = JSONObject()
            prefs(section).all.forEach { (key, value) ->
                if (value != null && LauncherBackupPolicy.allowed(section, key)) values.put(key, value)
            }
            sections.put(section, values)
        }
        put("sections", sections)
    }
    private fun components(raw: JSONArray, max: Int, nullable: Boolean = false): List<String> {
        require(raw.length() <= max)
        val seen = mutableListOf<String>()
        for (i in 0 until raw.length()) {
            if (nullable && raw.isNull(i)) continue
            val item = raw.get(i)
            require(item is String && LauncherBackupPolicy.component(item) && item !in seen)
            seen.add(item)
        }
        return seen
    }
    fun validate(root: JSONObject): JSONObject {
        require(root.get("schema") == LauncherBackupPolicy.SCHEMA && root.getString("format") == "uaisentinela-launcher")
        val sections = root.getJSONObject("sections")
        require(sections.keys().asSequence().toSet() == LauncherBackupPolicy.sections.toSet())
        for (section in LauncherBackupPolicy.sections) {
            val data = sections.getJSONObject(section)
            require(data.length() <= 1024)
            data.keys().forEach { key ->
                val value = data.get(key)
                require(LauncherBackupPolicy.validScalar(section, key, value))
                if (section == "launcher_home" && value is String) when {
                    key == "folders" -> {
                        val folders = JSONArray(value)
                        require(folders.length() <= LauncherFolderPolicy.MAX_FOLDERS)
                        val ids = mutableSetOf<String>(); val names = mutableSetOf<String>()
                        for (i in 0 until folders.length()) {
                            val f = folders.getJSONObject(i)
                            val id = f.get("id"); val name = f.get("name")
                            require(id is String && id.length in 1..128 && ids.add(id))
                            require(name is String && LauncherFolderPolicy.validName(name) == name && names.add(name.lowercase(java.util.Locale.ROOT)))
                            components(f.getJSONArray("members"), LauncherFolderPolicy.MAX_MEMBERS)
                        }
                    }
                    key == "dock" -> components(JSONArray(value), LauncherDock.MAX_DOCK)
                    else -> components(JSONArray(value), LauncherFavorites.MAX_FAVORITES, key.endsWith("_cells_v1"))
                }
                if (section == "launcher_widgets") {
                    if (key == "widget") require(HomeWidget.values().any { it.id == value })
                    if (key == "shortcuts") require(LauncherWidgetPolicy.encode(LauncherWidgetPolicy.decode(null, value as String)) == value)
                }
            }
        }
        val home = sections.getJSONObject("launcher_home")
        val count = home.optInt("page_count", 1)
        require(home.optInt("selected_page", 0) in 0 until count)
        for (i in 0 until LauncherPagePolicy.MAX_PAGES) {
            val key = LauncherPagePolicy.key(i)
            val cells = "${key}_cells_v1"
            if (i >= count) require(!home.has(key) && !home.has(cells))
            if (home.has(cells)) {
                require(home.has(key))
                require(components(JSONArray(home.getString(cells)), LauncherFavorites.MAX_FAVORITES, true) == components(JSONArray(home.getString(key)), LauncherFavorites.MAX_FAVORITES))
            }
        }
        return sections
    }
    private fun replace(section: String, data: JSONObject): Boolean {
        val pref = prefs(section)
        val edit = pref.edit()
        pref.all.keys.filter { LauncherBackupPolicy.allowed(section, it) }.forEach { edit.remove(it) }
        data.keys().forEach { key -> when (val value = data.get(key)) {
            is String -> edit.putString(key,value)
            is Boolean -> edit.putBoolean(key,value)
            is Int -> edit.putInt(key,value)
            else -> error("Tipo não suportado")
        } }
        return edit.commit()
    }
}
