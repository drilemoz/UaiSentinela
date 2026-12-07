package alsistemas.uaisentinela.launcher

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.AtomicFile
import java.io.File
import org.json.JSONObject

/** Opt-in technical reports, only while LauncherActivity is resumed. No service or location polling. */
internal class LauncherPeriodicSync(private val activity: Activity, private val origin: () -> String?, private val online: () -> Boolean) {
    data class Options(val deviceId: String, val origin: String, val minutes: Int, val mask: Int, val history: Boolean = false) {
        init { require(minutes in LauncherSyncPolicy.intervals && mask in 1..15 && (!history || mask and 5 != 0)) }
        fun selected(index: Int) = mask and (1 shl index) != 0
    }
    private val file = AtomicFile(File(activity.noBackupFilesDir, "al-sync-periodic-v1"))
    private val handler = Handler(Looper.getMainLooper())
    @Volatile private var active = false
    @Volatile private var generation = 0L
    private var nextAt = 0L
    private var disabledInMemory = false
    private var reviewRequired = false
    var changed: (() -> Unit)? = null
    var status = "Nenhum envio periódico nesta sessão."
        private set
    fun options(): Options? = runCatching {
        if (disabledInMemory) return null
        val data = JSONObject(String(file.readFully(), Charsets.UTF_8))
        val link = LauncherSyncClient.read(activity) ?: return null
        Options(data.getString("deviceId"), data.getString("origin"), data.getInt("minutes"), data.getInt("mask"), data.optBoolean("history", false))
            .takeIf { it.deviceId == link.deviceId && it.origin == link.origin && it.origin == origin() }
    }.getOrNull()
    fun configure(link: LauncherSyncClient.Link, minutes: Int, mask: Int, history: Boolean = false) {
        val value = Options(link.deviceId, link.origin, minutes, mask, history)
        require(LauncherSyncClient.read(activity) == link && origin() == link.origin)
        val stream = file.startWrite()
        try {
            stream.write(JSONObject().put("deviceId", value.deviceId).put("origin", value.origin)
                .put("minutes", minutes).put("mask", mask).put("history", history).toString().toByteArray(Charsets.UTF_8))
            file.finishWrite(stream)
        } catch (e: Exception) { file.failWrite(stream); throw e }
        disabledInMemory = false
        reviewRequired = false
        generation++
        nextAt = SystemClock.elapsedRealtime()
        status = "Sincronização periódica autorizada."
        schedule()
        changed?.invoke()
    }
    fun disable() {
        generation++
        handler.removeCallbacks(tick)
        disabledInMemory = true
        reviewRequired = false
        file.delete()
        check(!file.baseFile.exists() && !File(file.baseFile.path + ".bak").exists()) { "Não foi possível remover a autorização" }
        nextAt = 0L
        status = "Sincronização periódica desativada."
        changed?.invoke()
    }
    fun nextEstimatedAt(): Long? = if (active && !reviewRequired && options() != null && nextAt > 0L)
        System.currentTimeMillis() + (nextAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L) else null
    fun canSyncNow() = active && !reviewRequired && options() != null
    fun syncNow() { if (canSyncNow()) attempt() }
    fun resume() { active = true; schedule() }
    fun pause() { active = false; generation++; handler.removeCallbacks(tick) }
    private fun schedule() {
        handler.removeCallbacks(tick)
        if (!active || reviewRequired) return
        val config = options() ?: return
        if (nextAt == 0L) nextAt = SystemClock.elapsedRealtime() + config.minutes * 60_000L
        handler.postDelayed(tick, (nextAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
    }
    private val tick = Runnable { attempt() }
    private fun attempt() {
        if (!active || reviewRequired) return
        val config = options() ?: return
        nextAt = SystemClock.elapsedRealtime() + config.minutes * 60_000L
        schedule()
        if (!online()) { status = "Envio adiado: internet não validada."; changed?.invoke(); return }
        if (!LauncherSyncClient.begin()) { status = "Envio adiado: outra operação em andamento."; changed?.invoke(); return }
        val stamp = generation
        val context = activity.applicationContext
        status = "Enviando relatório técnico periódico…"
        changed?.invoke()
        Thread {
            var needsReview = false
            val result = try {
                check(active && generation == stamp)
                val link = checkNotNull(LauncherSyncClient.read(context))
                check(link.deviceId == config.deviceId && link.origin == config.origin)
                val version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
                val receipt = LauncherSyncClient.report(context, config.origin, version,
                    config.selected(0), config.selected(1), config.selected(2), config.selected(3),
                    periodicInterval = config.minutes, shareHistory = config.history, maySend = { active && generation == stamp })
                "Relatório periódico ${receipt.sequence} confirmado."
            } catch (_: LauncherSyncClient.PendingScopeMismatch) {
                needsReview = true
                "Periódica pausada: pendência com outra seleção. Revise o envio manual e reautorize."
            } catch (_: LauncherSyncClient.ExpiredLink) {
                needsReview = true
                "Periódica pausada: validade do vínculo encerrada. Revogue e vincule novamente."
            } catch (e: LauncherSyncClient.HttpFailure) {
                needsReview = LauncherSyncPolicy.requiresReview(e.status)
                if (needsReview) "Periódica pausada (HTTP ${e.status}). Revise o diagnóstico e reautorize após corrigir."
                else "Envio periódico não confirmado (HTTP ${e.status})."
            } catch (_: Exception) {
                "Envio periódico não confirmado."
            } finally { LauncherSyncClient.end() }
            handler.post {
                if (generation == stamp) {
                    if (needsReview) {
                        reviewRequired = true
                        handler.removeCallbacks(tick)
                    }
                    status = result
                    changed?.invoke()
                }
            }
        }.start()
    }
}
