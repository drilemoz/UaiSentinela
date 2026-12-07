# Validação Uai Sentinela 1.0.482+482

Base exclusiva: ZIP local 1.0.481+481, confirmado no pubspec. AGENTS, README, ARCHITECTURE, CHANGELOG e notas/validação anteriores consultados. Sem consulta remota ou alteração de servidor.

## Implementação
- Margens laterais e verticais simétricas independentes: Automático (-1), 0, 2, 4, 6, 8, 12, 16, 20, 24 dp. Automático mantém 4 dp laterais e 6/10 dp verticais. Não altera painel ou gaveta; preserva insets de barras, recortes e teclado, inclusive em 0 dp.
- Editor HOME usa os seletores compartilhados, com ajuda e desativação quando área de trabalho limpa estiver desligada. Salvar aplica as preferências; cancelar não grava. A restauração HOME inclui as margens sem apagar outras seções.
- Margens aplicadas à raiz da área de trabalho, portanto grade, dock e relógio usam a mesma área útil; cálculo medido da grade e editor do relógio continuam existentes. Não grava novas posições de atalhos.
- Backup permite e valida apenas os valores previstos. Backup antigo sem chaves volta ao automático. Versões antigas podem rejeitar novos backups com essas chaves; esquema permanece 1. Sem alteração na integração AL Sistemas, permissões, dependências ou workflow.

## Testes efetivos
- 333 testes estáticos do launcher (3 novos); 330 contratos anteriores mantidos.
- 634 verificações Kotlin/JVM de margens e backup, inclusive valores inválidos e isolamento da gaveta/painel; 20 verificações Kotlin/JVM de restauração por seção com valores de margens não padrão, compilando modelo com stub Android (não executa SharedPreferences real).
- Versionamento, consistência, novidades e inicialização aprovados.
- Verificador integral executado com limite de 25 s, interrompido (124), 11 grupos OK até interrupção; sem falhas observadas nas etapas concluídas. Não equivale a aprovação integral.
- Flutter e Android SDK indisponíveis: analyze, testes Flutter, compilação APK e teste em aparelho pendentes. Sem medição de desempenho, captura real da nova interface ou validação de backup em Android.

## Homologação
Instalar sobre 1.0.481; conferir margens Automático, 0, 4 e 24 dp, rotação, recortes, fontes ampliadas, HOME e dock, prévia do relógio, gaveta com oito fileiras, restauração isolada e backup de ida/volta. Ajustes são simétricos e afetam toda a HOME; não são margens independentes por lado. Próxima etapa sugerida: redimensionamento direto do relógio em modo de edição da HOME.
