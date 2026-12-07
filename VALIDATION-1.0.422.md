# Validação 1.0.422+422

Base local 1.0.421+421; GitHub main consultado: 1.0.420+420; Drive sem resultados. Nenhum commit, upload ou exclusão remota realizado.

- 97 testes direcionados (launcher, contrato de startup 420, atualização GitHub e versionamento) aprovados. Testes 405, 409 e 421 atualizados para contratos intencionalmente alterados, sem desativar checagens; 6 novos testes 422.
- check_release_consistency.py, check_version_sync.py, check_latest_baseline.py, check_ci_contract.py, check_import_targets.py e sintaxe bash aprovados.
- tool/verify_project.sh executado por 15 segundos; saída 124 por limite, sem falha observada até a interrupção. Não equivale à aprovação integral.
- SDK 36, dependências e workflow preservados. Manifesto ativo e espelho sincronizados; filtros HOME e LAUNCHER separados, consulta HOME adicionada sem nova permissão. MainActivity preservada para módulos/notificações; atalhos antigos do Android que apontam diretamente para ela podem continuar abrindo Flutter.
- Sem SDK Android/Flutter local: compilação, flutter analyze/test e teste em aparelho pendentes. Testar gesto HOME com outro launcher escolhido e com Sentinela escolhido; voltar na HOME, drawer, ícone novo, ícone interno Sentinela, widgets existentes, modo painel e rotação. A resolução HOME é diagnóstico local, não garantia de comportamento em ROM específica. A seleção permanece sob controle do usuário.
- Área limpa não apaga preferências. O painel antigo continua opcional; o fundo ainda é o degradê anterior. Grade sequencial e gestos limitados; papel de parede e posicionamento livre pendentes. Toque prolongado em área vazia deve ser verificado em aparelho; engrenagem inferior é alternativa explícita.
