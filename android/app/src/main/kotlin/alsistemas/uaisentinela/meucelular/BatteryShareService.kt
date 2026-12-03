package alsistemas.uaisentinela.meucelular

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.*
import alsistemas.uaisentinela.MainActivity
import org.json.JSONObject
import java.net.*
import java.io.*
import java.security.SecureRandom
import java.util.Base64

/** Explicit, temporary, visible LAN battery sharing. Optional owner-published position, no background GPS, boot restart or stored secrets. */
class BatteryShareService : Service() {
    companion object {
        const val HOST = "host"
        private const val STOP = "alsistemas.uaisentinela.BATTERY_SHARE_STOP"
        private const val CHANNEL = "my_phone_share"
        private const val ID = 39410
        private const val SESSION_MS = 2 * 60 * 60 * 1000L
        @Volatile var pair: Map<String, Any>? = null
            private set
        @Volatile var pending = false
            private set
        private data class SharedPosition(val key: String, val data: Map<String, Any>, val expires: Long)
        @Volatile private var position: SharedPosition? = null
        fun publishPosition(key: String, latitude: Double, longitude: Double, accuracy: Double, updated: Long): Boolean {
            if (pair?.get("key") != key || !latitude.isFinite() || !longitude.isFinite() || !accuracy.isFinite() ||
                latitude !in -90.0..90.0 || longitude !in -180.0..180.0 || accuracy !in 0.0..10000.0 ||
                System.currentTimeMillis() - updated !in 0L..60_000L) return false
            position = SharedPosition(key, mapOf("latitude" to latitude, "longitude" to longitude,
                "accuracyM" to accuracy, "updatedMs" to updated), SystemClock.elapsedRealtime() + 300_000L)
            return true
        }
        fun clearPosition(key: String): Boolean {
            if (pair?.get("key") != key) return false
            position = null
            return true
        }
        private fun positionFor(key: String): Map<String, Any>? = position?.takeIf {
            it.key == key && pair?.get("key") == key && SystemClock.elapsedRealtime() < it.expires
        }?.data
        private fun privateIpv4(address: InetAddress?): Boolean {
            if (address !is Inet4Address) return false
            val b = address.address.map { it.toInt() and 255 }
            return b[0] == 10 || (b[0] == 172 && b[1] in 16..31) || (b[0] == 192 && b[1] == 168)
        }
        private fun localAddress(host: String): InetAddress? {
            if (!Regex("[0-9.]{7,15}").matches(host)) return null
            val address = InetAddress.getByName(host)
            return address.takeIf { privateIpv4(it) && it.hostAddress == host && NetworkInterface.getByInetAddress(it)?.isUp == true }
        }
    }
    private val lock = Any()
    @Volatile private var running = false
    private var server: ServerSocket? = null
    private var client: Socket? = null
    private val handler = Handler(Looper.getMainLooper())
    private val manager get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private fun visible() = manager.areNotificationsEnabled() && manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    private val check = object : Runnable {
        override fun run() {
            if (!running) return
            if (!visible()) { end(); return }
            handler.postDelayed(this, 1000L)
        }
    }
    private fun notification(text: String): Notification {
        val open = PendingIntent.getActivity(this, ID, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val stop = PendingIntent.getService(this, ID, Intent(this, BatteryShareService::class.java).setAction(STOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Builder(this, CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Meu celular — bateria compartilhada").setContentText(text)
            .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
            .addAction(Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel, "Parar compartilhamento", stop).build()).build()
    }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null || intent.action == STOP) { end(); return START_NOT_STICKY }
        if (running) return START_NOT_STICKY
        val host = intent.getStringExtra(HOST) ?: run { end(); return START_NOT_STICKY }
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Compartilhamento de bateria", NotificationManager.IMPORTANCE_LOW))
        if (!visible()) { end(); return START_NOT_STICKY }
        try {
            if (Build.VERSION.SDK_INT >= 34) startForeground(ID, notification("Iniciando sessão autorizada…"), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            else startForeground(ID, notification("Iniciando sessão autorizada…"))
            running = true
            pending = true
            handler.post(check)
            Thread({ serve(host) }, "battery-share").apply { isDaemon = true; start() }
        } catch (_: Exception) { end() }
        return START_NOT_STICKY
    }
    private fun serve(host: String) {
        val recent = LinkedHashSet<String>()
        val deadline = SystemClock.elapsedRealtime() + SESSION_MS
        try {
            val address = localAddress(host) ?: return
            val key = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(32).also(SecureRandom()::nextBytes))
            val listener = ServerSocket()
            synchronized(lock) {
                if (!running) { listener.close(); return }
                server = listener
            }
            listener.bind(InetSocketAddress(address, 0), 4)
            listener.soTimeout = 1000
            synchronized(lock) {
                if (!running) return
                pair = mapOf("host" to host, "port" to listener.localPort, "key" to key)
                pending = false
            }
            handler.post { if (running) manager.notify(ID, notification("Rede local · bateria e posição opcional por 5 min")) }
            while (running && SystemClock.elapsedRealtime() < deadline && localAddress(host) != null) {
                val socket = try { listener.accept() } catch (_: SocketTimeoutException) { continue }
                synchronized(lock) {
                    if (!running) { socket.close(); return }
                    client = socket
                }
                try { socket.use { if (privateIpv4(it.inetAddress)) handle(it, key, recent, deadline) } }
                catch (_: Exception) { /* malformed, revoked or disconnected */ }
                finally { synchronized(lock) { client = null } }
            }
        } catch (_: Exception) { /* fail closed */ }
        finally { handler.post { if (running) end() } }
    }
    private fun handle(socket: Socket, key: String, recent: MutableSet<String>, sessionDeadline: Long) {
        val deadline = minOf(sessionDeadline, SystemClock.elapsedRealtime() + 4000L)
        socket.soTimeout = 1000
        val input = BufferedInputStream(socket.getInputStream())
        fun readByte(): Int {
            require(running && SystemClock.elapsedRealtime() < deadline)
            return input.read().also { require(it >= 0) }
        }
        fun line(): String {
            val bytes = ByteArrayOutputStream()
            while (bytes.size() < 1024) {
                val b = readByte()
                if (b == 13) { require(readByte() == 10); return bytes.toString("US-ASCII") }
                require(b in 32..126 || b == 9)
                bytes.write(b)
            }
            error("header too large")
        }
        fun reply(status: String, body: String = "") {
            require(running && SystemClock.elapsedRealtime() < deadline)
            val data = body.toByteArray(Charsets.US_ASCII)
            val headers = "HTTP/1.1 $status\r\nContent-Type: text/plain\r\nContent-Length: ${data.size}\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n"
            socket.getOutputStream().apply { write(headers.toByteArray(Charsets.US_ASCII)); write(data); flush() }
        }
        try {
            require(line() == "POST /battery/v1 HTTP/1.1")
            var length: Int? = null
            var ended = false
            for (i in 0 until 24) {
                val header = line()
                if (header.isEmpty()) { ended = true; break }
                require(':' in header)
                val name = header.substringBefore(':').trim().lowercase()
                val value = header.substringAfter(':').trim()
                require(name != "transfer-encoding")
                if (name == "content-length") { require(length == null); length = value.toInt() }
            }
            val size = requireNotNull(length)
            require(ended && size in 1..6000)
            val packet = ByteArray(size) { readByte().toByte() }.toString(Charsets.US_ASCII)
            val challenge = TelemetryCrypto.open(key, packet, "request")
            require(Regex("[A-Za-z0-9_-]{22}").matches(challenge) && recent.add(challenge))
            if (recent.size > 128) recent.remove(recent.first())
            val reading = BatteryReader.snapshot(this)
            val sample = JSONObject()
            for (field in listOf("levelPercent", "currentMa", "temperatureC", "voltageMv", "batteryNetPowerW", "updatedMs", "state", "powerSource", "currentSource")) {
                sample.put(field, reading[field] ?: JSONObject.NULL)
            }
            positionFor(key)?.let { sample.put("position", JSONObject(it)) }
            val response = JSONObject().put("challenge", challenge).put("sample", sample).toString()
            reply("200 OK", TelemetryCrypto.seal(key, response, "response"))
        } catch (_: Exception) { try { reply("403 Forbidden") } catch (_: Exception) {} }
    }
    private fun revoke() {
        synchronized(lock) {
            running = false
            pair = null
            position = null
            pending = false
            try { client?.close() } catch (_: Exception) {}
            try { server?.close() } catch (_: Exception) {}
            client = null; server = null
        }
        handler.removeCallbacksAndMessages(null)
    }
    private fun end() { revoke(); stopSelf() }
    override fun onDestroy() {
        revoke()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
