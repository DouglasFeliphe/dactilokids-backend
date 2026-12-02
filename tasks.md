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
| ⬜ A fazer | 20 |
| 🟨 Em andamento | 0 |
| ✅ Feito | 0 |

---

## Decisões registradas

| # | Decisão | Escolha |
| - | ------- | ------- |
| 1 | Dashboard | **Calculado** a partir de `assessments` e `sessions` (sem tabela estática). |
| 2 | Formato de data | **Forçar** ISO-8601 UTC com milissegundos e `Z`: `2026-09-14T10:20:00.000Z`. |
| 3 | Exclusão de aluno | **Cascatear**: excluir também as `assessments` e `sessions` do aluno. |
| 4 | Filtros de igualdade (`studentId`, `classId`, `mode`) | **Depois** — fora do escopo desta fase. |

### Premissas derivadas (validar durante a implementação)

- `PUT` e `PATCH` fazem **merge** em todos os recursos, não apenas em `settings`.
- `id` enviado no corpo é **ignorado** (não pode alterar a PK).
- Excluir turma continua retornando **409** quando houver alunos vinculados (não cascatear turma).
- `GET /dashboard` é **somente leitura** e retorna **objeto** (não array), como no `db.json`.
- Regras de cálculo do dashboard:
  - `activeNow` = `sessions` com `status = 'active'`
  - `students` = total de `students`
  - `avgPpm` / `avgAccuracy` = média das **30 avaliações mais recentes** por `date DESC`
  - `weekBars` = contagem de avaliações por dia nos **7 dias que terminam na data da avaliação mais recente** (âncora em `MAX(date)` para o seed de setembro/2026 continuar demonstrável), label `dd/MM`
  - `recent` = **3** avaliações mais recentes
  - `latestMedal` = avaliação mais recente com `grade = "10.0"` → medalha de ouro (`${studentName} — Nota ${grade}`); `null` se não houver
  - `id` fixo = `1`
- Divergências numéricas em relação ao `db.json` são aceitáveis (o mock é artesanal); o aceite exige estrutura/tipos corretos e telas renderizando.

---

## Fase 0 — Base

### 1. ⬜ Configuração base do projeto e execução local

- [ ] Criar `pom.xml` (Spring Boot 3.5.x, Java 21, starters web/data-jpa/validation/test, Flyway, driver PostgreSQL).
- [ ] Criar `src/main/java/com/dactilokids/api/DactilokidsApiApplication.java`.
- [ ] Criar `src/main/resources/application.yml`:
  - [ ] `server.port: 8080`
  - [ ] datasource `jdbc:postgresql://localhost:5432/dactilokids` (`dactilokids`/`dactilokids`)
  - [ ] `jpa.hibernate.ddl-auto: validate`, `open-in-view: false`, `hibernate.jdbc.time_zone: UTC`
  - [ ] Flyway habilitado
  - [ ] Jackson `write-dates-as-timestamps: false`
- [ ] Criar `docker-compose.yml` com PostgreSQL 16 + volume.
- [ ] Criar `.gitignore` (`target/`, `.idea/`, `.vscode/`, `*.iml`, `.DS_Store`).
- [ ] Subir o banco: `docker compose up -d`.
- [ ] Subir a API: `mvn spring-boot:run` (porta 8080) sem erros.
- [ ] Smoke test: requisição simples a um endpoint/health e retorno esperado.

**DoD:** banco no ar, aplicação iniciando na 8080, conexão com o Postgres validada e sem stacktrace no boot.

---

### 2. ⬜ Migração `V1__init.sql`

- [ ] Criar `src/main/resources/db/migration/V1__init.sql` com as 7 tabelas (`users`, `classes`, `students`, `assessments`, `missions`, `sessions`, `settings`).
- [ ] Aplicar nomes de colunas snake_case e mapeamentos especiais (`sort_order`, `class_id`, `avatar_color`, `student_name`, `institution_name`, `allow_register_screens`, `started_at`, `last_activity`, `last_key`).
- [ ] Criar índices de `assessments` (`date DESC`, `student_id`, `class_id`).
- [ ] Garantir `students.class_id` nullable com `ON DELETE RESTRICT` e `missions.items` como `JSONB`.

**DoD:** `mvn spring-boot:run` aplica a migração e o schema existe no Postgres.

---

### 3. ⬜ Seed `V2__seed.sql`

