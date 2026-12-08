# Uai Sentinela 1.0.512+512

## 1.0.512+512 — Planejamento de viagens na HOME

- Widget opcional Planejamento de viagem abre o editor e a biblioteca compartilhada pelo launcher.
- Acesso às rotas, etapas e viagens salvas sem iniciar GPS, rede ou carregar arquivos de viagem na HOME.
- Integração reutiliza o catálogo, a navegação e as preferências existentes, sem novos serviços ou permissões.
- Preservadas a renderização dos ícones da 511 e as configurações dos demais widgets.

[Notas](RELEASE-1.0.512.md) · [Validação](VALIDATION-1.0.512.md)

Base ZIP local 511, GitHub main 511; pasta Drive consultada sem arquivos.

Ative em Widgets e atalhos → Conteúdo → Planejamento de viagem → Salvar. O widget é uma entrada passiva, sem contadores ou duplicação da biblioteca. O toque usa LauncherModule.TRIPS e a rota Flutter existente; a biblioteca só é carregada no planejador. Atalhos de Mapas, energia, memória e demais módulos continuam disponíveis. Próxima etapa: câmeras e monitoramento.
