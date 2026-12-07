# Uai Sentinela 1.0.467

## 1.0.467+467 — Estabilização AL Sistemas

- Validade local do vínculo verificada antes de parear (resposta), consultar capacidades ou enviar relatório. A central distingue vínculo vencido de vínculo válido localmente; não comprova revogação remota. Relógio do dispositivo deve estar correto.
- Confirmação de relatório exige sequência inteira JSON e protocolo de capacidades exige inteiro JSON, sem coerção de strings ou frações. Pendência preservada até confirmação válida.
- Sincronização periódica pausa na sessão diante de vínculo vencido, pendência incompatível, redirecionamento ou falhas HTTP definitivas. Após corrigir, reautorizar localmente; reiniciar o processo também reinicia o estado de pausa. Falhas temporárias continuam no intervalo autorizado. Nenhuma mudança de escopo, coleta ou permissões.
- Mensagens de formato/tamanho e acesso recusado mais específicas. QR e convite manual preservados. Base AL Sistemas 3.0.88 (3.0.87 para convite manual); sem mudança no servidor.
- Encerramento da lista de implementação, não homologação em produção. Retomar desenvolvimento do launcher a partir deste ZIP. Drive/GitHub não consultados.

[Notas](RELEASE-1.0.467.md) · [Validação](VALIDATION-1.0.467.md)

