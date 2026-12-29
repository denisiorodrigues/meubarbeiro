# Gestão do Projeto: Barbearia API

Documento vivo de escopo, decisões e acompanhamento. Atualize-o sempre que uma decisão mudar.

**Responsável:** você
**Início:** dezembro/2026
**Situação atual:** Fase 1 (Unidades e equipe) em andamento. Fase 0 concluída.
 
---

## 1. Objetivo

Construir uma API REST em Spring Boot para uma rede de barbearias. O sistema permite que clientes agendem horários em qualquer unidade, que barbeiros acompanhem sua agenda e que gestores administrem sua unidade ou a rede inteira.

Objetivo secundário: aprender Spring Boot, Spring Data JPA, Spring Security e boas práticas de API REST desenvolvendo o projeto do zero.
 
---

## 2. Escopo

### Dentro do MVP

- Gestão de unidades
- Gestão de barbeiros por unidade
- Catálogo de serviços por unidade
- Expediente semanal e bloqueios de agenda
- Consulta de horários disponíveis
- Criação, cancelamento e listagem de agendamentos
- Mudança de status do agendamento
- Controle de acesso por perfil
- Tratamento padronizado de erros e validação de entrada
- Testes automatizados das regras de negócio

### Fora do MVP

- Pagamento online
- Notificações por email ou WhatsApp
- Avaliações de clientes
- Controle de estoque e produtos
- Frontend (web ou mobile)
- Programa de fidelidade

---

## 3. Atores e permissões

| Perfil | Descrição | Pode fazer | Não pode fazer |
|---|---|---|---|
| **Cliente** | Pessoa que agenda serviços | Ver unidades, serviços e horários livres; agendar; cancelar os próprios agendamentos; ver o próprio histórico | Ver agenda de outros clientes; alterar preços |
| **Barbeiro** | Profissional que atende | Ver a própria agenda; definir expediente e bloqueios; marcar agendamento como concluído ou não compareceu | Gerenciar outros barbeiros; alterar serviços |
| **Gerente de unidade** | Responsável por uma unidade | Gerenciar barbeiros, serviços e expediente da própria unidade; ver agendamentos da unidade | Acessar outras unidades |
| **Administrador da rede** | Dono ou diretor da rede | Gerenciar unidades e gerentes; visão consolidada de todas as unidades | — |

Observação: "Gerente de unidade" e "Administrador da rede" são papéis de autorização. Na fase de segurança, cada um terá regras próprias.
 
---

## 4. Entidades

| Entidade | Campos principais | Observações |
|---|---|---|
| **Unidade** | id, nome, logradouro, número, bairro, cidade, UF, CEP, telefone, ativa | Raiz da estrutura de dados. Quase tudo pertence a uma unidade. |
| **Usuario** | id, nome, email, telefone, senha (hash), papel, unidade (opcional) | Cada usuário tem um papel (ver "Papéis do usuário" abaixo). `email` é único na rede (D27); `senha` só entra na Fase 5 (D26). |
| **Barbeiro** | id, usuario (1:1), unidade, biografia, ativo | Perfil profissional de um usuário com papel `BARBEIRO`. |
| **Servico** | id, unidade, nome, descrição, duração (minutos), preço, ativo | Cada unidade tem seu próprio catálogo e preços. |
| **Expediente** | id, barbeiro, dia da semana, hora de início, hora de fim | Define quando o barbeiro atende. Pode haver mais de um bloco por dia. |
| **Bloqueio** | id, barbeiro, início, fim, motivo | Folgas, férias e compromissos pontuais. |
| **Agendamento** | id, cliente, barbeiro, unidade, serviço, início, fim, status, preço cobrado, observação, criado em | `unidade` é gravada no momento da criação para facilitar relatórios. Status: `AGENDADO`, `CONCLUIDO`, `CANCELADO`, `NAO_COMPARECEU`. |

### Papéis do usuário

Valores do campo `papel` de **Usuario**. O que cada perfil pode fazer está na seção 3.

| Papel | Perfil | Campo `unidade` | Acesso aos dados |
|---|---|---|---|
| `CLIENTE` | Cliente | Não obrigatório | Só os próprios agendamentos (RN15) |
| `BARBEIRO` | Barbeiro | Não obrigatório: a unidade fica em **Barbeiro** (RN09) | A própria agenda |
| `GERENTE_UNIDADE` | Gerente de unidade | Obrigatório | Só a própria unidade (RN13) |
| `ADMIN_REDE` | Administrador da rede | Não obrigatório | Todas as unidades (RN14) |

