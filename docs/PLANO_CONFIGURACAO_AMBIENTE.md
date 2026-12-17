# Plano: configuração de ambiente fácil e segura (HU00)

## Contexto

Hoje as credenciais do banco têm **valores padrão fracos escritos em arquivos versionados** (`meubarbeiro`/`meubarbeiro` no `docker-compose.yml` e no `application-dev.yml`). Além disso:
- a aplicação conecta como **superusuário** do PostgreSQL;
- a porta do banco é publicada em **todas as interfaces** (o Docker ignora o firewall `ufw`);
- o Spring **não lê o `.env`**;
- `spring.profiles.default: dev` (com `create-drop`) faz qualquer execução sem perfil virar dev.

Objetivo: **um comando prepara tudo** (`./scripts/setup-env.sh`) e nenhuma senha fica no repositório. A aplicação deve usar um usuário com privilégio mínimo e falhar com mensagem clara quando faltar configuração.

Escolhas do usuário:
1. Nenhum padrão de senha, com o `.env` gerado por script.
2. Spring lê o `.env` via `spring.config.import`.
3. Usuário da aplicação separado do superusuário já na HU00.

Situação atual: o repositório é **público**, com secret scanning e push protection **já ligados** (verificado). O `.gitignore` já tem `.env`. Existem `.env.example`, que precisa de correção, e `.env`, vazio e sem commit.

## Passo 0: salvar este plano no projeto (pedido do usuário)

Antes de qualquer outra mudança, copiar este plano para **`docs/PLANO_CONFIGURACAO_AMBIENTE.md`**, em português e no mesmo formato. Ele fica versionado junto da HU00 (commit `docs: plano de configuração de ambiente seguro`) e serve de referência enquanto os passos 1 a 8 são executados.

## Variáveis (`.env`)

| Variável | Quem usa | Padrão? |
|---|---|---|
| `DB_NAME` | compose, Spring | sim: `meubarbeiro` |
| `DB_PORT` | compose, Spring | sim: `5432` |
| `DB_ADMIN_USERNAME` | compose (superusuário do container) | sim: `postgres` |
| `DB_ADMIN_PASSWORD` | compose | **não**: `:?` com mensagem |
| `DB_USERNAME` | init script, Spring (usuário da aplicação) | sim: `meubarbeiro_app` |
| `DB_PASSWORD` | init script, Spring | **não** |

