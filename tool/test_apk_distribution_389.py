"""Exercise APK packaging with synthetic ZIPs, without requiring the Android SDK."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import textwrap
import unittest
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
WORKFLOW = (ROOT / '.github/workflows/android-apk.yml').read_text()
STEP = WORKFLOW.split('      - name: Nomear APKs e analisar tamanho\n', 1)[1]
SCRIPT = textwrap.dedent(STEP.split("<<'PY'\n", 1)[1].split('\n          PY', 1)[0])
ABIS = ('armeabi-v7a', 'arm64-v8a', 'x86_64')


class ApkDistributionTests(unittest.TestCase):
    def fixture(self, fault=None):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            model = b'x' * 3_000_000
            asset = root / 'assets/models/yolo26s.tflite'
            asset.parent.mkdir(parents=True)
            asset.write_bytes(model)
            apk_dir = root / 'build/app/outputs/apk/release'
            apk_dir.mkdir(parents=True)
            release_dir = root / 'build/release'
            release_dir.mkdir(parents=True)
            elements = []
            for abi in (*ABIS, 'universal'):
                if fault == 'missing' and abi == 'x86_64':
                    continue
                name = f'app-{abi}.apk'
                libs = ABIS if abi == 'universal' else (abi,)
                if fault == 'wrong-abi' and abi == 'arm64-v8a':
                    libs = ('arm64-v8a', 'x86_64')
                with ZipFile(apk_dir / name, 'w') as apk:
                    for lib in libs:
                        apk.writestr(f'lib/{lib}/libapp.so', b'fake')
                    apk.writestr('assets/flutter_assets/assets/models/yolo26s.tflite', model)
                elements.append(dict(outputFile=name, versionName='1.0.389', versionCode=388 if fault == 'version' else 389, filters=[] if abi == 'universal' else [dict(filterType='ABI', value=abi)]))
            if fault == 'duplicate':
                elements.append(elements[0])
            (apk_dir / 'output-metadata.json').write_text(json.dumps(dict(applicationId='alsistemas.uaisentinela', elements=elements)))
            result = subprocess.run([sys.executable, '-c', SCRIPT, '1.0.389+389', str(release_dir)], cwd=root, capture_output=True, text=True)
            return result, {p.name for p in release_dir.glob('*.apk')}

    def test_all_four_independent_outputs(self):
        result, names = self.fixture()
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(names, {f'UaiSentinela-v1.0.389+389-{abi}.apk' for abi in (*ABIS, 'universal')})

    def test_missing_duplicate_or_wrong_abi_or_version_refused(self):
        for fault in ('missing', 'duplicate', 'wrong-abi', 'version'):
            with self.subTest(fault=fault):
                self.assertNotEqual(self.fixture(fault)[0].returncode, 0)

    def test_actions_artifacts_and_release(self):
        for abi in (*ABIS, 'universal'):
            self.assertIn('path: build/release/UaiSentinela-v${{ steps.meta.outputs.full_version }}-' + abi + '.apk', WORKFLOW)
        self.assertNotIn('path: build/release/*.apk', WORKFLOW)
        self.assertNotIn('mode=test', WORKFLOW)
        self.assertIn('gh release create "$TAG" build/release/*.apk', WORKFLOW)
        self.assertIn('gh release edit "$TAG" --draft=false', WORKFLOW)


if __name__ == '__main__':
    unittest.main()
