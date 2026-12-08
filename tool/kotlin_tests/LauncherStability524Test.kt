package alsistemas.uaisentinela.launcher
fun main() {
    var n=0
    val retry=LauncherWeatherPolicy.RETRY
    for (last in listOf(null,0L,1L,1000000L)) for (now in listOf(0L,1L,100000L,999999L,1000000L,1000000L+retry-1,1000000L+retry,1000000L+retry+1)) {
        check(LauncherWeatherPolicy.retryDue(last,now)==(last==null || now<last || now>=last+retry));n++
    }
    for (size in 1..100) for (index in 0 until size) {
        val old=List(size){"app$it"}; val anchor=old[index]
        val inserted=listOf("new")+old
        check(LauncherCatalogRestorePolicy.index(inserted,anchor,index)==index+1);n++
        val removed=old.filter{it!=anchor}
        check(LauncherCatalogRestorePolicy.index(removed,anchor,index)==if(removed.isEmpty())0 else index.coerceAtMost(removed.lastIndex));n++
    }
    println("$n verificações de recuperação e retry aprovadas")
}
