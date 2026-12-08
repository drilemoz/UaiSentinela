# Uai Sentinela 1.0.502+502

Base: ZIP local 1.0.501 corrigido, metadados confirmados.

- Catálogo de 14 destinos do Sentinela organizado por categorias, com descrições e ícones no menu do launcher.
- Atalho para conectar ao monitoramento existente, sem iniciar captura ou análise automaticamente pelo catálogo.
- Energia rápida e AL Sistemas reutilizam as centrais nativas; os atalhos e identificadores anteriores são preservados.

## Arquitetura

`LauncherModuleCatalog` organiza 12 destinos Flutter e dois nativos. `ModuleEntry` diferencia destinos por tipo; o menu usa os componentes visuais existentes e a ponte com confirmação e TTL permanece inalterada. O novo destino `monitor` abre `MonitorConnectScreen`, que carrega preferências; a conexão depende de ações do usuário. Os IDs antigos e o limite de quatro atalhos rápidos não mudam. A gaveta e a HOME não recebem ícones automaticamente nesta etapa. Nenhum serviço ou permissão novo foi adicionado.
