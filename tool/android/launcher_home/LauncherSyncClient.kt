package alsistemas.uaisentinela.launcher

import android.content.Context
import android.content.pm.PackageManager
import android.Manifest
import android.location.LocationManager
import android.os.SystemClock
import java.time.format.DateTimeFormatterBuilder
import kotlin.math.round
import android.os.Build
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import alsistemas.uaisentinela.meucelular.SharedDeviceResources
import alsistemas.uaisentinela.meucelular.BatteryReader
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import org.json.JSONObject
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.security.KeyStore
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.net.ssl.HttpsURLConnection

/** Explicit, foreground actions only. Manual reports with optional battery, resource and coarse network data; no remote commands or background polling. */
internal object LauncherSyncClient {
    const val SERVER_APP_ID = "uai-sentinela"
    private const val KEY_ALIAS = "uai-al-sync-v1"
    private val credentialPattern = Regex("[a-f0-9]{32}\\.[a-f0-9]{64}")
    private val busy = AtomicBoolean(false)
    fun begin() = busy.compareAndSet(false, true)
    fun end() { busy.set(false) }
    fun validCode(code: String) = credentialPattern.matches(code)
    data class Link(val origin: String, val deviceId: String, val token: String, val expiresAt: String) {
        override fun toString() = "Link(redacted)"
    }
    class HttpFailure(val status: Int): Exception("HTTP $status")
    class ExpiredLink : Exception("Validade local do vínculo encerrada")
    private fun requireCurrent(link: Link) {
        if (!LauncherSyncPolicy.credentialCurrent(link.expiresAt)) throw ExpiredLink()
    }
    private fun file(context: Context) = AtomicFile(File(context.noBackupFilesDir, "al-sync-credential-v1"))
    private fun key(create: Boolean): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        check(create) { "Credencial local indisponível" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build())
            generateKey()
        }
    }
    private fun parse(origin: String, data: JSONObject): Link {
        require(data.getString("appId") == SERVER_APP_ID)
        val id = data.getString("deviceId")
        val token = data.getString("token")
        val expires = data.getString("expiresAt")
        require(validCode(token) && token.substringBefore('.') == id)
        Instant.parse(expires)
        return Link(origin, id, token, expires)
    }
    fun read(context: Context): Link? {
        val f = file(context)
        if (!f.baseFile.exists() && !File(f.baseFile.path + ".bak").exists()) return null
        val bytes = f.readFully()
        require(bytes.size in 29..4096)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(false), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        val obj = JSONObject(String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8))
        val origin = obj.getString("origin")
        require(LauncherSyncPolicy.serverOrigin(origin) == origin)
        return parse(origin, obj)
    }
    private fun save(context: Context, link: Link) {
        val obj = JSONObject().put("origin", link.origin).put("appId", SERVER_APP_ID)
            .put("deviceId", link.deviceId).put("token", link.token).put("expiresAt", link.expiresAt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(true))
        require(cipher.iv.size == 12)
        val bytes = cipher.iv + cipher.doFinal(obj.toString().toByteArray(Charsets.UTF_8))
        val f = file(context)
        val stream = f.startWrite()
        try { stream.write(bytes); f.finishWrite(stream) }
        catch (e: Exception) { f.failWrite(stream); throw e }
        check(read(context) == link)
    }
    fun forget(context: Context) {
        reportFile(context).delete()
        file(context).delete()
        check(read(context) == null)
    }
    private fun reportFile(context: Context) = AtomicFile(File(context.noBackupFilesDir, "al-sync-basic-report-v1"))
    private fun readReport(context: Context, link: Link): JSONObject {
        val f = reportFile(context)
        if (!f.baseFile.exists() && !File(f.baseFile.path + ".bak").exists())
            return JSONObject().put("deviceId", link.deviceId).put("origin", link.origin).put("sequence", 0).put("pending", JSONObject.NULL)
        val bytes = f.readFully()
        require(bytes.size in 1..65536)
        val prefix = "US1".toByteArray(Charsets.US_ASCII)
        val plain = if (bytes.size >= 32 && bytes.copyOfRange(0, 3).contentEquals(prefix)) {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(false), GCMParameterSpec(128, bytes.copyOfRange(3, 15)))
            cipher.updateAAD(prefix)
            cipher.doFinal(bytes.copyOfRange(15, bytes.size))
        } else bytes // Legacy private JSON from 1.0.459, migrated on the next write.
        val saved = JSONObject(String(plain, Charsets.UTF_8))
        require(saved.getString("deviceId") == link.deviceId && saved.getString("origin") == link.origin)
        require(saved.getInt("sequence") in 0..1_000_000_000)
        return saved
    }
    private fun writeReport(context: Context, saved: JSONObject) {
        val f = reportFile(context)
        val prefix = "US1".toByteArray(Charsets.US_ASCII)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(false))
        cipher.updateAAD(prefix)
        require(cipher.iv.size == 12)
        val encrypted = prefix + cipher.iv + cipher.doFinal(saved.toString().toByteArray(Charsets.UTF_8))
        require(encrypted.size <= 65536)
        val stream = f.startWrite()
        try { stream.write(encrypted); f.finishWrite(stream) }
        catch (e: Exception) { f.failWrite(stream); throw e }
    }
    // A user-opened preview only: never request updates, use GPS, or register a listener.
    fun previewLocation(context: Context, origin: String): JSONObject? {
        if (context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null
        val link = checkNotNull(read(context))
        require(link.origin == origin)
        val pending = readReport(context, link).optJSONObject("pending")
        if (pending != null) return pending.optJSONObject("location")?.takeIf { locationFresh(it) }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        if (!manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) return null
        val fix = manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) ?: return null
        val ageMs = (SystemClock.elapsedRealtimeNanos() - fix.elapsedRealtimeNanos) / 1_000_000
        if (ageMs !in 0L..900_000L || !fix.latitude.isFinite() || !fix.longitude.isFinite() ||
            fix.latitude !in -90.0..90.0 || fix.longitude !in -180.0..180.0) return null
        val accuracy = if (fix.hasAccuracy()) fix.accuracy.toDouble().takeIf { it.isFinite() && it in 0.0..98_000.0 } ?: return null else return null
        val measured = DateTimeFormatterBuilder().appendInstant(3).toFormatter().format(Instant.ofEpochMilli(fix.time))
        return JSONObject().put("consent", true)
            .put("latitude", round(fix.latitude * 100) / 100)
            .put("longitude", round(fix.longitude * 100) / 100)
            .put("accuracyM", accuracy + 2_000.0).put("measuredAt", measured)
            .takeIf { locationFresh(it) }
    }
    private fun locationFresh(sample: JSONObject): Boolean {
        val age = System.currentTimeMillis() - Instant.parse(sample.getString("measuredAt")).toEpochMilli()
        return age in 0L..86_400_000L
    }
    // Called only after the user explicitly selects packages in the visible launcher catalog.
    private val packagePattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
    const val MAX_SELECTED_APPS = 20
    private fun safeText(value: String?, max: Int): Any = value?.trim()?.takeIf {
        it.isNotEmpty() && it.length <= max && it.none { c -> c.code < 32 || c.code == 127 }
    } ?: JSONObject.NULL
    @Suppress("DEPRECATION")
    fun previewApplications(context: Context, origin: String, packages: List<String>): JSONObject {
        require(packages.size in 1..MAX_SELECTED_APPS && packages.distinct().size == packages.size)
        require(packages.all { it.length <= 160 && packagePattern.matches(it) })
        val link = checkNotNull(read(context))
        require(link.origin == origin)
        val pending = readReport(context, link).optJSONObject("pending")
        if (pending != null) {
            val previous = pending.optJSONObject("applications") ?: throw PendingScopeMismatch()
            val items = previous.getJSONArray("items")
            val names = (0 until items.length()).map { items.getJSONObject(it).getString("packageName") }
            if (names != packages.sorted()) throw PendingScopeMismatch()
            return previous
        }
        val pm = context.packageManager
        val items = JSONArray()
        packages.sorted().forEach { name ->
            val info = pm.getPackageInfo(name, 0)
            val label = info.applicationInfo?.let { pm.getApplicationLabel(it).toString() }
            items.put(JSONObject().put("packageName", name)
                .put("label", safeText(label, 80)).put("versionName", safeText(info.versionName, 40))
                .put("versionCode", info.longVersionCode.takeIf { it in 0L..9_007_199_254_740_991L } ?: JSONObject.NULL))
        }
        require(items.toString().toByteArray(Charsets.UTF_8).size <= 24576)
        return JSONObject().put("consent", true).put("items", items).put("truncated", false)
    }
    data class ReportReceipt(val sequence: Int, val duplicate: Boolean)
    class PendingScopeMismatch : Exception("Seleção diferente do relatório pendente")
    fun report(context: Context, origin: String, appVersion: String, basicBattery: Boolean, advancedBattery: Boolean, shareResources: Boolean, shareNetwork: Boolean, location: JSONObject? = null, applications: JSONObject? = null, periodicInterval: Int? = null, shareHistory: Boolean = false, maySend: () -> Boolean = { true }): ReportReceipt {
        val link = checkNotNull(read(context))
        require(link.origin == origin)
        requireCurrent(link)
        val saved = readReport(context, link)
        val previous = saved.getInt("sequence")
        val pending = saved.optJSONObject("pending")
        require(!shareHistory || basicBattery || shareResources)
        if (pending != null && pending.has("healthHistory") != shareHistory) throw PendingScopeMismatch()
        require(periodicInterval == null || (periodicInterval in LauncherSyncPolicy.intervals && location == null && applications == null))
        // A periodic operation may never replay a manually authorized sample.
        if (periodicInterval != null && pending != null && pending.optJSONObject("syncPolicy")?.optInt("intervalMinutes") != periodicInterval)
            throw PendingScopeMismatch()
        if (pending != null && (pending.has("telemetry") != basicBattery || pending.has("batteryDetails") != advancedBattery || pending.has("resources") != shareResources || pending.has("networkDetails") != shareNetwork || pending.has("location") != (location != null) || pending.has("applications") != (applications != null)))
            throw PendingScopeMismatch()
        if (location != null) {
            require(context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
            require(locationFresh(location))
            if (pending != null && pending.getJSONObject("location").toString() != location.toString()) throw PendingScopeMismatch()
        }
        if (applications != null) {
            require(applications.opt("consent") == true)
            if (pending != null && pending.getJSONObject("applications").toString() != applications.toString()) throw PendingScopeMismatch()
        }
        check(maySend())
        val payload = saved.optJSONObject("pending") ?: run {
            require(previous < 1_000_000_000 && appVersion.isNotBlank() && appVersion.length <= 40)
            JSONObject().put("sequence", previous + 1).put("appVersion", appVersion)
                .put("state", "idle").put("sent", 0).put("received", 0).put("pending", 0).also {
                    if (basicBattery || advancedBattery) {
                        val snapshot = BatteryReader.snapshot(context)
                        if (basicBattery) it.put("telemetry", batteryBasic(snapshot))
                        if (advancedBattery) it.put("batteryDetails", batteryAdvanced(snapshot))
                    }
                    if (shareResources) it.put("resources", resourceSnapshot(context))
                    if (shareNetwork) it.put("networkDetails", networkSnapshot(context))
                    if (location != null) it.put("location", location)
                    if (applications != null) it.put("applications", applications)
                    if (shareHistory) it.put("healthHistory", JSONObject().put("consent", true))
                    if (periodicInterval != null) it.put("syncPolicy", JSONObject().put("consent", true).put("intervalMinutes", periodicInterval))
                    saved.put("pending", it)
                    writeReport(context, saved)
                }
        }
        require(payload.getInt("sequence") == previous + 1)
        check(maySend())
        val response = post(origin, "report", payload, link.token)
        require(response.opt("accepted") == true && response.opt("duplicate") is Boolean)
        // JSONObject.getInt coerces strings and fractional values; reject them first.
        require(response.opt("sequence") is Int)
        require(response.getInt("sequence") == payload.getInt("sequence"))
        val receipt = ReportReceipt(payload.getInt("sequence"), response.getBoolean("duplicate"))
        saved.put("sequence", receipt.sequence).put("pending", JSONObject.NULL)
            .put("lastConfirmedAt", Instant.now().toString()).put("lastDuplicate", receipt.duplicate)
        writeReport(context, saved)
        return receipt
    }
    // Read only local delivery metadata; never expose tokens, samples or application lists.
    data class DeliveryStatus(val sequence: Int, val pendingSequence: Int?, val pendingPeriodic: Boolean,
        val pendingHistory: Boolean, val confirmedAt: String?, val duplicate: Boolean)
    fun deliveryStatus(context: Context, origin: String): DeliveryStatus {
        val link = checkNotNull(read(context))
        require(link.origin == origin)
        val saved = readReport(context, link)
        val pending = saved.optJSONObject("pending")
        return DeliveryStatus(saved.getInt("sequence"), pending?.getInt("sequence"),
            pending?.has("syncPolicy") == true, pending?.has("healthHistory") == true,
            saved.optString("lastConfirmedAt", "").takeIf { it.isNotBlank() }, saved.optBoolean("lastDuplicate", false))
    }
    private fun batteryBasic(s: Map<String, Any?>): JSONObject = JSONObject()
        .put("consent", true)
        .put("batteryPercent", (s["levelPercent"] as? Int)?.takeIf { it in 0..100 } ?: JSONObject.NULL)
        .put("charging", when (s["statusCode"]) { 2, 5 -> true; 3, 4 -> false; else -> JSONObject.NULL })
        .put("batteryTemperatureC", (s["temperatureC"] as? Double)?.takeIf { it.isFinite() && it in -30.0..100.0 } ?: JSONObject.NULL)
        .put("network", "unknown") // Network sharing is not enabled by battery consent.
    private fun batteryAdvanced(s: Map<String, Any?>): JSONObject = JSONObject()
        .put("consent", true)
        .put("voltageMv", (s["voltageMv"] as? Int)?.takeIf { it in 1..30000 } ?: JSONObject.NULL)
        .put("currentUa", (s["rawNowMicroA"] as? Int)?.takeIf { it in -20000000..20000000 } ?: JSONObject.NULL)
        .put("chargeCounterUah", (s["chargeCounterMicroAh"] as? Int)?.takeIf { it in 0..100000000 } ?: JSONObject.NULL)
        .put("health", when (s["healthCode"]) { 1 -> "unknown"; 2 -> "good"; 3 -> "overheat"; 4 -> "dead"; 5 -> "overvoltage"; 6 -> "failure"; 7 -> "cold"; else -> JSONObject.NULL })
        .put("source", when (s["pluggedCode"]) { 0 -> "none"; 1 -> "ac"; 2 -> "usb"; 4 -> "wireless"; 8 -> "dock"; null -> JSONObject.NULL; else -> "other" })
        .put("status", when (s["statusCode"]) { 1 -> "unknown"; 2 -> "charging"; 3 -> "discharging"; 4 -> "not_charging"; 5 -> "full"; else -> JSONObject.NULL })
        .put("technology", (s["technology"] as? String)?.trim()?.takeIf { it.isNotEmpty() && it.length <= 40 } ?: JSONObject.NULL)
    private fun resourceSnapshot(context: Context): JSONObject {
        val reading = SharedDeviceResources.snapshot(context)
        val ramTotal = reading.totalMemory?.takeIf { it in 1L..(1L shl 50) }
        val storageTotal = reading.totalStorage?.takeIf { it in 1L..(1L shl 50) }
        val ramAvailable = ramTotal?.let { total -> reading.availableMemory?.takeIf { it in 0L..total } }
        val storageAvailable = storageTotal?.let { total -> reading.availableStorage?.takeIf { it in 0L..total } }
        val model = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL.trim().takeIf {
            it.isNotEmpty() && it.length <= 80 && !it.equals("unknown", ignoreCase = true) &&
                it.none { c -> c.code < 32 || c.code == 127 }
        } else null
        return JSONObject().put("consent", true)
            .put("ramTotalBytes", ramTotal ?: JSONObject.NULL)
            .put("ramAvailableBytes", ramAvailable ?: JSONObject.NULL)
            .put("storageTotalBytes", storageTotal ?: JSONObject.NULL)
            .put("storageAvailableBytes", storageAvailable ?: JSONObject.NULL)
            .put("cpuCores", Runtime.getRuntime().availableProcessors().takeIf { it in 1..256 } ?: JSONObject.NULL)
            .put("cpuModel", model ?: JSONObject.NULL)
    }
    /** Coarse passive snapshot only: no identifiers, probes or additional permissions. */
    @Suppress("DEPRECATION")
    private fun networkSnapshot(context: Context): JSONObject {
        val result = JSONObject().put("consent", true).put("transport", "unknown")
            .put("validated", JSONObject.NULL).put("metered", JSONObject.NULL)
            .put("signalLevel", JSONObject.NULL).put("downstreamKbps", JSONObject.NULL)
            .put("upstreamKbps", JSONObject.NULL)
        return runCatching {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return result
            val active = manager.activeNetwork ?: return result.put("transport", "offline")
            val caps = manager.getNetworkCapabilities(active) ?: return result
            val transport = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "other"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "mobile"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
                else -> "other"
            }
            // Signal strength is optional; only interpret Wi-Fi RSSI, never mobile radio identifiers.
            val signal = if (transport == "wifi" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                caps.signalStrength.takeIf { it in -126..-1 }?.let { WifiManager.calculateSignalLevel(it, 5) }
            } else null
            result.put("transport", transport)
                .put("validated", caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                .put("metered", !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED))
                .put("signalLevel", signal ?: JSONObject.NULL)
                .put("downstreamKbps", caps.linkDownstreamBandwidthKbps.takeIf { it in 1..10000000 } ?: JSONObject.NULL)
                .put("upstreamKbps", caps.linkUpstreamBandwidthKbps.takeIf { it in 1..10000000 } ?: JSONObject.NULL)
        }.getOrDefault(result)
    }
    private fun post(origin: String, route: String, payload: JSONObject, token: String? = null): JSONObject {
        require(LauncherSyncPolicy.serverOrigin(origin) == origin)
        require(route == "pair" || route == "capabilities" || route == "report")
        val connection = URI("$origin/api/sync/v1/$route").toURL().openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10_000
            connection.readTimeout = 15_000
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.useCaches = false
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connection.setRequestProperty("Accept", "application/json")
            if (token != null) connection.setRequestProperty("Authorization", "Bearer $token")
            val bytes = payload.toString().toByteArray(Charsets.UTF_8)
            require(bytes.size <= if (route == "report") 32768 else 2048)
            connection.setFixedLengthStreamingMode(bytes.size)
            connection.outputStream.use { it.write(bytes) }
            val status = connection.responseCode
            if (status != 200) throw HttpFailure(status)
            val output = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val buffer = ByteArray(2048)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    require(output.size() + n <= 16384)
                    output.write(buffer, 0, n)
                }
            }
            return JSONObject(output.toString("UTF-8"))
        } finally { connection.disconnect() }
    }
    fun pair(context: Context, origin: String, code: String): Link {
        require(validCode(code))
        check(read(context) == null)
        val result = post(origin, "pair", JSONObject().put("appId", SERVER_APP_ID).put("code", code).put("consent", true))
        val link = parse(origin, result)
        require(link.deviceId == code.substringBefore('.'))
        requireCurrent(link)
        save(context, link)
        return link
    }
    fun capabilities(context: Context, origin: String, onIntervals: (List<Int>) -> Unit = {}): Int {
        val link = checkNotNull(read(context))
        require(link.origin == origin)
        requireCurrent(link)
        val result = post(origin, "capabilities", JSONObject().put("consent", true), link.token)
        require(result.opt("protocol") is Int)
        require(result.getString("appId") == SERVER_APP_ID && result.getInt("protocol") == 1)
        val operations = result.getJSONArray("operations")
        require((0 until operations.length()).any { operations.optString(it) == "report" })
        val announced = result.optJSONArray("reportIntervals")
        val supported = if (announced == null) LauncherSyncPolicy.legacyIntervals else
            LauncherSyncPolicy.intervals.filter { interval -> (0 until announced.length()).any { announced.opt(it) == interval } }
        onIntervals(supported)
        return result.getJSONArray("reportExtensions").length()
    }
}
