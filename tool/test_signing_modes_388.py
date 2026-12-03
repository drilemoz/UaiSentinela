"""Exercita os modos de assinatura com keystores descartáveis locais."""
import base64
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import textwrap
import unittest

ROOT = Path(__file__).resolve().parents[1]
WORKFLOW = (ROOT / '.github/workflows/android-apk.yml').read_text()
STEP = WORKFLOW.split('      - name: Preparar assinatura release\n', 1)[1].split('      - name: Build APKs release', 1)[0]
SCRIPT = textwrap.dedent(STEP.split('        run: |\n', 1)[1])
KEYS = ('ANDROID_KEYSTORE_BASE64', 'ANDROID_KEYSTORE_PASSWORD', 'ANDROID_KEY_ALIAS', 'ANDROID_KEY_PASSWORD')


@unittest.skipUnless(all(shutil.which(x) for x in ('bash', 'keytool', 'openssl', 'base64')), 'ferramentas de assinatura indisponiveis')
class SigningModesTests(unittest.TestCase):
    def run_mode(self, values):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            env = dict(os.environ, **{key: '' for key in KEYS})
            env.update(values)
            env.update(RUNNER_TEMP=folder, GITHUB_ENV=str(root / 'env'), GITHUB_OUTPUT=str(root / 'output'))
            result = subprocess.run(['bash', '-c', SCRIPT], env=env, capture_output=True, timeout=30)
            mode = (root / 'output').read_text().strip() if (root / 'output').exists() else ''
            keyfile = root / 'uaisentinela-release.jks'
            payload = keyfile.read_bytes() if keyfile.exists() else b''
            return result.returncode, mode, payload

    def test_missing_all_refuses_temporary_key(self):
        code, mode, payload = self.run_mode({})
        self.assertNotEqual(code, 0)
        self.assertEqual((mode, payload), ('', b''))

    def test_partial_secrets_refused(self):
        code, mode, payload = self.run_mode({KEYS[1]: 'fixture-password'})
        self.assertNotEqual(code, 0)
        self.assertEqual((mode, payload), ('', b''))

    def test_invalid_key_refused(self):
        code, mode, _ = self.run_mode(dict(zip(KEYS, ('bm90IGEga2V5', 'fixture-password', 'fixture', 'fixture-password'))))
        self.assertNotEqual(code, 0)
        self.assertEqual(mode, '')

    def test_valid_permanent_key_and_wrong_key_password(self):
        with tempfile.TemporaryDirectory() as folder:
            path = Path(folder) / 'fixture.jks'
            subprocess.run(['keytool', '-genkeypair', '-noprompt', '-storetype', 'JKS', '-keystore', str(path), '-storepass', 'fixture-store', '-keypass', 'fixture-key', '-alias', 'fixture', '-keyalg', 'RSA', '-keysize', '2048', '-validity', '1', '-dname', 'CN=Fixture'], capture_output=True, check=True, timeout=30)
            original = path.read_bytes()
            values = dict(zip(KEYS, (base64.b64encode(original).decode(), 'fixture-store', 'fixture', 'fixture-key')))
            self.assertEqual(self.run_mode(values), (0, 'mode=release', original))
            values[KEYS[3]] = 'incorrect-key'
            code, mode, _ = self.run_mode(values)
            self.assertNotEqual(code, 0)
            self.assertEqual(mode, '')


if __name__ == '__main__':
    unittest.main()
