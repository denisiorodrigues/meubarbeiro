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

O `docker-compose.yml` e o `application-dev.yml` usam variáveis de ambiente para os dados do banco. Se nenhuma estiver definida, valem os **valores padrão** escritos nos próprios arquivos, e o projeto funciona sem configurar nada.

| Variável | Padrão | Uso |
|---|---|---|
| `DB_NAME` | `meubarbeiro` | Nome do banco |
| `DB_USERNAME` | `meubarbeiro` | Usuário do banco |
| `DB_PASSWORD` | `meubarbeiro` | Senha do banco |
| `DB_PORT` | `5432` | Porta exposta na sua máquina |

### Como ler a sintaxe

| Arquivo | Sintaxe | Significado |
|---|---|---|
| `docker-compose.yml` | `${DB_PORT:-5432}` | Usa `DB_PORT`; se não existir (ou estiver vazia), usa `5432` |
| `application-dev.yml` | `${DB_PORT:5432}` | Mesma ideia, com a sintaxe do Spring (só `:`) |

### De onde cada ferramenta lê as variáveis

**Docker Compose**, nesta ordem:

1. Variáveis exportadas no terminal (`export DB_PORT=5436`).
2. Arquivo **`.env`** na mesma pasta do `docker-compose.yml`, lido automaticamente.

**Spring Boot**:

1. Variáveis de ambiente do sistema ou do terminal.
2. Configuração de execução da IDE (IntelliJ: *Run → Edit Configurations → Environment variables*).
3. **Não** lê `.env` sozinho. Para isso precisa de configuração extra, como `spring.config.import: optional:file:.env[.properties]` no `application.yml`.

### Mudando os valores no ambiente local

Crie um `.env` na raiz do projeto:

```bash
# .env (NÃO versionar)
DB_NAME=meubarbeiro
DB_USERNAME=meubarbeiro
DB_PASSWORD=minha-senha-local
DB_PORT=5436
```

Boas práticas:

- Coloque o `.env` no `.gitignore`.
- Versione um `.env.example` com os nomes das variáveis e valores de exemplo, para quem clonar o projeto saber o que preencher.
- Se já houver outro PostgreSQL usando a porta `5432` na sua máquina, o `docker compose up` falha. Use `DB_PORT=5436` (ou outra porta livre) e garanta que o Spring também enxergue esse valor.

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

> **Atenção:** o `application.yml` tem `spring.profiles.default: dev`, e o perfil `dev` usa `ddl-auto: create-drop`, que **apaga as tabelas ao desligar**. Se o `SPRING_PROFILES_ACTIVE=prod` for esquecido, a aplicação sobe como dev. Para evitar esse risco, tire o `default: dev` e ative o `dev` só na sua máquina (pela IDE ou com `SPRING_PROFILES_ACTIVE=dev`), ou garanta que o perfil dev nunca consiga alcançar o banco de produção.

### Resumo: dev × produção

| | Dev (sua máquina) | Produção |
|---|---|---|
| Onde ficam os valores | Padrões no YAML ou `.env` local | Painel ou secrets da plataforma |
| Senha | `meubarbeiro` (padrão) | Forte, gerada, só na plataforma |
| Falta de variável | Usa o padrão | Aplicação não sobe |
| `ddl-auto` | `create-drop` | `validate` + Flyway |
| `show-sql` / log | ligado / `debug` | desligado / `info` |
| Banco | Container do `docker-compose.yml` | Banco gerenciado (RDS, Neon, Supabase...) ou container com volume e backup |
