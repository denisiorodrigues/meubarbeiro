# Barbearia API

API REST para gestão de uma rede de barbearias com múltiplas unidades: unidades, equipe, serviços, expediente e agendamentos.

> **Status:** em planejamento. Veja [GESTAO_PROJETO.md](GESTAO_PROJETO.md) para escopo, roadmap e backlog.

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
- Gradle (Kotlin DSL)
- Spring Web MVC, Spring Data JPA e Bean Validation
- PostgreSQL com migrações Flyway
- Springdoc OpenAPI (Swagger)
- JUnit 5 e Testcontainers
- Spring Security com JWT (fase final)

## Pré-requisitos

- JDK 25
- Docker (para executar o PostgreSQL localmente)

## Como executar

Os comandos abaixo valem após a criação do projeto (Fase 0):

```bash
# subir o banco local
docker compose up -d

# executar a aplicação
./gradlew bootRun

# executar os testes
./gradlew test
```

## Estrutura do projeto

Arquitetura em camadas (controller → service → repository), o padrão mais usado em APIs Spring Boot no mercado.

- **Group:** `br.com.meubarbeiro`
- **Artifact:** `barbearia-api`
- **Pacote base:** `br.com.meubarbeiro`

```
barbearia-api/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew / gradlew.bat
├── gradle/wrapper/
├── docker-compose.yml
├── README.md
├── GESTAO_PROJETO.md
└── src/
    ├── main/
    │   ├── java/br/com/meubarbeiro/
    │   │   ├── BarbeariaApiApplication.java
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
        └── java/br/com/meubarbeiro/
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
- Commits seguem o padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/).
- Datas e horas sempre em UTC na persistência e na API, com fuso `America/Fortaleza` tratado na apresentação.

## Documentação

  - [GESTAO_PROJETO.md](GESTAO_PROJETO.md): escopo, atores, entidades, regras de negócio, decisões, roadmap e backlog.