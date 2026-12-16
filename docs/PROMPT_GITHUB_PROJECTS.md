Quero migrar a gestão do projeto "Meu Barbeiro" do arquivo GESTAO_PROJETO.md para o GitHub (Issues, Milestones e GitHub Projects), usando apenas o GitHub CLI (`gh`) e `git`. Estou na raiz do repositório.

## Contexto

- Projeto: API REST em Spring Boot 4 + Java 25 + Gradle (Groovy), pacote `br.com.meubarbeiro.meubarbeiro`. Desenvolvo sozinho, para aprender.
- A fonte da verdade hoje é o arquivo `../GESTAO_PROJETO.md`, na raiz. **Leia o arquivo inteiro antes de começar.** Ele contém atores, entidades, regras de negócio (RN01 a RN15), decisões (D01 em diante), roadmap (Fase 0 a Fase 6, com checklist da Fase 0), backlog (HU01 a HU13), convenção de branches e definição de pronto.
- A `main` é protegida por ruleset: só recebe mudanças por Pull Request (squash merge). Nunca faça push direto na `main`.
- Idioma: títulos, descrições, labels e textos em português. Nomes de branch em inglês, seguindo a convenção da seção 8 do documento.

## Regras para você seguir

1. **Primeiro planeje, depois execute.** Faça as verificações da Etapa 1, monte o plano completo (lista de labels, milestones, issues com títulos, campos do Project e arquivos que vai criar) e **espere a minha confirmação** antes de criar qualquer coisa no GitHub.
2. **Seja idempotente.** Antes de criar label, milestone, issue ou project, verifique se já existe (pelo nome ou título). Se existir, reaproveite e não duplique.
3. **Não apague nem sobrescreva nada** que já exista no GitHub (labels padrão, issues, projects). Se achar que algo deveria ser removido, só me avise no relatório final.
4. Use `--json` e `jq` para ler IDs. Não invente IDs.
5. Se um comando falhar, mostre o erro, tente corrigir uma vez e, se não der, registre no relatório final e siga com o resto.
6. Ao final, mostre os comandos principais que usou, para eu aprender o `gh`.

## Etapa 1: Verificações

- `gh --version` e `gh auth status`.
- O token precisa dos escopos `project` e `repo`. Se faltar, pare e me peça para rodar `gh auth refresh -s project,read:project`. Esse comando abre o navegador e quem faz o login sou eu.
- Descubra o repositório com `gh repo view --json nameWithOwner,owner,defaultBranchRef`.
- Confirme que o working tree está limpo (`git status`) e que a `main` local está atualizada (`git switch main && git pull`).
- Liste o que já existe: `gh label list`, `gh api repos/{owner}/{repo}/milestones`, `gh issue list --state all`, `gh project list --owner @me`.

## Etapa 2: Labels

Crie com `gh label create` (cor e descrição curta em português):

- Tipo, alinhado à convenção de branches: `feat`, `fix`, `test`, `refactor`, `build`, `docs`, `chore`
- Natureza: `historia` (história de usuário), `tarefa-tecnica`, `bug`
- Prioridade: `prioridade: alta`, `prioridade: media`, `prioridade: baixa`

## Etapa 3: Milestones (uma por fase)

O `gh` não tem comando próprio para milestone. Use `gh api repos/{owner}/{repo}/milestones -f title=... -f description=...`.

Crie de "Fase 0: Preparação" até "Fase 6: Melhorias", usando os títulos do roadmap (seção 7). A descrição de cada uma deve ter a **entrega** e o **critério de conclusão** da tabela do roadmap. Não defina prazo (due date).

## Etapa 4: Issues

Crie uma issue por item abaixo com `gh issue create --title ... --body-file ... --label ... --milestone ...`. Escreva o corpo em um arquivo temporário para evitar problemas de aspas no shell.

### 4.1 Fase 0

