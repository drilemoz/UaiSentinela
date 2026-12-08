# Validação 1.0.525+525

Base: ZIP local 1.0.524+524, GitHub main 1.0.523+523, busca de ZIPs no Drive sem resultados. Nenhuma alteração remota. Preservados SDK 36, pacote, assinatura e workflow.

- 484 testes estáticos de launcher aprovados (480 anteriores e 4 novos).
- Consistência de versão e baseline aprovadas; User-Agent sincronizado.
- `tool/verify_project.sh` executado: após sincronização do User-Agent, atingiu limite de 25 segundos (124), sem falhas no trecho concluído. Validação integral pendente.
- Flutter/Dart e SDK Android não disponíveis: analyze, flutter test e APK pendentes no workflow.
- Os novos padrões de 64 dp não sobrescrevem tamanhos explicitamente salvos. A dimensão efetiva pode ser limitada pelo espaço disponível.
- Busca e Play Store mantêm ações existentes e alvos de toque de 48 dp. Ícone da loja usa o aplicativo instalado ou desenho vetorial local de reserva.
- Homologar no Moto G60: barra, contraste sobre papel de parede, toque e teclado, recentes instalados, ícone da loja, restauração dos padrões, grade/dock e navegação em diferentes densidades.
