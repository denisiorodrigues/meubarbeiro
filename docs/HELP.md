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

Para abrir o PR depois dos commits, siga o [Fluxo de Pull Request](#fluxo-de-pull-request).

### Boas práticas

- Um commit, uma intenção. Se precisar de "e" na descrição, provavelmente são dois commits.
- Prefira o tipo mais específico: mudança no `../build.gradle` é `build`, não `feat` nem `chore`.
- Use `Closes #N` no rodapé (ou na descrição do PR) para fechar a issue automaticamente no merge.
- Com squash merge, o **título do PR** vira o commit na `main`, então ele também deve seguir a convenção.

---

## Fluxo de Pull Request

Toda mudança entra na `main` por Pull Request (PR) com squash merge (D18). Este é o passo a passo do dia a dia; os detalhes e o caminho pelo site do GitHub estão no [guia-pr.md](guia-pr.md).

```
main atualizada → branch → commits → testes → push → PR → revisão → squash merge → limpeza
```

### 1. Criar a branch

```bash
git switch main && git pull
git switch -c feat/hu02-cadastrar-gerentes
```

O nome segue `<tipo>/<id-da-história>-<descrição>`, em português e sem acento (D24). A lista está na seção 8 do [GESTAO_PROJETO.md](GESTAO_PROJETO.md).

### 2. Fazer os commits

Siga a convenção da seção [Conventional Commits](#conventional-commits).

```bash
git status                  # confira o que mudou
git add <arquivos>
git commit -m "feat: cadastrar gerente de unidade"
```

### 3. Conferir antes de enviar

```bash
./gradlew test                  # só precisa do Docker aberto (Testcontainers)
git fetch origin
git log --oneline HEAD..origin/main   # o que a main tem e a branch não
git log --oneline origin/main..HEAD   # os commits que vão entrar no PR
```

Se o primeiro `git log` listar commits, traga-os com `git merge origin/main` e rode os testes de novo. O CI (GitHub Actions) também compila e roda os testes em cada PR para a `main`, mas rodar antes na sua máquina mostra o erro mais cedo.

### 4. Enviar a branch

```bash
git push -u origin HEAD     # HEAD = a branch atual; depois basta git push
```

### 5. Escrever a descrição

Escreva em `docs/pr.md`. O arquivo está no `.gitignore`: é só um rascunho local, reescrito a cada PR. Modelo:

```markdown
## Resumo
O que muda e por quê, em uma ou duas frases.

## Mudanças
- `arquivo ou parte do sistema`: o que mudou.

## Como testar
- `./gradlew test`
- Passos manuais, se houver.

## Issues relacionadas
Closes #18
Refs #32
```

| Texto | Efeito no merge |
|---|---|
| `Closes #18` | Fecha a issue. Use só se o PR a conclui por inteiro |
| `Refs #32` | Só cria a referência; a issue continua aberta |

### 6. Abrir o PR

```bash
gh pr create --base main \
    --title "feat: HU02 cadastrar gerentes" \
    --body-file docs/pr.md
```

Com squash merge, o **título do PR** vira o commit na `main`. Confira o prefixo: no PR #39, `feat:` saiu como `eat:` e ficou assim no histórico.

### 7. Revisar e corrigir

```bash
gh pr diff                  # mudanças no terminal
gh pr view --web            # abre o PR no navegador
```

Para corrigir algo, faça um novo commit e `git push` na mesma branch: o PR se atualiza sozinho. Para mudar o título ou a descrição:

```bash
gh pr edit --title "feat: novo título" --body-file docs/pr.md
```

### 8. Fazer o merge e limpar

```bash
gh pr merge --squash --delete-branch   # mescla e apaga a branch remota e a local
git switch main && git pull
```

Depois, marque a história como **Concluída** no `GESTAO_PROJETO.md`, em um próximo PR de documentação, e confira as issues e o quadro do projeto.

### Checklist

- [ ] A branch está atualizada com a `main`
- [ ] Os testes passam
- [ ] Não há segredos nem arquivos indevidos no `gh pr diff`
- [ ] O título segue a convenção e está sem erro de digitação
- [ ] `Closes` aparece só nas issues concluídas por este PR
- [ ] A definição de pronto foi atendida (seção 9 do `GESTAO_PROJETO.md`)

---

## Variáveis de ambiente

As credenciais do banco ficam no arquivo **`.env`**, na raiz do projeto. Ele **não é versionado** (está no `.gitignore`) e é criado por um script:

```bash
./scripts/setup-env.sh      # cria o .env a partir do .env.example, com senhas aleatórias
```

O script não sobrescreve um `.env` que já tenha conteúdo. Para gerar de novo: `rm .env && ./scripts/setup-env.sh`.

| Variável | Padrão | Uso |
|---|---|---|
| `DB_NAME` | `meubarbeiro` | Nome do banco |
| `DB_PORT` | `5432` (`5436` no `.env.example`) | Porta do banco na sua máquina |
| `DB_ADMIN_USERNAME` | `postgres` | Superusuário do PostgreSQL (só administração) |
| `DB_ADMIN_PASSWORD` | **nenhum** | Senha do superusuário |
| `DB_USERNAME` | `meubarbeiro_app` | Usuário da aplicação |
| `DB_PASSWORD` | **nenhum** | Senha do usuário da aplicação |

### Como ler a sintaxe

| Arquivo | Sintaxe | Significado |
|---|---|---|
| `docker-compose.yml` | `${DB_PORT:-5432}` | Usa `DB_PORT`; se não existir (ou estiver vazia), usa `5432` |
| `docker-compose.yml` | `${DB_PASSWORD:?mensagem}` | Obrigatória: se não existir, o compose **para** e mostra a mensagem |
| `application-dev.yml` | `${DB_PORT:5432}` | Mesma ideia do `:-`, com a sintaxe do Spring (só `:`) |
| `application-dev.yml` | `${DB_PASSWORD}` | Sem padrão: se não existir, a aplicação **não sobe** |

### De onde cada ferramenta lê as variáveis

- **Docker Compose:** variáveis exportadas no terminal e o arquivo `.env` da mesma pasta, lido automaticamente.
- **Spring Boot (perfil dev):** variáveis do sistema ou da IDE e o `.env`, importado por `spring.config.import: optional:file:.env[.properties]` no `application-dev.yml`. Como é lido como `.properties`, use `NOME=valor`, sem aspas e sem espaços ao redor do `=`.

### Camadas de segurança do ambiente local

| Medida | Onde | O que protege |
|---|---|---|
| Nenhuma senha em arquivo versionado | `.env.example`, compose, `application-dev.yml` | Senha vazada pelo repositório público |
| Senhas aleatórias de 32 caracteres | `scripts/setup-env.sh` | Senhas fracas e repetidas entre projetos |
| `.env` com permissão `600` | `scripts/setup-env.sh` | Outros usuários da máquina lerem o arquivo |
| Porta publicada em `127.0.0.1` | `docker-compose.yml` | Acesso ao banco pela rede (o Docker ignora o firewall `ufw`) |
| Usuário da aplicação sem superpoderes | `docker/postgres/init/01-create-app-user.sh` | Um bug ou injeção de SQL afeta só o schema `meubarbeiro` |
| Sem perfil padrão | `application.yml` + `build.gradle` | O `.jar` subir com a configuração de dev por esquecimento |
| Secret scanning e push protection | GitHub (já ativos) | Push de tokens e chaves conhecidos |

### Usuário da aplicação (privilégio mínimo)

Na **primeira criação do volume**, o PostgreSQL executa `docker/postgres/init/01-create-app-user.sh`, que:

- cria o usuário `DB_USERNAME`, sem `SUPERUSER`, `CREATEDB` ou `CREATEROLE`;
- tira o acesso público ao banco e ao schema `public`;
- cria o schema `meubarbeiro`, de propriedade desse usuário. A aplicação cria e altera tabelas só ali.

O superusuário (`DB_ADMIN_USERNAME`) fica só para administração:

```bash
docker compose exec postgres psql -U postgres -d meubarbeiro          # como admin
docker compose exec postgres psql -U meubarbeiro_app -d meubarbeiro   # como a aplicação
```

> **Atenção:** os scripts de init **só rodam com o volume vazio**. Se trocar as senhas ou o usuário no `.env`, recrie o banco (os dados locais são apagados):
> ```bash
> docker compose down -v && docker compose up -d
> ```

### Perfil dev

A aplicação **não tem perfil padrão**. O perfil `dev` é ativado assim:

- `./gradlew bootRun` e `./gradlew test`: automaticamente (configurado no `build.gradle`);
- IntelliJ, rodando a classe principal (botão ▶): configure uma vez, como mostrado abaixo;
- VS Code, pelo **Run and Debug**: configure uma vez no `launch.json`, como mostrado abaixo;
- outros casos: `SPRING_PROFILES_ACTIVE=dev`.

Sem perfil, a aplicação falha com `Failed to configure a DataSource`. Isso é de propósito: impede que o `.jar` suba com a configuração de dev por esquecimento.

#### Configurando o IntelliJ

1. **Run → Edit Configurations...** → selecione **MeubarbeiroApplication**.
2. Em **Active profiles**, digite `dev`. Se o campo não aparecer: **Modify options → Active profiles**.
3. **Working directory**: deixe a raiz do projeto (o padrão), porque o `.env` é lido de lá.
4. **OK** e rode. O log deve mostrar `The following 1 profile is active: "dev"` e `HikariPool-1 - Start completed`.

#### Configurando o VS Code

1. Abra o `.vscode/launch.json`. Se ele não existir: **Run and Debug → create a launch.json file**.
2. Na configuração da `MeubarbeiroApplication`, adicione a linha `env`:
   ```json
   "cwd": "${workspaceFolder}",
   "envFile": "${workspaceFolder}/.env",
   "env": { "SPRING_PROFILES_ACTIVE": "dev" }
   ```
3. Rode por essa configuração. O log deve mostrar as mesmas mensagens do passo 4 do IntelliJ.

> O `.vscode/` está no `.gitignore`: cada pessoa configura na própria máquina.

### Erros comuns

| Erro | Causa | Solução |
|---|---|---|
| `Failed to configure a DataSource ... (no profiles are currently active)` | Rodou sem o perfil `dev` (IDE ou `.jar`) | Active profiles `dev` no IntelliJ, `env` no `launch.json` do VS Code ou `SPRING_PROFILES_ACTIVE=dev` |
| `Could not resolve placeholder 'DB_PASSWORD'` | `.env` ausente, ou working directory fora da raiz do projeto | `./scripts/setup-env.sh` e working directory = raiz do projeto |
| `password authentication failed for user "meubarbeiro_app"` | `.env` regerado depois de o volume do banco ter sido criado | `docker compose down -v && docker compose up -d` (apaga os dados locais) |
| `Connection refused` | Banco parado ou porta diferente da do `.env` | `docker compose up -d` e conferir `DB_PORT` |
| compose: `required variable DB_PASSWORD is missing a value` | `.env` ausente ou vazio | `./scripts/setup-env.sh` |

---

## Configuração em produção

Em produção a ideia continua sendo usar variáveis de ambiente, mas mudam **quem define os valores**, **o que acontece quando um valor falta** e **qual perfil o Spring usa**.

### Quem define as variáveis

Em produção não existe `.env` versionado nem senha padrão. Os valores são injetados pela plataforma:

| Onde roda | Onde as variáveis são definidas |
|---|---|
| VPS com Docker Compose | `.env` **só no servidor**, criado à mão e com permissão restrita (`chmod 600`) |
| Railway, Render, Fly.io, Heroku | Painel da plataforma, em *Environment Variables* ou *Secrets* |
| AWS, GCP, Azure | Secrets Manager, Parameter Store ou Key Vault, injetados no container |
| Kubernetes | `Secret` e `ConfigMap` montados como variáveis |
| GitHub Actions (deploy) | *Settings → Secrets and variables → Actions* |

A senha do banco de produção nunca entra no repositório.

### Sem valor padrão para segredos

Um valor padrão para a senha, como `${DB_PASSWORD:meubarbeiro}`, é perigoso: se alguém esquecer de definir a variável, a aplicação sobe com uma senha fraca e conhecida. Por isso o `application-dev.yml` já usa `${DB_PASSWORD}` sem padrão. Em produção, o `application-prod.yml` (ainda não criado) deve fazer o mesmo com **todas** as variáveis do banco:

```yaml
# application-prod.yml
spring:
  datasource:
    url: ${DB_URL}              # ex.: jdbc:postgresql://host-do-banco:5432/meubarbeiro
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate        # nunca create-drop; o esquema vem do Flyway (D12, D17)
    show-sql: false

logging:
  level:
    root: info
```

Se faltar uma variável, a aplicação **não sobe** e mostra o erro. Isso se chama *fail fast*: é melhor falhar no deploy do que rodar mal configurada.

### Ativando o perfil `prod`

Na plataforma, defina:

```bash
SPRING_PROFILES_ACTIVE=prod
```

> O projeto não tem perfil padrão (D22). Se o `SPRING_PROFILES_ACTIVE=prod` for esquecido, a aplicação **não sobe**, em vez de subir com a configuração de dev.

### Resumo: dev × produção

| | Dev (sua máquina) | Produção |
|---|---|---|
| Onde ficam os valores | `.env` local, gerado por script | Painel ou secrets da plataforma |
| Senha | Aleatória, só no `.env` local | Forte, gerada, só na plataforma |
| Falta de senha | Não sobe (as outras variáveis têm padrão) | Aplicação não sobe |
| `ddl-auto` | `validate` + Flyway | `validate` + Flyway |
| `show-sql` / log | ligado / `debug` | desligado / `info` |
| Banco | Container do `docker-compose.yml` | Banco gerenciado (RDS, Neon, Supabase...) ou container com volume e backup |

---

## Validação de entrada e tratamento de erros

### O caminho de uma requisição inválida

```
POST /api/unidades  { "uf": "SPX", "cep": "123" }
        │
        ▼
@Valid @RequestBody UnidadeRequest   →  Bean Validation confere @NotBlank, @Size, @Pattern...
        │  falhou
        ▼
MethodArgumentNotValidException       →  o controller nem chega a executar
        │
        ▼
@RestControllerAdvice                 →  GlobalExceptionHandler trata essa exceção
        │
        ▼
400 Bad Request (ProblemDetail)       →  resposta padronizada com a lista de campos
```

### As peças

| Peça | O que faz |
|---|---|
| `@Valid` | Pede ao Spring para validar o objeto recebido usando as anotações do DTO (`@NotBlank`, `@Size`, `@Pattern`...). |
| `MethodArgumentNotValidException` | É **exatamente** o que o `@Valid` lança quando a validação de um `@RequestBody` falha. |
| `BindingResult` | Vem dentro da exceção (`ex.getBindingResult()`) e carrega a lista de cada campo que falhou e sua mensagem. É daí que os campos são extraídos. |
| `@RestControllerAdvice` | Classe que "escuta" as exceções de **todos** os controllers, num lugar só (`exception/GlobalExceptionHandler.java`). |
| `ResponseEntityExceptionHandler` | Classe do Spring que já trata os erros do próprio MVC (validação, JSON malformado, 405, 415...). O `GlobalExceptionHandler` a estende e sobrescreve só o que quer personalizar. |
| `@ExceptionHandler(RegraDeNegocioException.class)` | "Quando essa exceção específica subir de qualquer controller, chame este método." Usado para as exceções **do projeto**. |
| `ProblemDetail` | Formato padrão de erro HTTP (RFC 9457), já incluso no Spring. |

### Exemplo

```java
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    public record CampoInvalido(String campo, String mensagem) {}

    @Override   // erro do Spring MVC: sobrescreve o método da classe mãe
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<CampoInvalido> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new CampoInvalido(e.getField(), e.getDefaultMessage()))
                .toList();

        ProblemDetail body = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Um ou mais campos são inválidos");
        body.setTitle("Dados inválidos");
        body.setProperty("campos", campos);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @ExceptionHandler(RegraDeNegocioException.class)   // exceção do projeto
    public ProblemDetail tratarRegraDeNegocio(RegraDeNegocioException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setTitle("Conflito com regra de negócio");
        return problemDetail;
    }
}
```

- `getFieldErrors()`: um `FieldError` por regra que falhou. Um campo pode aparecer mais de uma vez se quebrar duas regras.
- `e.getField()`: nome do campo no DTO (`uf`, `cep`...).
- `e.getDefaultMessage()`: a mensagem da anotação (`message = "..."`) ou a padrão do Bean Validation.

### Resposta gerada

```json
{
  "type": "about:blank",
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos são inválidos",
  "instance": "/api/unidades",
  "campos": [
    { "campo": "uf",  "mensagem": "deve ter exatamente 2 letras maiúsculas" },
    { "campo": "cep", "mensagem": "deve conter 8 dígitos" }
  ]
}
```

### Exceções do projeto

| Exceção | Status | Quando |
|---|---|---|
| `RecursoNaoEncontradoException` | `404 Not Found` | O id não existe |
| `RegraDeNegocioException` | `409 Conflict` | O pedido é válido, mas uma regra impede (ex.: RN12) |

As duas estendem `RuntimeException`. Por isso não exigem `try/catch`, e o `@Transactional` desfaz a transação (rollback) quando elas são lançadas.

### Cuidados

- **Sem o `@ExceptionHandler` em cima do método**, o `@RestControllerAdvice` não sabe que ele existe, e a exceção do projeto vira um erro 500.
- Para uma exceção que o `ResponseEntityExceptionHandler` já trata, **sobrescreva o método** em vez de criar outro `@ExceptionHandler`. Dois métodos para a mesma exceção impedem a aplicação de subir (*Ambiguous @ExceptionHandler*).
- `@Valid` em **parâmetros simples** (`@PathVariable`, `@RequestParam` com `@Min`, `@NotBlank`...) lança outra exceção (`HandlerMethodValidationException`). A classe mãe já responde 400, mas sem a lista `campos`: para incluí-la, sobrescreva `handleHandlerMethodValidationException`.
- Escreva as mensagens das anotações em português (D23): elas vão direto para o cliente da API.

---

## Migrações com Flyway

O **Flyway** versiona o esquema do banco junto com o código (D12). Cada mudança na estrutura do banco vira um arquivo SQL numerado, aplicado uma única vez, em ordem.

### Como funciona no projeto

```
src/main/resources/db/migration/
└── V1__create_unidade.sql      # cria a tabela unidade
```

- Nome do arquivo: `V<versão>__<descrição>.sql`, com **dois** sublinhados. Exemplo: `V2__create_usuario.sql`.
- Ao subir, o Flyway confere a tabela `flyway_schema_history` e executa só as versões que ainda não rodaram.
- Depois, o Hibernate (`ddl-auto: validate`, D17) só **confere** se as entidades batem com as tabelas. Se não baterem, a aplicação não sobe.

### `ddl-auto`: quem manda no esquema

| Valor | O que o Hibernate faz | Quando usar |
|---|---|---|
| `create-drop` | Cria as tabelas ao subir e **apaga ao parar** | Só para experimentar, sem Flyway |
| `update` | Tenta alterar as tabelas sozinho | Evite: não remove colunas e esconde erros |
| `validate` | Não altera nada, só confere | Com Flyway (é o caso do projeto) |
| `none` | Nada | Quando outra ferramenta cuida de tudo |

### Cuidados

- **Nunca edite uma migração que já rodou.** O Flyway guarda um checksum de cada arquivo e recusa subir se ele mudar. Para alterar uma tabela, crie uma nova versão (`V2__...`).
- `create-drop` junto com Flyway apaga as tabelas a cada parada. Foi o problema corrigido na HU01.
- O nome do campo na entidade precisa bater com a coluna. `complomento` × `complemento` quebrou o `validate`.
- No banco local, para começar do zero: `docker compose down -v && docker compose up -d`.

---

## `@Embeddable` e `@Embedded`: objetos de valor na entidade

`Endereco` não tem tabela própria: seus campos ficam **na tabela `unidade`**. É um *objeto de valor*, que agrupa dados relacionados e não tem identidade (id).

```java
@Embeddable                    // Endereco pode ser "embutido" em entidades
public class Endereco {
    @Column(nullable = false, length = 200)
    private String logradouro;
    // numero, complemento, bairro, cidade, uf, cep...
    protected Endereco() {}    // exigido pelo JPA
}

@Entity
public class Unidade {
    @Embedded                  // as colunas de Endereco entram na tabela unidade
    private Endereco endereco;
}
```

- **Vantagem:** o código fica organizado (`unidade.getEndereco().getCidade()`) sem criar outra tabela nem join.
- **Construtor sem argumentos:** o JPA exige um. Ele pode ser `protected`, para ninguém criar um `Endereco` vazio por engano.
- O mapper converte o DTO "achatado" (`UnidadeRequest` com `logradouro`, `cidade`...) no objeto `Endereco`, e o inverso no `UnidadeResponse`.

---

## Respondendo `201 Created` com `Location`

No REST, o `POST` que cria um recurso deve responder **201** e informar no header `Location` a URL do recurso criado.

```java
URI location = ServletUriComponentsBuilder.fromCurrentRequest()   // http://localhost:8080/api/unidades
        .path("/{id}")                                             // + /{id}
        .buildAndExpand(response.id())                             // {id} -> 1
        .toUri();                                                  // http://localhost:8080/api/unidades/1
return ResponseEntity.created(location).body(response);           // 201 + Location + corpo
```

### Cuidados

- O `.path(...)` **concatena** o texto ao caminho atual, sem pôr a barra sozinho. `.path("{id}")` gera `/api/unidades1`.
- No teste, confira o **valor** do header, não só se ele existe:
  ```java
  .andExpect(header().string("Location", endsWith("/api/unidades/1")))
  ```

---

## Paginação com `Pageable` e `Page`

Listar tudo de uma vez fica lento quando a tabela cresce. Com paginação, a API devolve um pedaço por vez.

```java
// controller: valores usados quando o cliente não informa nada
@GetMapping
public Page<UnidadeResponse> listar(@PageableDefault(size = 3, sort = "nome") Pageable pageable) {
    return service.listar(pageable);
}

// service: findAll(pageable) já vem do JpaRepository; map converte cada item
return repository.findAll(pageable).map(mapper::paraResponse);
```

O cliente controla pela URL: `GET /api/unidades?page=0&size=10&sort=nome,desc`.

### Cuidados

- A primeira página é a **0**, não a 1.
- As unidades vêm dentro de `content`, junto com os dados da paginação. No teste: `jsonPath("$.content[0].nome")`.
- Defina sempre uma ordenação. Sem ela, o banco não garante a ordem, e um item pode se repetir ou sumir entre as páginas.

---

## Atualizando sem `save()`: dirty checking

No `UnidadeService.atualizar`, não há chamada ao `repository.save(...)`, e mesmo assim o banco é atualizado:

```java
@Transactional
public UnidadeResponse atualizar(Long id, UnidadeRequest unidadeRequest) {
    Unidade unidade = buscarEntidade(id);          // entidade gerenciada pelo Hibernate
    mapper.atualizar(unidade, unidadeRequest);     // muda o objeto em memória
    return mapper.paraResponse(unidade);           // no commit, o Hibernate gera o UPDATE
}
```

Uma entidade buscada dentro da transação fica **gerenciada**: o Hibernate guarda o estado original, compara no commit e grava a diferença. O `desativar` funciona do mesmo jeito.

### Cuidados

- Sem `@Transactional` no método, a entidade deixa de ser gerenciada depois da busca, e a mudança **não** é salva.
- Um objeto criado com `new` não é gerenciado. Para inserir, o `save()` continua necessário.
- O teste com mock só confere o objeto em memória. Quem prova que o `UPDATE` chegou ao banco é o `UnidadeIntegrationTest`.

---

## Interface como ponto de extensão: `AgendamentoGateway`

A RN12 proíbe desativar uma unidade com agendamentos futuros, mas Agendamento só existirá na Fase 3. O service depende de uma **interface**, e não de quem a implementa:

```java
public interface AgendamentoGateway {
    boolean existeAgendamentoParaUnidade(Long unidadeId);
}

@Component   // provisório: sempre responde que não há agendamentos
public class AgendamentoGatewayProvisorio implements AgendamentoGateway { ... }
```

- **Vantagem:** a regra já está escrita e testada no `UnidadeService`. Na Fase 3, só a implementação muda.
- **No teste**, um `@Mock AgendamentoGateway` simula os dois casos (com e sem agendamento).

### Cuidados

- Até a Fase 3, a API **sempre permite** desativar.
- Ao criar a implementação real, remova a provisória. Com dois `@Component` para a mesma interface, o Spring não sabe qual injetar e a aplicação não sobe.

---

## Documentação da API com OpenAPI (springdoc)

A dependência `springdoc-openapi-starter-webmvc-ui` lê os controllers e gera, sem configuração extra:

| URL | O que é |
|---|---|
| `/swagger-ui.html` | Página interativa para ver e testar os endpoints |
| `/v3/api-docs` | A especificação OpenAPI em JSON, útil para gerar clientes ou importar no Postman e no Insomnia |

A classe `config/OpenApiConfig.java` define título, versão e descrição exibidos na página (um `@Bean` do tipo `OpenAPI`).

### Cuidados

- Em produção, desligue a UI e a especificação com `springdoc.swagger-ui.enabled=false` e `springdoc.api-docs.enabled=false` no perfil `prod` (issue #36).
- As anotações `@Operation`, `@ApiResponse` e `@Schema` enriquecem a documentação (descrições, exemplos), mas são opcionais.

---

## Testes: unidade × fatia web

| | `UnidadeServiceTest` | `UnidadeControllerTest` |
|---|---|---|
| Tipo | Teste de unidade, sem Spring | Teste de fatia web (`@WebMvcTest`) |
| Sobe | Nada: só a classe testada | Só a camada web: controller, validação e `@RestControllerAdvice` |
| Dependências | `@Mock` do Mockito (`@ExtendWith(MockitoExtension.class)`) | `@MockitoBean`: um mock colocado no contexto do Spring |
| Testa | Regras e mapeamento do service | Rota, status HTTP, JSON, validação e headers |
| Velocidade | Milissegundos | Rápido: não sobe banco nem a aplicação inteira |

### Mockito em uma frase cada

- `when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0))`: "quando chamarem `save`, devolva o mesmo objeto recebido".
- `verify(repository).save(any(Unidade.class))`: confere que o método foi chamado.
- `any()`: aceita qualquer argumento.

### MockMvc

```java
mvc.perform(post("/api/unidades").contentType(MediaType.APPLICATION_JSON).content(json))
   .andExpect(status().isCreated())
   .andExpect(jsonPath("$.id").value(1))
   .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("uf", "cep")));
```

- `jsonPath("$.campo")` navega no JSON da resposta. `$.campos[*].campo` pega o campo `campo` de cada item da lista.
- Os matchers do Hamcrest (`endsWith`, `containsInAnyOrder`...) deixam as verificações precisas.

### Cuidados

- `@WebMvcTest` **não** carrega service nem repository de verdade. Tudo o que o controller usa precisa de um `@MockitoBean`.
- Um método `void` não aceita `when(...).thenReturn(...)`. Para simular uma exceção nele: `doThrow(new RegraDeNegocioException("RN12.")).when(service).desativar(1L)`.

---

## Teste de integração com Testcontainers

O `UnidadeIntegrationTest` sobe a **aplicação inteira** com um PostgreSQL de verdade, criado em um container só para o teste e descartado no fim.

```java
@SpringBootTest            // sobe o contexto completo
@AutoConfigureMockMvc      // permite chamar a API com o MockMvc
@Testcontainers            // liga e desliga os containers
class UnidadeIntegrationTest {

    @Container
    @ServiceConnection     // aponta o datasource para o container
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18-alpine");
}
```

- O Flyway roda sobre um banco vazio, então o teste também confere as migrações.
- O fluxo testado é `POST → GET → PUT → GET`: o último `GET` prova que a atualização foi gravada.
- O campo é `static` para que um único container sirva a todos os testes da classe.

### Cuidados

- O **Docker precisa estar rodando**. A primeira execução demora mais, porque baixa a imagem.
- É mais lento que os outros tipos. Use para fluxos importantes e deixe os detalhes de validação no `@WebMvcTest`.
- Use a mesma versão do PostgreSQL do `docker-compose.yml`.
