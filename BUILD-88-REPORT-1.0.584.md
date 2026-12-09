# Uai Sentinela — correção do build 88 — 1.0.584+584

## Diagnóstico
- Log `UaiSentinela-Android-APK-88-logs.zip`, `build/12_Analise estatica.txt`.
- 09/12/2026, 15:46:12 (Brasília): `use_null_aware_elements`, `lib/screens/clock_dashboard_screen.dart:170:13`.
- O CI usou Flutter 3.44.9; `flutter analyze --fatal-infos --fatal-warnings` retornou 1 por um único info. A verificação preventiva havia terminado sem erro. A compilação do APK não chegou a executar.

## Correção
`if (trailing != null) trailing,` → `?trailing,` no literal de lista de widgets. A sintaxe está disponível no SDK declarado (Dart >=3.12). Sem alteração do comportamento: o botão é incluído quando não nulo. A condição independente para a seta de navegação permanece intacta.

## Validação local
- Base: ZIP 1.0.583+583; GitHub main confirmado na mesma versão. Busca em duas contas Drive não retornou ZIP mais recente.
- 613 testes estáticos de launcher aprovados (7 na suíte direcionada, incluindo a nova regressão).
- Sincronização de versão, consistência da release, base de versionamento e contrato CI aprovados.
- Verificador integral: execução parcial, conclusão não confirmada nesta entrega.
- Flutter/Dart e SDK Android não disponíveis localmente; analyze, flutter test e compilação APK dependem do workflow.
- Sem mudanças no código Kotlin, nas dependências, SDK 36, assinatura ou workflow. Sem publicação remota.
- Nenhum arquivo da base eliminado.

## Próximo teste
Subir o ZIP 584 no fluxo usual e verificar que a análise estática passa. Depois, validar compilação e centrais no aparelho.
