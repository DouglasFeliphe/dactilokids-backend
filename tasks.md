# tasks.md — DactiloKids API (Fase 2)

**Fonte da verdade do contrato:** `../admin-panel/db.json` + `../admin-panel/src/app/models/*.ts`
**Especificação:** `BACKEND.md`
**Objetivo:** substituir o `json-server` por uma API Spring Boot mantendo o contrato REST, alterando no front apenas `environment.apiUrl`.

---

## Legenda de status

| Símbolo | Status |
| ------- | ------ |
| ⬜ | A fazer |
| 🟨 | Em andamento |
| ✅ | Feito |

## Resumo

| Métrica | Valor |
| ------- | ----- |
| Total de tarefas | 20 |
| ⬜ A fazer | 2 |
| 🟨 Em andamento | 0 |
| ✅ Feito | 18 |

**Pendências:** tarefa 18 (Testcontainers — bloqueada por ausência de Docker) e tarefa 19 (aceite visual no `admin-panel`).

---

## Decisões registradas

| # | Decisão | Escolha |
| - | ------- | ------- |
| 1 | Dashboard | **Calculado** a partir de `assessments` e `sessions` (sem tabela estática). |
| 2 | Formato de data | **Forçar** ISO-8601 UTC com milissegundos e `Z`: `2026-09-14T10:20:00.000Z`. |
| 3 | Exclusão de aluno | **Cascatear**: excluir também as `assessments` e `sessions` do aluno. |
| 4 | Filtros de igualdade (`studentId`, `classId`, `mode`) | **Depois** — fora do escopo desta fase. |

### Regras implementadas

- `PUT` e `PATCH` fazem **merge** em todos os recursos; `id` do corpo é ignorado.
- Excluir turma com alunos retorna **409** (não cascateia).
- `GET /dashboard` é somente leitura, retorna **objeto** (não array) e calcula:
  - `activeNow` = `sessions` com `status = 'active'`
  - `students` = total de `students`
  - `avgPpm` / `avgAccuracy` = média das 30 avaliações mais recentes
  - `weekBars` = 7 dias terminando em `MAX(date)` das avaliações (UTC, label `dd/MM`)
  - `recent` = 3 avaliações mais recentes
  - `latestMedal` = avaliação mais recente com `grade = "10.0"`; senão `null`
  - `id` fixo = `1`
- Bean Validation nas entidades: payload inválido → **400**; violação de integridade → **409**.
- CORS aceita `http://localhost:*` e `http://127.0.0.1:*`.

---

## Fase 0 — Base

### 1. ✅ Configuração base do projeto e execução local

- [x] `pom.xml` com Spring Boot 3.5.16, Java 21, web/data-jpa/validation/test, Flyway e driver PostgreSQL.
- [x] `DactilokidsApiApplication`.
- [x] `application.yml` (porta 8080, datasource, `ddl-auto: validate`, `open-in-view: false`, timezone UTC, Flyway, Jackson).
- [x] `docker-compose.yml` com PostgreSQL 16 + volume.
- [x] `.gitignore`.
- [x] Banco local no ar (PostgreSQL 16.16 na porta 5432).
- [x] API sobe na 8080 (`java -jar` / `mvn spring-boot:run`) e conecta no Postgres.
- [x] `GET /health` → `{"status":"ok","service":"dactilokids-api"}`.

**DoD:** atendido. Sem stacktrace no boot; HikariPool conectado.

> **Nota de ambiente:** a máquina não possui Docker, JDK 21 nem Maven instalados. A validação usou toolchain portátil em `%TEMP%\opencode\datilokids-tools` (Temurin 21.0.13.1, Maven 3.9.16, PostgreSQL 16.16). O `docker-compose.yml` permanece como caminho padrão.

---

### 2. ✅ Migração `V1__init.sql`

