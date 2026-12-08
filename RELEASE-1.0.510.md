# Uai Sentinela 1.0.510+510

## 1.0.510+510 — Mapas e correções do build 63

- Correção do teste preventivo de navegação do build 63, preservando os dois observadores.
- Widget opcional Mapas e localização abre o mapa compartilhado sem iniciar GPS na HOME.
- Bússola indisponível: orientação de reserva e suspensão de novas tentativas na sessão; HTTP 503: intervalo automático de dez minutos.
- Liberação do cache de pesquisa da gaveta sob pressão de memória em segundo plano.

[Notas](RELEASE-1.0.510.md) · [Validação](VALIDATION-1.0.510.md)

Base 509 local; GitHub main 508; Drive sem arquivos. Incidente da 502 exportado pela 505: processo cached, SIGKILL, trim 80, PSS 53.643 KiB; não comprova vazamento nem crash fatal. Redução de cache é mitigação, não garantia contra encerramento pelo Android.
