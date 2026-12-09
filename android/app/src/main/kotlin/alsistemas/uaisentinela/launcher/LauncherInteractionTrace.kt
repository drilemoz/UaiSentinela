package alsistemas.uaisentinela.launcher
import java.util.ArrayDeque

/** Process-local, bounded interaction history. No app IDs, coordinates or exception messages. */
internal class LauncherInteractionHistory(private val capacity: Int = 80, private val clock: () -> Long = System::currentTimeMillis) {
    enum class Surface { HOME, DRAWER, DOCK, FOLDER, NONE }
    enum class Event {
        DOWN_APP, DOWN_OTHER, UP, CANCEL, INTERRUPTED, TAP_ROUTED, TAP_REJECTED, ICON_MOVED,
        TAP_REJECTED_TARGET, TAP_REJECTED_INTERRUPTED, TAP_REJECTED_MOVEMENT, TAP_REJECTED_OTHER,
        GRID_CLICK_APP, GRID_CLICK_EMPTY, DOCK_CLICK, FOLDER_CLICK, FOLDER_MISSING, FOLDER_GROUPED, FOLDER_GROUP_REJECTED,
        GRID_LONG_CLICK, GRID_LONG_APP, GRID_LONG_FOLDER, GRID_LONG_EMPTY, GRID_LONG_UNBOUND,
        FALLBACK_HOLD, PRESS_REJECTED, PRESS_TARGET_LOST, PRESS_DIRECT_MENU, MENU_PREVIEW,
        PRESS_ANCHOR_REUSED, PRESS_ANCHOR_REBOUND, PRESS_CONTEXT_INVALID, PRESS_SLOT_INVALID, PRESS_DOCK_INVALID, PRESS_BINDING_INVALID,
        PRESS_DRAG, PRESS_MENU, PRESS_CANCEL, SWIPE, CONSUMED, CLOCK_EDIT,
        DRAG_STARTED, DRAG_START_FAILED, DRAG_ACCEPTED, DRAG_REJECTED, DRAG_CANCELLED,
        OPEN_REQUEST, OPEN_INTERNAL, OPEN_INACTIVE, OPEN_DUPLICATE,
        OPEN_SERVICE, OPEN_DIRECT, OPEN_DISPATCHED, OPEN_FAILED
    }
    private data class Entry(val sequence: Long, val time: Long, val surface: Surface, val event: Event)
    private val entries = ArrayDeque<Entry>()
    private var sequence = 0L
    init { require(capacity > 0) }
    @Synchronized fun record(event: Event, surface: Surface = Surface.NONE) {
        if (entries.size == capacity) entries.removeFirst()
        entries.addLast(Entry(++sequence, clock(), surface, event))
    }
    @Synchronized fun snapshot(): String = buildString {
        append("\nINTERAÇÕES DO LAUNCHER (até $capacity eventos, somente memória)\n")
        if (entries.isEmpty()) append("Nenhuma interação registrada nesta sessão do processo.\n")
        for (entry in entries) append("#${entry.sequence} ${entry.time} ${entry.surface} ${entry.event}\n")
        append("UP não garante clique; OPEN_DISPATCHED não confirma que o app permaneceu aberto.\n")
    }
}

internal object LauncherInteractionTrace {
    private val history = LauncherInteractionHistory()
    fun record(event: LauncherInteractionHistory.Event, surface: LauncherInteractionHistory.Surface = LauncherInteractionHistory.Surface.NONE) =
        history.record(event, surface)
    fun snapshot() = history.snapshot()
}
