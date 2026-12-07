# API de Reserva de Salas — Simulado Prático

API REST para **cadastrar salas** e **gerenciar reservas**. Ela impede reservas em salas inativas, acima da capacidade, com período inválido ou com conflito de horário.

Feita com **Java 17+, Spring Boot 3, Spring Data JPA, Spring Security (HTTP Basic), Flyway e PostgreSQL**, e preparada para ser aberta, executada e testada pelo **VS Code**.

---

## Sumário

**Parte 1: rodando o projeto no VS Code**
1. [Instalar o que precisa](#1-instalar-o-que-precisa)
2. [Instalar as extensões do VS Code](#2-instalar-as-extensões-do-vs-code)
3. [Clonar e abrir o projeto](#3-clonar-e-abrir-o-projeto)
4. [Criar o banco de dados](#4-criar-o-banco-de-dados)
5. [Conferir a senha do banco](#5-conferir-a-senha-do-banco)
6. [Rodar a aplicação](#6-rodar-a-aplicação)
7. [Conferir se subiu](#7-conferir-se-subiu)
8. [Testar as rotas](#8-testar-as-rotas)
9. [Parar, rodar de novo e zerar o banco](#9-parar-rodar-de-novo-e-zerar-o-banco)
10. [Problemas comuns](#10-problemas-comuns)

**Parte 2: entendendo a API**

11. [Rotas da API](#11-rotas-da-api)
12. [Códigos HTTP usados](#12-códigos-http-usados-e-por-quê)
13. [Estrutura do projeto](#13-estrutura-do-projeto-camadas)
14. [Decisões importantes](#14-decisões-importantes-o-que-o-professor-avalia)
15. [Roteiro para fazer a prova](#15-roteiro-para-fazer-a-prova)

---

# Parte 1: rodando o projeto no VS Code

## 1. Instalar o que precisa

| Programa | Para quê | Como conferir (terminal do VS Code) |
|---|---|---|
| **JDK 17 ou 21** | compilar e rodar Java | `java -version` |
| **PostgreSQL** (com pgAdmin) | banco de dados | abrir o pgAdmin |
| **Git** | versionar e clonar o projeto | `git --version` |
| **VS Code** | editor | — |

> **Não precisa instalar o Maven.** O projeto tem o **Maven Wrapper** (`mvnw` / `mvnw.cmd`), e a extensão de Java do VS Code usa o Maven sozinha.

---

## 2. Instalar as extensões do VS Code

Abra a aba **Extensions** (`Ctrl+Shift+X`), pesquise pelo nome e clique em **Install**:

| Extensão | Autor | Obrigatória? | Para quê |
|---|---|---|---|
| **Extension Pack for Java** | Microsoft | ✅ Sim | entende Java e Maven, mostra erros, botões `Run \| Debug` |
| **Spring Boot Extension Pack** | VMware / Broadcom | Recomendada | painel **Spring Boot Dashboard** e autocompletar no `application.properties` |
| **REST Client** | Huachao Mao | Recomendada | executa o arquivo `requisicoes.http` direto no VS Code |

Depois de instalar, **feche e abra o VS Code de novo**.

---

## 3. Clonar e abrir o projeto

### Clonar pelo VS Code

1. `Ctrl+Shift+P` → digite **Git: Clone** → Enter.
2. Cole a URL do repositório:
   ```
   https://github.com/Ispikee/reserva-salas-api.git
   ```
3. Escolha a pasta onde o projeto vai ficar.
4. Quando perguntar *"Would you like to open the cloned repository?"*, clique em **Open**.

> Se já tiver o projeto no computador: **File → Open Folder...** e escolha a pasta do projeto.

### Conferir se abriu a pasta certa

Se aparecer *"Do you trust the authors of the files in this folder?"*, clique em **Yes, I trust the authors**.

No Explorer (`Ctrl+Shift+E`), o `pom.xml` precisa aparecer **direto na raiz**, sem nenhuma pasta antes:

```
RESERVA-SALAS-API
├── .mvn
├── scripts
├── src
├── .gitignore
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── pom.xml          ← tem que estar AQUI, na raiz
├── README.md
└── requisicoes.http
```

> Se o `pom.xml` estiver dentro de outra pasta, o VS Code não reconhece o projeto Java. Abra de novo a pasta que contém o `pom.xml`.

### Esperar o Java carregar

Na primeira vez, o VS Code baixa as dependências do Maven. Isso leva alguns minutos e **precisa de internet**. Acompanhe na **barra azul de baixo**:

- `Java: Importing...` / `Building...` → ainda carregando;
- `Java: Ready` (ou um ícone `{ }` com um 👍) → pronto.

> Se aparecer *"A build file was modified. Do you want to synchronize the Java classpath/configuration?"*, clique em **Always**.

---

## 4. Criar o banco de dados

O **Flyway cria as tabelas sozinho**, mas o **banco** precisa existir, mesmo que vazio.

**Pelo pgAdmin:**

1. Abra o pgAdmin e conecte no servidor (vai pedir a senha do usuário `postgres`).
2. Clique com o botão direito em **Databases → Create → Database...**
3. Em **Database**, digite `reserva_salas` e clique em **Save**.

**Ou por SQL** (Query Tool do pgAdmin):

```sql
CREATE DATABASE reserva_salas;
```

> **Não crie nenhuma tabela.** Quem cria é o Flyway, ao iniciar a aplicação. O enunciado exige que tudo seja criado pelas migrations.

---

## 5. Conferir a senha do banco

No VS Code, abra `src/main/resources/application.properties` (atalho: `Ctrl+P` e digite o nome) e procure:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/reserva_salas}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

O valor **depois dos dois-pontos** é o que será usado. Se a senha do seu PostgreSQL **não** for `postgres`, troque só essa parte. Exemplo para a senha `1234`:

```properties
spring.datasource.password=${DB_PASSWORD:1234}
```

Salve com `Ctrl+S`.

---

## 6. Rodar a aplicação

Escolha **uma** das formas abaixo.

### Forma A: botão "Run" na classe principal (mais fácil)

1. Abra `src/main/java/br/com/senai/reservasalas/ReservaSalasApiApplication.java`.
2. Logo acima do `public static void main`, aparecem os links **`Run | Debug`**.
3. Clique em **Run**.

> Também funciona com esse arquivo aberto: **`F5`** (com Debug) ou **`Ctrl+F5`** (sem Debug).

### Forma B: Spring Boot Dashboard

1. Na barra da esquerda, clique no ícone do **Spring Boot Dashboard** (uma folha com um botão de power).
2. Em **APPS**, aparece `reserva-salas-api`.
3. Passe o mouse e clique no **▶ (Start)**.

### Forma C: terminal integrado do VS Code

Abra o terminal: **Terminal → New Terminal** (ou `` Ctrl+` ``).

**PowerShell (padrão do Windows):**

```bash
.\mvnw.cmd spring-boot:run
```

**Git Bash:**

```bash
./mvnw spring-boot:run
```

> No PowerShell o `.\` é obrigatório. Sem ele, aparece *"mvnw.cmd não é reconhecido"*.

---

## 7. Conferir se subiu

No painel **Terminal** ou **Debug Console** (parte de baixo do VS Code), procure:

```
Migrating schema "public" to version "1 - criar tabela salas"
Migrating schema "public" to version "2 - criar tabela reservas"
Successfully applied 2 migrations to schema "public", now at version v2
Tomcat started on port 8080 (http)
Started ReservaSalasApiApplication in 5.1 seconds
```

- **Migrating... / Successfully applied 2 migrations** → o Flyway criou as tabelas no banco vazio.
- **Tomcat started on port 8080** → a API está no ar.

Teste no navegador: **<http://localhost:8080/status>**. A resposta deve ser:

```json
{ "status": "online" }
```

> Se abrir <http://localhost:8080/salas> no navegador, ele vai pedir usuário e senha. Isso mostra que a segurança está funcionando.

---

## 8. Testar as rotas

**Credenciais de todas as rotas, exceto `/status`:**

```
Usuário: avaliador
Senha:   senai123
```

### Opção 1: arquivo `requisicoes.http` (extensão REST Client) ⭐

1. Abra o arquivo `requisicoes.http`, na raiz do projeto.
2. Acima de cada requisição aparece o link **`Send Request`**.
3. Clique nele e a resposta abre numa aba ao lado, com o **código HTTP** (200, 201, 404...) e o **JSON**.

O usuário e a senha já estão no arquivo:

```http
### Listar salas
GET http://localhost:8080/salas
Authorization: Basic avaliador senai123
```

**Ordem sugerida:** status → cadastrar sala 1 → cadastrar sala 2 → listar salas → cadastrar reserva → reserva conflitante (deve dar **409**) → listar reservas → atualizar → cancelar → cancelar de novo (deve dar **409**).

### Opção 2: script automático (47 testes de uma vez)

Com a aplicação rodando e o **banco vazio**:

1. No painel de terminal, clique na **setinha ao lado do +** e escolha **Git Bash**.
2. Rode:

```bash
bash scripts/testar-api.sh
```

O script testa sucesso, 400, 401, 404, 409, 422, filtros e todos os exemplos de conflito de horário do enunciado. O resultado esperado é:

```
===== RESULTADO: 47 passaram, 0 falharam =====
```

> O script cria dados e conta os ids a partir de 1. Para rodar de novo, zere o banco (passo 9) e reinicie a aplicação.

### Opção 3: Postman ou Insomnia

Em cada requisição: aba **Authorization** → tipo **Basic Auth** → usuário `avaliador`, senha `senai123`. Para POST e PUT, use **Body → raw → JSON**.

---

## 9. Parar, rodar de novo e zerar o banco

| Como rodou | Como parar |
|---|---|
| Botão Run / F5 | **quadrado vermelho ⏹** na barra de debug (no alto da tela) ou `Shift+F5` |
| Spring Boot Dashboard | **⏹ (Stop)** ao lado do app |
| Terminal | clique no terminal e aperte `Ctrl+C` (no Windows, confirme com `S` ou `Y`) |

> **Sempre pare antes de rodar de novo.** Se rodar duas vezes, a segunda falha com *"Port 8080 was already in use"*.

**Para zerar o banco e começar do zero** (útil para treinar), pare a aplicação e rode no pgAdmin, conectado no banco `postgres` e **não** no `reserva_salas`:

```sql
DROP DATABASE reserva_salas;
```

```sql
CREATE DATABASE reserva_salas;
```

Ao rodar a aplicação de novo, o Flyway recria todas as tabelas.

---

## 10. Problemas comuns

### No VS Code

| Problema | Causa provável | Solução |
|---|---|---|
| Não aparece `Run \| Debug` acima do `main` | Java ainda carregando ou extensão faltando | espere `Java: Ready`; confira a **Extension Pack for Java** |
| Tudo sublinhado em vermelho (`cannot be resolved`) | o VS Code não importou o Maven | `Ctrl+Shift+P` → **Java: Clean Java Language Server Workspace** → **Restart and delete** |
| O projeto não é reconhecido como Java | pasta errada aberta (pasta dentro de pasta) | **File → Open Folder** escolhendo a pasta do `pom.xml` |
| `JAVA_HOME not found` ao rodar `mvnw` | variável de ambiente do Java não configurada | configure o `JAVA_HOME` com a pasta do JDK (ex.: `C:\Program Files\Java\jdk-21`) e reabra o VS Code |
| `mvnw.cmd não é reconhecido` | faltou o `.\` no PowerShell | `.\mvnw.cmd spring-boot:run` |
| `Send Request` não aparece no `.http` | extensão REST Client não instalada | instale a **REST Client** (passo 2) |

### Banco e aplicação

| Problema | Causa provável | Solução |
|---|---|---|
| `FATAL: database "reserva_salas" does not exist` | o banco não foi criado | passo 4 |
| `password authentication failed for user "postgres"` | senha do banco diferente | passo 5 |
| `Connection refused` (porta 5432) | PostgreSQL desligado | Windows: **Serviços** → `postgresql-x64-...` → **Iniciar** |
| `Port 8080 was already in use` | a aplicação já está rodando | pare a outra execução (passo 9) |
| `Unsupported Database: PostgreSQL` | falta uma dependência do Flyway | conferir se `flyway-database-postgresql` está no `pom.xml` |
| `Migration checksum mismatch` | uma migration já executada foi alterada | zere o banco (passo 9) |
| `Schema-validation: missing table/column` | entidade e migration com nomes diferentes | conferir `@Table`/`@Column` × SQL da migration |
| Todo POST/PUT/PATCH retorna **403** | CSRF ligado | `.csrf(csrf -> csrf.disable())` no `SecurityConfig` |
| Console mostra `Using generated security password` | o usuário `avaliador` não foi criado | conferir `@Configuration` + `@Bean` no `SecurityConfig` |
| `LazyInitializationException` | acessou `reserva.getSala()` fora de transação | converter para DTO **dentro** do service com `@Transactional` |
| Erro 500 ao enviar dados inválidos | faltou `@Valid` ou um handler | `@Valid @RequestBody` + `GlobalExceptionHandler` |

### Atalhos úteis do VS Code

| Atalho | O que faz |
|---|---|
| `Ctrl+Shift+P` | paleta de comandos (procura qualquer ação) |
| `Ctrl+P` | abrir arquivo pelo nome |
| `Ctrl+Shift+E` | Explorer (arquivos) |
| `Ctrl+Shift+G` | Source Control (Git) |
| `` Ctrl+` `` | abrir/fechar terminal |
| `F5` / `Shift+F5` | rodar com debug / parar |
| `F2` | renomear classe/variável em todos os arquivos |
| `Ctrl+.` | sugestões rápidas (ex.: importar uma classe que está em vermelho) |
| `Shift+Alt+F` | formatar o código |
| `Shift+Alt+O` | organizar os imports |

---

# Parte 2: entendendo a API

## 11. Rotas da API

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

## 12. Códigos HTTP usados (e por quê)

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

## 13. Estrutura do projeto (camadas)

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
│   └── CancelamentoResponseDTO / StatusResponseDTO / ErroResponseDTO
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

## 14. Decisões importantes (o que o professor avalia)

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

## 15. Roteiro para fazer a prova

Ordem sugerida, com tempo aproximado para 2h30. **Rode a aplicação (botão Run) a cada etapa** em vez de deixar tudo para o final.

| # | Etapa | Tempo | Arquivo(s) de consulta |
|---|---|---|---|
| 1 | Criar o projeto copiando o `pom.xml` deste repositório. **Lembrar do `flyway-database-postgresql`** | 10 min | `pom.xml` |
| 2 | `application.properties` + criar o banco vazio no pgAdmin | 5 min | `application.properties` |
| 3 | Migration V1 (salas) + entidade `Sala` → **Run e ver o Flyway migrar** | 15 min | `V1__...sql`, `Sala.java` |
| 4 | `SecurityConfig` → **testar `/status` sem login** | 10 min | `SecurityConfig.java` |
| 5 | DTOs de sala + `SalaRepository` + `SalaService` + `SalaController` → **testar POST/GET** | 20 min | pastas `dto`, `service`, `controller` |
| 6 | Exceções + `GlobalExceptionHandler` → **testar 404 e 400** | 15 min | pasta `exception` |
| 7 | Migration V2 + enum + entidade `Reserva` → **Run** | 15 min | `V2__...sql`, `Reserva.java` |
| 8 | DTOs de reserva + `ReservaRepository` (filtros + conflito) | 15 min | `ReservaRepository.java` |
| 9 | `ReservaService` (regras) + `ReservaController` | 30 min | `ReservaService.java` |
| 10 | Testar tudo com o `requisicoes.http` e revisar códigos HTTP | 15 min | `requisicoes.http` |

> **Dica:** use `Ctrl+P` para abrir rapidamente qualquer arquivo deste projeto como consulta, e `Ctrl+.` para importar classes sublinhadas em vermelho.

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
