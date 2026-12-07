package alsistemas.uaisentinela.launcher

import kotlin.math.abs

internal enum class HomeDirection(val label: String, val symbol: String) { UP("Para cima", "↑"), DOWN("Para baixo", "↓"), LEFT("Para esquerda", "←"), RIGHT("Para direita", "→") }
internal enum class HomeAction(val label: String) { NONE("Nenhuma"), DRAWER("Abrir gaveta"), NEXT("Próxima página"), PREVIOUS("Página anterior"), SETTINGS("Configurações"), MODULES("Módulos do Sentinela"), ENERGY("Energia") }
internal object LauncherGesturePolicy {
    fun default(direction: HomeDirection) = when (direction) {
        HomeDirection.UP -> HomeAction.DRAWER
        HomeDirection.DOWN -> HomeAction.NONE
        HomeDirection.LEFT -> HomeAction.NEXT
        HomeDirection.RIGHT -> HomeAction.PREVIOUS
    }
    fun defaults(): Map<HomeDirection, HomeAction> = HomeDirection.values().associateWith { default(it) }
    fun decode(direction: HomeDirection, raw: String?) = HomeAction.values().firstOrNull { it.name == raw } ?: default(direction)
    fun direction(dx: Float, dy: Float, threshold: Float): HomeDirection? {
        if (!dx.isFinite() || !dy.isFinite() || !threshold.isFinite() || threshold <= 0f) return null
        return when {
            abs(dx) >= threshold && abs(dx) > abs(dy) * 1.5f -> if (dx < 0) HomeDirection.LEFT else HomeDirection.RIGHT
            abs(dy) >= threshold && abs(dy) > abs(dx) * 1.5f -> if (dy < 0) HomeDirection.UP else HomeDirection.DOWN
            else -> null
        }
    }
}
