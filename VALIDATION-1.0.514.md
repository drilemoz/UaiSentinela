# Validação — Uai Sentinela 1.0.514+514

Base confirmada: ZIP local 1.0.513+513; GitHub main 1.0.511+511; consulta à pasta Drive sem arquivos retornados. Nenhuma alteração remota.

## Executado
- `python3 -m unittest discover -s tool -p 'test_launcher_*.py' -q`: 442 testes aprovados.
- Kotlin/JVM: sete programas isolados (LauncherWorkspace484Test: 18.761 verificações; LauncherGesture495Test: 14.224; LauncherModule441Test: 81; LauncherModuleRequestTest: 38; LauncherCatalog502Test: aprovado; LauncherModulesDrawer503Test e LauncherModulesWorkspace504Test: aprovados). São testes de políticas puras, não de eventos Android reais.
- `check_release_consistency.py`, `check_version_sync.py`, `check_latest_baseline.py`, `check_startup_news_420.py`: aprovados.
- `bash -n tool/verify_project.sh`: aprovado. Execução do verificador geral limitada a 25 s, retorno 124 por timeout; sem falhas registradas no trecho concluído. Não equivale a aprovação integral do workflow.
- Android SDK configurado em 36 (compileSdk e targetSdk); applicationId preservado. Arquivos nativos ativos e espelhos do bootstrap idênticos; 2.118 arquivos da base preservados, 4 novos. Sem credenciais adicionadas.

## Pendências de homologação
- Flutter analyze/test e build Android indisponíveis neste ambiente (sem SDK Flutter/Dart ou Android). Teste Dart de rota ampliado, mas não executado aqui.
- Moto G60: abrir o relógio nos dois modos, conferir hora e data, previsão horária após autorização de localização, bateria e data/hora do último envio local confirmado; retornar à HOME e verificar edição do relógio nas configurações.
- Pressionar ícones na HOME e gaveta, sem mover (menu após reconhecimento e janela de 180 ms), soltar (menu), mover antes do menu (arraste no modo desktop), usar Organizar e arrastar no dock; verificar toque rápido em apps distintos, rolagem e cancelamento por múltiplos dedos.
- Verificar popup durante atualização da lista, retorno do Android, e comparar nitidez de ícones com 511.
- AL Sistemas: o painel exibe o vínculo e a rede local; não comprova autenticação em tempo real nem envia relatório. Testar conexão pelo painel AL Sistemas existente. Clima utiliza o serviço de Mapas e não inicia consulta enquanto na HOME. Previsões indisponíveis ou antigas são indicadas.
