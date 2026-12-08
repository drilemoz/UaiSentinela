# Validação 1.0.496+496

- Base exclusiva ZIP local 1.0.495, versão confirmada no pubspec. Drive/repositório remoto não consultados.
- 375 testes estáticos de launcher aprovados; contrato histórico 479 atualizado para permitir os três novos diálogos sem eliminar os anteriores.
- 861 verificações Kotlin/JVM de descritores, escopo de backup e dimensões aprovadas. Primeira execução detectou identificador inválido aceito pela política de componentes antiga; a política individual foi reforçada e a escala passou a usar aritmética inteira. A nova execução passou.
- 9 testes de inicialização aprovados; verificadores de release, catálogo, baseline e versão aprovados.
- Verificador integral interrompido pelo limite de 18 segundos (8 grupos OK, nenhuma falha registrada antes do limite).
- Flutter e Android SDK indisponíveis; flutter analyze, flutter test, compilação APK, renderização, seletor de imagens e teste em aparelho pendentes. Kotlin/JVM testa políticas puras com stub de Context, não a API de imagens do Android.
- Imagem: escolha explícita no seletor Android, sem permissões adicionais, leitura em worker, PNG privado de até 192 px e 180.000 bytes; proporção preservada. Fonte limitada a 16.384 px por dimensão e 64 milhões de pixels. Sem editor de recorte; imagens animadas usam quadro estático. Backup schema 1 guarda referências, não PNGs; referências ausentes retornam ao ícone padrão. Imagens substituídas ou removidas pelo menu são excluídas; restauração de backup pode deixar arquivo local órfão, sem limpeza automática nesta entrega.
- Pacote individual usa appfilter e referência de aplicativo instalado, não enumera todos os drawables. Personalização por componente vale em todas as ocorrências, não por cópia de atalho. Cache de até três pacotes individuais além do pacote global; fallback preservado. Não altera aplicativo real nem seus dados.
- Sem alteração de dependências, manifesto, workflow ou integração AL Sistemas. Espelhamento Kotlin e integridade ZIP conferidos.
