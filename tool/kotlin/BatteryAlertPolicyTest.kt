package alsistemas.uaisentinela.meucelular

fun main() {
    val p = BatteryAlertPolicy()
    check(p.evaluate(50, 30.0, true).isEmpty())
    check(p.evaluate(15, 45.0, false).size == 3)
    check(p.evaluate(14, 46.0, false).isEmpty())
    check(p.evaluate(null, null, null).isEmpty())
    check(p.evaluate(19, 43.0, false).isEmpty())
    check(p.evaluate(15, 45.0, false).isEmpty())
    check(p.evaluate(20, 42.0, true).isEmpty())
    check(p.evaluate(15, 45.0, false).size == 3)
    check(p.evaluate(0, Double.NaN, null).isEmpty())
    val custom = BatteryAlertPolicy()
    check(custom.evaluate(24, 40.0, null, 25, 40).size == 2)
    check(custom.evaluate(29, 38.0, null, 25, 40).isEmpty())
    check(custom.evaluate(30, 37.0, null, 25, 40).isEmpty())
    check(custom.evaluate(25, 40.0, null, 25, 40).size == 2)
    println("13 verificações de alertas aprovadas")
}
