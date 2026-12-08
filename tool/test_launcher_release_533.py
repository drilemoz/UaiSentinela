import hashlib
from pathlib import Path
import tempfile
import unittest
from tool.check_release_assets import ABIS, verify_assets

ROOT = Path(__file__).resolve().parents[1]

class Release533(unittest.TestCase):
    def test_release_assets(self):
        version = '1.0.533+533'
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            assets = []
            for abi in ABIS:
                path = folder / f'UaiSentinela-v{version}-{abi}.apk'
                data = abi.encode()
                path.write_bytes(data)
                assets.append(dict(name=path.name, state='uploaded', size=len(data), digest='sha256:'+hashlib.sha256(data).hexdigest()))
            release = dict(tag_name='v'+version, assets=assets)
            verify_assets(version, folder, release)
            for key, value in [('digest', None), ('size', 0), ('state', 'starter'), ('name', 'wrong.apk')]:
                with self.subTest(key=key):
                    broken = dict(assets[0], **{key: value})
                    with self.assertRaises(ValueError):
                        verify_assets(version, folder, dict(release, assets=[broken, *assets[1:]]))
            for bad in (assets[:-1], assets + assets[:1]):
                with self.assertRaises(ValueError):
                    verify_assets(version, folder, dict(release, assets=bad))
            with self.assertRaises(ValueError):
                verify_assets(version, folder, dict(release, tag_name='v1.0.532+532'))

    def test_published_release_is_not_overwritten(self):
        workflow = (ROOT/'.github/workflows/android-apk.yml').read_text()
        step = workflow.split('Publicar APKs na Release',1)[1].split('Disponibilizar APK',1)[0]
        self.assertIn('verify_uploaded\n              exit 0', step)
        self.assertIn('verify_uploaded\n          gh release edit "$TAG" --draft=false\n          verify_uploaded', step)
        self.assertEqual(step.count('--clobber'), 1)
        self.assertIn('gh api --paginate "repos/${GITHUB_REPOSITORY}/releases?per_page=100"', step)

    def test_native_mirrors(self):
        for source, dest in [('tool/android/launcher_home','android/app/src/main/kotlin/alsistemas/uaisentinela/launcher'),('tool/android/launcher/drawable','android/app/src/main/res/drawable')]:
            for file in (ROOT/source).iterdir():
                if file.is_file():
                    self.assertEqual(file.read_bytes(), (ROOT/dest/file.name).read_bytes(), file.name)
        for file in ('MainActivity.kt','UaiSentinelaUpdateInstaller.kt'):
            self.assertEqual((ROOT/'tool/android'/file).read_bytes(), (ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela'/file).read_bytes())
