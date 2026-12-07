# Uai Sentinela 1.0.465

## 1.0.465+465 — Histórico técnico e diagnóstico

- Histórico opcional, desmarcado por padrão em envios manuais e nas autorizações periódicas anteriores. Requer bateria básica ou recursos; contrato `healthHistory: {consent: true}`. O servidor AL Sistemas 3.0.87 mantém até 50 amostras dos últimos sete dias, de percentual/temperatura da bateria e percentual usado de RAM/armazenamento, sem histórico de localização, rede ou inventário. Omissão em relatório novo limpa o histórico; omissão de uma fonte limpa suas métricas anteriores. Desativação local não apaga dados já enviados; enviar sem histórico ou revogar no painel.
- Reenvio exige autorização de histórico idêntica à pendência. Preferência periódica ligada ao vínculo, sem novos serviços, coleta em segundo plano ou permissões. A seleção manual sem histórico pode limpar o histórico acumulado; a sincronização periódica continua somente em primeiro plano.
- Diagnóstico local mostra validade declarada, rede, última sequência confirmada, instante local UTC da confirmação, reenvio duplicado, pendência manual/periódica e autorização de histórico. Não mostra credenciais ou conteúdo das amostras. Consulta autenticada de capacidades permanece separada, sem telemetria. Não há leitura do histórico administrativo no Android.
- Base local 1.0.464+464, contrato local VPS 3.0.87. Sem consulta remota, alteração na VPS, dependências ou workflow.

[Notas](RELEASE-1.0.465.md) · [Validação](VALIDATION-1.0.465.md)

