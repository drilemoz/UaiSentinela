package alsistemas.uaisentinela.launcher

/** Local state machine; IDs are allocated and validated by the Android host. */
internal object LauncherExternalWidgetPolicy {
    const val HOST_ID = 41901
    const val REQUEST_BIND = 4191
    const val REQUEST_CONFIG = 4192
    const val NONE = -1
    enum class Stage { NONE, BIND, CONFIG }
    data class State(val active: Int = NONE, val pending: Int = NONE,
        val stage: Stage = Stage.NONE, val provider: String = "", val height: Int = 180) {
        fun valid(): Boolean = height in 120..300 &&
            (active == NONE || active > 0) && (pending == NONE || pending > 0) &&
            !(active > 0 && pending > 0) &&
            ((pending > 0) == (stage != Stage.NONE)) &&
            ((active > 0 || pending > 0) == provider.isNotBlank())
    }
    fun height(value: Int) = value.coerceIn(120, 300)
    fun accepts(state: State, request: Int, returnedId: Int?): Boolean =
        state.valid() && state.pending > 0 &&
            (returnedId == null || returnedId == state.pending) &&
            ((request == REQUEST_BIND && state.stage == Stage.BIND) ||
             (request == REQUEST_CONFIG && state.stage == Stage.CONFIG))
    fun activate(state: State): State {
        require(state.valid() && state.pending > 0)
        return state.copy(active = state.pending, pending = NONE, stage = Stage.NONE)
    }
    fun orphans(owned: IntArray, state: State): List<Int> =
        owned.filter { it > 0 && it != state.active && it != state.pending }.distinct()
}
