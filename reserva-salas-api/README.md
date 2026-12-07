# API de Reserva de Salas — Simulado Prático

API REST para **cadastrar salas** e **gerenciar reservas**. Ela impede reservas em salas inativas, acima da capacidade, com período inválido ou com conflito de horário.

Feita com **Java 17+, Spring Boot 3, Spring Data JPA, Spring Security (HTTP Basic), Flyway e PostgreSQL**.

> O código é comentado para servir de **material de consulta**. Cada classe explica **o que** faz e **por que** foi feita assim.

---

## Sumário

1. [Pré-requisitos](#1-pré-requisitos)
2. [Como rodar o projeto](#2-como-rodar-o-projeto)
3. [Como testar a API](#3-como-testar-a-api)
4. [Rotas da API](#4-rotas-da-api)
5. [Códigos HTTP usados](#5-códigos-http-usados-e-por-quê)
6. [Estrutura do projeto](#6-estrutura-do-projeto-camadas)
7. [Decisões importantes](#7-decisões-importantes-o-que-o-professor-avalia)
8. [Roteiro para fazer a prova na mão](#8-roteiro-para-fazer-a-prova-na-mão)
9. [Erros comuns e como resolver](#9-erros-comuns-e-como-resolver)

---

## 1. Pré-requisitos

| Ferramenta | Versão | Como conferir |
|---|---|---|
| JDK (Java) | 17 ou superior | `java -version` |
| PostgreSQL | 13 ou superior | pgAdmin ou `psql --version` |
| Maven | **não precisa instalar**: o projeto tem o Maven Wrapper (`mvnw`) | — |
| IDE (opcional) | IntelliJ IDEA, VS Code ou Eclipse/STS | — |
| Cliente HTTP | Postman, Insomnia, o `requisicoes.http` ou `curl` | — |

---

## 2. Como rodar o projeto

### Passo 1: clonar o repositório

```bash
git clone https://github.com/SEU-USUARIO/reserva-salas-api.git
```

```bash
cd reserva-salas-api
```

### Passo 2: criar o banco de dados (vazio)

O Flyway cria as **tabelas**, mas o **banco** (database) precisa existir. Escolha **uma** das opções:

**Opção A: PostgreSQL instalado na máquina (pgAdmin)**

No pgAdmin, clique com o botão direito em *Databases → Create → Database...*, dê o nome `reserva_salas` e salve. Ou rode no Query Tool / `psql`:

```sql
CREATE DATABASE reserva_salas;
```

**Opção B: Docker**

```bash
docker compose up -d
```

Isso sobe um PostgreSQL 16 com o banco `reserva_salas` já criado (usuário `postgres`, senha `postgres`).

### Passo 3: conferir usuário e senha do banco

Por padrão a aplicação conecta em:

```
URL:     jdbc:postgresql://localhost:5432/reserva_salas
Usuário: postgres
Senha:   postgres
```

Se o seu PostgreSQL usa outra senha, você tem duas opções:

- alterar `src/main/resources/application.properties` (troque o valor depois dos `:` em `${DB_PASSWORD:postgres}`); ou
- definir variáveis de ambiente antes de rodar: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

### Passo 4: rodar a aplicação

**Pela IDE:** abra o projeto como projeto Maven e rode a classe `ReservaSalasApiApplication` (botão ▶).

**Pelo terminal (Linux/macOS/Git Bash):**

```bash
./mvnw spring-boot:run
```

**Pelo terminal (Windows CMD/PowerShell):**

```bash
mvnw.cmd spring-boot:run
```

### Passo 5: confirmar que subiu

No console devem aparecer as migrations sendo aplicadas:

```
Migrating schema "public" to version "1 - criar tabela salas"
Migrating schema "public" to version "2 - criar tabela reservas"
Successfully applied 2 migrations to schema "public", now at version v2
Tomcat started on port 8080 (http)
```

Depois acesse no navegador: <http://localhost:8080/status>. A resposta deve ser `{"status":"online"}`.

---

## 3. Como testar a API

**Credenciais de todas as rotas, exceto `/status`:**

```
Usuário: avaliador
Senha:   senai123
```

- **Postman/Insomnia:** aba *Authorization/Auth* → tipo **Basic Auth** → usuário e senha acima.
- **Arquivo `requisicoes.http`:** abra no IntelliJ ou no VS Code (extensão *REST Client*) e clique em *Send Request*. Já tem todas as rotas prontas.
- **curl:**

```bash
curl -u avaliador:senai123 http://localhost:8080/salas
```

### Teste automático de todos os cenários

O script `scripts/testar-api.sh` executa 47 cenários do enunciado (sucesso, 400, 401, 404, 409, 422, filtros, conflitos de horário...) e mostra `[OK]` ou `[FALHOU]` para cada um.

Use com a aplicação rodando e o **banco vazio**, porque o script cria dados e conta os ids a partir de 1. No Windows, rode pelo Git Bash.

```bash
bash scripts/testar-api.sh
```

Para rodar de novo, zere o banco (`DROP DATABASE reserva_salas;` + `CREATE DATABASE reserva_salas;`, ou `docker compose down -v` + `docker compose up -d`) e reinicie a aplicação.

---

## 4. Rotas da API

| # | Operação | Método | Rota | Auth | Sucesso |
|---|---|---|---|---|---|
| 1 | Verificar funcionamento | `GET` | `/status` | ❌ pública | 200 |
| 2 | Cadastrar sala | `POST` | `/salas` | ✅ | 201 + `Location` |
| 3 | Listar salas | `GET` | `/salas` | ✅ | 200 (`[]` se vazio) |
| 4 | Buscar sala | `GET` | `/salas/{id}` | ✅ | 200 |
| 5 | Cadastrar reserva | `POST` | `/reservas` | ✅ | 201 + `Location` |
| 6 | Listar reservas | `GET` | `/reservas?salaId=&status=` | ✅ | 200 (`[]` se vazio) |
| 7 | Buscar reserva | `GET` | `/reservas/{id}` | ✅ | 200 |
| 8 | Atualizar reserva | `PUT` | `/reservas/{id}` | ✅ | 200 |
| 9 | Cancelar reserva | `PATCH` | `/reservas/{id}/cancelamento` | ✅ | 200 |

Exemplo de corpo para cadastrar uma reserva:

```json
{
  "responsavel": "Maria da Silva",
  "emailResponsavel": "maria.silva@email.com",
  "quantidadeParticipantes": 10,
  "dataHoraInicio": "2026-12-10T14:00:00",
  "dataHoraFim": "2026-12-10T16:00:00",
  "finalidade": "Reunião de planejamento",
  "salaId": 1
}
```

---

## 5. Códigos HTTP usados (e por quê)

| Código | Quando | Por quê |
|---|---|---|
| **200 OK** | consultas, atualização, cancelamento | deu certo e há corpo na resposta |
| **201 Created** | cadastro de sala e de reserva | um recurso novo foi criado (com cabeçalho `Location`) |
| **400 Bad Request** | campo obrigatório faltando, e-mail inválido, capacidade ≤ 0, JSON mal formado, data em formato errado, `/salas/abc`, `?status=XYZ` | a requisição está mal formada |
| **401 Unauthorized** | sem credenciais ou credenciais erradas | falta autenticação válida (resposta com `WWW-Authenticate: Basic`) |
| **404 Not Found** | sala ou reserva inexistente | o recurso não existe |
| **409 Conflict** | conflito de horário; cancelar reserva já cancelada ou concluída | a operação conflita com o **estado atual** dos dados |
| **422 Unprocessable Entity** | sala inativa, capacidade excedida, início ≥ término | o JSON está certo, mas viola uma **regra de negócio** |

> Para sala inativa, capacidade e período, muitos professores também aceitam **400**. O importante é ser coerente e saber justificar.

---

## 6. Estrutura do projeto (camadas)

```
src/main/java/br/com/senai/reservasalas/
├── ReservaSalasApiApplication.java   → classe principal (main)
├── config/
│   └── SecurityConfig.java           → HTTP Basic, rota pública, usuário avaliador, BCrypt
├── controller/                       → camada HTTP: rotas, @Valid, códigos de status
│   ├── StatusController.java
│   ├── SalaController.java
│   └── ReservaController.java
├── service/                          → REGRAS DE NEGÓCIO
│   ├── SalaService.java
│   └── ReservaService.java
├── repository/                       → acesso ao banco (Spring Data JPA)
│   ├── SalaRepository.java
│   └── ReservaRepository.java        → filtros + consulta de conflito (@Query)
├── entity/                           → espelho das tabelas (@Entity)
│   ├── Sala.java                     → @OneToMany(mappedBy = "sala")
│   ├── Reserva.java                  → @ManyToOne + @JoinColumn(sala_id)
│   └── StatusReserva.java            → enum AGENDADA / CANCELADA / CONCLUIDA
├── dto/                              → o que ENTRA e SAI da API (records)
│   ├── SalaRequestDTO / SalaResponseDTO
│   ├── ReservaRequestDTO / ReservaResponseDTO / ReservaListagemDTO
│   ├── SalaResumoDTO / SalaReferenciaDTO   → sala "resumida" dentro da reserva
│   ├── CancelamentoResponseDTO / StatusResponseDTO / ErroResponseDTO
└── exception/                        → exceções de negócio + tratamento global
    ├── RecursoNaoEncontradoException → 404
    ├── RegraNegocioException         → 422
    ├── ConflitoException             → 409
    └── GlobalExceptionHandler        → @RestControllerAdvice

src/main/resources/
├── application.properties            → banco, ddl-auto=validate, Flyway
└── db/migration/
    ├── V1__criar_tabela_salas.sql    → estrutura inicial
    └── V2__criar_tabela_reservas.sql → evolução: reservas + FK para salas
```

**Caminho de uma requisição:**

```
Cliente → [Spring Security: autenticou?] → Controller (@Valid no DTO)
        → Service (regras) → Repository (banco) → Service (entidade → DTO)
        → Controller (status HTTP) → Cliente
Erro em qualquer ponto → GlobalExceptionHandler → resposta com o código certo
```

---

## 7. Decisões importantes (o que o professor avalia)

### Banco e migrations
- **`spring.jpa.hibernate.ddl-auto=validate`**: o Hibernate **não cria nem altera** tabelas, só confere se as entidades batem com o banco. É o que o enunciado exige. `none` também é aceito.
- **Duas migrations**: `V1` cria `salas` (estrutura inicial) e `V2` cria `reservas` com a chave estrangeira `sala_id` (evolução).
- Restrições no banco: `NOT NULL`, `FOREIGN KEY`, `CHECK (capacidade > 0)`, `CHECK (data_hora_inicio < data_hora_fim)` e `CHECK (status IN (...))`.
- Nome do arquivo: `V1__descricao.sql`, com **V maiúsculo e dois underlines**.

### Relacionamento
- **1 sala → N reservas.** A chave estrangeira fica em `reservas.sala_id` (lado "muitos").
- `Reserva` tem `@ManyToOne` + `@JoinColumn(name = "sala_id")`; é o lado **dono** do relacionamento.
- `Sala` tem `@OneToMany(mappedBy = "sala")`, que é opcional e só deixa o modelo explícito.

### Status
- `enum StatusReserva` com `@Enumerated(EnumType.STRING)`, para gravar o texto e não o número.
- O cliente **nunca** envia o status: no cadastro é sempre `AGENDADA`, e na atualização o status atual é preservado.

### Conflito de horário (consulta no banco)
Dois períodos se cruzam quando:

```
inicioExistente < fimNovo   E   fimExistente > inicioNovo
```

A consulta só considera reservas da **mesma sala** e com status **`AGENDADA`**. Os sinais `<` e `>` são **estritos**, para que horários "encostados" (12h–14h e 14h–16h) sejam permitidos. Na atualização, a própria reserva é ignorada com `AND r.id <> :reservaId`.

### Métodos HTTP
- **`PUT /reservas/{id}`**: substitui todos os dados editáveis (o corpo é completo).
- **`PATCH /reservas/{id}/cancelamento`**: alteração **parcial** (só o status muda) e sem corpo. **Não** é `DELETE`, porque a reserva continua existindo, apenas com status `CANCELADA`.

### Segurança
- `csrf.disable()`: sem isso, todo POST/PUT/PATCH retorna **403**.
- `SessionCreationPolicy.STATELESS`: a API REST não guarda sessão.
- `/status` e `/error` com `permitAll()`; todo o resto com `authenticated()`.
- A senha é codificada com **BCrypt** (`passwordEncoder.encode("senai123")`), nunca guardada em texto puro.

### DTOs
- Entrada e saída usam `record`. A entidade **nunca** é devolvida pelo controller.
- A sala é recebida só pelo id (`salaId`) e devolvida resumida (`SalaResumoDTO` / `SalaReferenciaDTO`), sem a lista de reservas. Isso também evita loop infinito no JSON.

---

## 8. Roteiro para fazer a prova na mão

Ordem sugerida, com tempo aproximado para 2h30. **Teste a cada etapa** em vez de deixar tudo para o final.

| # | Etapa | Tempo | Arquivo(s) de consulta |
|---|---|---|---|
| 1 | Criar o projeto (Initializr): Web, JPA, Security, Validation, Flyway, PostgreSQL. **Lembrar do `flyway-database-postgresql`** | 10 min | `pom.xml` |
| 2 | `application.properties` + criar o banco vazio | 5 min | `application.properties` |
| 3 | Migration V1 (salas) + entidade `Sala` → **rodar e ver o Flyway migrar** | 15 min | `V1__...sql`, `Sala.java` |
| 4 | `SecurityConfig` → **testar `/status` sem login** | 10 min | `SecurityConfig.java` |
| 5 | DTOs de sala + `SalaRepository` + `SalaService` + `SalaController` → **testar POST/GET** | 20 min | pasta `dto`, `service`, `controller` |
| 6 | Exceções + `GlobalExceptionHandler` → **testar 404 e 400** | 15 min | pasta `exception` |
| 7 | Migration V2 + enum + entidade `Reserva` → **rodar** | 15 min | `V2__...sql`, `Reserva.java` |
| 8 | DTOs de reserva + `ReservaRepository` (filtros + conflito) | 15 min | `ReservaRepository.java` |
| 9 | `ReservaService` (regras) + `ReservaController` | 30 min | `ReservaService.java` |
| 10 | Testar tudo (checklist abaixo) e revisar códigos HTTP | 15 min | `requisicoes.http` |

### Checklist final (do próprio enunciado)
- [ ] A aplicação inicia com o banco **vazio**?
- [ ] As migrations rodam na ordem (V1, V2)?
- [ ] `/status` funciona **sem** login?
- [ ] As outras rotas dão **401** sem login?
- [ ] Cadastro de sala → **201**?
- [ ] Reserva válida → **201** com status `AGENDADA`?
- [ ] Reserva conflitante → **409**? E 12h–14h / 16h–18h passam?
- [ ] Capacidade excedida → **422**?
- [ ] Filtros `salaId` e `status` funcionam (juntos e separados)?
- [ ] Cancelar → `CANCELADA`; cancelar de novo → **409**?
- [ ] Atualizar no mesmo horário **não** conflita com ela mesma?

---

## 9. Erros comuns e como resolver

| Erro / sintoma | Causa | Solução |
|---|---|---|
| `Unsupported Database: PostgreSQL ...` | falta o módulo do Flyway para Postgres | adicionar `flyway-database-postgresql` no `pom.xml` |
| `FATAL: database "reserva_salas" does not exist` | o banco não foi criado | `CREATE DATABASE reserva_salas;` |
| `password authentication failed for user "postgres"` | senha do banco diferente | ajustar `spring.datasource.password` |
| `Schema-validation: missing table [...]` / `missing column` | entidade e migration com nomes diferentes | conferir `@Table`/`@Column` × SQL |
| `Validate failed: Migration checksum mismatch` | uma migration **já executada** foi editada | em estudo: apagar e recriar o banco. Em produção: criar uma V3 |
| Todo POST/PUT/PATCH retorna **403** | CSRF ligado | `.csrf(csrf -> csrf.disable())` |
| Login correto e mesmo assim 401 | senha sem encoder ou usuário errado | usar `passwordEncoder.encode(...)` + bean `PasswordEncoder` |
| No console aparece `Using generated security password` | o `UserDetailsService` não foi criado | conferir `@Configuration` + `@Bean` no `SecurityConfig` |
| `LazyInitializationException` | acessou `reserva.getSala()` fora de transação | converter para DTO **dentro** do service com `@Transactional` |
| Erro 500 ao enviar dados inválidos | faltou `@Valid` ou um handler | `@Valid @RequestBody` + `GlobalExceptionHandler` |
| `Port 8080 was already in use` | outra instância rodando | parar a outra ou mudar `server.port` |
