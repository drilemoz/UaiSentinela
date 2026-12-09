"""Wallpaper integration contracts; real compositor behavior requires Android."""
import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class Launcher424(unittest.TestCase):
    def test_wallpaper_system_surface_and_drawer(self):
        s=(L/'LauncherActivity.kt').read_text()
        s += (L/'LauncherWindowLayout.kt').read_text()
        for marker in ('window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))','window.setFormat(PixelFormat.TRANSLUCENT)','window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)','window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)','else design.backdrop()', 'appearance.desktop, appearance.systemWallpaper, drawer','private fun renderMode() {\n        renderWallpaper()'):
            self.assertIn(marker,s)
        for marker in ('WallpaperManager.getDrawable','getWallpaperFile','BitmapFactory.decode'):
            self.assertNotIn(marker,s)
    def test_readability_and_dock(self):
        s=(L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherDockRenderer.kt').read_text()
        for marker in ('if (wallpaperVisible) Color.WHITE else normalColor','view.setShadowLayer','else view.setShadowLayer(0f','!visible && !design.dark','wallpaperLabel(this, design.text)','LauncherWallpaperPolicy.dockColor()','if (!appearance.dockBackground) null'):
            self.assertIn(marker,s)
        self.assertGreaterEqual(s.count('wallpaperLabel(this, design.text)'),3)
    def test_preferences_and_dialog(self):
        a=(L/'LauncherAppearance.kt').read_text();d=(L/'LauncherAppearanceDialog.kt').read_text()
        for marker in ('val systemWallpaper: Boolean = true','getBoolean("systemWallpaper", true)','putBoolean("systemWallpaper", systemWallpaper)','putInt("wallpaperShade", wallpaperShade)','LauncherWallpaperPolicy.normalize'):
            self.assertIn(marker,a)
        for marker in ('wallpaper.isChecked','shades[shade.selectedItemPosition]','current.wallpaperShade','setNegativeButton("Cancelar", null)'):
            self.assertIn(marker,d)
    def test_picker_is_user_initiated(self):
        s=(L/'LauncherActivity.kt').read_text()
        self.assertIn('launchSafely(Intent(Intent.ACTION_SET_WALLPAPER)',s)
        self.assertIn('6 -> openWallpaperPicker()',s)
        self.assertIn('15 -> openWallpaperPicker()',s)
        manifest=(R/'android/app/src/main/AndroidManifest.xml').read_text()
        self.assertNotIn('android.permission.SET_WALLPAPER',manifest)
    def test_history_and_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'tool/android/launcher_home'/p.name).read_bytes())
        self.assertEqual((R/'lib/screens/app_info_history_panels.dart').read_text().count('_release424,\n  _release423,'),2)
