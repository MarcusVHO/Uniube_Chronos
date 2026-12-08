CREATE TABLE users (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name             VARCHAR(150) NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    password_hash    VARCHAR(255) NOT NULL,
    role             VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'GESTOR', 'DOCENTE', 'ESTUDANTE')),
    ra               VARCHAR(20)  UNIQUE,
    status           VARCHAR(20)  NOT NULL CHECK (status IN ('PENDENTE', 'ATIVO', 'INATIVO', 'REJEITADO')),
    approved_by_id   BIGINT       REFERENCES users (id),
    approved_at      TIMESTAMP,
    rejection_reason VARCHAR(255),
    created_at       TIMESTAMP    NOT NULL,
    updated_at       TIMESTAMP    NOT NULL
);

CREATE TABLE city (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    state VARCHAR(2)   NOT NULL,
    UNIQUE (name, state)
);

CREATE TABLE campus (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    city_id BIGINT       NOT NULL REFERENCES city (id),
    UNIQUE (name, city_id)
);

CREATE TABLE subject (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(20)  NOT NULL UNIQUE
);

CREATE TABLE discipline (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    subject_id BIGINT      NOT NULL REFERENCES subject (id),
    campus_id  BIGINT      NOT NULL REFERENCES campus (id),
    type       VARCHAR(20) NOT NULL CHECK (type IN ('THEORETICAL', 'PRACTICAL')),
    code       VARCHAR(20) NOT NULL,
    UNIQUE (subject_id, campus_id, type)
);

CREATE TABLE school_class (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    discipline_id BIGINT      NOT NULL REFERENCES discipline (id),
    code          VARCHAR(20) NOT NULL,
    period        VARCHAR(10) NOT NULL,
    shift         VARCHAR(20) NOT NULL CHECK (shift IN ('MORNING', 'AFTERNOON', 'EVENING')),
    UNIQUE (discipline_id, code, period)
);

CREATE TABLE professor_discipline (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    professor_id  BIGINT    NOT NULL REFERENCES users (id),
    discipline_id BIGINT    NOT NULL REFERENCES discipline (id),
    created_at    TIMESTAMP NOT NULL,
    UNIQUE (professor_id, discipline_id)
);

CREATE TABLE professor_class (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    professor_id    BIGINT    NOT NULL REFERENCES users (id),
    school_class_id BIGINT    NOT NULL REFERENCES school_class (id),
    created_at      TIMESTAMP NOT NULL,
    UNIQUE (professor_id, school_class_id)
);

CREATE TABLE class_enrollment (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id       BIGINT      NOT NULL REFERENCES users (id),
    school_class_id  BIGINT      NOT NULL REFERENCES school_class (id),
    status           VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELED')),
    origin           VARCHAR(20) NOT NULL CHECK (origin IN ('REQUEST', 'BULK_IMPORT')),
    approved_by_id   BIGINT      REFERENCES users (id),
    rejection_reason VARCHAR(255),
    requested_at     TIMESTAMP   NOT NULL,
    responded_at     TIMESTAMP,
    UNIQUE (student_id, school_class_id)
);

CREATE TABLE academic_event (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type            VARCHAR(30)  NOT NULL CHECK (type IN ('EXAM', 'ASSIGNMENT', 'PRESENTATION', 'MAKEUP_CLASS',
                                                          'TEACHER_ABSENCE', 'HOLIDAY', 'EVENT', 'LECTURE', 'NO_CLASS_DAY')),
    title           VARCHAR(150) NOT NULL,
    description     VARCHAR(500),
    start_date      TIMESTAMP    NOT NULL,
    end_date        TIMESTAMP,
    school_class_id BIGINT       REFERENCES school_class (id),
    campus_id       BIGINT       REFERENCES campus (id),
    city_id         BIGINT       REFERENCES city (id),
    created_by_id   BIGINT       NOT NULL REFERENCES users (id),
    created_at      TIMESTAMP    NOT NULL,
    updated_at      TIMESTAMP    NOT NULL,
    canceled_at     TIMESTAMP,
    CONSTRAINT ck_academic_event_scope CHECK (num_nonnulls(school_class_id, campus_id, city_id) >= 1),
    CONSTRAINT ck_academic_event_period CHECK (end_date >= start_date)
);

CREATE TABLE academic_event_history (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id    BIGINT      NOT NULL REFERENCES academic_event (id),
    user_id     BIGINT      NOT NULL REFERENCES users (id),
    action      VARCHAR(20) NOT NULL CHECK (action IN ('CREATED', 'UPDATED', 'CANCELED')),
    occurred_at TIMESTAMP   NOT NULL,
    details     TEXT
);

-- Índices nas chaves estrangeiras que não são a primeira coluna de um UNIQUE
CREATE INDEX idx_users_approved_by ON users (approved_by_id);
CREATE INDEX idx_campus_city ON campus (city_id);
CREATE INDEX idx_discipline_campus ON discipline (campus_id);
CREATE INDEX idx_professor_discipline_discipline ON professor_discipline (discipline_id);
CREATE INDEX idx_professor_class_class ON professor_class (school_class_id);
CREATE INDEX idx_class_enrollment_class ON class_enrollment (school_class_id);
CREATE INDEX idx_class_enrollment_approved_by ON class_enrollment (approved_by_id);
CREATE INDEX idx_academic_event_class ON academic_event (school_class_id);
CREATE INDEX idx_academic_event_campus ON academic_event (campus_id);
CREATE INDEX idx_academic_event_city ON academic_event (city_id);
CREATE INDEX idx_academic_event_created_by ON academic_event (created_by_id);
CREATE INDEX idx_academic_event_history_event ON academic_event_history (event_id);
CREATE INDEX idx_academic_event_history_user ON academic_event_history (user_id);
