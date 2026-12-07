package alsistemas.uaisentinela.launcher
fun main() {
    val c = LauncherCellPolicy
    val cells = listOf(LauncherCellPolicy.HitCell(4,0,0,40,40),LauncherCellPolicy.HitCell(5,44,0,84,40),LauncherCellPolicy.HitCell(9,0,44,40,84))
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "case ${n+1}" }; n++ }
    for ((x,y,expected) in listOf(Triple(20f,20f,4),Triple(60f,20f,5),Triple(20f,60f,9),Triple(41f,20f,4),Triple(43f,20f,5),Triple(20f,41f,4),Triple(20f,43f,9),Triple(90f,20f,-1),Triple(60f,60f,-1),Triple(20f,90f,-1))) verify(c.nearestCell(cells,x,y,4,4)==expected)
    verify(c.nearestCell(emptyList(),0f,0f,4,4)==-1)
    verify(c.nearestCell(cells,42f,20f,4,4)==4)
    verify(c.nearestCell(cells,42f,20f,0,0)==-1)
    val slots = listOf("A",null,"B",null)
    verify(c.drop(slots,"A",1)==listOf(null,"A","B",null))
    verify(c.drop(slots,"A",2)==listOf("B",null,"A",null))
    verify(c.drop(slots,"A",0)==slots)
    verify(c.drop(slots,"C",2)==null)
    verify(c.drop(slots,"A",-1)==null)
    verify(c.drop(slots,"A",4)==null)
    verify(c.restore(listOf("A","B"),listOf(null,"A",null,"B"),4)==listOf(null,"A",null,"B"))
    println("$n Kotlin/JVM cases passed")
}
