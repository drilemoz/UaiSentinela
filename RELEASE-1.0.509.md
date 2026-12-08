# Uai Sentinela 1.0.509+509

## 1.0.509+509 — Recursos compartilhados do celular

- Widget de memória e armazenamento mostra percentual em uso, espaço livre e capacidade total.
- Toque em Memória e armazenamento para abrir Meu celular; Tempo ligado abre Saúde do sistema.
- Leituras compartilhadas são renovadas ao retornar à HOME, sem novos serviços ou temporizadores.

[Notas](RELEASE-1.0.509.md) · [Validação](VALIDATION-1.0.509.md)

## Arquitetura

LauncherWidgetStrip mantém a amostra de SharedDeviceResources e a cadência de 30 segundos; LauncherResourceReading calcula o percentual em uso (total menos disponível) e trata valores ausentes/inválidos. O widget abre a rota DEVICE existente. Tempo ligado abre HEALTH. Retorno à HOME invalida apenas o prazo da leitura do widget. Nenhum serviço, permissão ou coleta remota adicional.

Base ZIP 508; GitHub main 505; pasta Drive consultada sem arquivos.