### Relacionamentos

```
Unidade 1 ── N Barbeiro
Unidade 1 ── N Servico
Unidade 1 ── N Usuario (apenas gerentes)
Barbeiro 1 ── N Expediente
Barbeiro 1 ── N Bloqueio
Barbeiro 1 ── N Agendamento
Servico  1 ── N Agendamento
Usuario(cliente) 1 ── N Agendamento
```
 
---

## 5. Regras de negócio

### Agendamento

- RN01: um barbeiro não pode ter dois agendamentos com horários sobrepostos.
- RN02: o horário final é calculado a partir da duração do serviço.
- RN03: o agendamento só pode ser criado dentro do expediente do barbeiro.
- RN04: o agendamento não pode cair em um bloqueio do barbeiro.
- RN05: o cliente só cancela os próprios agendamentos, com antecedência mínima configurável por unidade (padrão: 2 horas).
- RN06: o preço é copiado do serviço para o agendamento na criação. Mudanças futuras de preço não alteram o histórico.
- RN07: transições de status inválidas são rejeitadas (ex.: concluir um agendamento cancelado).
- RN08: a unidade do agendamento é a unidade do barbeiro no momento da criação.

### Unidades e equipe

- RN09: um barbeiro pertence a uma única unidade por vez.
- RN10: um serviço pertence a uma única unidade. Serviços iguais em unidades diferentes são cadastros separados.
- RN11: ao desativar um barbeiro, agendamentos futuros precisam ser tratados antes (cancelados ou remanejados).
- RN12: não é possível desativar uma unidade que tenha agendamentos futuros em aberto.

### Acesso

- RN13: gerente de unidade só acessa dados da própria unidade.
- RN14: administrador da rede acessa todas as unidades.
- RN15: cliente só vê os próprios agendamentos.

---

## 6. Decisões

