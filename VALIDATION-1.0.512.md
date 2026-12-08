# Validação 1.0.512+512 — 08/12/2026

- Base local 1.0.511+511 confirmada pelo pubspec.yaml; GitHub main também 511; pasta Drive consultada, sem arquivos encontrados. Nenhuma alteração remota.
- 434 testes estáticos do launcher aprovados, quatro novos contratos da integração de viagens.
- 36 verificações Kotlin/JVM de LauncherWidgetPolicy aprovadas, incluindo persistência do novo widget, identidade do catálogo, compatibilidade dos IDs e atalhos.
- 49 testes estáticos específicos do planejamento de viagens e 4 da biblioteca unificada aprovados.
- check_release_consistency.py, check_version_sync.py, check_latest_baseline.py aprovados.
- Verificador geral tool/verify_project.sh interrompido pelo limite de 15 segundos (exit 124); sem falhas no trecho executado. Não equivale a aprovação integral.
- Flutter e Android SDK indisponíveis no ambiente: analyze, flutter test, compilação Android e teste no aparelho pendentes.
- Widget passivo: abre o planejador existente via LauncherModule.TRIPS; sem leitura de biblioteca, cálculo de rotas, GPS, rede ou temporizador na HOME. Não exibe estatísticas das viagens nem cria um segundo editor. Preserva o comportamento de deduplicação de navegação da 507.
- Teste manual: ativar em Widgets e atalhos → Conteúdo → Planejamento de viagem → Salvar. Conferir visualização na HOME normal e desktop, ocultação na gaveta, retorno da tela do planejador, acesso às viagens salvas e backup/restauração da seleção. Testar acesso via gaveta e widget com planejador já aberto. Conferir ausência de GPS/consultas adicionais enquanto somente HOME estiver visível. Revalidar Uai Glass da 511.
- SDK 36, pacote, assinatura, permissões, workflow e renderização dos ícones preservados. Espelhos ativos verificados. Nenhum arquivo da base removido. ZIP completo validado por CRC e comparação da lista de arquivos.
