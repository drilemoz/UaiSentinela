package alsistemas.uaisentinela.meucelular

/** Only an explicitly authorized continuous monitor may be recreated by Android. */
internal object BatteryWatchPolicy {
    enum class Start { STOP, CONTINUOUS, TEST, IGNORE }
    fun decide(stop: Boolean, restarted: Boolean, test: Boolean, requested: Boolean, active: Boolean): Start = when {
        stop -> Start.STOP
        active -> Start.IGNORE
        test && !restarted && !requested -> Start.TEST
        !test && requested -> Start.CONTINUOUS
        else -> Start.IGNORE
    }
    fun sticky(continuous: Boolean, requested: Boolean, visible: Boolean) = continuous && requested && visible
}