| # | Decisão | Justificativa | Situação |
|---|---|---|---|
| D01 | Suporte a múltiplas unidades desde o início | Evita refatoração grande depois | **Confirmada** |
| D02 | Código em inglês, documentação e mensagens ao usuário em português | Padrão comum em projetos Java; facilita o uso com bibliotecas | Substituída por D23 |
| D03 | Java 25 e Spring Boot 4.x | Versões LTS e atuais; confirmar no start.spring.io na Fase 0 | **Confirmada** |
| D04 | Gradle com Kotlin DSL | Padrão atual do ecossistema Spring | Substituída por D15 |
| D05 | PostgreSQL como banco principal, com Docker | Mais próximo de produção que H2 | **Confirmada**  |
| D06 | Segurança (JWT) na Fase 5, não no início | Permite focar primeiro no domínio e na API | **Confirmada**  |
| D07 | Serviços cadastrados por unidade | Preços e durações podem variar entre unidades | **Confirmada** |
| D08 | Cliente precisa de conta para agendar | Simplifica histórico e cancelamento | **Confirmada** |
| D09 | Barbeiro vinculado a uma unidade por vez | Simplifica agenda e relatórios no MVP | **Confirmada** |
| D10 | Cancelamento com antecedência mínima de 2 horas | Regra comum no setor; configurável | **Confirmada** |
| D11 | Arquitetura em camadas (`controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `exception`, `config`) | Padrão mais comum em vagas e projetos Spring Boot; fácil de aprender | **Confirmada** |
| D12 | Flyway para migrações do banco | Versiona o esquema junto com o código; padrão de mercado | **Confirmada** |
| D13 | DTOs como `record` e entidades nunca expostas na API | Separa contrato da API do modelo de dados | **Confirmada**  |
| D14 | Pacote base `br.com.meubarbeiro` | Nome do produto; pacotes Java não aceitam espaço | Substituída por D16 |
| D15 | Gradle com Groovy DSL (`../build.gradle`) | É o que o projeto usa hoje; migrar para Kotlin DSL fica como opção futura | **Confirmada** |
| D16 | Pacote base `br.com.meubarbeiro.meubarbeiro` | É o pacote real do código (`group` + nome do módulo do Spring Initializr) | **Confirmada** |
| D17 | `ddl-auto: create-drop` na Fase 0 e início da Fase 1; Flyway (D12) com `ddl-auto: validate` ao fechar a Fase 1 | Aprender o mapeamento JPA primeiro e depois entender na prática por que migrações existem | **Confirmada** |
| D18 | GitHub Flow: `main` protegida por ruleset, mudanças só por Pull Request com squash merge | Fluxo mais usado hoje; mantém o histórico limpo | **Confirmada** |
| D19 | Configuração em `application.yml` (comum) + `application-{perfil}.yml`, com `dev` como perfil padrão | Separa configurações por ambiente; padrão de mercado | Substituída por D22 |
| D20 | PostgreSQL 18 via `../docker-compose.yml`, credenciais por variável de ambiente com padrão local | Ambiente reproduzível sem senha fixa no código de produção | Substituída por D21 |
| D21 | Credenciais sem valor padrão em arquivos versionados: `.env` gerado por `scripts/setup-env.sh` com senhas aleatórias; aplicação usa um usuário com privilégio mínimo (dono só do schema `meubarbeiro`); banco publicado só em `127.0.0.1` | Repositório público; reduz o impacto de vazamentos, bugs e injeção de SQL; mesmo modelo usado em produção | **Confirmada** |
| D22 | Sem perfil padrão do Spring: `dev` ativado pelo `./gradlew bootRun`/`test` (ou pela IDE); o `.jar` sem `SPRING_PROFILES_ACTIVE` não sobe | Evita que produção suba como dev, com `create-drop` | **Confirmada** |
| D23 | Código em português (classes, métodos, campos, pacotes de domínio e rotas da API, ex.: `Unidade`, `criar`, `/api/unidades`), assim como documentação e mensagens ao usuário. Nomes de branch continuam em inglês (seção 8) | O domínio é brasileiro e o projeto é de aprendizado: os nomes ficam iguais aos do documento (Unidade, Barbeiro, Agendamento) e às regras de negócio. Termos técnicos do framework seguem como são (`Controller`, `Service`, `Request`, `Response`) | **Confirmada** (a parte das branches foi substituída por D24) |
| D24 | Nomes de branch em português, sem acento, a partir da HU02. Branches já criadas, como `feat/hu01-register-units`, mantêm o nome | Mantém branch, código e documentação no mesmo idioma (D23) | **Confirmada** |
| D26 | A HU02 cadastra gerentes sem senha. A coluna `senha` (hash) entra na Fase 5, por uma nova migração Flyway, e os gerentes já cadastrados definem então a primeira senha | Sem login (D06), a senha não teria uso agora, e guardá-la seria um risco sem benefício | **Confirmada** (ampliada por D32) |
| D27 | Email de `Usuario` único em toda a rede, para todos os papéis, gravado em minúsculas. O service verifica antes e responde 409; o banco garante com `UNIQUE` | Cada email identifica uma só conta, o que simplifica o login na Fase 5. A restrição no banco cobre cadastros simultâneos | **Confirmada** |
| D28 | Uma unidade pode ter vários gerentes, sem indicar um principal. Cada gerente pertence a uma única unidade | Segue a relação `Unidade 1 ── N Usuario` da seção 4 e facilita turnos, férias e troca de gerente | **Confirmada** |
| D29 | Unidade inativa não recebe novos gerentes: o service responde 409. Gerentes já vinculados continuam na unidade quando ela é desativada | Evita vincular alguém por engano a uma unidade fechada. A chave estrangeira só garante que a unidade existe, não que está ativa | **Confirmada** (ampliada por D30) |
| D30 | Ninguém pode ser cadastrado em uma unidade inativa, seja gerente ou barbeiro, nem transferido para ela: o service responde 409. Amplia a D29, que tratava só de gerentes | Uma unidade fechada não deve ganhar equipe nova; a mesma regra para todos evita exceções, e bloquear a transferência impede contornar a regra | **Confirmada** |
| D31 | Cada Unidade guarda seu fuso (nome IANA, ex.: `America/Fortaleza`). Expediente usa dia da semana e hora locais da unidade. Agendamento e Bloqueio são instantes, em UTC no banco e na API. A data na consulta de horários livres é a data local da unidade | O expediente é uma regra do relógio da loja: em UTC, o dia da semana poderia mudar e o horário de verão deslocaria a agenda. O fuso por unidade permite abrir lojas em outros estados | **Confirmada** |
| D32 | Clientes também são cadastrados sem senha até a Fase 5 (HU14). Quem já estiver cadastrado sem senha, de qualquer papel, define a primeira senha pela HU16. Amplia a D26, que tratava só de gerentes | Os agendamentos (Fase 3) precisam de clientes antes de existir login (D06). A mesma regra para todos evita guardar senhas sem uso | **Confirmada** |

Ao mudar uma decisão, mantenha a linha e marque a nova como D-número seguinte, sem apagar o histórico.
 
---

## 7. Roadmap

| Fase | Entrega | Critério de conclusão |
|---|---|---|
| **Fase 0: Preparação** | Projeto Gradle criado, Docker com PostgreSQL, primeira aplicação subindo, README e este documento | `./gradlew bootRun` sobe sem erro e conecta ao banco |
| **Fase 1: Unidades e equipe** | Entidades Unidade, Usuario, Barbeiro; CRUD completo | Endpoints testados e documentados |
| **Fase 2: Catálogo e expediente** | Serviço, Expediente e Bloqueio; CRUD e consulta de horários livres | Horários livres calculados corretamente em testes |
| **Fase 3: Agendamentos** | Criar, cancelar, listar e mudar status; regras RN01 a RN08 | Todas as regras de negócio cobertas por testes |
| **Fase 4: Qualidade** | Tratamento global de erros, validação, paginação, testes de integração | Cobertura das regras críticas e respostas de erro padronizadas |
| **Fase 5: Segurança** | Spring Security, JWT, autorização por perfil e por unidade | Regras RN13 a RN15 verificadas em testes |
| **Fase 6: Melhorias** | Notificações, relatórios, avaliações (opcional) | Decidido ao final da Fase 5 |

### Fase 0: tarefas

Branch: `build/hu00-postgres-docker`

- [x] Projeto criado no Spring Initializr com Gradle (Groovy), Java 25 e pacote `br.com.meubarbeiro.meubarbeiro`
- [x] Repositório no GitHub com a `main` protegida (ruleset exigindo PR)
- [x] Dependências: Spring Web, Spring Data JPA, Validation, PostgreSQL Driver
- [x] `../docker-compose.yml` com PostgreSQL 18
- [x] `application.yml` e `application-dev.yml` (trocar o `application.properties` gerado)
- [x] `.env` gerado por `scripts/setup-env.sh`, usuário da aplicação com privilégio mínimo e banco só em `127.0.0.1` (D21, D22)
- [x] Criar as pastas das camadas (seção "Estrutura do projeto" do README)
- [x] `docker compose up -d` e `./gradlew bootRun` sobem sem erro e a aplicação conecta ao banco
- [x] README e este documento versionados no repositório
- [x] PR aberto, revisado e mesclado na `main`

---

## 8. Backlog de histórias

Formato: **Como** [ator], **quero** [ação], **para** [benefício].

| ID | História | Fase | Prioridade | Situação |
|---|---|---|---|---|
| HU01 | Como administrador da rede, quero cadastrar unidades, para expandir a rede | 1 | Alta | Concluída |
| HU02 | Como administrador da rede, quero cadastrar gerentes para cada unidade, para delegar a gestão | 1 | Alta | Em andamento |
| HU03 | Como gerente, quero cadastrar barbeiros na minha unidade, para montar a equipe | 1 | Alta | Pendente |
| HU04 | Como gerente, quero cadastrar serviços com duração e preço, para oferecer o catálogo | 2 | Alta | Pendente |
| HU05 | Como barbeiro, quero definir meu expediente semanal, para que os clientes saibam quando posso atender | 2 | Alta | Pendente |
| HU06 | Como barbeiro, quero registrar folgas e bloqueios, para não receber agendamentos nesses períodos | 2 | Média | Pendente |
| HU07 | Como cliente, quero ver os horários livres de um barbeiro para um serviço, para escolher um horário | 2 | Alta | Pendente |
| HU08 | Como cliente, quero agendar um serviço, para garantir meu horário | 3 | Alta | Pendente |
| HU09 | Como cliente, quero cancelar meu agendamento com antecedência, para liberar o horário | 3 | Alta | Pendente |
| HU10 | Como cliente, quero ver meu histórico de agendamentos, para acompanhar meus atendimentos | 3 | Média | Pendente |
| HU11 | Como barbeiro, quero marcar um atendimento como concluído ou não comparecido, para manter o histórico correto | 3 | Alta | Pendente |
| HU12 | Como gerente, quero ver a agenda da unidade por dia, para organizar a operação | 3 | Média | Pendente |
| HU13 | Como administrador, quero ver um resumo consolidado de todas as unidades, para acompanhar a rede | 6 | Baixa | Pendente |
| HU14 | Como cliente, quero criar minha conta, para poder agendar | 3 | Alta | Pendente |
| HU15 | Como usuário, quero entrar com email e senha, para acessar o sistema conforme o meu papel | 5 | Alta | Pendente |
| HU16 | Como usuário já cadastrado sem senha, quero definir minha primeira senha, para acessar o sistema | 5 | Alta | Pendente |

A HU14 cria a conta sem senha, como na HU02, e vem antes da HU08: não há agendamento sem cliente (D08). A senha entra na Fase 5, com a HU15 e a HU16.

### Tarefas técnicas

Não são histórias de usuário, mas fazem parte das fases do roadmap.

| Tarefa | Fase | Issue | Situação |
|---|---|---|---|
| Tratamento global de erros e validação | 4 | #33 | Pendente |
| Segurança com Spring Security e JWT (base da HU15 e da HU16) | 5 | #34 | Pendente |
| Configurar perfil de produção (`application-prod.yml`) | 5 | #36 | Pendente |

### Convenção de branches

Padrão, alinhado aos tipos do Conventional Commits. As branches ficam em português, como o código (D23, D24):

```
<tipo>/<id-da-história>-<descrição-curta-em-português>
```

- **Tipo:** `feat`, `fix`, `test`, `refactor`, `build`, `docs` ou `chore`.
- **ID:** `hu01`, `hu02` etc., em minúsculas, para ligar a branch ao backlog.
- **Descrição:** de 2 a 4 palavras em português, em minúsculas, separadas por hífen, **sem acento, sem `ç`** e sem espaço (ex.: `servicos`, `cancelar`, `seguranca`).
- Uma branch por história. Se a história for grande, divida (ex.: `feat/hu08-criar-agendamento-validacao`).

| História | Branch |
|---|---|
| HU01 | `feat/hu01-register-units` (criada antes da D24; mantém o nome) |
| HU02 | `feat/hu02-cadastrar-gerentes` |
| HU03 | `feat/hu03-cadastrar-barbeiros` |
| HU04 | `feat/hu04-cadastrar-servicos` |
| HU05 | `feat/hu05-expediente-barbeiro` |
| HU06 | `feat/hu06-folgas-barbeiro` |
| HU07 | `feat/hu07-horarios-disponiveis` |
| HU08 | `feat/hu08-criar-agendamento` |
| HU09 | `feat/hu09-cancelar-agendamento` |
| HU10 | `feat/hu10-historico-agendamentos` |
| HU11 | `feat/hu11-status-agendamento` |
| HU12 | `feat/hu12-agenda-diaria-unidade` |
| HU13 | `feat/hu13-resumo-rede` |
| HU14 | `feat/hu14-cadastrar-cliente` |
| HU15 | `feat/hu15-login` |
| HU16 | `feat/hu16-primeira-senha` |

Branches que não são história:

- `build/hu00-postgres-docker`: Fase 0 (Docker com PostgreSQL), já concluída
- `feat/tratamento-erros`: Fase 4
- `build/migracoes-flyway`: Flyway e `ddl-auto: validate` (issue #32)
- `build/integracao-continua`: pipeline de CI no GitHub Actions (issue #31)
- `build/perfil-producao`: perfil `prod` (issue #36)
- `feat/seguranca-jwt`: Fase 5
- `fix/hu08-agendamentos-sobrepostos`: correção de bug ligado a uma história
- `test/hu08-rn01-casos-sobreposicao`: testes de uma regra de negócio específica
- `docs/atualizar-backlog`: ajustes só na documentação

Fluxo:

1. Crie a branch a partir da `main` atualizada: `git switch -c feat/hu02-cadastrar-gerentes`.
2. Ao terminar, abra o PR com o título no formato `feat: HU01 cadastrar unidades`.
3. Depois do merge, marque a história como concluída no backlog e apague a branch.

---

## 9. Definição de pronto

Uma funcionalidade está pronta quando:

- [ ] O código compila e os testes passam
- [ ] As regras de negócio relacionadas têm testes
- [ ] Erros retornam o formato padronizado de resposta
- [ ] Os endpoints estão documentados (OpenAPI/Swagger, quando configurado)
- [ ] Os dados de exemplo ou migrações estão atualizados
- [ ] Este documento foi atualizado (status do backlog e decisões, se houver)

---

## 10. Riscos

| Risco | Impacto | Probabilidade | Mitigação |
|---|---|---|---|
| Escopo crescer antes do MVP ficar pronto | Alto | Alta | Manter a seção 2 como referência; itens novos vão para a Fase 6 |
| Curva de aprendizado de Spring Security | Médio | Alta | Deixar para a Fase 5, depois do domínio estar sólido |
| Regras de conflito de horário com erros sutis | Alto | Média | Testes específicos para RN01 e RN02, incluindo casos de borda |
| Mudanças de versão do Spring Boot durante o projeto | Baixo | Média | Fixar a versão no `../build.gradle` e atualizar em etapas |
 
---

## 11. Glossário

- **Unidade**: uma loja física da barbearia.
- **Expediente**: horário em que um barbeiro está disponível para atender.
- **Bloqueio**: período em que um barbeiro não atende, por qualquer motivo.
- **Agendamento**: reserva de um serviço com um barbeiro em um horário.
- **Slot**: intervalo de tempo disponível para um agendamento.

---

## 12. Histórico de alterações

| Data | Alteração |
|---|---|
| 09/12/2026 | Criação do documento. Escopo com múltiplas unidades, atores, entidades, regras e roadmap. |
| 09/12/2026 | Adotada arquitetura em camadas (D11), Flyway (D12) e DTOs como record (D13). Estrutura de pastas detalhada no README. |
| 09/12/2026 | Pacote base definido como `br.com.meubarbeiro` (D14). |
| 09/12/2026 | Java 25 aplicado no `../build.gradle` (D03, antes configurado como 27). Gradle com Groovy DSL (D15, substitui D04) e pacote base `br.com.meubarbeiro.meubarbeiro` (D16, substitui D14), alinhando o documento ao código. |
| 09/12/2026 | Adicionada a convenção de nomes de branches e as branches sugeridas para HU01 a HU13 (seção 8). |
| 09/12/2026 | Início da Fase 0. Decisões D17 a D20 (ddl-auto inicial, GitHub Flow, perfis de configuração, PostgreSQL via Docker) e checklist da Fase 0 na seção 7. |
| 16/12/2026 | Confirmadas as decisões D07, D08, D09, D10 e D12 (issues #7, #8, #9, #10 e #12 no GitHub) e D17 a D20, já aplicadas na Fase 0. A adoção do Flyway (D12) segue na issue #32. |
| 16/12/2026 | Configuração de ambiente segura (D21, substitui D20) e perfil dev sem padrão (D22, substitui D19). Plano em `docs/PLANO_CONFIGURACAO_AMBIENTE.md`. Checklist da Fase 0 atualizado. |
| 23/12/2026 | Fase 0 concluída (checklist completo, HU00 mesclada no PR #37). HU01 em andamento: `POST /api/unidades` com validação, `ProblemDetail` para erros, Flyway com `V1__create_unidade.sql` e `ddl-auto: validate` (D17, issue #32) e documentação OpenAPI (Swagger UI). |
| 23/12/2026 | Código em português (D23, substitui D02). Convenções e exemplos do README ajustados. |
| 23/12/2026 | Branches em português a partir da HU02 (D24). Tabela de branches da seção 8 atualizada. |
| 27/12/2026 | HU01 concluída (PR #39): listar com paginação, buscar, atualizar e desativar unidades, com a RN12 verificada por um `AgendamentoGateway` provisório até a Fase 3, e teste de integração com Testcontainers. |
| 27/12/2026 | Regras do cadastro de gerentes (HU02): senha só na Fase 5 (D26), email único na rede (D27), vários gerentes por unidade (D28) e unidade inativa não recebe gerente (D29). |
| 27/12/2026 | Unidade inativa não recebe cadastro novo nem transferência, de gerente ou de barbeiro (D30, amplia D29). Critério incluído na HU03 (issue #19). |
| 27/12/2026 | Fuso horário guardado por unidade; expediente em hora local e instantes em UTC (D31). Convenção do README ajustada. |
| 28/12/2026 | README e HELP atualizados: os testes só precisam do Docker aberto (Testcontainers) e o CI roda em cada PR (issue #31, PR #41). Corrigida a referência à D31 neste histórico. |
| 28/12/2026 | Papéis do usuário separados em uma tabela própria na seção 4, sem mudança de regra. HU02 em andamento. |
| 29/12/2026 | Backlog com as histórias de conta e acesso: HU14 (conta do cliente, Fase 3), HU15 (login) e HU16 (primeira senha), ambas na Fase 5. Tabela de tarefas técnicas das Fases 4 e 5 na seção 8. |
| 29/12/2026 | Clientes cadastrados sem senha até a Fase 5 (D32, amplia D26). |
