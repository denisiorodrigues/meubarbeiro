---
name: verificar-erros
description: Revisa o código do Meu Barbeiro e mostra um relatório de erros na tela, sem corrigir nada. Use quando o usuário digitar /verificar-erros.
disable-model-invocation: true
allowed-tools: Read, Grep, Glob, Bash(git status:*), Bash(git diff:*), Bash(git log:*), Bash(git ls-files:*)
argument-hint: "[arquivo, pasta ou 'tudo'] (padrão: mudanças da branch)"
---

# Verificar erros (somente relatório)

O usuário está aprendendo e **quer corrigir os erros sozinho**.

## Regras absolutas

- **Não edite, não crie e não apague arquivos.** Não use Edit, Write nem comandos que alterem algo.
- **Não execute** build, testes, a aplicação, Docker nem comandos que mudem o estado (git add/commit, gh...).
- **Não escreva o código corrigido.** Explique o problema e dê uma **dica** do caminho. Pode citar o nome da anotação, do método ou da propriedade, mas não entregue o trecho pronto.
- Se o usuário pedir a correção depois do relatório, lembre a regra e pergunte se ele quer mesmo que você corrija.

## Escopo

- Sem argumento: arquivos alterados na branch, com `git diff --name-only main...HEAD` mais `git status --short`.
- Com argumento (`$ARGUMENTS`): o arquivo ou a pasta indicada. `tudo` = `src/`, `build.gradle`, `docker-compose.yml`, `docker/`, `scripts/` e `.env.example`.
- Leia também os arquivos relacionados necessários para julgar, por exemplo a migration de uma entidade.

## O que verificar

### Bugs no código

- Handlers sem `@ExceptionHandler`, controllers sem `@Valid` no `@RequestBody`, beans sem anotação (`@Service`, `@Component`...).
- Entidade × migration Flyway (`src/main/resources/db/migration`): nome de coluna, tipo, tamanho, `nullable`, nome da tabela. Leve em conta a convenção de nomes do Hibernate.
- Getters e setters e mapeamentos (`mapper/`) que usam campos errados, campos esquecidos, parâmetros com nomes trocados.
- Typos em nomes e em mensagens de validação (as mensagens vão para o cliente da API).
- `Optional.get()` sem checagem, `equals`/`hashCode` em entidades, `null` não tratado, status HTTP incorreto (201 com Location no POST, 404, 400).
- Testes que não testam nada ou que testam o comportamento errado.

### Configuração e segurança

- `ddl-auto` coerente com o Flyway (`validate`), sem `create-drop` com migrations (D17).
- Senhas e segredos com valor padrão ou escritos em arquivo versionado. `.env` rastreado pelo git (D21).
- Banco publicado fora de `127.0.0.1`. Perfil padrão definido no `application.yml` (D22).
- Entidades expostas na API em vez de DTOs `record` (D13).
- Dados sensíveis em logs.

### Aderência às decisões e regras

- Leia a seção 6 (Decisões, só as **Confirmadas**) e a seção 5 (RN01 a RN15) de `docs/GESTAO_PROJETO.md`.
- Aponte código que contradiz uma decisão: camadas (D11), DTOs (D13), serviço por unidade (D07), idioma (D23: código e mensagens ao usuário em português, termos técnicos do framework como estão; D24: branches em português, sem acento)...
- Aponte uma regra de negócio da fase atual que deveria estar implementada ou testada e não está.

## Formato do relatório (em português)

```
# Relatório de verificação — <escopo> — <data>

Resumo: X críticos · Y importantes · Z sugestões

## 🔴 Crítico   (quebra, perde dados ou expõe segredo)
### 1. <título curto>
- **Onde:** `caminho/Arquivo.java:linha`
- **O que acontece:** <efeito concreto>
- **Por quê:** <causa>
- **Dica:** <direção para corrigir, sem código pronto>
- **Para estudar:** <conceito ou doc oficial>   (opcional)

## 🟡 Importante (bug provável, contradiz uma decisão)
## 🔵 Sugestão   (clareza, nomes, typos)

## ✅ Conferido e ok
- <lista curta do que foi verificado sem problemas>
```

- Ordene do mais grave para o menos grave. Só aponte o que você conferiu no código, sem especular. Se houver dúvida, diga que é dúvida.
- Se não achar nada, diga isso e liste o que foi conferido.
- Termine **sem** oferecer correção. No máximo: "Quando corrigir, rode /verificar-erros de novo."
