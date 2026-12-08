# Validação Uai Sentinela 1.0.483+483

Base exclusiva: ZIP 1.0.482+482 local, confirmado no pubspec. AGENTS, README, ARCHITECTURE, CHANGELOG, release e validação anteriores consultados. Sem consulta ou upload remoto.

## Implementação
- Modo direto acessível no menu do relógio (área de trabalho limpa e relógio visível, página principal). Arraste com um dedo e pinça com dois dedos no relógio real; barra de edição sobreposta, sem modificar a geometria disponível. Contorno visual e valores de posição/tamanho.
- O modelo de configuração permanece em memória durante a edição; gravação apenas no Salvar. Cancelar, Voltar, abrir gaveta, trocar página, organizar, sair da HOME, destruir Activity ou mudança de aplicativos descartam a edição. O toque prolongado de arraste anterior e o editor de sliders continuam disponíveis; exploração por toque usa o editor anterior.
- Eventos de toque fora da superfície não são encaminhados durante a edição direta; gestos normais do launcher não são acionados. A superfície intercepta toques fora da barra e inicia movimento apenas dentro do relógio. Divisão de eventos entre filhos desativada temporariamente nos ancestrais da superfície e restaurada ao concluir. A troca de quantidade de dedos redefine a referência do gesto. A grade segue a política existente de não sobrepor relógio. A barra pode encobrir temporariamente parte da grade e, em espaços extremamente pequenos, parte do relógio.
- Sem novos campos de backup, permissões, dependências ou mudanças em AL Sistemas. Tamanho 32–112 sp, sujeito ao autoajuste real, e coordenadas normalizadas preservados.

## Testes efetivos
- 336 testes estáticos do launcher, incluindo 3 novos; contratos anteriores preservados.
- 17.280 verificações Kotlin/JVM da política de movimento, escala, limites e redefinição da referência; não são testes de MotionEvent ou layout Android.
- Versionamento, consistência, novidades e 9 testes de startup aprovados. Verificador integral limitado a 25 s: interrompido (124), 10 grupos OK sem falhas nas etapas concluídas, antes do ajuste final de isolamento de ponteiros. Suite estática reexecutada depois desse ajuste.
- Integridade do pacote conferida separadamente.
- Flutter e Android SDK indisponíveis: analyze, testes Flutter, compilação APK e homologação em aparelho pendentes.

## Homologação necessária
Instalar sobre 1.0.482, tocar no relógio, escolher Editar diretamente na HOME, testar arraste, pinça, trocar de um para dois dedos e vice-versa, Salvar, Cancelar, Voltar e botão HOME, abertura de apps fora da área, mudanças de catálogo, rotação, fontes grandes, margens e oito fileiras na gaveta. Validar editor alternativo e leitor de tela. Sem captura real nem teste instrumentado neste ambiente.