Os nomes `DB_USERNAME`/`DB_PASSWORD` são os mesmos que o perfil `prod` (#36) vai usar.

## Mudanças

### 1. `scripts/setup-env.sh` (novo, executável)
- Se `.env` existe e não está vazio, avisa e sai sem sobrescrever (idempotente).
- Copia o `.env.example` e substitui `DB_ADMIN_PASSWORD` e `DB_PASSWORD` por senhas aleatórias: `openssl rand -base64 48 | tr -dc 'A-Za-z0-9' | head -c 32`. Só alfanuméricos, para não quebrar o parse de `.properties` e do compose.
- Aplica `chmod 600 .env` e imprime os próximos passos.

### 2. `.env.example` (corrigir)
- Tirar a indentação (as linhas começam com espaços).
- Listar as 6 variáveis com senha `troque-me` e comentários curtos.
- Avisar: sem aspas e sem espaços ao redor do `=`, pois o arquivo é lido como `.properties` pelo Spring.

### 3. `.gitignore`
- Trocar `.env` por um bloco próprio: `.env`, `.env.*` e `!.env.example`.

### 4. `docker-compose.yml`
- `POSTGRES_USER: ${DB_ADMIN_USERNAME:-postgres}`
- `POSTGRES_PASSWORD: ${DB_ADMIN_PASSWORD:?Defina DB_ADMIN_PASSWORD no .env (rode ./scripts/setup-env.sh)}`
- Passar `DB_USERNAME` e `DB_PASSWORD` para o container, com `:?` também, para o init script.
- `ports: "127.0.0.1:${DB_PORT:-5432}:5432"`: só a sua máquina acessa.
- Montar `./docker/postgres/init:/docker-entrypoint-initdb.d:ro`.
- Healthcheck: usar o usuário admin. O restante continua como está: PG 18 alpine, volume em `/var/lib/postgresql`, `TZ: UTC`.

### 5. `docker/postgres/init/01-create-app-user.sh` (novo)
Roda **só na primeira criação do volume**. Usa `psql -v ON_ERROR_STOP=1` com variáveis `-v` (`:"app_user"`, `:'app_password'`), sem concatenar strings no SQL, para evitar injeção:
- `CREATE ROLE :"app_user" LOGIN PASSWORD :'app_password' NOSUPERUSER NOCREATEDB NOCREATEROLE;`
- `REVOKE ALL ON DATABASE <db> FROM PUBLIC; GRANT CONNECT ON DATABASE <db> TO :"app_user";`
- `CREATE SCHEMA meubarbeiro AUTHORIZATION :"app_user";`. O usuário da aplicação é dono só desse schema, então pode criar e alterar tabelas ali (necessário para o `create-drop` agora e para o Flyway depois) e nada além.

### 6. Spring
- **`application.yml`**: remover `spring.profiles.default: dev`. Sem perfil, a aplicação não encontra o datasource e **não sobe** (fail fast).
- **`application-dev.yml`**:
  - `spring.config.import: optional:file:.env[.properties]`. Fica só no perfil dev, então produção nunca lê um `.env` esquecido.
  - `url: jdbc:postgresql://localhost:${DB_PORT:5432}/${DB_NAME:meubarbeiro}?currentSchema=meubarbeiro`
  - `username: ${DB_USERNAME:meubarbeiro_app}` e `password: ${DB_PASSWORD}`, **sem padrão**.
- **`build.gradle`**: o dev continua fácil sem depender do `default`:
  ```groovy
  tasks.named('bootRun') { systemProperty 'spring.profiles.active', System.getenv('SPRING_PROFILES_ACTIVE') ?: 'dev' }
  tasks.named('test')    { systemProperty 'spring.profiles.active', 'dev' }
  ```
  Ou seja, `./gradlew bootRun` e `./gradlew test` usam dev, e o `.jar` empacotado nunca usa. No IntelliJ, basta preencher *Active profiles: dev* uma vez na Run Configuration.

### 7. Documentação
- **`README.md`**, seção "Variáveis de ambiente" e passo a passo: `./scripts/setup-env.sh` → `docker compose up -d` → `./gradlew bootRun`. Trocar a tabela pelas 6 variáveis.
- **`docs/HELP.md`**: atualizar a seção "Variáveis de ambiente" (sem padrão de senha, script, `127.0.0.1`, usuário da aplicação e `docker compose down -v` para recriar).
- **`docs/GESTAO_PROJETO.md`**:
  - nova **D21**: credenciais sem padrão, `.env` gerado por script, usuário com privilégio mínimo e banco só em `127.0.0.1`. D20 passa a "Substituída por D21".
  - nova **D22**: perfil dev ativado pelo Gradle, sem `profiles.default`. D19 passa a "Substituída por D22".
  - checklist da Fase 0 e linha no histórico.

### 8. Commits (branch atual da HU00)
- `build: gerar .env com senhas aleatórias e criar usuário da aplicação no banco`
- `docs: documentar configuração de ambiente segura (D21, D22)`

## Fora do escopo (registrar depois)
- Hook `gitleaks` no pre-commit. O GitHub já bloqueia segredos conhecidos no push.
- Testcontainers para os testes não dependerem do banco local (Fase 4).
- Script equivalente para Windows (PowerShell).

## Verificação
1. `.env` vazio → `docker compose up -d` falha com a mensagem do `:?`.
2. `./scripts/setup-env.sh` → `.env` criado com `-rw-------` e duas senhas diferentes. Rodar de novo **não** sobrescreve.
3. `docker compose down -v && docker compose up -d` → container `healthy`. `docker compose logs postgres` mostra o init script rodando.
4. `ss -ltn | grep <porta>` mostra só `127.0.0.1:<porta>`.
5. Conectar como `meubarbeiro_app` com `docker compose exec postgres psql -U meubarbeiro_app -d meubarbeiro`:
   - `CREATE TABLE meubarbeiro.t(id int)` funciona;
   - `CREATE DATABASE x` e `CREATE TABLE public.t(id int)` falham.
6. `./gradlew bootRun` sobe e o log mostra `HikariPool-1 - Start completed`.
7. `./gradlew bootJar && java -jar build/libs/*-SNAPSHOT.jar` **sem** perfil → falha ao configurar o DataSource, o que comprova que não cai em dev por acidente.
8. `./gradlew test` passa, com o banco no ar.
9. `git status` não lista `.env` e `git check-ignore -v .env` confirma.