- [x] 7 tabelas com snake_case (`users`, `classes`, `students`, `assessments`, `missions`, `sessions`, `settings`).
- [x] Mapeamentos especiais (`sort_order`, `class_id`, `avatar_color`, `student_name`, `institution_name`, `allow_register_screens`, `started_at`, `last_activity`, `last_key`).
- [x] Índices de `assessments` (`date DESC`, `student_id`, `class_id`).
- [x] `students.class_id` nullable com `ON DELETE RESTRICT`; `missions.items` como `JSONB`.
- [x] FK `student_id` em `assessments`/`sessions` com `ON DELETE CASCADE` (decisão #3).

**DoD:** Flyway aplicou a migração v1 com sucesso.

---

### 3. ✅ Seed `V2__seed.sql`

- [x] Dados do `db.json` com IDs explícitos: 1 usuário, 3 turmas, 9 alunos, 24 avaliações, 5 missões, 3 sessões e 1 settings.
- [x] Datas convertidas para `TIMESTAMPTZ` e campos para snake_case.
- [x] Sequences avançadas com `setval(pg_get_serial_sequence(...), MAX(id))`.
- [x] Volumes conferidos no Postgres e credencial `prof@dactilokids.com` / `admin123` funcionando.

**DoD:** Flyway aplicou a v2; contagens conferem (1/3/9/24/5/3/1).

---

## Fase 1 — Núcleo da API

### 4. ✅ CORS

- [x] `WebConfig` com `allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")`.
- [x] Métodos `GET, POST, PUT, PATCH, DELETE, OPTIONS` e headers liberados.
- [x] Preflight `OPTIONS /students` com `Origin: http://localhost:4200` → `200` + headers corretos.

---

### 5. ✅ CRUD genérico

- [x] `CrudController<T>` com `GET`, `GET /{id}`, `POST` (201), `PUT` (200), `PATCH` (200), `DELETE` (204).
- [x] `CrudService<T>` com merge via `ObjectMapper` e `saveAndFlush`.
- [x] Merge global validado em `settings`, `students` e `missions`.
- [x] `id` do corpo ignorado; `FAIL_ON_UNKNOWN_PROPERTIES = false`.
- [x] Listas como array puro.

---

### 6. ✅ Tratamento de erros

- [x] `ResourceNotFoundException` → 404.
- [x] `ConflictException` / `DataIntegrityViolationException` → 409.
- [x] `InvalidPayloadException` / JSON malformado / Bean Validation → 400.
- [x] Corpo `{timestamp,status,error,message,path}` validado em `/users/999`.

---

### 7. ✅ Entidades, repositórios e controllers

- [x] Entidades `User`, `SchoolClass`, `Student`, `Assessment`, `Mission`, `Session`, `Settings`.
- [x] 7 repositórios Spring Data.
- [x] 7 controllers REST.
- [x] `Mission.order` → `sort_order`; `Mission.items` com `@JdbcTypeCode(SqlTypes.JSON)`.
- [x] `ddl-auto: validate` passou sem divergências.

---

## Fase 2 — Regras de contrato

### 8. ✅ `/users` + login por query string

- [x] `GET /users?email=&password=` retorna array (0 ou 1) sempre `200`.
- [x] Payload inclui `password`.
- [x] Credencial inválida → `200` + `[]`.
- [x] `PUT /users/{id}` atualiza senha e mantém o restante do usuário (testado com troca e restauração).

---

### 9. ✅ `/classes` + bloqueio de exclusão

- [x] CRUD completo (create/update/delete testados).
- [x] `DELETE /classes/1` com alunos → **409**.
- [x] Checagem explícita em `ClassService` + `ON DELETE RESTRICT`.

---

### 10. ✅ `/students` + `classId: null` + cascade

- [x] CRUD aceitando `classId: null`; `PATCH` de nome preserva `classId` nulo.
- [x] Exclusão de aluno remove `assessments` e `sessions` via FK `ON DELETE CASCADE` (validado por teste).
- [x] Pós-exclusão, `GET /assessments/{id}` e `GET /sessions/{id}` retornam 404.

---

### 11. ✅ `/assessments`

- [x] CRUD completo.
- [x] `grade` permanece **string** (`"9.0"`).
- [x] Datas em UTC.
- [x] `DELETE` individual funciona (usado por "limpar histórico").

---

### 12. ✅ `/missions` + ordenação

- [x] `GET /missions?_sort=order` → ordem 1→5.
- [x] `_sort=name` e `_order=desc` funcionam; whitelist impede ordenação arbitrária.
- [x] `PATCH { "enabled": false }` persiste e preserva `items` (24 itens).
- [x] `items` serializa como `string[]`.

---

### 13. ✅ `/sessions`

- [x] CRUD completo.
- [x] Campos desnormalizados (`studentName`, `className`) preservados.
- [x] `GET /sessions` servindo o polling de 5s do monitoramento.

---

### 14. ✅ `/settings` + merge

- [x] CRUD completo (id 1).
- [x] `PUT /settings/1` com apenas `institutionName` preserva `allowRegisterScreens = true`.

---

### 15. ✅ Datas no formato `...:00.000Z`

- [x] `@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")` em `Assessment.date`, `Session.startedAt`, `Session.lastActivity` e `ApiError.timestamp`.
- [x] `hibernate.jdbc.time_zone: UTC`.
- [x] Teste de contrato valida `2026-09-14T10:20:00.000Z`.

---

### 16. ✅ `GET /dashboard` calculado

- [x] Endpoint somente leitura retornando objeto.
- [x] `activeNow = 2`, `students = 9`, `avgPpm/avgAccuracy` calculados das 30 últimas avaliações.
- [x] `weekBars` com 7 posições (10/09→16/09), `recent` com 3 e `latestMedal` = Gabriela Ramos (10.0).
- [x] Consultas via repositório, sem N+1.

---

## Fase 3 — Qualidade e aceite

### 17. ✅ Testes de contrato (MockMvc)

- [x] Login com senha e login inválido (`200` + `[]`).
- [x] Merge de `settings`.
- [x] `_sort=order`, `_sort=name`, `_order=desc` e whitelist.
- [x] 404 formatado, 409 de turma com alunos e 400 de payload inválido.
- [x] Datas `.000Z`, `grade` string e ids numéricos.
- [x] Dashboard (estrutura e valores).
- [x] `classId: null`, merge de missão e cascade de aluno.

**Resultado:** `mvn test` → **13 testes, 0 falhas**.

---

### 18. ⬜ Testes de integração (Testcontainers)

- [ ] Adicionar `testcontainers-postgresql` e `@ServiceConnection`.
- [ ] Rodar Flyway + `ddl-auto: validate` contra Postgres do container.
- [ ] Validar `JSONB`/`TIMESTAMPTZ` e cascade em ambiente isolado.

**Bloqueio:** Docker não está instalado na máquina de desenvolvimento. Os testes atuais usam o PostgreSQL local.

---

### 19. ⬜ Aceite manual com o `admin-panel`

- [ ] Alterar **somente** `../admin-panel/src/environments/environment.ts` para `http://localhost:8080`.
- [ ] Percorrer o checklist do `BACKEND.md §9` no navegador (dashboard, turmas, alunos, relatórios, missões, monitoramento, configurações).
- [ ] Reverter `environment.ts` ao final.

**Parcial:** o contrato foi validado via HTTP e MockMvc (login, CRUD, dashboard, CORS, sort, merge, cascade). Falta a conferência visual.

---

### 20. ✅ Documentação

- [x] `BACKEND.md` atualizado com `/dashboard`, decisões de cascade, datas forçadas, CORS por pattern, validação e nota de ambiente.
- [x] `tasks.md` com status, decisões e resultados.
- [x] Comandos de execução registrados (Docker/Maven e toolchain portátil).

---

## Fora de escopo (não implementar nesta fase)

- `/reports` — código morto no front, não existe no `db.json`.
- Filtros de igualdade (`studentId`, `classId`, `mode`) e de período (`date_gte`/`date_lte`) — decisão #4.
- Autenticação JWT/BCrypt e remoção de `password` do payload (Fase 3 / §11).
- SSE `GET /sessions/stream` (substituir polling).
- Ingestão de resultados do app Electron (`POST /api/ingest/assessments`).
- Paginação, observabilidade/Actuator, backup automatizado.
