# Uai Sentinela 1.0.453+453 — Correção de compilação Kotlin do APK 34

- Corrigida a referência ao adaptador da HOME no clique de célula vazia.
- Utilizada a chamada nativa setStackFromBottom para manter a grade junto ao dock.
- Preservadas as opções de personalização e a integração existente.

Log APK 34: Flutter Analyze sem problemas e 742 testes Flutter aprovados no build anterior; compilação Kotlin falhou nas linhas 572 e 790. Dentro de GridView.apply, adapter resolve para ListAdapter, não AppsAdapter; qualificação explícita corrige o escopo. O setter Java setStackFromBottom(boolean) evita a propriedade Kotlin incorreta. As duas cópias nativas foram sincronizadas. Sem alterações em dependências, assinatura, workflow ou protocolo remoto. A entrega 453 é exclusivamente buildfix; a personalização das páginas fica para 454.

Base: ZIP local 1.0.452+452, GitHub main 1.0.451+451, buscas Drive vazias. Nenhuma alteração remota.
