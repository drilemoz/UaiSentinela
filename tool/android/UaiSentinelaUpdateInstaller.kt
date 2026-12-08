package alsistemas.uaisentinela

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import android.util.AtomicFile
import org.json.JSONObject
import java.util.UUID
import alsistemas.uaisentinela.launcher.LauncherUpdatePolicy
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import io.flutter.embedding.android.FlutterActivity
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import alsistemas.uaisentinela.launcher.LauncherUpdateClient
import java.util.concurrent.Executors
import java.io.File
import java.security.MessageDigest

/** Download gerenciado pelo Android em diretório específico do app; instalação sempre explícita. */
internal object UaiSentinelaUpdateInstaller {
    private const val authoritySuffix = ".updates"
    private const val maxBytes = 600L * 1024L * 1024L

    private val releaseWorker = Executors.newSingleThreadExecutor()

    fun handle(activity: FlutterActivity, call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "openReleases" -> {
                try {
                    activity.startActivity(Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/drilemoz/UaiSentinela/releases")))
                    result.success(null)
                } catch (error: Exception) {
                    result.error("browser", "Não foi possível abrir o GitHub.", null)
                }
            }
            "releaseBody" -> {
                val force = call.argument<Boolean>("force") == true
                releaseWorker.execute {
                    try {
                        result.success(LauncherUpdateClient.releases(force))
                    } catch (error: Exception) {
                        result.error("release_query", "Não foi possível consultar o GitHub.", null)
                    }
                }
            }
            "supportedAbis" -> result.success(Build.SUPPORTED_ABIS.toList())
            "downloadStart" -> background(result) { startDownload(activity.applicationContext, call) }
            "downloadStatus" -> background(result) { downloadStatus(activity.applicationContext) }
            "downloadCancel" -> background(result) {
                clearJob(activity.applicationContext)
                mapOf("state" to "none")
            }
            "install" -> install(activity, call, result)
            else -> result.notImplemented()
        }
    }

    private const val directory = "sentinela-updates"
    private const val journalName = "github-update-job-v1.json"
    private var verifiedId: Long? = null

    private fun background(result: MethodChannel.Result, operation: () -> Any?) {
        releaseWorker.execute {
            try { result.success(operation()) }
            catch (e: Exception) { result.error("update_download", e.message ?: "Falha no atualizador", null) }
        }
    }
    private fun journal(context: Context) = AtomicFile(File(context.noBackupFilesDir, journalName))
    private fun job(context: Context): JSONObject? = try {
        JSONObject(String(journal(context).readFully(), Charsets.UTF_8))
    } catch (e: java.io.FileNotFoundException) { null }
    private fun save(context: Context, job: JSONObject) {
        val journal = journal(context)
        val output = journal.startWrite()
        try {
            output.write(job.toString().toByteArray(Charsets.UTF_8))
            journal.finishWrite(output)
        } catch (e: Exception) {
            journal.failWrite(output)
            throw e
        }
    }
    private fun manager(context: Context) = context.getSystemService(DownloadManager::class.java)
        ?: error("Gerenciador de downloads indisponível")
    private fun file(context: Context, job: JSONObject): File {
        val name = job.getString("file")
        require(name.matches(Regex("[a-f0-9-]{36}[.]apk"))) { "Arquivo inválido" }
        val base = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: error("Armazenamento indisponível")
        return File(File(base, directory), name)
    }
    private fun installed(context: Context): LauncherUpdatePolicy.Version {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        return LauncherUpdatePolicy.version("${info.versionName}+${info.longVersionCode}")
            ?: error("Versão instalada inválida")
    }
    private fun clearJob(context: Context) {
        val current = job(context)
        if (current != null) {
            manager(context).remove(current.getLong("id"))
            file(context, current).delete()
        }
        journal(context).delete()
        verifiedId = null
    }
    private fun response(job: JSONObject, state: String, bytes: Long = 0, message: String? = null): Map<String, Any?> =
        mapOf("state" to state, "bytes" to bytes.coerceAtLeast(0), "size" to job.getLong("size"),
            "tag" to job.getString("tag"), "version" to job.getString("version"),
            "build" to job.getLong("build"), "name" to job.getString("name"),
            "url" to job.getString("url"), "sha256" to job.getString("sha256"),
            "notes" to job.optString("notes"), "wifiOnly" to job.optBoolean("wifiOnly"),
            "message" to message)

