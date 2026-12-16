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

## Como executar

```bash
# 1. subir o banco local
docker compose up -d

# 2. executar a aplicação (perfil dev é o padrão)
./gradlew bootRun

# 3. executar os testes
./gradlew test

# parar o banco (os dados ficam no volume)
docker compose down

# parar o banco e apagar os dados
docker compose down -v
```

No Windows, use `gradlew.bat` no lugar de `./gradlew`.

### Variáveis de ambiente

Os valores padrão servem para desenvolvimento local. Para trocar, defina as variáveis antes de subir o banco e a aplicação:

| Variável | Padrão | Uso |
|---|---|---|
| `DB_NAME` | `meubarbeiro` | Nome do banco |
| `DB_USERNAME` | `meubarbeiro` | Usuário do banco |
| `DB_PASSWORD` | `meubarbeiro` | Senha do banco |
| `DB_PORT` | `5432` | Porta exposta na sua máquina |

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
├── README.md
├── GESTAO_PROJETO.md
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