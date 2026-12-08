# Uai Sentinela 1.0.495+495

Base: ZIP local 1.0.494.

- Corrige conflito de tipos Boolean/Int no editor de widgets identificado no APK 56.
- Gestos rápidos com limiar adaptativo e reconhecimento no soltar; evita cliques acidentais no dock.
- Protege início do arraste contra exceções e preserva rolagem circular, SDK 36 e integração AL Sistemas.

Limiar de gestos: 32 dp até 180 ms, 48 dp depois, ambos pelo menos três touch-slops. Reconhecimento ao soltar antes do timeout de toque prolongado. Nenhuma alteração na configuração de gestos, no protocolo de integração ou no workflow. As animações continuam opcionais.

Próximo: personalização individual de ícones.
