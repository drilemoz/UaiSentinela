package alsistemas.uaisentinela
fun main() {
    var n = 0
    for (current in listOf("a", "b", "c", "session-123")) {
        val fatal = DiagnosticPolicy.fatalKey(current)
        val ui = DiagnosticPolicy.uiKey(current)
        check(!DiagnosticPolicy.isPriorFatalKey(fatal,current)); n++
        check(!DiagnosticPolicy.isPriorUiKey(ui,current)); n++
        check(DiagnosticPolicy.isPriorFatalKey("fatal",current)); n++
        check(!DiagnosticPolicy.isPriorUiKey("last",current)); n++
        for (other in listOf("old", "older", "session-999")) {
            check(DiagnosticPolicy.isPriorFatalKey(DiagnosticPolicy.fatalKey(other),current)); n++
            check(DiagnosticPolicy.isPriorUiKey(DiagnosticPolicy.uiKey(other),current)); n++
        }
        val keys = mutableSetOf("fatal", "fatal:old", "ui:old", "last")
        val old = keys.filter { DiagnosticPolicy.isPriorFatalKey(it,current) }
        keys.add(fatal) // crash after the recovery snapshot
        keys.removeAll(old.toSet())
        check(fatal in keys && "fatal:old" !in keys && "fatal" !in keys); n++
        val oldUi = keys.filter { DiagnosticPolicy.isPriorUiKey(it,current) }
        keys.add(ui) // UI action while previous evidence is being recovered
        keys.removeAll(oldUi.toSet())
        check(ui in keys && "ui:old" !in keys && "last" in keys); n++
    }
    println("$n verificações de chaves de diagnóstico")
}
