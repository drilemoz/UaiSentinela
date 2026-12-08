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
    fun clockStyle(): LauncherClockStyle {
        fun string(key: String, fallback: String) = runCatching { prefs.getString(key, fallback) ?: fallback }.getOrDefault(fallback)
        return LauncherClockStylePolicy.normalize(LauncherClockStyle(string("clock_font", "light"), string("clock_color", "auto"),
            string("clock_format", "system"), runCatching { prefs.getBoolean("clock_seconds", false) }.getOrDefault(false), string("clock_date", "long"), string("clock_model", "classic")))
    }
    fun setClockStyle(value: LauncherClockStyle) {
        val s = LauncherClockStylePolicy.normalize(value)
        prefs.edit().putString("clock_font", s.font).putString("clock_color", s.color)
            .putString("clock_format", s.format).putBoolean("clock_seconds", s.seconds).putString("clock_date", s.date).putString("clock_model", s.model).apply()
    }
    fun setClockVisible(visible: Boolean) { prefs.edit().putBoolean("clock_visible", visible).apply() }
}
