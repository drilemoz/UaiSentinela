import unittest
from pathlib import Path
R = Path(__file__).resolve().parents[1]
L = R/'tool/android/launcher_home'
A = R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'
class IconRaster511(unittest.TestCase):
    def test_raster_is_per_physical_size(self):
        s = (L/'LauncherIcons.kt').read_text()
        for marker in ('RasterKey(val component: ComponentName, val pixels: Int)', 'LruCache<RasterKey, Bitmap>', 'old.pixels == side', 'loadBitmap(component, side)', 'cache.get(key)', 'cache.put(key, bitmap)', 'result.density = Bitmap.DENSITY_NONE', 'LauncherIconRasterPolicy.fit(', 'drawable.setFilterBitmap(true)', 'view.drawable?.setFilterBitmap(true)'):
            self.assertIn(marker,s)
        self.assertNotIn('Bitmap.createBitmap(pixels, pixels',s)
    def test_native_resource_resolution(self):
        s = (L/'LauncherIconPack.kt').read_text()
        for marker in ('inScaled = false','inJustDecodeBounds = true','res.openRawResource(id)', 'LauncherIconRasterPolicy.sampleSize', 'bitmap.density = Bitmap.DENSITY_NONE', 'path.endsWith(".9.png")', 'res.getDrawable(id, null)'):
            self.assertIn(marker,s)
    def test_all_surfaces(self):
        s = (L/'LauncherActivity.kt').read_text() + '\n' + (L/'LauncherAppsAdapter.kt').read_text() + '\n' + (L/'LauncherDockRenderer.kt').read_text()
        for marker in ('icons.bind(image, app.component, renderedIcon)', 'icons.bind(image, component, dp(19))', 'view.width - view.paddingLeft - view.paddingRight', 'view.height - view.paddingTop - view.paddingBottom', 'icons.bind(view as ImageView, app.component, side)', 'LauncherIconRasterPolicy.size(dp(appearance.drawerIconSize))'):
            self.assertIn(marker,s)
    def test_personal_image_lossless_bounded(self):
        s = (L/'LauncherIconOverrides.kt').read_text()
        p = (L/'LauncherIconOverridePolicy.kt').read_text()
        for marker in ('if (size.first != info.size.width || size.second != info.size.height)', 'Bitmap.CompressFormat.PNG', 'inScaled = false','bitmap.density = Bitmap.DENSITY_NONE'):
            self.assertIn(marker,s)
        self.assertIn('IMAGE_SIZE = 512',p)
        self.assertIn('MAX_IMAGE_BYTES = 1_200_000',p)
    def test_mirror(self):
        for f in L.glob('*.kt'):
            self.assertEqual(f.read_bytes(), (A/f.name).read_bytes())
