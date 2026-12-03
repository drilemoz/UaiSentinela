# Validação Uai Sentinela 1.0.393+393

Base: ZIP local 1.0.392. Implementação parcial da etapa de segundo plano: serviço local, alertas, retry de sessão LAN na tela ativa. Não foram modificados os secrets, o workflow de APK ou o identificador Android.

Executados: 21 testes Python de contratos dos módulos 390–393 e distribuição 389; nove verificações Kotlin da política de alertas; validação de versão e baseline; cinco testes de contratos 393 repetidos após proteção de visibilidade da notificação.

Limites: não há SDK Flutter/Android instalado no ambiente; compilação, analyze, execução dos testes Dart, teste real de notificação/serviço e comunicação entre aparelhos não realizados. O intervalo de 15 s não é garantido em suspensão profunda; não foi adicionado wakelock. O laboratório e o compartilhamento LAN ainda se encerram ao sair da tela ou colocar em segundo plano. Não há rastreamento GPS novo, envio de dados ou sincronização online. O repositório remoto não foi alterado nem comparado. O verificador integral não foi executado.
