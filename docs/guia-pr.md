# Como criar um Pull Request com git e GitHub CLI (`gh`)

Foram quatro passos, usando só `git` e `gh`. Prefere o navegador? Veja [Como criar um Pull Request pelo site do GitHub](#como-criar-um-pull-request-pelo-site-do-github).

## 1. Verificar o terreno

```bash
git remote -v
```
Mostra para qual repositório no GitHub o projeto aponta (`origin`).

```bash
gh auth status
```
Confere se o `gh` está logado na sua conta. Sem isso, nenhum comando `gh` funciona. Se não estiver, rode `gh auth login`.

```bash
git fetch origin
git log --oneline origin/main..HEAD
```
- `fetch` baixa o estado atual do GitHub sem mexer nos arquivos locais.
- `origin/main..HEAD` lista os commits que estão na branch atual e não estão na `main` remota. É exatamente o que vai entrar no PR.

```bash
gh pr list --head docs/readme-instalacao
```
Confere se já existe PR aberto para a branch, para não criar um duplicado.

## 2. Subir a branch

```bash
git push -u origin docs/readme-instalacao
```
- Envia a branch para o GitHub, porque o PR é criado a partir de uma branch remota.
- `-u` (`--set-upstream`) liga a branch local à remota. Daqui em diante basta `git push` e `git pull`, sem repetir o nome.

## 3. Escrever a descrição em um arquivo

Escrever a descrição em um arquivo Markdown (`pr.md`), com resumo, mudanças e pendências, evita problemas com aspas, crases e quebras de linha no terminal.

## 4. Criar o PR

```bash
gh pr create \
  --base main \
  --head docs/readme-instalacao \
  --title "docs: README, gestão do projeto e ajustes no docker compose" \
  --body-file pr.md
```

| Opção | O que faz |
|---|---|
| `--base` | Branch que **recebe** as mudanças (`main`) |
| `--head` | Branch que **contém** as mudanças |
| `--title` | Título, no mesmo padrão dos commits (`docs:`, `feat:`...) |
| `--body-file` | Descrição lida do arquivo |

O comando devolve o link do PR (#35).

## Atalhos úteis

```bash
gh pr create --fill                       # usa a mensagem dos commits como título e descrição
gh pr create --web                        # abre o formulário do PR no navegador
gh pr view 35 --web                       # abre o PR no navegador
gh pr status                              # resume os seus PRs
gh pr diff 35                             # mostra as mudanças no terminal
gh pr merge 35 --squash --delete-branch   # faz o merge com squash e apaga a branch
```

> **Dica:** use `gh pr merge 35 --squash --delete-branch` para mesclar o PR #35 pelo terminal, já que a `main` usa squash merge.

---

# Como criar um Pull Request pelo site do GitHub

Antes, a branch precisa estar no GitHub (`git push -u origin <branch>`).

## Formas de abrir o formulário

| Forma | Como |
|---|---|
| Link direto | `https://github.com/denisiorodrigues/meubarbeiro/compare/main...<branch>?expand=1` |
| Aviso amarelo | Na página do repositório, logo após o push: **Compare & pull request** |
| Aba Pull requests | **New pull request** → `base: main` ← `compare: <branch>` → **Create pull request** |
| Página da branch | Escolha a branch no seletor → **Contribute → Open pull request** |
| Pelo terminal | `gh pr create --web` abre o mesmo formulário no navegador |

## Preencher o formulário

1. Confira `base: main` (recebe as mudanças) e `compare: <branch>` (contém as mudanças).
2. **Título:** no padrão dos commits, como `feat: HU01 cadastrar unidades`. Com squash merge, ele vira o commit na `main`.
3. **Descrição:** resumo, mudanças, como testar e as issues ligadas.
4. **Barra lateral** (opcional):

| Campo | O que colocar |
|---|---|
| Reviewers | Quem vai revisar. Você não pode pedir revisão a si mesmo |
| Assignees | Responsável pelo PR (**assign yourself**) |
| Labels | Tipo da mudança: `feat`, `fix`, `docs`, `build`... |
| Projects | O quadro do projeto, se houver |
| Milestone | A fase, como `Fase 1: Unidades e equipe` |

5. Revise a aba **Files changed** no fim da página.
6. Escolha o botão:

| Botão | Quando usar |
|---|---|
| **Create pull request** | Está pronto para revisão e merge |
| **Create draft pull request** (na seta ao lado) | Ainda em andamento. O merge fica bloqueado até clicar em **Ready for review** |

## Ligar o PR às issues

| Texto na descrição | Efeito |
|---|---|
| `Closes #17` ou `Fixes #17` | Fecha a issue quando o PR entra na `main` |
| `Refs #32` | Só cria a referência; a issue continua aberta |

Repita a palavra para cada issue: `Closes #17, closes #38`. Em `Closes #17, #38`, só a #17 é fechada.

## Fazer o merge

Na página do PR, a seta ao lado do botão verde mostra as opções:

| Opção | Resultado na `main` |
|---|---|
| **Squash and merge** (padrão do projeto) | Todos os commits viram um só |
| **Create a merge commit** | Mantém todos os commits e adiciona um de merge |
| **Rebase and merge** | Mantém todos os commits, em linha, sem commit de merge |

O repositório apaga a branch remota sozinho depois do merge. Na sua máquina:

```bash
git switch main && git pull
git branch -D <branch>     # -D porque, com squash, o git não reconhece a branch como mesclada
```

> **Commits novos:** com o PR aberto, basta `git push` na mesma branch. O PR é atualizado sozinho, sem precisar abrir outro.