Uma issue **"HU00 - Preparação do ambiente"**, com labels `build` e `tarefa-tecnica` e milestone Fase 0. O corpo é o checklist da Fase 0 da seção 7, exatamente como está, com os itens já marcados `[x]` mantidos marcados. Indique a branch `build/hu00-postgres-docker`.

### 4.2 Histórias HU01 a HU13

Labels `feat` + `historia` + prioridade da tabela. A milestone é a fase da tabela.

- **Título:** `HU01 - Cadastrar unidades`, ou seja, o ID seguido de um resumo curto no infinitivo.
- **Corpo**, neste modelo:

```markdown
## História
Como <ator>, quero <ação>, para <benefício>.

## Critérios de aceite
- [ ] ...

## Regras de negócio relacionadas
- RNxx: <texto da regra copiado do GESTAO_PROJETO.md>

## Branch sugerida
`feat/hu01-register-units`

## Definição de pronto
- [ ] O código compila e os testes passam
- [ ] As regras de negócio relacionadas têm testes
- [ ] Erros retornam o formato padronizado de resposta
- [ ] Os endpoints estão documentados (OpenAPI/Swagger, quando configurado)
- [ ] Os dados de exemplo ou migrações estão atualizados
```

- Use exatamente as branches da tabela da seção 8.
- Escreva de 3 a 6 critérios de aceite objetivos e testáveis para cada história, baseados nas entidades (seção 4), nas permissões (seção 3) e nas regras de negócio. Inclua pelo menos um caso de erro, como dado inválido, recurso inexistente ou regra violada.
- Associe as regras assim:
  - HU01: RN12
  - HU02: RN13, RN14
  - HU03: RN09, RN11
  - HU04: RN10
  - HU05: RN03
  - HU06: RN04
  - HU07: RN03, RN04
  - HU08: RN01, RN02, RN03, RN04, RN06, RN08
  - HU09: RN05, RN07
  - HU10: RN15
  - HU11: RN07
  - HU12: RN13
  - HU13: RN14

### 4.3 Tarefas técnicas

Labels `tarefa-tecnica` + o tipo indicado:

- "Tratamento global de erros e validação": `feat`, Fase 4, branch `feat/error-handling`
- "Segurança com Spring Security e JWT": `feat`, Fase 5, branch `feat/security-jwt`, regras RN13 a RN15
- "Adotar Flyway e trocar ddl-auto para validate (D12, D17)": `build`, Fase 1, prioridade alta
- "Pipeline de CI no GitHub Actions (build e testes em cada PR)": `build`, Fase 0, prioridade média. No corpo, explique que, depois de pronta, a regra "Require status checks to pass" deve ser ativada no ruleset da `main`.

Guarde o mapeamento **ID da história → número da issue**. Ele será usado nas próximas etapas.

## Etapa 5: GitHub Project

1. Crie o project na minha conta: `gh project create --owner @me --title "Meu Barbeiro"`. Depois vincule ao repositório com `gh project link`.
2. Defina uma descrição curta e um README para o project com `gh project edit`. O README deve resumir objetivo, fases e como o fluxo funciona: issue → branch → PR → merge fecha a issue.
3. **Campo Status:** quero as opções `Backlog`, `Pronto para iniciar`, `Em andamento`, `Em revisão` e `Concluído`. O `gh project` não edita as opções do campo Status padrão. Tente pela API GraphQL (`gh api graphql`, mutation `updateProjectV2Field` com `singleSelectOptions`). Se não funcionar, mantenha o padrão (Todo, In Progress, Done) e me diga como ajustar pela interface.
4. **Campos personalizados** com `gh project field-create`:
   - `Prioridade` (single select: Alta, Média, Baixa)
   - `Tipo` (single select: História, Tarefa técnica, Bug)
   - `Estimativa` (number, em horas)

   A fase não precisa de campo próprio, porque o Project já mostra a Milestone das issues.
