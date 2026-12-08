# Validação 1.0.513+513 — 08/12/2026

- Base local ZIP 512 conferida pelo pubspec; GitHub main 511; pasta Drive consultada sem arquivos retornados. Nenhuma modificação remota.
- 438 testes estáticos do launcher aprovados (quatro novos), incluindo espelhos Kotlin e preservação dos contratos anteriores. O contrato de quantidade de atalhos foi atualizado de sete para oito entradas com `module_`; o limite de quatro atalhos selecionados não mudou.
- Kotlin/JVM: 48 verificações da configuração de widgets, 36 verificações de módulos e teste de catálogo aprovados. Verificações de versão, novidades e baseline aprovadas.
- `tool/verify_project.sh` executado por 18 s e interrompido por timeout (124), sem falhas registradas no trecho concluído. Não equivale a aprovação integral.
- Flutter e Android SDK indisponíveis: `flutter analyze`, `flutter test`, compilação Android e homologação no aparelho pendentes.
- Widgets passivos de Câmeras e Monitoramento e atalho rápido Monitoramento encaminham aos destinos existentes. Na HOME não há consulta a câmeras, captura, análise ou serviço novo. Ao abrir a central, as sondagens existentes continuam funcionando; a tela Monitoramento exige conexão explícita para abrir o vídeo. O descarte da central impede criação tardia de temporizador, mas não cancela sondagem que já começou.
- Teste manual recomendado: ativar Câmeras ou Monitoramento em Widgets e atalhos; confirmar funcionamento em HOME normal e desktop, ocultação na gaveta, retorno à HOME, ajuste da análise por IA e ausência de captura automática. Abrir/fechar rapidamente a central durante uma sondagem; verificar que não resta temporizador periódico. Confirmar backup/restauração de seleção, quatro atalhos máximos e preservação de Uai Glass.
- SDK 36, identidade, assinatura, permissões e workflow preservados. Nenhum arquivo da base removido. ZIP verificado por CRC e comparação da lista de arquivos.
