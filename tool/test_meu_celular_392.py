import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
MODULE = ROOT / 'lib/modules/meu_celular'
class RemoteBatteryContracts(unittest.TestCase):
    def test_crypto_template(self):
        name = 'meucelular/TelemetryCrypto.kt'
        self.assertEqual((ROOT/'tool/android'/name).read_bytes(), (ROOT/'android/app/src/main/kotlin/alsistemas/uaisentinela'/name).read_bytes())
    def test_private_protocol(self):
        s = (MODULE/'lan_telemetry.dart').read_text()
        for item in ['isPrivateIpv4', 'Random.secure()', '_secret(32)', 'HttpServer.bind(InternetAddress(host)', 'followRedirects = false', "raw['challenge'] != challenge", 'request.contentLength > _maxPacket', 'server?.close(force: true)']:
            self.assertIn(item, s)
    def test_consent_and_lifecycle(self):
        s = (MODULE/'remote_battery_screen.dart').read_text()
        for item in ['Autorizar compartilhamento','Encerrar compartilhamento','state == AppLifecycleState.resumed','myPhoneShareStop', 'Duration(seconds: 5)', 'Últimos dados recebidos']:
            self.assertIn(item,s)
    def test_scanner_compatible(self):
        s = (ROOT/'lib/screens/phone_pairing_scanner_screen.dart').read_text()
        for item in ['this.battery = false','TelemetryPair.decode(raw)','RemoteCameraPairingService.decode(raw)']:
            self.assertIn(item,s)
if __name__ == '__main__': unittest.main()
