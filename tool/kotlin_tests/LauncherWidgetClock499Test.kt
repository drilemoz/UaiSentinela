package alsistemas.uaisentinela.launcher
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import alsistemas.uaisentinela.launcher.LauncherExternalWidgetPolicy as W
fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "case ${checks+1}" }; checks++ }
    val C = LauncherClockStylePolicy
    verify(C.models.size == 7 && C.models.size == C.modelLabels.size && C.models.distinct().size == 7)
    verify(C.normalize(LauncherClockStyle(model="invalid")).model == "classic")
    for (model in C.models) {
        verify(LauncherBackupPolicy.validScalar("launcher_names", "clock_model", model))
        verify(!LauncherBackupPolicy.allowed("launcher_home", "clock_model"))
        for (font in C.fonts) for (color in C.colors) for (format in C.formats) for (seconds in listOf(false,true)) for (date in C.dates) {
            val s = LauncherClockStyle(font,color,format,seconds,date,model)
            verify(C.normalize(s) == s)
            val foreground = C.color(s, 0xFF182A3A.toInt())
            val frame = C.frame(model, foreground)
            verify(frame.radiusDp in 0..100 && frame.strokeDp in 0..2)
            verify((frame.fill ushr 24 == 0) == (model in listOf("classic","outline","minimal")))
            if (frame.fill ushr 24 != 0) verify(frame.fill and 0xFFFFFF == C.shadow(foreground) and 0xFFFFFF)
            for (system24 in listOf(true,false)) {
                val use24 = format == "24" || format == "system" && system24
                val sep = if (model == "minimal") "." else ":"
                val expected = (if (use24) "22" else "10") + sep + "47" + (if(seconds) sep+"12" else "") + (if(use24) "" else " PM")
                val actual = SimpleDateFormat(C.timePattern(s,system24),Locale.US).apply { timeZone=TimeZone.getTimeZone("UTC") }.format(Date(82032000L))
                verify(actual == expected)
            }
        }
    }
    verify(!LauncherBackupPolicy.validScalar("launcher_names","clock_model","invalid"))
    verify(!LauncherBackupPolicy.validScalar("launcher_names","clock_model",1))
    for (stage in W.Stage.values()) for (request in listOf(W.REQUEST_BIND,W.REQUEST_CONFIG,123)) for (id in listOf<Int?>(null,10,11,0,-1)) for (success in listOf(false,true)) {
        val state = if(stage == W.Stage.NONE) W.State() else W.State(pending=10,stage=stage,provider="pkg/Widget")
        val matches = stage != W.Stage.NONE && (id==null || id==10) && ((stage==W.Stage.BIND && request==W.REQUEST_BIND)||(stage==W.Stage.CONFIG && request==W.REQUEST_CONFIG))
        verify(W.resultAction(state,request,id,success)==if(!matches) W.ResultAction.IGNORE else if(success) W.ResultAction.ADVANCE else W.ResultAction.CANCEL)
    }
    for (previous in listOf(null,"pkg/Widget","pkg/Other")) for (current in listOf(null,"pkg/Widget","pkg/Other")) for (hasView in listOf(false,true)) {
        verify(W.reuseView(previous,current,hasView)==(hasView && previous!=null && previous==current))
    }
    val bound = W.State(active=10,provider="pkg/Widget")
    val pending = W.State(pending=11,stage=W.Stage.CONFIG,provider="pkg/Other")
    val collection = W.Collection(listOf(bound),pending)
    verify(collection.valid())
    verify(W.orphans(intArrayOf(10,11,12),collection)==listOf(12))
    println("$checks verificações Kotlin/JVM aprovadas")
}
