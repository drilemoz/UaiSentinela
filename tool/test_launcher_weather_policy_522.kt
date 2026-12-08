package alsistemas.uaisentinela.launcher
fun main() {
    val h = LauncherWeatherPolicy.HOUR
    var count = 0
    for (saving in listOf(false,true)) for (age in listOf(-1L,0L,1L, h-1,h,h+1,2*h-1,2*h,2*h+1)) {
        check(LauncherWeatherPolicy.due(10*h,10*h+age,saving) == (age < 0 || age >= h * if(saving) 2 else 1)); count++
    }
    for (age in listOf(-1L,0L,h-1,h,h+1)) {
        check(LauncherWeatherPolicy.stale(10*h,10*h+age)==(age < 0 || age>=h));count++
    }
    check(LauncherWeatherPolicy.condition(0)=="☀");count++
    check(LauncherWeatherPolicy.condition(95)=="⚡");count++
    check(LauncherWeatherPolicy.condition(-1)=="");count++
    for (age in listOf(-1L,0L,h,48*h,48*h+1)) {
        check(LauncherWeatherPolicy.usable(10*h,10*h+age)==(age in 0L..48*h)); count++
    }
    check(!LauncherWeatherPolicy.usable(0L,h)); count++
    println("$count verificações Kotlin aprovadas")
}
