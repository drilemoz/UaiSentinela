# Uai Sentinela 1.0.506+506

Base 1.0.505 local e GitHub main (pubspec confirmado); pasta Drive encontrada sem arquivos.

## 1.0.506+506 — Personalização dos módulos internos

- Personalize os nomes e ícones dos módulos do Sentinela, sem alterar suas funções.
- Use imagens pessoais, ícones de referência ou pacotes instalados; restaure o ícone original quando desejar.
- A pesquisa reconhece o nome original e o personalizado; a gaveta, HOME, pastas e dock compartilham a mesma aparência.

## Arquitetura

O catálogo mantém IDs estáveis e usa LauncherNames e LauncherIconOverrides. A resolução de originais internos usa recurso local; pacotes sem mapeamento retornam ao recurso original. Os ícones sem personalização ou pacote mantêm a via síncrona. O catálogo de aplicativos instalados permanece separado. Nenhuma mudança de permissões, serviços, rotas ou geometria da gaveta.
