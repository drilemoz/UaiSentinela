# Validação — 1.0.526+526

- Base: ZIP local 1.0.525+525 inspecionado. GitHub main retornou 1.0.523+523; pasta Uai Sentinela consultada no Drive sem arquivos.
- Versionamento: verificadores de consistência e sincronização aprovados.
- 487 testes estáticos do launcher aprovados, incluindo três novos contratos do relógio nativo. Quatro contratos históricos foram adaptados à nova demanda compartilhada de bateria e ao histórico da versão 525.
- Verificador integral iniciado, mas interrompido pelo limite de execução local de 25 segundos; não declarado aprovado.
- Flutter/Android SDK indisponíveis: analyze, flutter test, compilação e testes em aparelho pendentes.
- Homologação: tocar no relógio e no clima em modo desktop e convencional, verificar retorno à HOME, tema claro/escuro, cache offline, rolagem horizontal, atualização manual, AL Sistemas, bateria e fechamento ao pausar. Confirmar tempo de abertura no Moto G60.
- Atualização manual usa última localização consultada, permissões e provedor público elegível; respeita intervalo de tentativas. Se não houver cache, abrir Mapas para consulta/configuração.
