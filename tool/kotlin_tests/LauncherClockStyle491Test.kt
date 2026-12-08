package alsistemas.uaisentinela.launcher
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.Date
fun main() {
    val p = LauncherClockStylePolicy
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "case ${checks+1}" }; checks++ }
    verify(p.normalize(LauncherClockStyle("bad", "bad", "bad", false, "bad")) == LauncherClockStyle())
    for (font in p.fonts) for (color in p.colors) for (format in p.formats) for (seconds in listOf(false,true)) for (date in p.dates) {
        val style = LauncherClockStyle(font,color,format,seconds,date)
        verify(p.normalize(style) == style)
        for (system24 in listOf(false,true)) {
            val is24 = format == "24" || format == "system" && system24
            val text = SimpleDateFormat(p.timePattern(style, system24), Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(22*3600000L+47*60000L+12000L))
            verify(text == (if (is24) "22:47" else "10:47") + (if (seconds) ":12" else "") + (if (is24) "" else " PM"))
        }
        verify(p.datePattern(style).isEmpty() == (date == "hidden"))
        verify(p.color(style, 0xFF123456.toInt()) ushr 24 == 255)
    }
    val b = LauncherBackupPolicy
    val valid = mapOf("clock_font" to p.fonts, "clock_color" to p.colors, "clock_format" to p.formats, "clock_date" to p.dates, "clock_seconds" to listOf(true,false))
    for ((key, values) in valid) {
        for (v in values) verify(b.validScalar("launcher_names",key,v))
        verify(!b.validScalar("launcher_names",key,"invalid"))
        verify(!b.validScalar("launcher_names",key,1))
        verify(!b.allowed("launcher_home",key))
    }
    verify(p.shadow(0xFF000000.toInt()) == 0xFFFFFFFF.toInt())
    verify(p.shadow(0xFFFFFFFF.toInt()) == 0xFF000000.toInt())
    for (size in 32..112) {
        val c = LauncherClockConfig(size=size)
        verify(LauncherClockPolicy.requestedHeightDp(c) == size+40)
        verify(LauncherClockPolicy.requestedHeightDp(c,false) == size+12)
    }
    println("$checks verificações Kotlin/JVM aprovadas")
}
