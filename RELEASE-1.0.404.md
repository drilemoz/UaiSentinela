# Uai Sentinela 1.0.404+404 — Atualização por arquitetura

- Atualizador seleciona automaticamente o APK compatível com a arquitetura do Android, com universal como reserva.
- Central de atualizações informa a arquitetura e o tamanho do download antes da confirmação.
- Seleção mantém SHA-256 obrigatório e verificações de pacote, versão e assinatura; bloqueia ações com release desatualizada.

Base: 1.0.403+403. SDK 36, assinatura, workflow e instalação explícita mantidos. Download persistente, pausa e retomada ficam para 1.0.405. Integração online com AL Sistemas adiada.

Para migrar da versão antiga, instalar a 404 uma vez (APK compatível baixado manualmente ou universal pelo atualizador antigo). A próxima atualização será selecionada por ABI. O tamanho economizado depende dos APKs publicados.
