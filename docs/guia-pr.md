# Como criar um Pull Request com git e GitHub CLI (`gh`)

Foram quatro passos, usando só `git` e `gh`.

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
