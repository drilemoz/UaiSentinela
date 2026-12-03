# Assinatura Android — Uai Sentinela

Desde 1.0.389, o workflow produz apenas builds release com assinatura permanente. Se qualquer Secret estiver ausente ou inválido, a compilação é interrompida explicitamente. Não gera chaves temporárias nem publica APKs que não possam ser atualizados com a chave permanente.

No repositório UaiSentinela, abra Settings > Secrets and variables > Actions > New repository secret. Cadastre:

- `ANDROID_KEYSTORE_BASE64`: conteúdo da keystore permanente codificado em Base64, em uma linha.
- `ANDROID_KEYSTORE_PASSWORD`: senha da keystore.
- `ANDROID_KEY_ALIAS`: alias da chave.
- `ANDROID_KEY_PASSWORD`: senha da chave privada.

Reutilize a mesma chave para todas as versões. Se ainda não existir, gere uma localmente com `keytool`, mantenha backup protegido e nunca envie a chave privada ou senhas ao repositório. Para Base64 no Linux: `base64 -w 0 arquivo.jks`. No macOS: `base64 -i arquivo.jks | tr -d '\n'`. Nunca imprima credenciais em logs.

O CI publica quatro arquivos `.apk` independentes no GitHub Releases: armeabi-v7a, arm64-v8a, x86_64 e universal. No Actions, cada artefato contém somente o APK correspondente (o Actions v4 usa um envelope ZIP). O atualizador interno mantém a seleção do universal, os controles de SHA-256, pacote `alsistemas.uaisentinela`, versão e assinatura. Uma instalação assinada pela chave temporária de 1.0.388 não pode ser atualizada com outra chave; será necessário instalar a primeira versão oficial separadamente, com possível perda de dados na desinstalação anterior.
