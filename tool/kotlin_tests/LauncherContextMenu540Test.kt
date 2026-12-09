package alsistemas.uaisentinela.launcher

fun main() {
    fun place(x: Int, y: Int, desiredHeight: Int = 200) = LauncherContextMenuPolicy.place(8, 24, 392, 776, x, y, 64, 80, 244, desiredHeight, 4)
    val middle = place(168, 400)
    check(middle.yOffset == -284); check(middle.xOffset == -90); check(middle.height == 200)
    val top = place(0, 40)
    check(top.yOffset == 4); check(top.xOffset == 8)
    val right = place(340, 660)
    check(right.xOffset == -192); check(right.yOffset == -284)
    val cramped = place(168, 300, 900)
    check(cramped.height == 392); check(cramped.yOffset == 4)
    val narrow = LauncherContextMenuPolicy.place(10, 0, 130, 300, 100, 200, 20, 20, 244, 600, 4)
    check(narrow.width == 120); check(narrow.xOffset == -90); check(narrow.height == 196)
    println("12 verificações de posicionamento aprovadas")
}
