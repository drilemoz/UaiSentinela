# 1.0.443+443 — Aparência geral compartilhada

- Tema geral e cor principal compartilhados entre a HOME e o Sentinela.
- Aparência geral acessível pelo menu da HOME, sem seletor de tema duplicado.
- Preferências gravadas em sequência com substituição atômica do arquivo.

A fonte única é o arquivo `appearance_settings.json` existente, escrito pelo serviço Flutter e lido pela HOME ao iniciar e retomar. O tema geral prevalece sobre escolhas antigas específicas do launcher; a chave legada permanece no backup, mas não afeta a renderização. O padrão sem arquivo é sistema/turquesa. O novo acesso Tema e cores gerais usa o catálogo existente. As quatro cores principais usam os mesmos tokens nativos e Flutter; os demais papéis Material, componentes Android e cores de segurança podem diferir. Dock, grade, papel de parede, relógio, gestos e widgets permanecem locais. A HOME poderá recriar sua Activity quando o tema ou a cor mudar, não a cada retorno sem mudanças. Sem novo serviço, canal, permissões, SDK ou dependências. A sincronização não exige iniciar Flutter para ler as preferências. Backup geral será tratado na etapa 444.
