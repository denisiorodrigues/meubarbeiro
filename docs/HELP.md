# Meu Barbeiro

### Reference Documentation
For further reference, please consider the following sections:

* [Official Gradle documentation](https://docs.gradle.org)
* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/4.2.0/gradle-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.2.0/gradle-plugin/packaging-oci-image.html)
* [Spring Web](https://docs.spring.io/spring-boot/4.2.0/reference/web/servlet.html)

### Guides
The following guides illustrate how to use some features concretely:
//////
* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
* [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
* [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)

### Additional Links
These additional references should also help you:

* [Gradle Build Scans – insights for your project's build](https://scans.gradle.com#gradle)

### Docker
```bash
docker compose up -d        # sobe o PostgreSQL em segundo plano
docker compose ps           # verifica se está rodando
docker compose logs -f postgres
docker compose down         # para o container (mantém os dados)
docker compose down -v      # para e apaga o volume (apaga os dados)
```

---

## Conventional Commits

Convenção para escrever mensagens de commit padronizadas. Ela deixa o histórico fácil de ler, ajuda a gerar changelog automaticamente e combina com os nomes de branch do projeto (`feat/...`, `fix/...`, `build/...`).

Especificação oficial: https://www.conventionalcommits.org/pt-br/v1.0.0/

### Estrutura

```
<tipo>(<escopo opcional>)<! opcional>: <descrição>

<corpo opcional>

<rodapé(s) opcional(is)>
```

| Parte | Regra |
|---|---|
| `tipo` | Obrigatório. Diz que tipo de mudança é (tabela abaixo). Sempre em minúsculas. |
| `escopo` | Opcional, entre parênteses. Diz a parte do sistema afetada: `(agendamento)`, `(unidade)`, `(docker)`. |
| `!` | Opcional. Marca uma mudança que quebra compatibilidade (breaking change). |
| `descrição` | Obrigatória. Resumo curto, no imperativo ou no infinitivo, sem ponto final, com até ~72 caracteres. |
| `corpo` | Opcional, separado por uma linha em branco. Explica **o porquê** e o contexto, não o "como". |
| `rodapé` | Opcional. Referências a issues (`Closes #30`), `BREAKING CHANGE:` e coautores. |

### Tipos

| Tipo | Quando usar | Exemplo |
|---|---|---|
| `feat` | Nova funcionalidade para o usuário da API | `feat(unidade): adicionar endpoint de cadastro de unidades` |
| `fix` | Correção de bug | `fix(agendamento): impedir agendamento em horário já ocupado` |
| `docs` | Só documentação (README, gestão, comentários, Javadoc) | `docs: adicionar guia de criação de PR com gh` |
| `style` | Formatação que não muda o comportamento (espaços, indentação, ponto e vírgula) | `style: aplicar formatação padrão nas classes de controller` |
| `refactor` | Mudança no código que não corrige bug nem adiciona funcionalidade | `refactor(cpf): extrair validação de CPF para classe própria` |
| `perf` | Melhoria de desempenho | `perf(agendamento): usar consulta paginada na listagem` |
| `test` | Criar ou corrigir testes, sem mudar código de produção | `test(cpf): cobrir CPFs com dígitos repetidos` |
| `build` | Sistema de build e dependências (Gradle, Docker, versões) | `build: adicionar dependência de validation` |
| `ci` | Configuração de integração contínua (GitHub Actions etc.) | `ci: rodar testes a cada pull request` |
| `chore` | Tarefas de manutenção que não entram nas outras categorias (`../.gitignore`, scripts) | `chore: ignorar pasta .idea no git` |
| `revert` | Desfaz um commit anterior | `revert: desfazer "feat(unidade): adicionar endpoint de cadastro"` |

> **Atenção:** o tipo é `refactor`, não `refact`.

### Breaking change

Use quando a mudança obriga quem usa a API a se adaptar (rota renomeada, campo removido, contrato alterado). Há duas formas, que podem ser usadas juntas:

```
feat(agendamento)!: renomear campo dataHora para inicio

BREAKING CHANGE: o JSON de agendamento agora usa "inicio" no lugar de "dataHora".
```

### Relação com versionamento (SemVer)

| Commit | Versão gerada |
|---|---|
| `fix` | PATCH: `1.0.0` → `1.0.1` |
| `feat` | MINOR: `1.0.0` → `1.1.0` |
| `!` ou `BREAKING CHANGE` | MAJOR: `1.0.0` → `2.0.0` |
| Demais tipos | Não mudam a versão |

### Exemplos completos

Commit simples:
```
build: atualizar PostgreSQL para a versão 18 no docker compose
```

Commit com escopo, corpo e referência à issue:
```
feat(unidade): adicionar endpoint de cadastro de unidades

Cria POST /unidades com validação de nome e endereço obrigatórios.
Retorna 201 com o recurso criado no corpo e no header Location.

Closes #31
```

Correção com contexto:
```
fix(agendamento): respeitar antecedência mínima de 2 horas no cancelamento

A comparação usava a data sem o horário, o que permitia cancelar
minutos antes do atendimento. Segue a decisão D10.

Refs #45
```

### Modo de uso no terminal

```bash
# Commit de uma linha
git commit -m "build: adicionar dependência de validation"

# Commit com corpo e rodapé: cada -m vira um parágrafo
git commit -m "feat(unidade): adicionar endpoint de cadastro" \
           -m "Cria POST /unidades com validação dos campos obrigatórios." \
           -m "Closes #31"

# Abre o editor para escrever mensagens longas
git commit

# Corrige a mensagem do último commit (só se ainda não fez push)
git commit --amend -m "fix: mensagem corrigida"
```

### Boas práticas

- Um commit, uma intenção. Se precisar de "e" na descrição, provavelmente são dois commits.
- Prefira o tipo mais específico: mudança no `../build.gradle` é `build`, não `feat` nem `chore`.
- Use `Closes #N` no rodapé (ou na descrição do PR) para fechar a issue automaticamente no merge.
- Com squash merge, o **título do PR** vira o commit na `main`, então ele também deve seguir a convenção.
