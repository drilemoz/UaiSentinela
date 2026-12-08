# Uai Sentinela 1.0.498+498

Base: ZIP local 1.0.497.

- Cancela carregamentos obsoletos de ícones e libera a thread ociosa.
- Reduz consultas repetidas do catálogo e respeita a cadência da bateria.
- Atualiza miniaturas ao retornar e reduz retenção de pacotes; SDK 36 e integração AL Sistemas mantidos.

Fila limitada a 128 tarefas, descarte de vínculos obsoletos e timeout ocioso de 15 segundos. Catálogo válido por até cinco minutos com receiver registrado, um minuto sem registro; eventos de pacote continuam invalidando imediatamente. Atualização de bateria no launcher respeita 15 segundos, com atualização explícita imediata. Libera mapas de pacotes individuais ao parar; em aparelhos low-RAM libera também o pacote global. Não altera monitoramento autorizado, armazenamento ou permissões.

Próximo: estabilização dos widgets.
