# Meu Barbeiro API

API REST para gestão de uma rede de barbearias com múltiplas unidades: unidades, equipe, serviços, expediente e agendamentos.

> **Status:** Fase 0 (preparação) em andamento. Veja [GESTAO_PROJETO.md](docs/GESTAO_PROJETO.md) para escopo, roadmap e backlog.

## Funcionalidades previstas

- Cadastro e gestão de unidades (endereço, contato, status)
- Cadastro de barbeiros vinculados a uma unidade
- Catálogo de serviços por unidade (duração e preço)
- Expediente semanal e bloqueios (folgas, férias, compromissos)
- Consulta de horários disponíveis
- Agendamento, cancelamento e mudança de status
- Perfis de acesso: cliente, barbeiro, gerente de unidade e administrador da rede

## Stack

- Java 25 (LTS)
- Spring Boot 4.x
- Gradle (Groovy DSL, `build.gradle`)
- Spring Web MVC, Spring Data JPA e Bean Validation
- PostgreSQL 18 (Docker), com migrações Flyway a partir da Fase 1
- Springdoc OpenAPI (Swagger)
- JUnit 5 e Testcontainers
- Spring Security com JWT (Fase 5)

## Pré-requisitos

- JDK 25
- Docker com Docker Compose
- `openssl` (para gerar as senhas locais)

## Como executar

```bash
# 1. criar o .env com senhas aleatórias (só na primeira vez)
./scripts/setup-env.sh

# 2. subir o banco local
docker compose up -d

# 3. executar a aplicação (o Gradle ativa o perfil dev)
./gradlew bootRun

# 4. executar os testes (precisam do banco no ar)
./gradlew test

# parar o banco (os dados ficam no volume)
docker compose down

# parar o banco e apagar os dados (necessário se trocar as senhas do .env)
docker compose down -v
```

No Windows, use `gradlew.bat` no lugar de `./gradlew` e rode o script pelo Git Bash.

### Executando pelo IntelliJ

A aplicação **não tem perfil padrão** (D22). O `./gradlew bootRun` ativa o perfil `dev` sozinho, mas o botão ▶ do IntelliJ roda a classe principal direto e precisa ser configurado **uma vez**:

1. Abra **Run → Edit Configurations...** e selecione **MeubarbeiroApplication**.
2. Em **Active profiles**, digite `dev`. Se o campo não aparecer, clique em **Modify options → Active profiles**.
3. Confira que o **Working directory** é a raiz do projeto (o padrão). É de lá que o `.env` é lido.
4. Clique em **OK** e rode a aplicação.

O log deve mostrar `The following 1 profile is active: "dev"` e `HikariPool-1 - Start completed`.

Sem o perfil, a aplicação para com este erro, e isso é **esperado**:

```
Failed to configure a DataSource: 'url' attribute is not specified and no embedded datasource could be configured.
...
If you have database settings to be loaded from a particular profile you may need to activate it (no profiles are currently active).
```

