package alsistemas.uaisentinela.launcher

/** Unknown role or resolver status is not evidence that HOME can be finished. */
internal object LauncherHomePolicy {
    fun mayFinishPreview(homeSeen: Boolean, roleHeld: Boolean?, resolvedSelf: Boolean,
                         resolvedOther: Boolean): Boolean =
        !homeSeen && roleHeld == false && !resolvedSelf && resolvedOther
}
