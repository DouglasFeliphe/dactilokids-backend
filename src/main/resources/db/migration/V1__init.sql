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
  mode          VARCHAR(60) NOT NULL,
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
