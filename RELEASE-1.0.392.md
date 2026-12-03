# Uai Sentinela 1.0.392+392

- Pareamento de bateria por QR ou código privado de sessão; ambos os aparelhos devem executar 1.0.392 na mesma rede privada IPv4.
- Compartilhamento iniciado pelo proprietário do aparelho, com escolha explícita de IP. Chave aleatória de 256 bits, em memória, renovada a cada sessão. O código é confidencial.
- AES-256-GCM adaptado de CryptoBox do Uai Remoto, com domínio de autenticação separado por direção, nonce de 96 bits e desafio aleatório verificado na resposta. HTTP local transporta apenas o pacote criptografado; não há TLS ou autenticação de identidade além da posse do código.
- Consulta de porcentagem, corrente líquida, temperatura, tensão, potência e fonte, com atualização a cada 5 segundos; última leitura marcada como não atual em caso de erro.
- Sem GPS, câmera, acesso a arquivos, internet ou novos privilégios. O compartilhamento e a consulta são encerrados ao sair da tela ou colocar o app em segundo plano. Sem pareamento persistente nesta etapa.
- Próxima etapa: serviço de monitoramento autorizado em segundo plano, alertas e reconexão controlada.
