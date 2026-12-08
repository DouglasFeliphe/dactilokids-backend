# DactiloKids API

API REST em Spring Boot que substitui o `json-server` do painel administrativo do DactiloKids, mantendo o mesmo contrato consumido pelo front Angular/Electron.

## Stack

- Java 21
- Spring Boot 3.5.16
- Spring Web, Spring Data JPA e Bean Validation
- Flyway (migrações e seed)
- PostgreSQL 16
- Maven
- MockMvc para testes de contrato

## Pré-requisitos

- JDK 21 (`java -version` deve mostrar 21)
- Maven 3.9+
- PostgreSQL 16 local **ou** Docker com Docker Compose

> O projeto não compila com Java 17. Se necessário, ajuste o `JAVA_HOME` para um JDK 21 antes dos comandos.

## 1. Subir o banco

Com Docker:

```bash
docker compose up -d
```

Isso cria o banco `dactilokids` com usuário/senha `dactilokids` na porta `5432`.

Sem Docker, crie um PostgreSQL 16 local com:

- banco: `dactilokids`
- usuário: `dactilokids`
- senha: `dactilokids`
- porta: `5432`

As migrações e o seed são aplicados automaticamente pelo Flyway na primeira inicialização.

## 2. Rodar a aplicação

```bash
mvn spring-boot:run
```

Ou gerar o jar e executar:

```bash
mvn -DskipTests package
java -jar target/dactilokids-api-0.1.0-SNAPSHOT.jar
```

A API fica disponível em `http://localhost:8080`.

Smoke test:

```bash
curl http://localhost:8080/health
# {"status":"ok","service":"dactilokids-api"}
```

## 3. Rodar os testes

Com o PostgreSQL no ar:

```bash
mvn test
```

Os testes de contrato usam `@SpringBootTest` + MockMvc e o mesmo banco configurado em `application.yml`. O Flyway aplica as migrações e o seed antes da execução. Atualmente são **13 testes**, cobrindo login, CRUD, merge, ordenação, erros, formatos de data, dashboard e cascade.

Para rodar tudo do zero:

```bash
mvn clean test
```

## Configuração

Arquivo principal: `src/main/resources/application.yml`.

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/dactilokids
    username: dactilokids
    password: dactilokids
```

As credenciais podem ser sobrescritas por variáveis de ambiente do Spring Boot, por exemplo:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/dactilokids \
SPRING_DATASOURCE_USERNAME=dactilokids \
SPRING_DATASOURCE_PASSWORD=dactilokids \
mvn spring-boot:run
```

## Endpoints

| Método | Rota | Descrição |
| ------ | ---- | --------- |
| `GET` | `/health` | Health check simples |
| `GET/POST` | `/users` | Lista/cria usuários |
| `GET` | `/users?email=&password=` | Login do painel (retorna array, inclusive `[]`) |
| `GET/PUT/PATCH/DELETE` | `/users/{id}` | CRUD de usuário |
| `GET/POST` | `/classes` | Lista/cria turmas |
| `GET/PUT/PATCH/DELETE` | `/classes/{id}` | CRUD de turma (exclusão com alunos retorna `409`) |
| `GET/POST` | `/students` | Lista/cria alunos |
| `GET/PUT/PATCH/DELETE` | `/students/{id}` | CRUD de aluno (exclusão cascateia avaliações e sessões) |
| `GET/POST` | `/assessments` | Lista/cria avaliações |
| `GET/PUT/PATCH/DELETE` | `/assessments/{id}` | CRUD de avaliação |
| `GET/POST` | `/missions` | Lista/cria missões |
| `GET` | `/missions?_sort=order` | Lista missões ordenadas (`order`, `name` ou `id`) |
| `GET/PUT/PATCH/DELETE` | `/missions/{id}` | CRUD de missão |
| `GET/POST` | `/sessions` | Lista/cria sessões |
| `GET/PUT/PATCH/DELETE` | `/sessions/{id}` | CRUD de sessão |
| `GET/POST` | `/settings` | Lista/cria configurações |
| `GET/PUT/PATCH/DELETE` | `/settings/{id}` | CRUD de configuração (normalmente `id=1`) |
| `GET` | `/dashboard` | Dashboard calculado a partir de avaliações/sessões |

## Contrato

- Listas são retornadas como array JSON puro.
- `PUT` e `PATCH` fazem merge em todos os recursos; o `id` do corpo é ignorado.
- Datas são serializadas em ISO-8601 UTC com milissegundos e `Z`: `2026-09-14T10:20:00.000Z`.
- `grade` de avaliação é string (`"9.0"`), não número.
- Payload inválido retorna `400`; recurso inexistente, `404`; conflito de integridade, `409`.
- Excluir turma com alunos vinculados retorna `409`.
- Excluir aluno remove suas avaliações e sessões.
- CORS liberado para `http://localhost:*` e `http://127.0.0.1:*`.
- `GET /dashboard` retorna um objeto (não array) e é somente leitura.

## Seed

O seed inclui:

- 1 usuário: `prof@dactilokids.com` / `admin123`
- 3 turmas
- 9 alunos
- 24 avaliações
- 5 missões
- 3 sessões
- 1 configuração

Para recriar o banco do zero com Docker:

```bash
docker compose down -v
docker compose up -d
```

## Estrutura

```text
src/main/java/com/dactilokids/api/
  common/       # CRUD genérico, erros, health
  config/       # CORS
  controller/   # endpoints REST
  dashboard/    # dashboard calculado
  entity/       # entidades JPA
  repository/   # Spring Data
  service/      # regras de negócio
src/main/resources/
  application.yml
  db/migration/ # V1__init.sql, V2__seed.sql
src/test/java/com/dactilokids/api/
  ApiContractTest.java
```

## Painel administrativo

No front, altere apenas:

```ts
// admin-panel/src/environments/environment.ts
apiUrl: 'http://localhost:8080'
```

Nenhuma outra alteração é necessária no Angular/Electron.

## Observações

- A senha ainda é armazenada em texto puro nesta fase (contrato do mock). Hash/BCrypt e JWT ficam para uma fase posterior.
- `/reports` não é implementado: é código morto no front e não existe no `db.json`.
- Filtros de igualdade e de período são feitos no cliente nesta fase.
- Testcontainers e aceite visual automatizado ficam pendentes; os testes atuais usam o PostgreSQL local.