- [ ] Copiar os dados de `../admin-panel/db.json` (1 usuário, 3 turmas, 9 alunos, 24 avaliações, 5 missões, 3 sessões, 1 settings) com IDs explícitos.
- [ ] Converter campos para snake_case e datas para `TIMESTAMPTZ`.
- [ ] Avançar todas as sequences com `setval(pg_get_serial_sequence(...), MAX(id))`.
- [ ] Validar volumes e credencial `prof@dactilokids.com` / `admin123`.

**DoD:** banco populado, contagens conferem e `POST` gera o próximo ID corretamente.

---

## Fase 1 — Núcleo da API

### 4. ⬜ CORS

- [ ] Implementar `WebConfig` liberando `http://localhost:4200`.
- [ ] Usar `allowedOriginPatterns("http://localhost:*")` em dev para suportar 4201/127.0.0.1.
- [ ] Permitir `GET, POST, PUT, PATCH, DELETE, OPTIONS` e `allowedHeaders("*")`.

**DoD:** preflight de `PUT/PATCH/DELETE` responde sem erro de CORS.

---

### 5. ⬜ CRUD genérico

- [ ] Criar `common/CrudController<T, ID>` com `GET(list)`, `GET /{id}`, `POST` (201), `PUT` (200), `PATCH` (200), `DELETE` (204).
- [ ] Criar `common/CrudService<T, ID>` com merge via `ObjectMapper`.
- [ ] Garantir merge em **todos** os recursos (payload parcial preserva campos ausentes).
- [ ] Ignorar `id` do corpo no update (não alterar a PK).
- [ ] Configurar `FAIL_ON_UNKNOWN_PROPERTIES = false`.
- [ ] Listas sempre como array puro.

**DoD:** `PUT` com payload parcial preserva os demais campos; `id` do corpo não altera o registro.

---

### 6. ⬜ Tratamento de erros

- [ ] `ApiExceptionHandler` com `ResourceNotFoundException` → 404.
- [ ] `DataIntegrityViolationException` → 409.
- [ ] Payload inválido → 400.
- [ ] Corpo de erro `{timestamp,status,error,message,path}`.

**DoD:** 404/409/400 retornam o formato definido e não vazam stacktrace.

---

### 7. ⬜ Entidades, repositórios e controllers

- [ ] `User`, `SchoolClass`, `Student`, `Assessment`, `Mission`, `Session`, `Settings`.
- [ ] Repositórios Spring Data correspondentes.
- [ ] Controllers `/users`, `/classes`, `/students`, `/assessments`, `/missions`, `/sessions`, `/settings`.
- [ ] `Mission.order` mapeado para `sort_order`.
- [ ] `Mission.items` com `@JdbcTypeCode(SqlTypes.JSON)`.
- [ ] `Settings` com nomes mapeados e booleanos corretos.

**DoD:** CRUD básico de cada recurso responde no Postgres com payload igual ao mock.

---

## Fase 2 — Regras de contrato

### 8. ⬜ `/users` + login por query string

- [ ] `GET /users?email=&password=` retorna array (0 ou 1) **sempre 200**.
- [ ] Objeto retornado inclui o campo `password`.
- [ ] Credencial inválida retorna `200` + `[]` (nunca 404).
- [ ] `PUT /users/{id}` com o `User` completo do front atualiza a senha e mantém o payload.

**DoD:** login do painel funciona apontando só `apiUrl` para a 8080.

---

### 9. ⬜ `/classes` + bloqueio de exclusão

- [ ] CRUD completo.
- [ ] `DELETE /classes/{id}` com alunos vinculados → **409**.
- [ ] Checagem explícita no service (`existsByClassId`) além da constraint.

**DoD:** exclusão de turma com alunos é bloqueada com 409 e mensagem clara.

---

### 10. ⬜ `/students` + `classId: null` + cascade

- [ ] CRUD completo aceitando `classId: null`.
- [ ] Ao excluir aluno, excluir em transação suas `assessments` e `sessions`.
- [ ] (Opcional) adicionar FK `student_id` com `ON DELETE CASCADE` para reforçar a integridade.

**DoD:** excluir aluno remove avaliações/sessões dele; nenhuma referência órfã sobra em relatórios.

---

### 11. ⬜ `/assessments`

- [ ] CRUD completo.
- [ ] `grade` permanece **string** (`"9.0"`).
- [ ] Datas em UTC.
- [ ] `DELETE` individual funciona (usado por "limpar histórico").

**DoD:** relatórios e detalhe do aluno renderizam; limpar histórico apaga N registros.

---

### 12. ⬜ `/missions` + ordenação

