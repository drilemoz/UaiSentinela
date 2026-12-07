package alsistemas.uaisentinela.launcher

import android.content.ComponentName
import alsistemas.uaisentinela.AppDiagnostics
import android.content.Context

internal class LauncherNames(context: Context) {
    private val prefs = context.getSharedPreferences("launcher_names", Context.MODE_PRIVATE)
    fun label(app: LauncherApp): String = LauncherNamePolicy.normalize(runCatching {
        prefs.getString("name:" + app.component.flattenToString(), null)
    }.getOrNull()) ?: app.label
    fun set(component: ComponentName, value: String?) {
        val key = "name:" + component.flattenToString()
        val name = LauncherNamePolicy.normalize(value)
        val edit = prefs.edit()
        if (name == null) edit.remove(key) else edit.putString(key, name)
        edit.apply()
    }
    fun clockVisible() = try { prefs.getBoolean("clock_visible", true) }
        catch (error: ClassCastException) { AppDiagnostics.launcherFailure("clockPreference", error); true }
    fun setClockVisible(visible: Boolean) { prefs.edit().putBoolean("clock_visible", visible).apply() }
}
