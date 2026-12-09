package alsistemas.uaisentinela.launcher

import alsistemas.uaisentinela.AppDiagnostics
import android.app.Activity
import android.util.AtomicFile
import org.json.JSONObject
import org.json.JSONArray
import java.io.FileNotFoundException
import java.io.File
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as Policy

/** Widget transaction persistence; no host IDs are allocated or deleted here. */
internal class LauncherExternalWidgetJournal(activity: Activity) {
    private val journal = AtomicFile(File(activity.noBackupFilesDir, "launcher-external-widget-v1.json"))
    var journalReadable = true
        private set

    private fun decode(json: JSONObject) = Policy.State(json.getInt("active"), json.getInt("pending"),
        Policy.Stage.valueOf(json.getString("stage")), json.getString("provider"), json.getInt("height"),
        json.optInt("page", Policy.ALL_PAGES), json.optInt("widthPercent", 100), json.optString("alignment", "center"), json.optJSONObject("cell")?.let {
            LauncherWidgetGridPolicy.Cell(it.getInt("slot"), it.getInt("columns"), it.getInt("wide"), it.getInt("tall"))
        })
    private fun encode(record: Policy.State) = JSONObject().put("active", record.active).put("pending", record.pending)
        .put("stage", record.stage.name).put("provider", record.provider).put("height", record.height)
        .put("page", record.page).put("widthPercent", record.widthPercent).put("alignment", record.alignment).apply {
            record.cell?.let { put("cell", JSONObject().put("slot", it.slot).put("columns", it.columns).put("wide", it.wide).put("tall", it.tall)) }
        }
    fun read(): Policy.Collection = try {
        val json = JSONObject(String(journal.readFully(), Charsets.UTF_8))
        val result = if (json.has("widgets")) {
            require(json.getInt("schema") in 2..4)
            val array = json.getJSONArray("widgets")
            require(array.length() <= Policy.MAX_WIDGETS)
            Policy.Collection(List(array.length()) { decode(array.getJSONObject(it)) }, decode(json.getJSONObject("transaction")))
        } else Policy.migrate(decode(json))
        require(result.valid()); result
    } catch (_: FileNotFoundException) {
        // Do not treat an existing but unreadable file as an empty journal.
        journalReadable = !journal.baseFile.exists() && !File(journal.baseFile.path + ".bak").exists() && !File(journal.baseFile.path + ".new").exists()
        Policy.Collection()
    } catch (error: Exception) {
        journalReadable = false
        AppDiagnostics.launcherFailure("widgetJournal", error)
        Policy.Collection()
    }

    fun save(next: Policy.Collection): Boolean = runCatching {
        require(journalReadable && next.valid())
        val entries = JSONArray().apply { next.widgets.forEach { put(encode(it)) } }
        val bytes = JSONObject().put("schema", 4).put("widgets", entries)
            .put("transaction", encode(next.transaction)).toString().toByteArray(Charsets.UTF_8)
        val stream = journal.startWrite()
        try { stream.write(bytes); journal.finishWrite(stream) }
        catch (error: Exception) { journal.failWrite(stream); throw error }
    }.isSuccess

}