- [ ] CRUD completo.
- [ ] `GET /missions?_sort=order` ordena por `sort_order` ascendente.
- [ ] Aceitar `_sort=name`/`id` e `_order=desc` com **whitelist** (sem concatenar parâmetro).
- [ ] `PATCH { "enabled": false }` persiste o toggle.
- [ ] `items` serializa como `string[]`.

**DoD:** 5 missões em ordem 1→5 e toggle de `enabled` persistindo.

---

### 13. ⬜ `/sessions`

- [ ] CRUD completo.
- [ ] Campos desnormalizados (`studentName`, `className`) preservados no JSON.
- [ ] `GET /sessions` eficiente para o polling de 5s do monitoramento.

**DoD:** monitoramento atualiza a cada 5s sem erro.

---

### 14. ⬜ `/settings` + merge

- [ ] CRUD completo (na prática só `id = 1`).
- [ ] `PUT /settings/1` com apenas `institutionName` **preserva** `allowRegisterScreens`.

**DoD:** salvar instituição não zera o toggle.

---

### 15. ⬜ Datas no formato `...:00.000Z`

- [ ] Serializar `Instant`/`OffsetDateTime` sempre com milliseconds e `Z`.
- [ ] Usar `@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")` ou serializer customizado.
- [ ] Persistir e ler em UTC (`hibernate.jdbc.time_zone: UTC`).
- [ ] Teste de contrato validando o padrão exato.

**DoD:** `GET /assessments` retorna `2026-09-14T10:20:00.000Z`; CSV do front sai idêntico ao mock.

---

### 16. ⬜ `GET /dashboard` calculado

- [ ] Endpoint somente leitura retornando **objeto** (não array).
- [ ] `activeNow`, `students`, `avgPpm`, `avgAccuracy`.
- [ ] `weekBars` (7 dias ancorados em `MAX(date)`), `recent` (3 últimas), `latestMedal`.
- [ ] `id = 1`.
- [ ] Definir consultas/repositórios para as agregações (sem N+1).

**DoD:** Dashboard renderiza KPIs, gráfico e medalha sem usar o fallback client-side e sem 404 no console.

---

## Fase 3 — Qualidade e aceite

### 17. ⬜ Testes de contrato (MockMvc)

- [ ] Login: sucesso (com `password`) e inválido (`200` + `[]`).
- [ ] `settings`: merge preserva `allowRegisterScreens`.
- [ ] `missions?_sort=order`: ordem correta e whitelist.
- [ ] 404 em `GET` inexistente e 409 em `DELETE` de turma com alunos.
- [ ] Formatos: datas com `.000Z`, `grade` string, ids numéricos, listas como array.
- [ ] `dashboard`: estrutura e tipos.

**DoD:** `mvn test` verde.

---

### 18. ⬜ Testes de integração (Testcontainers)

- [ ] PostgreSQL 16 real nos testes de integração.
- [ ] Validar Flyway + `ddl-auto: validate`.
- [ ] Validar `JSONB` (`missions.items`) e `TIMESTAMPTZ`.
- [ ] Validar cascade de aluno.

**DoD:** migrações e tipos especiais validados contra Postgres real.

---

### 19. ⬜ Aceite manual com o `admin-panel`

- [ ] Alterar **somente** `../admin-panel/src/environments/environment.ts` para `http://localhost:8080`.
- [ ] Rodar `npm start` + API e percorrer o checklist do `BACKEND.md §9`.
- [ ] Dashboard, turmas, alunos, relatórios, missões, monitoramento e configurações sem erro.
- [ ] Reverter `environment.ts` ao final (ou deixar conforme combinado).

**DoD:** painel funcional sem qualquer outra alteração no Angular.

---

### 20. ⬜ Documentação

- [ ] Atualizar `BACKEND.md` com: `/dashboard`, decisões de cascade, formato de data forçado, CORS com pattern e remoção/inexistência de `/reports`.
- [ ] Manter este `tasks.md` com os status atualizados a cada tarefa.
- [ ] Registrar comandos de execução (banco, API, front) no `BACKEND.md`.

**DoD:** documentação reflete o comportamento real da API.

---

## Fora de escopo (não implementar nesta fase)

- `/reports` — código morto no front, não existe no `db.json`.
- Filtros de igualdade (`studentId`, `classId`, `mode`) e de período (`date_gte`/`date_lte`) — decisão #4.
- Autenticação JWT/BCrypt e remoção de `password` do payload (Fase 3 / §11).
- SSE `GET /sessions/stream` (substituir polling).
- Ingestão de resultados do app Electron (`POST /api/ingest/assessments`).
- Paginação, observabilidade/Actuator, backup automatizado.
