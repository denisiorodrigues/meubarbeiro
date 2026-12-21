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
| Sem perfil padrão | `application.yml` + `build.gradle` | O `.jar` subir em dev (`create-drop`) por esquecimento |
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
- outros casos: `SPRING_PROFILES_ACTIVE=dev`.

Sem perfil, a aplicação falha com `Failed to configure a DataSource`. Isso é de propósito: impede que o `.jar` suba como dev (com `create-drop`) por esquecimento.

#### Configurando o IntelliJ

1. **Run → Edit Configurations...** → selecione **MeubarbeiroApplication**.
2. Em **Active profiles**, digite `dev`. Se o campo não aparecer: **Modify options → Active profiles**.
3. **Working directory**: deixe a raiz do projeto (o padrão), porque o `.env` é lido de lá.
4. **OK** e rode. O log deve mostrar `The following 1 profile is active: "dev"` e `HikariPool-1 - Start completed`.

### Erros comuns

| Erro | Causa | Solução |
|---|---|---|
| `Failed to configure a DataSource ... (no profiles are currently active)` | Rodou sem o perfil `dev` (IDE ou `.jar`) | Active profiles `dev` na IDE ou `SPRING_PROFILES_ACTIVE=dev` |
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

No `application-dev.yml`, o padrão `${DB_PASSWORD:meubarbeiro}` é conveniente. Em produção, ele é perigoso: se alguém esquecer de definir a variável, a aplicação sobe com uma senha fraca e conhecida. Por isso o `application-prod.yml` usa as variáveis **sem padrão**:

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

> O projeto não tem perfil padrão (D22). Se o `SPRING_PROFILES_ACTIVE=prod` for esquecido, a aplicação **não sobe**, em vez de subir como dev com `create-drop`.

### Resumo: dev × produção

| | Dev (sua máquina) | Produção |
|---|---|---|
| Onde ficam os valores | `.env` local, gerado por script | Painel ou secrets da plataforma |
| Senha | Aleatória, só no `.env` local | Forte, gerada, só na plataforma |
| Falta de senha | Não sobe (as outras variáveis têm padrão) | Aplicação não sobe |
| `ddl-auto` | `create-drop` | `validate` + Flyway |
| `show-sql` / log | ligado / `debug` | desligado / `info` |
| Banco | Container do `docker-compose.yml` | Banco gerenciado (RDS, Neon, Supabase...) ou container com volume e backup |

---

## Validação de entrada e tratamento de erros

### O caminho de uma requisição inválida

```
POST /unidades  { "uf": "SPX", "cep": "123" }
        │
        ▼
@Valid @RequestBody UnidadeRequest   →  Bean Validation confere @NotBlank, @Size, @Pattern...
        │  falhou
        ▼
MethodArgumentNotValidException       →  o controller nem chega a executar
        │
        ▼
@RestControllerAdvice                 →  procura um @ExceptionHandler para essa exceção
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
| `@ExceptionHandler(MethodArgumentNotValidException.class)` | "Quando essa exceção específica subir de qualquer controller, chame este método." |
| `ProblemDetail` | Formato padrão de erro HTTP (RFC 9457), já incluso no Spring. |

### Exemplo

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record CampoInvalido(String campo, String mensagem) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)   // sem esta linha, o método nunca é chamado
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {
        List<CampoInvalido> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new CampoInvalido(e.getField(), e.getDefaultMessage()))
                .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Um ou mais campos são inválidos");
        problem.setTitle("Dados inválidos");
        problem.setProperty("campos", campos);
        return problem;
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
  "instance": "/unidades",
  "campos": [
    { "campo": "uf",  "mensagem": "deve ter exatamente 2 caracteres" },
    { "campo": "cep", "mensagem": "deve conter 8 digitos" }
  ]
}
```

### Cuidados

- **Sem o `@ExceptionHandler` em cima do método**, o `@RestControllerAdvice` não sabe que ele existe. O Spring responde com o 400 padrão, sem a lista `campos`.
- `@Valid` em **parâmetros simples** (`@PathVariable`, `@RequestParam` com `@Min`, `@NotBlank`...) lança outra exceção (`HandlerMethodValidationException`), que precisa de um handler próprio.
- Escreva as mensagens das anotações em português (D02): elas vão direto para o cliente da API.
