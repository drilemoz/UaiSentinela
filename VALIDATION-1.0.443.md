# Validação 1.0.443+443

Base: ZIP local 1.0.442+442; GitHub main 1.0.440+440; consultas às duas conexões Drive sem resultados. Nenhuma alteração remota.

- 179 testes estáticos do launcher aprovados (incluindo 4 novos; 2 contratos antigos adequados à unificação de tema).
- 41 verificações Kotlin/JVM de SharedAppearancePolicy aprovadas.
- 17 testes complementares de atualização, novidades e consistência aprovados.
- Verificadores de versão, consistência, base e CI aprovados.
- `tool/verify_project.sh`: interrompido pelo timeout de 15 s (124), sem falhas reportadas até a interrupção. Não representa aprovação integral.
- Flutter e Android SDK indisponíveis: analyze, flutter test, compilação e testes em aparelho pendentes.

## Roteiro físico

1. Atualizar sobre 442 sem desinstalar. Verificar dock, atalhos, relógio, widgets e grade.
2. Abrir Configurações do launcher > Aparência > Tema e cores gerais. Alternar sistema, claro, escuro e as quatro cores. Voltar à HOME e conferir cor e tema; conferir os módulos Flutter.
3. Alterar várias cores rapidamente, retornar à HOME, reabrir o Sentinela e reiniciar o aparelho. Conferir que o último valor persistido prevalece; a atualização na HOME ocorre na próxima retomada após a gravação.
4. Restaurar só a aparência da HOME: não alterar tema geral, favoritos ou dock. Restaurar backup antigo: a chave theme é aceita mas não determina a renderização. A migração do backup geral fica para 444.
5. Alternar tema do Android no modo sistema. Testar widgets de terceiros e contraste; controles Material Android e widgets externos podem usar cores próprias.
6. Abrir e minimizar ChatGPT. Não há confirmação de correção do desaparecimento dos recentes.
