# Uai Sentinela 1.0.514+514

## 1.0.514+514 — Relógio e gestos da HOME

- Toque no relógio abre a central de horário, previsão, bateria e AL Sistemas; edição permanece nas configurações da HOME.
- Previsão reutiliza Mapas, bateria reutiliza Meu celular e AL Sistemas exibe vínculo local e último envio confirmado sem enviar dados.
- Pressão longa reconhecida abre o menu após breve janela de arraste, ou ao soltar; o arraste usa movimento a partir da pressão reconhecida.
- Toques em aplicativos diferentes não são bloqueados pelo antiduplo clique; abertura pela HOME não reconstrói a gaveta desnecessariamente.

[Notas](RELEASE-1.0.514.md) · [Validação](VALIDATION-1.0.514.md)

Base: ZIP local 513; GitHub main 511; pasta Drive consultada sem arquivos retornados. A central é um destino Flutter allowlisted, também disponível na gaveta, sem serviço novo. Ao abrir, consulta localização se já autorizada; botão Atualizar previsão permite solicitar permissão. Não há GPS na HOME nem envio AL Sistemas por abrir a central. A previsão usa cache e intervalo do Mapas; o status de vínculo não confirma conexão autenticada ao vivo. Leituras locais a cada 15 segundos, relógio por segundo enquanto visível; timer cancelado em segundo plano e descarte. Pressão longa da grade usa tolerância de movimento do Android a partir do ponto reconhecido, menu ao soltar ou após 180 ms de janela para iniciar arraste, preservando scroll antes do reconhecimento. Arraste tardio usa Posicionar na grade ou Organizar. Configurações → Relógio mantém edição. Próxima etapa: histórico, galeria e estatísticas.

Atualizações assíncronas do catálogo aguardam o término do toque/arraste e o fechamento do menu ancorado; menu oferece Organizar e arrastar na HOME e dock e recorre ao diálogo se a janela ancorada não abrir.
