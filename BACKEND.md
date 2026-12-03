# BACKEND.md — DactiloKids API (Fase 2)

**Status:** 📋 Especificação para implementação em Java  
**Destino:** `C:\projetos\Projetos Pessoais\Datilokids\backend\`  
**Fonte da verdade do contrato:** `admin-panel/db.json` + `admin-panel/src/app/models/*.ts`

---

## 1. Objetivo

Substituir o `json-server` por uma API real mantendo **exatamente o mesmo contrato REST**.
O frontend Angular não muda lógica: apenas `environment.apiUrl` passa de
`http://localhost:3000` para `http://localhost:8080`.

> Regra de ouro: **se o painel funciona hoje no mock, deve funcionar igual no Java, sem
> tocar em nenhum componente/service Angular além da URL base.**

### Escopo deste documento

- ✅ **Fase 2:** API REST, PostgreSQL, schema, seed, CORS, compatibilidade com o front.
- ⏭️ **Fase 3 e realtime:** documentados na §11 como futura implementação — **não implementar agora**.

---

## 2. Stack

| Item         | Versão / escolha                                              |
| ------------ | ------------------------------------------------------------- |
| Linguagem    | Java 21 (LTS)                                                 |
| Framework    | Spring Boot 3.5.x                                             |
| Build        | Maven                                                         |
| Web          | `spring-boot-starter-web`                                     |
| Persistência | `spring-boot-starter-data-jpa` + Flyway                       |
| Validação    | `spring-boot-starter-validation`                              |
| Banco        | PostgreSQL 16                                                 |
| Driver       | `org.postgresql:postgresql` (scope runtime)                   |
| Testes       | `spring-boot-starter-test` (MockMvc), Testcontainers opcional |
| Porta        | `8080` (configurável)                                         |

### `pom.xml` — dependências essenciais

```xml
<parent>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-parent</artifactId>
  <version>3.5.0</version>
  <relativePath/>
</parent>

<groupId>com.dactilokids</groupId>
<artifactId>dactilokids-api</artifactId>
<version>0.1.0-SNAPSHOT</version>

<properties>
  <java.version>21</java.version>
</properties>

<dependencies>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-data-jpa</artifactId></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-validation</artifactId></dependency>
  <dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-test</artifactId><scope>test</scope></dependency>
  <dependency><groupId>org.flywaydb</groupId><artifactId>flyway-core</artifactId></dependency>
  <dependency><groupId>org.flywaydb</groupId><artifactId>flyway-database-postgresql</artifactId></dependency>
  <dependency><groupId>org.postgresql</groupId><artifactId>postgresql</artifactId><scope>runtime</scope></dependency>
</dependencies>
```

---

## 3. Estrutura sugerida do projeto

```
backend/
├─ pom.xml
├─ docker-compose.yml              # PostgreSQL local
└─ src/
   ├─ main/
   │  ├─ java/com/dactilokids/api/
   │  │  ├─ DactilokidsApiApplication.java
   │  │  ├─ config/WebConfig.java          # CORS + ObjectMapper
   │  │  ├─ config/OpenApiConfig.java      # opcional
   │  │  ├─ common/CrudController.java     # controller genérico
   │  │  ├─ common/CrudService.java        # service genérico
   │  │  ├─ common/ApiExceptionHandler.java
   │  │  ├─ common/ResourceNotFoundException.java
   │  │  ├─ entity/{User,SchoolClass,Student,Assessment,Mission,Session,Settings}.java
   │  │  ├─ repository/{...}Repository.java
   │  │  └─ controller/{...}Controller.java
   │  └─ resources/
   │     ├─ application.yml
   │     └─ db/migration/V1__init.sql
   │        db/migration/V2__seed.sql
   └─ test/java/com/dactilokids/api/
```

Pacote base: `com.dactilokids.api`.

---

## 4. Contrato REST

### 4.1 Regras gerais

- Base URL: `http://localhost:8080`
- `Content-Type: application/json`
- **Listas retornam arrays puros** (`[...]`), nunca `{ content: [...] }`.
- `GET /{recurso}/{id}` → `200` com objeto, `404` se inexistente.
- `POST /{recurso}` → `201` com objeto criado (incluindo `id` gerado).
- `PUT /{recurso}/{id}` e `PATCH /{recurso}/{id}` → `200` com objeto atualizado.
- `DELETE /{recurso}/{id}` → `204` sem corpo.
- IDs são **`number`** (BigInteger/BigDecimal no JSON via `Long`), nunca UUID, nunca string.
- Novo id vem de `BIGSERIAL` (numérico, crescente). A sequence é avançada no seed; após exclusões os ids podem ser pulados — o front não depende de continuidade.
- Erros: `{"timestamp","status","error","message","path"}`; `404` para inexistente, `409` para conflito (ex.: excluir turma com alunos), `400` para payload inválido.

### 4.2 CORS

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")
        .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")
        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        .allowedHeaders("*");
  }
}
```

Não usar `allowedOrigins("*")` — o front roda na 4200.

### 4.3 Endpoints por recurso

| Recurso        | Endpoints obrigatórios                                                                           |
| -------------- | ------------------------------------------------------------------------------------------------ |
| `/users`       | `GET /users`, `GET /users/{id}`, `GET /users?email=&password=`, `POST`, `PUT`, `PATCH`, `DELETE` |
| `/classes`     | CRUD completo + `DELETE` bloqueado se houver alunos vinculados (`409`)                           |
| `/students`    | CRUD completo (aceita `classId: null`)                                                           |
| `/assessments` | CRUD completo                                                                                    |
| `/missions`    | CRUD completo + `GET /missions?_sort=order`                                                      |
| `/sessions`    | CRUD completo                                                                                    |
| `/settings`    | CRUD completo (na prática só `id=1`)                                                             |
| `/dashboard`   | `GET /dashboard` (somente leitura) retorna **objeto** calculado a partir de assessments/sessions  |

### 4.4 Casos especiais — **críticos para o front**

#### a) Login por query string

```http
GET /users?email=prof%40dactilokids.com&password=admin123
```

- Retorna **array** com 0 ou 1 elemento, **sempre `200`**. Nunca `404` quando não encontrado.
- O objeto retornado **deve conter o campo `password`**: `AuthService` persiste o `User` inteiro no
  `localStorage` e `SettingsComponent` compara `current !== user.password`.
- Implementação sugerida:

```java
@GetMapping(params = {"email", "password"})
public List<User> findByCredentials(@RequestParam String email,
                                    @RequestParam String password) {
  return service.findByCredentials(email, password); // [] se não achar
}
```

#### b) Ordenação das missões

```http
GET /missions?_sort=order
```

Ordenar por `sort_order` **ascendente**. Aceitar também `_sort=name`, `_sort=id` e
`_order=desc` como ampliação, com **whitelist de campos** (nunca concatenar o parâmetro
diretamente no SQL/JPQL).

#### c) `PUT` com merge (não substituição)

`settings.component.ts` envia:

```http
PUT /settings/1
{ "institutionName": "Escola Municipal Estrela do Saber" }
```

Se o backend fizer replace, `allowRegisterScreens` é perdido. Implemente `PUT` e `PATCH`
como **mesclagem** sobre a entidade existente:

```java
public T update(ID id, Map<String, Object> patch) {
  T existing = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException(...));
  objectMapper.updateValue(existing, patch); // FAIL_ON_UNKNOWN_PROPERTIES = false
  return repo.save(existing);
}
```

#### d) Filtros (compatibilidade recomendada, não obrigatória hoje)

O painel filtra **no cliente** (`students`, `reports`, `dashboard`). Implemente os filtros
de igualdade simples abaixo para equivaler ao json-server e facilitar o futuro:

| Parâmetro           | Recurso                                  | Exemplo                       |
| ------------------- | ---------------------------------------- | ----------------------------- |
| `studentId`         | `/assessments`, `/sessions`              | `/assessments?studentId=1`    |
| `classId`           | `/assessments`, `/students`, `/sessions` | `/students?classId=2`         |
| `mode`              | `/assessments`, `/sessions`              | `/assessments?mode=Avaliação` |
| `email`, `password` | `/users`                                 | ver item (a)                  |

Filtros de período (`from`, `to`) também são client-side; implementar `date_gte`/`date_lte`
é opcional.

#### e) Dashboard (endpoint adicional)

`dashboard.service.ts` chama `GET /dashboard` e espera um **objeto** (não array). O mock possui
`"dashboard": { ... }` no `db.json`; a API calcula o payload em tempo real:

| Campo         | Regra                                                                                     |
| ------------- | ----------------------------------------------------------------------------------------- |
| `id`          | fixo `1`                                                                                  |
| `activeNow`   | `COUNT(sessions WHERE status = 'active')`                                                 |
| `students`    | `COUNT(students)`                                                                         |
| `avgPpm`      | média de `ppm` das 30 avaliações mais recentes                                            |
| `avgAccuracy` | média de `accuracy` das 30 avaliações mais recentes                                       |
| `weekBars`    | 7 dias terminando em `MAX(assessments.date)`, contagem por dia (label `dd/MM`, UTC)       |
| `recent`      | 3 avaliações mais recentes                                                                |
| `latestMedal` | avaliação mais recente com `grade = "10.0"` → ouro; `null` se nenhuma                     |

A âncora em `MAX(date)` mantém o seed de setembro/2026 demonstrável em qualquer data de execução.

---

## 5. Modelo de dados (contrato JSON → SQL)

> **Não normalizar as tabelas além do necessário.** Campos como `studentName`, `classId` em
> `assessments` e `className` em `sessions` existem no contrato e devem continuar no JSON.
> Use colunas diretas, sem joins obrigatórios, para manter o payload idêntico ao mock.

### `V1__init.sql`

```sql
CREATE TABLE users (
  id       BIGSERIAL PRIMARY KEY,
  name     VARCHAR(120) NOT NULL,
  email    VARCHAR(160) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role     VARCHAR(20)  NOT NULL DEFAULT 'professor'
);

CREATE TABLE classes (
  id     BIGSERIAL PRIMARY KEY,
  name   VARCHAR(80)  NOT NULL,
  grade  VARCHAR(40)  NOT NULL,
  period VARCHAR(40)  NOT NULL,
  school VARCHAR(160) NOT NULL
);

CREATE TABLE students (
  id           BIGSERIAL PRIMARY KEY,
  name         VARCHAR(120) NOT NULL,
  class_id     BIGINT REFERENCES classes(id) ON DELETE RESTRICT,
  avatar_color VARCHAR(20)  NOT NULL
);

CREATE TABLE assessments (
  id           BIGSERIAL PRIMARY KEY,
  student_id   BIGINT      NOT NULL REFERENCES students(id) ON DELETE CASCADE,
  student_name VARCHAR(120) NOT NULL,
  class_id     BIGINT      NOT NULL,
  date         TIMESTAMPTZ NOT NULL,
  mode         VARCHAR(60) NOT NULL,
  ppm          INTEGER     NOT NULL,
  accuracy     INTEGER     NOT NULL,
  grade        VARCHAR(10) NOT NULL,
  hits         INTEGER     NOT NULL,
  attempts     INTEGER     NOT NULL
);
CREATE INDEX idx_assessments_date    ON assessments (date DESC);
CREATE INDEX idx_assessments_student ON assessments (student_id);
CREATE INDEX idx_assessments_class   ON assessments (class_id);

CREATE TABLE missions (
  id          BIGSERIAL PRIMARY KEY,
  key         VARCHAR(30) NOT NULL UNIQUE,
  name        VARCHAR(80) NOT NULL,
  description TEXT        NOT NULL,
  icon        VARCHAR(16) NOT NULL,
  enabled     BOOLEAN     NOT NULL DEFAULT TRUE,
  sort_order  INTEGER     NOT NULL,
  difficulty  VARCHAR(20) NOT NULL,
  items       JSONB       NOT NULL DEFAULT '[]'::jsonb
);

CREATE TABLE sessions (
  id            BIGSERIAL PRIMARY KEY,
  student_id    BIGINT      NOT NULL REFERENCES students(id) ON DELETE CASCADE,
  student_name  VARCHAR(120) NOT NULL,
  class_id      BIGINT      NOT NULL,
  class_name    VARCHAR(80)  NOT NULL,
  started_at    TIMESTAMPTZ NOT NULL,
  last_activity TIMESTAMPTZ NOT NULL,
  status        VARCHAR(10)  NOT NULL,
  mode          VARCHAR(60)  NOT NULL,
  ppm           INTEGER      NOT NULL,
  accuracy      INTEGER      NOT NULL,
  combo         INTEGER      NOT NULL,
  last_key      VARCHAR(8)   NOT NULL
);

CREATE TABLE settings (
  id                     BIGSERIAL PRIMARY KEY,
  institution_name       VARCHAR(160) NOT NULL,
  allow_register_screens BOOLEAN NOT NULL DEFAULT TRUE
);
```

### 5.1 Mapeamento de nomes (nomeclatura)

| JSON (front)                 | Coluna SQL                     | Observação                                                  |
| ---------------------------- | ------------------------------ | ----------------------------------------------------------- |
| `classId`                    | `class_id`                     | `@Column(name = "class_id")`                                |
| `avatarColor`                | `avatar_color`                 |                                                             |
| `studentName`                | `student_name`                 |                                                             |
| `institutionName`            | `institution_name`             |                                                             |
| `allowRegisterScreens`       | `allow_register_screens`       |                                                             |
| `startedAt` / `lastActivity` | `started_at` / `last_activity` |                                                             |
| `lastKey`                    | `last_key`                     |                                                             |
| `order` (mission)            | `sort_order`                   | `order` é palavra reservada no SQL                          |
| `items`                      | `items`                        | `jsonb` → `List<String>` via `@JdbcTypeCode(SqlTypes.JSON)` |

Exemplo:

```java
@Entity
@Table(name = "missions")
public class Mission {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String key;
  private String name;
  private String description;
  private String icon;
  private boolean enabled;
  @Column(name = "sort_order") private Integer order;
  private String difficulty;
  @JdbcTypeCode(SqlTypes.JSON) private List<String> items;
}
```

### 5.2 Tipos especiais

- `Assessment.grade` é **`string`** (`"9.0"`, `"10.0"`), não número. O front usa `parseFloat` e
  exporta direto no CSV. Manter `VARCHAR`.
- Datas devem serializar em **ISO-8601 UTC com milissegundos e `Z`**:
  `2026-09-14T10:20:00.000Z`. Configure oJackson:

```yaml
spring:
  jackson:
    serialization:
      write-dates-as-timestamps: false
    deserialization:
      fail-on-unknown-properties: false
```

Use `Instant` com `@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")`
em cada campo: o serializer padrão do `Instant` omite `.000` quando os nanos são zero.
Persistir/l er com `hibernate.jdbc.time_zone: UTC`.

- `Student.classId` aceita `null` (aluno sem turma). Todos os demais ids são obrigatórios.
- `Mission.items` é `string[]`.

---

## 6. Seed

1. Copiar os dados de `admin-panel/db.json` para `V2__seed.sql`.
2. Inserir com ids explícitos (1..N) para preservar as referências.
3. Avançar as sequences depois dos inserts:

```sql
SELECT setval(pg_get_serial_sequence('users','id'),       (SELECT MAX(id) FROM users));
SELECT setval(pg_get_serial_sequence('classes','id'),     (SELECT MAX(id) FROM classes));
SELECT setval(pg_get_serial_sequence('students','id'),    (SELECT MAX(id) FROM students));
SELECT setval(pg_get_serial_sequence('assessments','id'), (SELECT MAX(id) FROM assessments));
SELECT setval(pg_get_serial_sequence('missions','id'),    (SELECT MAX(id) FROM missions));
SELECT setval(pg_get_serial_sequence('sessions','id'),    (SELECT MAX(id) FROM sessions));
SELECT setval(pg_get_serial_sequence('settings','id'),    (SELECT MAX(id) FROM settings));
```

volumes esperados: 1 usuário, 3 turmas, 9 alunos, 24 avaliações, 5 missões, 3 sessões, 1 settings.

**Credencial de teste:** `prof@dactilokids.com` / `admin123`.

---

## 7. Configuração（`application.yml`）

```yaml
server:
  port: 8080

spring:
  application:
    name: dactilokids-api
  datasource:
    url: jdbc:postgresql://localhost:5432/dactilokids
    username: dactilokids
    password: dactilokids
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false
    properties:
      hibernate:
        jdbc:
          time_zone: UTC
  flyway:
    enabled: true
  jackson:
    serialization:
      write-dates-as-timestamps: false
    deserialization:
      fail-on-unknown-properties: false

logging:
  level:
    com.dactilokids.api: DEBUG
```

`docker-compose.yml` mínimo:

```yaml
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: dactilokids
      POSTGRES_USER: dactilokids
      POSTGRES_PASSWORD: dactilokids
    ports:
      - '5432:5432'
    volumes:
      - dk-pg:/var/lib/postgresql/data
volumes:
  dk-pg:
```

---

## 8. Implementação Spring (guias de código)

### 8.1 Controller genérico

Anotações em métodos de superclasse genérica são herdadas pelo Spring — evita repetir
7 controladores iguais:

```java
public abstract class CrudController<T, ID> {
  protected abstract CrudService<T, ID> service();

  @GetMapping
  public List<T> list(@RequestParam(name = "_sort", required = false) String sort) {
    return service.list(sort);
  }

  @GetMapping("/{id}")
  public T get(@PathVariable ID id) {
    return service.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public T create(@RequestBody JsonNode body) {
    return service.create(body);
  }

  @PutMapping("/{id}")
  public T replace(@PathVariable ID id, @RequestBody JsonNode body) {
    return service.update(id, body); // merge
  }

  @PatchMapping("/{id}")
  public T patch(@PathVariable ID id, @RequestBody JsonNode body) {
    return service.update(id, body); // merge
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable ID id) {
    service.delete(id);
  }
}
```

```java
@RestController
@RequestMapping("/students")
public class StudentController extends CrudController<Student, Long> {
  private final StudentService service;
  // ...
  @Override protected CrudService<Student, Long> service() { return service; }
}
```

### 8.2 Tratamento de erros

```java
@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  ResponseEntity<ApiError> notFound(ResourceNotFoundException ex, WebRequest req) {
    return ResponseEntity.status(404).body(new ApiError(404, ex.getMessage(), req));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<ApiError> conflict(DataIntegrityViolationException ex, WebRequest req) {
    return ResponseEntity.status(409).body(new ApiError(409, "Recurso vinculado a outros registros.", req));
  }
}
```

### 8.3 Exclusão de turma

No `ClassService.delete`, verificar `studentRepository.existsByClassId(id)`; se `true`,
lançar conflito (`409`). O front já bloqueia, mas a API precisa proteger a integridade.

A exclusão de **aluno** cascateia no banco: `assessments.student_id` e `sessions.student_id`
possuem `REFERENCES students(id) ON DELETE CASCADE`. Assim, remover um aluno elimina seu
histórico sem deixar registros órfãos.

### 8.4 Ordenação segura

Nunca fazer `ORDER BY ${sort}`. Use whitelist:

```java
private static final Map<String, Sort> SORTS = Map.of(
  "order", Sort.by("order"),
  "name",  Sort.by("name"),
  "id",    Sort.by("id")
);
```

---

## 9. Checklist de aceite (mapeado do PRD)

- [ ] `docker compose up -d` sobe o PostgreSQL; `mvn spring-boot:run` sobe a API na 8080.
- [ ] `GET /users?email=prof@dactilokids.com&password=admin123` retorna array com 1 usuário **com senha**.
- [ ] Credencial errada retorna `200` com `[]` (não 404).
- [ ] Trocando apenas `apiUrl` para `http://localhost:8080`, o login do painel funciona sem outro ajuste.
- [ ] `npm start` + API: Dashboard carrega KPIs e gráfico sem erro de CORS.
- [ ] Turmas: CRUD persiste no Postgres; excluir turma com alunos →frontend avisa e backend responde `409`.
- [ ] Alunos: CRUD com `classId: null` funciona; detalhe com gráfico carrega.
- [ ] Relatórios: filtros continuam funcionando (client-side); CSV gera com `;` + BOM; "limpar histórico" faz N `DELETE`s e funciona.
- [ ] `GET /missions?_sort=order` devolve as 5 missões em ordem 1→5; toggle `enabled` persiste.
- [ ] Monitoramento faz polling em `/sessions` a cada 5s sem erro.
- [ ] Configurações: `PUT /settings/1` com só `institutionName` **preserva** `allowRegisterScreens`; troca de senha atualiza `/users` e a sessão local.
- [ ] Datas retornam com `Z`; `grade` continua string; ids continuam `number`.
- [ ] Testes `mvn test` passam (MockMvc cobrindo login, merge do settings, sort de missões, 404/409).

---

## 10. Como o front troca de API (única mudança)

Arquivo: `admin-panel/src/environments/environment.ts`

```ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080', // era http://localhost:3000
};
```

> Se quiser **zero alteração no front**, configure `server.port: 3000` no backend e pare o
> `npm run mock`. Recomenda-se 8080 para evitar confusão com o json-server.

---

## 11. Trabalho futuro (fora do escopo desta especificação)

### Fase 3 — Electron enviando resultados

- Endpoint de ingestão: `POST /api/ingest/assessments` (ou reaproveitar `POST /assessments`).
- Autenticação do app: token de dispositivo ou API key por máquina,Distinto do login do professor.
- Idempotência: campo `clientId`/UUID por avaliação para evitar duplicidade em reenvio.
- Versionamento do contrato (`/v1/...`) antes de mudar o formato atual.
- Substituir o `localStorage` do Electron por sincronização com retry offline.

### Realtime (substituir polling de 5s)

- `GET /sessions/stream` com `text/event-stream` (SSE) — mais simples que WebSocket para
  fluxo unidirecional.
- Manter `GET /sessions` como fallback.
- Publicar evento a cada mudança de `lastActivity`/`status`/`ppm`; heartbeat a cada 15s;
  reconexão automática no front.
- Considerar Redis/pub-sub se houver múltiplas instâncias da API.

### Segurança (quando sair do mock)

- Hoje: senha em texto plano e comparada via query string — **por design do Fase 1**, igual ao PRD §7.
- Futuro: `POST /auth/login` com JWT (access + refresh), BCrypt, remover `password` do payload
  de `User`, atualizar `AuthService`/`AuthGuard` do Angular. Isso quebra a regra "só baseUrl"
  e deve vir em uma versão separada do contrato.

### Outros

- Paginação e índices para `/assessments` quando o volume crescer.
- Backup automatizado do Postgres e retenção de histórico.
- Observabilidade (Actuator + logs estruturados).

---

## 12. Convenções

- **Um recurso/feature por commit**, atualizando este `BACKEND.md` quando o contrato mudar.
- Não alterar nada dentro de `admin-panel/` neste projeto além de `environment.ts`.
- Não commitar artefatos do app Electron nem do Angular.
- `db.json` permanece como referência histórica do contrato — não editar.

---

## 13. Decisões de implementação (Fase 2)

- **Dashboard calculado:** `GET /dashboard` deriva os dados de `assessments` e `sessions` (sem tabela estática). Regras na §4.4e.
- **Datas forçadas:** campos `Instant` usam `@JsonFormat` com pattern `yyyy-MM-dd'T'HH:mm:ss.SSS'Z'`; a serialização padrão omitiria `.000`.
- **Cascade de aluno:** FKs `assessments.student_id` e `sessions.student_id` com `ON DELETE CASCADE`.
- **Turma:** exclusão continua bloqueada com `409` quando houver alunos (`ON DELETE RESTRICT` + checagem no service).
- **Filtros de igualdade/período:** adiados (o front filtra no cliente).
- **CORS:** `allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")` para tolerar 4201/127.0.0.1 em dev.
- **`/reports`:** não implementado — `ReportsService` é código morto no front e o recurso não existe no `db.json`.
- **Validação:** entidades usam Bean Validation; payload inválido retorna `400`, conflito de integridade `409`.
- **Ids:** `BIGSERIAL`; ids podem ser pulados após exclusões (o front não depende de continuidade).
- **Ambiente local:** a máquina de desenvolvimento original não tinha Docker/JDK 21/Maven; a validação usou toolchain portátil e PostgreSQL 16.16 na porta 5432. Em ambientes com Docker, usar `docker-compose.yml`.
