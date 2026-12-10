package alsistemas.uaisentinela.meucelular

import android.content.Context
import org.json.JSONObject
import org.json.JSONArray
import java.io.File
import java.util.UUID

/** Private, bounded, append-only records. No location, identifiers or network. */
internal object BatteryArchive {
    private const val MAX_LOG_BYTES = 128 * 1024L
    private const val MAX_TESTS = 40
    private val fields = listOf("updatedMs", "elapsedMs", "levelPercent", "currentMa", "currentSource",
        "temperatureC", "voltageMv", "batteryNetPowerW", "statusCode", "pluggedCode", "powerSource")
    private fun directory(context: Context) = File(context.filesDir, "my_phone_energy").apply { mkdirs() }
    private fun sampleJson(sample: Map<String, Any?>): JSONObject = JSONObject().apply {
        for (field in fields) put(field, sample[field] ?: JSONObject.NULL)
    }
    private fun append(file: File, record: JSONObject) { file.appendText(record.toString() + "\n", Charsets.UTF_8) }
    @Synchronized fun record(context: Context, sample: Map<String, Any?>, testId: String?) {
        val dir = directory(context)
        val log = File(dir, "battery.jsonl")
        if (log.length() >= MAX_LOG_BYTES) {
            val previous = File(dir, "battery.previous.jsonl")
            if (previous.exists() && !previous.delete()) error("Não foi possível rotacionar histórico")
            if (!log.renameTo(previous)) error("Não foi possível rotacionar histórico")
        }
        val row = sampleJson(sample)
        append(log, row)
        if (testId != null) append(testFile(context, testId), JSONObject().put("sample", row))
    }
    private fun testFile(context: Context, id: String): File {
        require(Regex("[0-9a-f-]{36}").matches(id))
        return File(directory(context), "test-$id.jsonl")
    }
    private fun tests(context: Context): List<File> = directory(context).listFiles().orEmpty()
        .filter { it.isFile && it.name.matches(Regex("test-[0-9a-f-]{36}\\.jsonl")) }
        .sortedByDescending { it.lastModified() }
    @Synchronized fun begin(context: Context, kind: String, minutes: Int, equipment: String? = null): String {
        require(kind in listOf("Solar", "Elétrico", "Descarga", "Livre", "Power Bank") && minutes in listOf(0,5,6,8,10,15,20,25,30,60,120))
        val id = UUID.randomUUID().toString()
        append(testFile(context, id), JSONObject().put("id", id).put("kind", kind).put("targetMinutes", minutes)
            .put("startedMs", System.currentTimeMillis()).apply { equipment?.trim()?.take(80)?.takeIf { it.isNotEmpty() }?.let { put("equipment", it) } })
        tests(context).drop(MAX_TESTS).forEach { it.delete() }
        return id
    }
    @Synchronized fun end(context: Context, id: String, reason: String) {
        append(testFile(context, id), JSONObject().put("reason", reason).put("endedMs", System.currentTimeMillis()))
    }
    private fun readRows(file: File): List<JSONObject> = if (!file.exists()) emptyList() else file.useLines { lines ->
        lines.mapNotNull { try { JSONObject(it) } catch (_: Exception) { null } }.toList()
    }
    @Synchronized fun log(context: Context): String {
        val dir = directory(context)
        val rows = readRows(File(dir, "battery.previous.jsonl")) + readRows(File(dir, "battery.jsonl"))
        return JSONArray(rows).toString()
    }
    @Synchronized fun list(context: Context): String = JSONArray(tests(context).mapNotNull { file ->
        val rows = readRows(file)
        rows.firstOrNull()?.apply { put("reason", rows.lastOrNull()?.optString("reason")?.takeIf { it.isNotBlank() } ?: "Sem encerramento registrado") }
    }).toString()
    @Synchronized fun details(context: Context, id: String): String = JSONArray(readRows(testFile(context, id))).toString()
    @Synchronized fun clearLog(context: Context) {
        val dir = directory(context)
        for (name in listOf("battery.jsonl", "battery.previous.jsonl")) {
            val file = File(dir, name)
            if (file.exists() && !file.delete()) error("Não foi possível apagar histórico")
        }
    }
}
