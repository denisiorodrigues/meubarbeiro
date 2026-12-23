---
name: atualizar-docs
description: Atualiza docs/GESTAO_PROJETO.md, README.md e docs/HELP.md conforme as mudanças do código no Meu Barbeiro. Use quando o usuário digitar /atualizar-docs.
disable-model-invocation: true
argument-hint: "[o que mudou, opcional]"
---

# Atualizar documentação

## Regras

- Altere **só** `docs/GESTAO_PROJETO.md`, `README.md` e `docs/HELP.md`. Não mexa em código, configuração, issues nem no GitHub.
- **Não faça commit.** No fim, sugira uma mensagem no padrão Conventional Commits (`docs: ...`).
- Português, no mesmo estilo e formatação dos documentos, sem reescrever seções que não mudaram.
- Documente só o que existe no código. Nada de funcionalidade planejada como se estivesse pronta.

## Passo 1: descobrir o que mudou

- `git diff --name-only main...HEAD`, `git status --short` e `git log --oneline main..HEAD`.
- Leia os arquivos alterados e o argumento do usuário (`$ARGUMENTS`), se houver.
- Leia os três documentos antes de editar.

## Passo 2: o que atualizar em cada documento

### docs/GESTAO_PROJETO.md

- **Backlog (seção 8):** a coluna "Situação" da história em andamento ou concluída (Pendente → Em andamento → Concluída), identificada pela branch (`feat/huXX-...`).
- **Checklist da fase (seção 7):** marque `[x]` só no que dá para comprovar no código.
- **Decisões (seção 6):** **nunca altere o texto de uma decisão existente.** Se o código adotou algo novo ou mudou uma decisão, crie uma linha `D<próximo número>` e marque a antiga como "Substituída por Dxx". Se não estiver claro se é decisão, **pergunte antes**.
- **"Situação atual"** no topo, se a fase mudou.
- **Histórico (seção 12):** uma linha com a data de hoje (`dd/mm/aaaa`) resumindo as mudanças.

### README.md

- Endpoints novos (método, rota, descrição curta), se houver uma seção de API.
- Como executar e variáveis de ambiente, se scripts, perfis ou variáveis mudaram.
- Árvore da "Estrutura do projeto", se surgiram pastas ou camadas novas.
- Stack e pré-requisitos, se entrou alguma dependência relevante.

### docs/HELP.md

Material de estudo do usuário.

- Para cada **conceito novo** que apareceu no código (anotação, padrão, biblioteca, configuração), acrescente ou complemente uma seção: o que é, por que foi usado aqui, um exemplo curto do próprio projeto e cuidados comuns.
- Não duplique: se a seção já existe, complemente.

## Passo 3: relatório final na tela

- Tabela com cada documento e o que mudou nele.
- O que você **não** atualizou por dúvida, com a pergunta.
- A mensagem de commit sugerida.
