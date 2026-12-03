# Assinatura Android — Uai Sentinela

O workflow aceita dois modos:

- **Release oficial:** os quatro Secrets devem existir e corresponder à mesma keystore. O CI valida a chave e publica APKs no GitHub Releases, mantendo o atualizador existente.
- **Teste:** se nenhum dos quatro Secrets estiver presente, o CI gera uma chave temporária nova no runner, assina os quatro APKs e os disponibiliza nos artefatos do Actions com o sufixo `-TESTE`. Não publica Releases. Cada execução terá uma assinatura diferente; poderá exigir desinstalação e perda de dados. Não usar para distribuição oficial.

Se apenas parte dos Secrets estiver configurada ou se a chave for inválida, o CI falha explicitamente em vez de trocar silenciosamente de assinatura.

## Configuração permanente

No repositório UaiSentinela, abra Settings > Secrets and variables > Actions > New repository secret. Cadastre:

- `ANDROID_KEYSTORE_BASE64`: conteúdo da keystore permanente codificado em Base64, em uma linha.
- `ANDROID_KEYSTORE_PASSWORD`: senha da keystore.
- `ANDROID_KEY_ALIAS`: alias da chave.
- `ANDROID_KEY_PASSWORD`: senha da chave privada.

Se você já tem uma chave permanente, reutilize-a para futuras atualizações da instalação assinada com ela. Se não tem, gere uma localmente com `keytool`, guarde backup protegido e não envie a chave privada ou senhas ao repositório. Para obter o Base64 em Linux: `base64 -w 0 arquivo.jks`. No macOS: `base64 -i arquivo.jks | tr -d '\n'`. Nunca imprima credenciais em logs.

O identificador `alsistemas.uaisentinela` é o mesmo nos dois modos. O Android não aceita atualizar um aplicativo com assinatura diferente; o atualizador continua validando pacote, versão, hash e assinatura.
