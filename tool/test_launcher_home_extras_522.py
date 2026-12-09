import unittest
from pathlib import Path
R=Path(__file__).resolve().parents[1]
L=R/'tool/android/launcher_home'
class HomeExtras522(unittest.TestCase):
    def test_recent_search_preserves_catalog(self):
        s=(L/'LauncherActivity.kt').read_text() + (L/'LauncherDrawerController.kt').read_text()
        for token in ('homeRecentSearch && searchExpanded && query.isBlank()', 'sortedByDescending(installedAt)','distinctBy(packageName).take(8)','if (!searchExpanded) homeRecentSearch = false','com.android.vending'):
            self.assertIn(token,s)
        self.assertIn('firstInstallTime',(L/'LauncherApps.kt').read_text())
    def test_shared_cache_and_lifecycle(self):
        a=(L/'LauncherActivity.kt').read_text(); n=(L/'LauncherWeatherCache.kt').read_text(); d=(R/'lib/services/map_weather_service.dart').read_text()
        for x in ('stopHomeWeather()', 'weatherWorker.shutdownNow()', 'ticket == weatherGeneration', 'if (active && weatherVisible())', 'handler.postDelayed(weatherTick, 60_000L)'): self.assertIn(x,a)
        for x in ('map_weather_cache.json','launcher_weather_public.enabled','ATOMIC_MOVE','ACCESS_COARSE_LOCATION','NET_CAPABILITY_VALIDATED','forecast_hours=48&timezone=GMT','dataSaverEnabled'): self.assertIn(x,n)
        for x in ('map_weather_cache.json','launcher_weather_public.enabled',"_providerHost == 'api.open-meteo.com' && _providerApiKey.isEmpty",'loaded.updatedAt.isAfter(_onlineCache!.updatedAt)'): self.assertIn(x,d)
        self.assertNotIn('LocationManager',n)
    def test_native_mirrors(self):
        for p in L.glob('*.kt'):
            self.assertEqual(p.read_bytes(),(R/'android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'/p.name).read_bytes())
    def test_cache_visible_in_clock(self):
        s=(R/'lib/screens/clock_dashboard_screen.dart').read_text()
        self.assertIn('reloadLocalCache()',s)
        self.assertIn('Última localização consultada:',s)
        self.assertIn('cached.updatedAt',s)
