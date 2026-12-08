package alsistemas.uaisentinela.launcher

/** Local state machine; IDs are allocated and validated by the Android host. */
internal object LauncherExternalWidgetPolicy {
    const val HOST_ID = 41901
    const val REQUEST_BIND = 4191
    const val REQUEST_CONFIG = 4192
    const val NONE = -1
    const val MIN_HEIGHT = 64
    const val MAX_HEIGHT = 480
    enum class Stage { NONE, BIND, CONFIG }
    data class State(val active: Int = NONE, val pending: Int = NONE,
        val stage: Stage = Stage.NONE, val provider: String = "", val height: Int = 180,
        val page: Int = ALL_PAGES, val widthPercent: Int = 100, val alignment: String = "center", val cell: LauncherWidgetGridPolicy.Cell? = null) {
        fun valid(): Boolean = (cell == null || (active > 0 && page != ALL_PAGES && cell.valid())) && height in MIN_HEIGHT..MAX_HEIGHT &&
            page in ALL_PAGES until LauncherPagePolicy.MAX_PAGES && widthPercent in 25..100 && alignment in ALIGNMENTS &&
            (active == NONE || active > 0) && (pending == NONE || pending > 0) &&
            !(active > 0 && pending > 0) &&
            ((pending > 0) == (stage != Stage.NONE)) &&
            ((active > 0 || pending > 0) == provider.isNotBlank())
    }
    fun height(value: Int) = value.coerceIn(MIN_HEIGHT, MAX_HEIGHT)
    data class HeightBounds(val minimum: Int, val maximum: Int, val initial: Int) {
        fun clamp(value: Int) = value.coerceIn(minimum, maximum)
        val adjustable: Boolean get() = maximum > minimum
    }
    /** Input dimensions already converted from provider pixels to dp. */
    fun heightBounds(defaultHeight: Int, minimumResize: Int, maximumResize: Int,
        vertical: Boolean): HeightBounds {
        val initial = height(if (defaultHeight > 0) defaultHeight else 180)
        if (!vertical) return HeightBounds(initial, initial, initial)
        val minimum = if (minimumResize in 1..defaultHeight) height(minimumResize) else initial
        val maximum = if (maximumResize > 0 && maximumResize >= defaultHeight)
            height(maximumResize).coerceAtLeast(initial) else MAX_HEIGHT
        return HeightBounds(minimum, maximum, initial)
    }
    fun accepts(state: State, request: Int, returnedId: Int?): Boolean =
        state.valid() && state.pending > 0 &&
            (returnedId == null || returnedId == state.pending) &&
            ((request == REQUEST_BIND && state.stage == Stage.BIND) ||
             (request == REQUEST_CONFIG && state.stage == Stage.CONFIG))
    enum class ResultAction { IGNORE, CANCEL, ADVANCE }
    fun resultAction(state: State, request: Int, returnedId: Int?, success: Boolean): ResultAction =
        if (!accepts(state, request, returnedId)) ResultAction.IGNORE
        else if (success) ResultAction.ADVANCE else ResultAction.CANCEL
    /** Preserve one host view per known ID/provider across position and size changes. */
    fun reuseView(previousProvider: String?, currentProvider: String?, hasView: Boolean): Boolean =
        hasView && previousProvider != null && previousProvider == currentProvider
    fun activate(state: State): State {
        require(state.valid() && state.pending > 0)
        return state.copy(active = state.pending, pending = NONE, stage = Stage.NONE)
    }
    fun orphans(owned: IntArray, state: State): List<Int> =
        owned.filter { it > 0 && it != state.active && it != state.pending }.distinct()
    const val ALL_PAGES = -1
    val ALIGNMENTS = setOf("start", "center", "end")
    fun effectivePage(page: Int, count: Int) = if (page == ALL_PAGES) ALL_PAGES else LauncherPagePolicy.selected(page, count)
    fun visible(record: State, page: Int, count: Int) = record.page == ALL_PAGES || effectivePage(record.page, count) == LauncherPagePolicy.selected(page, count)
    /** Width in dp: available space is the hard upper bound, even on narrow windows. */
    fun widthFor(available: Int, percent: Int, minimum: Int, maximum: Int, horizontal: Boolean): Int {
        if (available <= 0) return 0
        if (!horizontal) return available
        val low = minimum.coerceIn(1, available)
        val high = if (maximum > 0) maximum.coerceIn(low, available) else available
        return ((available.toLong() * percent.coerceIn(25, 100) + 50) / 100).toInt().coerceIn(low, high)
    }
    const val MAX_WIDGETS = 4
    data class Collection(val widgets: List<State> = emptyList(), val transaction: State = State()) {
        fun valid(): Boolean = widgets.size <= MAX_WIDGETS &&
            widgets.all { it.valid() && it.active > 0 } &&
            widgets.map { it.active }.distinct().size == widgets.size &&
            transaction.valid() && transaction.active == NONE &&
            (transaction.pending == NONE || (widgets.size < MAX_WIDGETS && widgets.none { it.active == transaction.pending }))
        fun canAdd() = valid() && widgets.size < MAX_WIDGETS && transaction.pending == NONE
        fun record(id: Int) = widgets.firstOrNull { it.active == id }
        fun complete(): Collection = copy(widgets = widgets + activate(transaction), transaction = State()).also { require(it.valid()) }
        fun remove(id: Int) = copy(widgets = widgets.filterNot { it.active == id })
        fun resize(id: Int, height: Int) = copy(widgets = widgets.map { if (it.active == id) it.copy(height = LauncherExternalWidgetPolicy.height(height)) else it })
        fun place(id: Int, page: Int, widthPercent: Int, alignment: String): Collection = copy(widgets = widgets.map {
            if (it.active == id) it.copy(page = page.coerceIn(ALL_PAGES, LauncherPagePolicy.MAX_PAGES - 1),
                widthPercent = widthPercent.coerceIn(25, 100), alignment = alignment.takeIf { value -> value in ALIGNMENTS } ?: "center", cell = null) else it
        })
        fun placeCell(id: Int, page: Int, cell: LauncherWidgetGridPolicy.Cell?): Collection = copy(widgets = widgets.map {
            if (it.active == id) it.copy(page = if (cell == null) it.page else page, cell = cell) else it
        })
        fun move(id: Int, delta: Int): Collection {
            val from = widgets.indexOfFirst { it.active == id }
            if (from < 0 || delta !in listOf(-1, 1)) return this
            val to = from + delta
            if (to !in widgets.indices) return this
            return copy(widgets = widgets.toMutableList().apply { add(to, removeAt(from)) })
        }
    }
    fun migrate(state: State): Collection {
        require(state.valid())
        return if (state.active > 0) Collection(listOf(state)) else Collection(transaction = state)
    }
    fun orphans(owned: IntArray, collection: Collection): List<Int> =
        if (!collection.valid()) emptyList() else owned.filter { id -> id > 0 &&
            id != collection.transaction.pending && collection.widgets.none { it.active == id } }.distinct()
}
