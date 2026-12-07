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
    private fun clockInt(key: String, fallback: Int): Int = try { prefs.getInt(key, fallback) }
        catch (error: ClassCastException) { AppDiagnostics.launcherFailure("clockPreference", error); fallback }
    fun clockConfig() = LauncherClockPolicy.normalize(clockInt("clock_x", 500), clockInt("clock_y", 0), clockInt("clock_size", 64))
    fun setClockConfig(value: LauncherClockConfig) {
        val c = LauncherClockPolicy.normalize(value.x, value.y, value.size)
        prefs.edit().putInt("clock_x", c.x).putInt("clock_y", c.y).putInt("clock_size", c.size).apply()
    }
    fun setClockVisible(visible: Boolean) { prefs.edit().putBoolean("clock_visible", visible).apply() }
}