A solução é o passo 2 acima. Outros erros comuns estão em [docs/HELP.md](docs/HELP.md#erros-comuns).

### Variáveis de ambiente

Ficam no arquivo `.env`, que é criado pelo `./scripts/setup-env.sh` e **nunca é versionado**. O modelo está em `.env.example`. As senhas não têm valor padrão: se faltarem, o `docker compose` e a aplicação param com uma mensagem de erro.

| Variável | Padrão | Uso |
|---|---|---|
| `DB_NAME` | `meubarbeiro` | Nome do banco |
| `DB_PORT` | `5432` (`5436` no `.env.example`) | Porta do banco na sua máquina, publicada só em `127.0.0.1` |
| `DB_ADMIN_USERNAME` | `postgres` | Superusuário do PostgreSQL, só para administração |
| `DB_ADMIN_PASSWORD` | — (obrigatória) | Senha do superusuário |
| `DB_USERNAME` | `meubarbeiro_app` | Usuário da aplicação, com acesso só ao schema `meubarbeiro` |
| `DB_PASSWORD` | — (obrigatória) | Senha do usuário da aplicação |

Detalhes em [docs/HELP.md](docs/HELP.md) e [docs/PLANO_CONFIGURACAO_AMBIENTE.md](docs/PLANO_CONFIGURACAO_AMBIENTE.md).

## Estrutura do projeto

Arquitetura em camadas (controller → service → repository), o padrão mais usado em APIs Spring Boot no mercado.

- **Group:** `br.com.meubarbeiro`
- **Artifact:** `meubarbeiro`
- **Pacote base:** `br.com.meubarbeiro.meubarbeiro`

```
meubarbeiro/
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
├── gradle/wrapper/
├── docker-compose.yml
├── .env.example             # modelo do .env (o .env real não é versionado)
├── docker/postgres/init/    # cria o usuário da aplicação no primeiro start do banco
├── scripts/setup-env.sh     # gera o .env com senhas aleatórias
├── README.md
├── docs/                    # gestão do projeto, ajuda e planos
└── src/
    ├── main/
    │   ├── java/br/com/meubarbeiro/meubarbeiro/
    │   │   ├── MeubarbeiroApplication.java
    │   │   ├── config/          # configurações (segurança, OpenAPI, CORS, Jackson)
    │   │   ├── controller/      # endpoints REST (@RestController)
    │   │   ├── service/         # regras de negócio (@Service)
    │   │   ├── repository/      # acesso a dados (Spring Data JPA)
    │   │   ├── entity/          # entidades JPA (@Entity)
    │   │   ├── enums/           # Role, AppointmentStatus etc.
    │   │   ├── dto/
    │   │   │   ├── request/     # dados de entrada (records com validação)
    │   │   │   └── response/    # dados de saída
    │   │   ├── mapper/          # conversão entity <-> DTO
    │   │   ├── exception/       # exceções de negócio e @RestControllerAdvice
    │   │   └── security/        # JWT, filtros, UserDetails (Fase 5)
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── application-test.yml
    │       └── db/migration/    # scripts Flyway (V1__create_units.sql ...)
    └── test/
        └── java/br/com/meubarbeiro/meubarbeiro/
            ├── controller/      # testes de API (@WebMvcTest)
            ├── service/         # testes unitários das regras de negócio
            └── repository/      # testes com banco real (Testcontainers)
```

### Responsabilidade de cada camada

| Camada | Faz | Não faz |
|---|---|---|
| `controller` | Recebe a requisição, valida o DTO, chama o service, devolve a resposta HTTP | Regra de negócio, acesso direto ao repository |
| `service` | Regras de negócio, transações (`@Transactional`), orquestração | Conhecer HTTP (status, headers) |
| `repository` | Consultas ao banco | Regra de negócio |
| `entity` | Mapeamento das tabelas | Ser exposta diretamente na API |
| `dto` | Contrato de entrada e saída da API | Lógica |
| `mapper` | Converter entre entity e DTO | Acessar banco |
| `exception` | Exceções de negócio e tratamento global de erros | — |

### Exemplo: nomes de arquivos de uma funcionalidade

```
controller/UnitController.java
service/UnitService.java
repository/UnitRepository.java
entity/Unit.java
dto/request/UnitRequest.java
dto/response/UnitResponse.java
mapper/UnitMapper.java
exception/ResourceNotFoundException.java
```

## Convenções

- **Código** (classes, métodos, campos, endpoints): inglês.
- **Documentação, mensagens de erro e textos para o usuário**: português.
- **Commits:** [Conventional Commits](https://www.conventionalcommits.org/pt-br/), por exemplo `feat(unit): cria entidade Unit`.
- **Branches:** `<tipo>/<id-da-história>-<descrição-em-inglês>`, por exemplo `feat/hu01-register-units`. Lista completa na seção 8 do [GESTAO_PROJETO.md](docs/GESTAO_PROJETO.md).
- **Fluxo:** a `main` é protegida e só recebe mudanças por Pull Request.
- **Datas e horas:** sempre em UTC na persistência e na API, com fuso `America/Fortaleza` tratado na apresentação.

## Documentação

- [GESTAO_PROJETO.md](docs/GESTAO_PROJETO.md): escopo, atores, entidades, regras de negócio, decisões, roadmap, backlog e convenção de branches.