5. Adicione todas as issues criadas com `gh project item-add`.
6. Preencha os campos de cada item com `gh project item-edit`. Para isso, pegue o ID do project, dos campos e das opções com `gh project view --format json`, `gh project field-list --format json` e `gh project item-list --format json`.
   - Status: `Pronto para iniciar` para a HU00, e `Backlog` para todo o resto.
   - Prioridade e Tipo: conforme a issue.
   - Estimativa: deixe vazio.

## Etapa 6: Arquivos no repositório (via Pull Request)

Crie a branch `docs/github-projects` a partir da `main` atualizada e adicione:

1. **`.github/ISSUE_TEMPLATE/historia.yml`**: formulário de história de usuário, com os campos ator, ação, benefício, critérios de aceite, regras relacionadas e branch sugerida. Aplica as labels `feat` e `historia`.
2. **`.github/ISSUE_TEMPLATE/bug.yml`**: comportamento esperado, comportamento atual, passos para reproduzir, história relacionada. Aplica a label `bug`.
3. **`.github/ISSUE_TEMPLATE/tarefa-tecnica.yml`**: descrição, motivação, checklist. Aplica a label `tarefa-tecnica`.
4. **`.github/ISSUE_TEMPLATE/config.yml`**: com `blank_issues_enabled: false`.
5. **`.github/pull_request_template.md`**: contém
   - "Issue relacionada: Closes #"
   - resumo das mudanças
   - tipo de mudança
   - checklist da definição de pronto
   - "Como testar"
6. **Atualize o `../GESTAO_PROJETO.md`:**
   - No início, adicione um aviso: o acompanhamento do dia a dia (backlog, status, prioridades) agora fica no GitHub Project, com o link. O documento continua sendo a referência de escopo, atores, entidades, regras de negócio, decisões e convenções.
   - Na seção 8, mantenha a tabela de histórias, mas troque a coluna "Situação" por "Issue", com o link de cada uma (`#n`). Adicione as tarefas técnicas da Etapa 4.3.
   - Na seção 7, troque o checklist da Fase 0 por um link para a issue HU00.
   - Na seção 8, no fluxo de branches, inclua: "Ao abrir o PR, escreva `Closes #n` na descrição para fechar a issue automaticamente no merge".
   - Adicione na seção 6 a decisão **D21**: "Backlog e acompanhamento no GitHub Projects (Issues + Milestones por fase); o GESTAO_PROJETO.md fica como documento de referência". Justificativa: padrão de mercado e integração com branches e PRs. Situação: **Confirmada**.
   - Adicione uma linha no histórico de alterações com a data de hoje.
7. **Atualize o `../README.md`**: na seção "Documentação", inclua o link do GitHub Project.

Faça commits separados no padrão Conventional Commits, por exemplo `chore(github): adiciona templates de issue e PR` e `docs: move backlog para o GitHub Projects (D21)`. Depois faça o push da branch e abra o PR com `gh pr create`:

- **Título:** `docs: migra gestão do projeto para o GitHub Projects`
- **Corpo:** o template de PR preenchido

**Não faça o merge.** Eu vou revisar e mesclar.

## Etapa 7: Relatório final

Me entregue:

1. Link do Project, do repositório e do PR aberto.
2. Tabela: ID → título → número da issue → milestone → prioridade.
3. O que não foi possível fazer pelo CLI e como faço pela interface. No mínimo:
   - criar as views do Project: **Quadro** (board por Status), **Backlog** (tabela agrupada por Milestone e ordenada por Prioridade) e **Roadmap**
   - conferir os workflows automáticos do Project (item fechado → Concluído, PR mesclado → Concluído)
   - ativar o workflow **Auto-add to project** para novas issues do repositório
4. Os comandos `gh` mais úteis do dia a dia para este fluxo, cada um com uma linha explicando:
   - criar issue pelo template
   - criar branch a partir da issue (`gh issue develop`)
   - abrir PR
   - ver o status do Project
   - mover um item de coluna