    private fun startDownload(context: Context, call: MethodCall): Map<String, Any?> {
        val previous = downloadStatus(context)
        if (previous["state"] in listOf("queued", "running", "paused", "ready")) return previous
        val release = LauncherUpdateClient.check(installed(context), Build.SUPPORTED_ABIS.toList())
            ?: error("Não há atualização mais recente")
        val asset = release.asset ?: error("APK compatível com SHA-256 indisponível")
        require(call.argument<String>("tag") == release.tag &&
            call.argument<String>("sha256") == asset.sha256 &&
            call.argument<String>("name") == asset.name &&
            call.argument<Number>("size")?.toLong() == asset.size) {
            "A versão disponível mudou. Verifique as atualizações novamente."
        }
        val wifiOnly = call.argument<Boolean>("wifiOnly") != false
        clearJob(context)
        val name = "${UUID.randomUUID()}.apk"
        val record = JSONObject().put("file", name).put("tag", release.tag)
            .put("version", release.version.name).put("build", release.version.build)
            .put("name", asset.name).put("size", asset.size).put("url", asset.url)
            .put("sha256", asset.sha256).put("notes", release.notes).put("wifiOnly", wifiOnly)
        val target = file(context, record)
        check(target.parentFile?.let { it.isDirectory || it.mkdirs() } == true) { "Armazenamento indisponível" }
        val request = DownloadManager.Request(Uri.parse(asset.url))
            .setTitle("Uai Sentinela ${release.version.name}")
            .setDescription("Atualização solicitada • APK será validado no Sentinela")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            .setAllowedOverMetered(!wifiOnly).setAllowedOverRoaming(false)
            .setMimeType("application/vnd.android.package-archive")
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "$directory/$name")
        if (wifiOnly) request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI)
        val id = manager(context).enqueue(request)
        try { save(context, record.put("id", id)) }
        catch (e: Exception) { manager(context).remove(id); throw e }
        return response(record, "queued")
    }
    private fun failJob(context: Context, record: JSONObject, message: String): Map<String, Any?> {
        save(context, record.put("failure", message))
        manager(context).remove(record.getLong("id"))
        file(context, record).delete()
        verifiedId = null
        return response(record, "failed", message = message)
    }
    private fun downloadStatus(context: Context): Map<String, Any?> {
        val record = job(context) ?: return mapOf("state" to "none")
        if (record.getLong("build") <= installed(context).build) {
            clearJob(context); return mapOf("state" to "none")
        }
        if (record.has("failure")) return response(record, "failed", message = record.getString("failure"))
        val id = record.getLong("id")
        val size = record.getLong("size")
        data class Snapshot(val state: Int, val bytes: Long, val total: Long, val reason: Int)
        val snapshot = manager(context).query(DownloadManager.Query().setFilterById(id)).use { cursor ->
            if (cursor == null || !cursor.moveToFirst()) return failJob(context, record, "Download não encontrado. Baixe novamente.")
            Snapshot(
                cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
                cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
                cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
                cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON)))
        }
        val (state, bytes, total, reason) = snapshot
        if (size !in 1L..maxBytes || bytes > size || total > size)
            return failJob(context, record, "Arquivo excede o tamanho publicado.")
        return when (state) {
            DownloadManager.STATUS_PENDING -> response(record, "queued", bytes)
            DownloadManager.STATUS_RUNNING -> response(record, "running", bytes)
            DownloadManager.STATUS_PAUSED -> response(record, "paused", bytes,
                "Aguardando rede permitida ou nova tentativa do Android.")
            DownloadManager.STATUS_SUCCESSFUL -> {
                try {
                    val apk = file(context, record)
                    if (verifiedId != id || !apk.isFile || apk.length() != size) {
                        verify(context, record.getLong("build"), record.getString("sha256"), apk, size, record.getString("version"))
                        verifiedId = id
                    }
                    response(record, "ready", size)
                } catch (e: Exception) {
                    failJob(context, record, e.message ?: "APK rejeitado")
                }
            }
            else -> failJob(context, record, "Download interrompido (Android: $reason). Tente novamente.")
        }
    }

    private fun install(activity: FlutterActivity, call: MethodCall, result: MethodChannel.Result) {
        releaseWorker.execute {
            try {
                val expectedBuild = call.argument<Number>("expectedBuild")?.toLong()
                    ?: error("Versão obrigatória")
                val sha256 = call.argument<String>("sha256")?.lowercase()
                    ?: error("SHA-256 obrigatório")
                val record = job(activity) ?: error("Nenhum download disponível")
                require(record.getLong("build") == expectedBuild && record.getString("sha256") == sha256)
                require(downloadStatus(activity)["state"] == "ready") { "APK ainda não está pronto" }
                val apk = verify(activity, expectedBuild, sha256, file(activity, record), record.getLong("size"), record.getString("version"))
                activity.runOnUiThread {
                    try {
                        check(!activity.isFinishing && !activity.isDestroyed)
                        result.success(openInstaller(activity, apk))
                    } catch (e: Exception) { result.error("update_rejected", e.message ?: "Instalador indisponível", null) }
                }
            } catch (e: Exception) {
                result.error("update_rejected", e.message ?: "Atualização não permitida", null)
            }
        }
    }
    private fun verify(activity: Context, expectedBuild: Long, sha256: String, apk: File, expectedSize: Long, expectedVersion: String): File {
            if (!sha256.matches(Regex("[a-f0-9]{64}"))) {
                throw IllegalArgumentException("SHA-256 inválido")
            }
            if (!apk.isFile || apk.length() <= 0 || apk.length() > maxBytes || apk.length() != expectedSize) {
                throw IllegalArgumentException("APK não encontrado ou tamanho inválido")
            }
            val hash = MessageDigest.getInstance("SHA-256")
            apk.inputStream().buffered().use { stream ->
                val buffer = ByteArray(32768)
                var readBytes = 0L
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    readBytes += count
                    if (readBytes > expectedSize) throw SecurityException("APK excede o tamanho publicado")
                    hash.update(buffer, 0, count)
                }
                if (readBytes != expectedSize) throw SecurityException("Tamanho do APK não confere")
            }
            val actual = hash.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
            if (actual != sha256) throw SecurityException("SHA-256 do APK não confere")

            @Suppress("DEPRECATION")
            val archive = activity.packageManager.getPackageArchiveInfo(
                apk.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
                ?: throw SecurityException("APK Android inválido")
            if (archive.packageName != activity.packageName || archive.longVersionCode != expectedBuild || archive.versionName != expectedVersion) {
                throw SecurityException("APK divergente: esperado $expectedVersion+$expectedBuild, encontrado ${archive.versionName}+${archive.longVersionCode}")
            }
            @Suppress("DEPRECATION")
            val installed = activity.packageManager.getPackageInfo(
                activity.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            if (expectedBuild <= installed.longVersionCode) {
                throw SecurityException("A atualização não é mais recente que a instalação atual")
            }
            // Não tenta atualizar com certificado de assinatura diferente.
            val archiveSignatures = archive.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet()
            val installedSignatures = installed.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet()
            if (archiveSignatures.isNullOrEmpty() || archiveSignatures != installedSignatures) {
                throw SecurityException("Assinatura incompatível: preserve seus dados e não desinstale o aplicativo")
            }
        return apk
    }

    private fun openInstaller(activity: Activity, apk: File): String {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !activity.packageManager.canRequestPackageInstalls()) {
                activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${activity.packageName}")))
                return "permission_required"
            }
            val uri = FileProvider.getUriForFile(activity,
                "${activity.packageName}$authoritySuffix", apk)
            activity.startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            })
            return "installer_opened"
    }

}
