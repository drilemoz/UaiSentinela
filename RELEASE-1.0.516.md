# Uai Sentinela 1.0.516+516

## 1.0.516+516 — Histórico, galeria e estatísticas

- Histórico, Galeria e Estatísticas disponíveis como widgets opcionais e atalhos, com os dados existentes do Sentinela.
- Galeria e Estatísticas ganham entradas próprias na gaveta e rotas compartilhadas com a navegação interna.
- Galeria aberta pelo launcher exige seleção de câmera antes de conectar; estatísticas permitem tentar novamente após falha de carregamento.
- Preservados relógio, gestos, ícones, IDs anteriores e limite de quatro atalhos.

[Notas](RELEASE-1.0.516.md) · [Validação](VALIDATION-1.0.516.md)

Base: ZIP 515; GitHub main 515; pasta Drive sem arquivos retornados. Ative em Widgets e atalhos → Conteúdo ou Atalhos rápidos → Salvar. Catálogo: 15 destinos Flutter e dois nativos. Galeria e estatísticas compartilham rotas nomeadas; a galeria aberta pelo launcher não conecta automaticamente, enquanto a navegação interna conserva o comportamento anterior. Não há leitura de registros, rede ou cálculo de estatísticas na HOME; as telas carregam ao abrir. A tela de estatísticas oferece nova tentativa após falha. Próxima etapa: integração AL Sistemas.
