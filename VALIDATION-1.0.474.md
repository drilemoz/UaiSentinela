# Validação Uai Sentinela 1.0.474+474

- Base exclusiva: ZIP 1.0.473, pubspec confirmado. README, CHANGELOG, ARCHITECTURE, AGENTS e relatórios recentes consultados. Não houve consulta nem alteração remota por solicitação de base exclusiva.
- 300 testes estáticos de launcher aprovados (295 anteriores, cinco novos); três contratos antigos atualizados para a troca intencional dos controles do relógio e contexto temático do redimensionador.
- Kotlin/JVM: 18 verificações da política de widgets, 22 da geometria do dock e 19 do redimensionamento externo, total 59. Não são testes Android nem de UI.
- check_version_sync.py, check_release_consistency.py e check_latest_baseline.py aprovados. verify_project.sh executado até limite de 25 s, exit 124; sem falhas observadas nas etapas concluídas. Flutter/Dart e SDK Android indisponíveis; analyze, flutter test, APK e aparelho não validados.
- 1.912 arquivos anteriores inalterados, 33 modificados, três novos, nenhum excluído. Cópias Kotlin espelhadas; workflow, manifestos, SDK 36 e dependências preservados. Integração AL Sistemas, permissões, protocolo e persistência dos widgets/dock/relógio não modificados; User-Agent de serviços de mapas apenas sincronizado com a versão.
- Limitações: relógio permanece na área de trabalho limpa e na página inicial; widget externo continua limitado a um, dock a quatro atalhos mais gaveta. O seletor de widget externo conserva seu motor original; sem nova busca de widgets nesta entrega. A visibilidade do relógio aplica imediatamente, os demais ajustes mantêm confirmação/salvamento. Testar tema claro/escuro, acessibilidade, fontes ampliadas, seleção e restauração em dispositivo.
- Próxima etapa: gestos e comportamento; progresso de implementação estimado em 57%, sem homologação.
