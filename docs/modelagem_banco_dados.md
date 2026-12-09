# Modelagem do Banco de Dados — Chronos

Modelo relacional elaborado com base nos documentos de requisitos funcionais, não funcionais, regras de negócio e decisões de projeto já levantados. Os nomes de entidade seguem o inglês, em consistência com a entidade `User` já existente no código; a terminologia de domínio (disciplina, turma, campus) é mantida como está documentada nos requisitos.

## Diagrama ER

```mermaid
erDiagram
    CITY ||--o{ CAMPUS : possui
    CAMPUS ||--o{ DISCIPLINE : oferece
    SUBJECT ||--o{ DISCIPLINE : desdobra_em
    DISCIPLINE ||--o{ SCHOOL_CLASS : possui
    USER ||--o{ PROFESSOR_DISCIPLINE : leciona
    DISCIPLINE ||--o{ PROFESSOR_DISCIPLINE : vincula
    USER ||--o{ PROFESSOR_CLASS : leciona
    SCHOOL_CLASS ||--o{ PROFESSOR_CLASS : vincula
    USER ||--o{ CLASS_ENROLLMENT : acompanha
    SCHOOL_CLASS ||--o{ CLASS_ENROLLMENT : recebe
    USER ||--o{ CLASS_ENROLLMENT : aprova
    SCHOOL_CLASS ||--o{ ACADEMIC_EVENT : possui
    CAMPUS ||--o{ ACADEMIC_EVENT : possui
    CITY ||--o{ ACADEMIC_EVENT : possui
    USER ||--o{ ACADEMIC_EVENT : cria
    ACADEMIC_EVENT ||--o{ ACADEMIC_EVENT_HISTORY : registra
    USER ||--o{ ACADEMIC_EVENT_HISTORY : realiza
    USER ||--o{ USER : aprova_cadastro
    USER ||--o{ AUTH_SESSION : abre
```

## Dicionário de dados

### USER *(tabela `users`, pois `user` é palavra reservada no PostgreSQL)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK, auto incremento |
| name | VARCHAR(150) | NOT NULL |
| email | VARCHAR(150) | NOT NULL, UNIQUE *(a adicionar)* |
| password_hash | VARCHAR(255) | NOT NULL |
| role | VARCHAR(20) | NOT NULL — enum `ADMIN`, `GESTOR`, `DOCENTE`, `ESTUDANTE` *(`GESTOR` a adicionar ao enum atual)* |
| ra | VARCHAR(20) | NOT NULL, UNIQUE — identificador de login de todos os perfis |
| status | VARCHAR(20) | NOT NULL — enum `PENDENTE`, `ATIVO`, `INATIVO`, `REJEITADO` *(a adicionar)* |
| approved_by_id | BIGINT | FK → `users.id`, NULLABLE |
| approved_at | TIMESTAMP | NULLABLE |
| rejection_reason | VARCHAR(255) | NULLABLE |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | NOT NULL |

### CITY

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| name | VARCHAR(100) | NOT NULL |
| state | VARCHAR(2) | NOT NULL |

- UNIQUE (`name`, `state`)

### CAMPUS

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| name | VARCHAR(100) | NOT NULL |
| city_id | BIGINT | FK → `city.id`, NOT NULL |

- UNIQUE (`name`, `city_id`)

### SUBJECT *("disciplina mãe")*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| name | VARCHAR(150) | NOT NULL |
| code | VARCHAR(20) | NOT NULL, UNIQUE |

### DISCIPLINE *(disciplina teórica/prática)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| subject_id | BIGINT | FK → `subject.id`, NOT NULL |
| campus_id | BIGINT | FK → `campus.id`, NOT NULL |
| type | VARCHAR(20) | NOT NULL — enum `THEORETICAL`, `PRACTICAL` |
| code | VARCHAR(20) | NOT NULL |

- UNIQUE (`subject_id`, `campus_id`, `type`)

### SCHOOL_CLASS *(turma)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| discipline_id | BIGINT | FK → `discipline.id`, NOT NULL |
| code | VARCHAR(20) | NOT NULL |
| period | VARCHAR(10) | NOT NULL — ex: `2026.2` |
| shift | VARCHAR(20) | NOT NULL — enum `MORNING`, `AFTERNOON`, `EVENING` |

- UNIQUE (`discipline_id`, `code`, `period`)

### PROFESSOR_DISCIPLINE *(vínculo professor–disciplina)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| professor_id | BIGINT | FK → `users.id`, NOT NULL |
| discipline_id | BIGINT | FK → `discipline.id`, NOT NULL |
| created_at | TIMESTAMP | NOT NULL |

- UNIQUE (`professor_id`, `discipline_id`)

### PROFESSOR_CLASS *(delegação de turma)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| professor_id | BIGINT | FK → `users.id`, NOT NULL |
| school_class_id | BIGINT | FK → `school_class.id`, NOT NULL |
| created_at | TIMESTAMP | NOT NULL |

- UNIQUE (`professor_id`, `school_class_id`)

### CLASS_ENROLLMENT *(acompanhamento do estudante na turma)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| student_id | BIGINT | FK → `users.id`, NOT NULL |
| school_class_id | BIGINT | FK → `school_class.id`, NOT NULL |
| status | VARCHAR(20) | NOT NULL — enum `PENDING`, `APPROVED`, `REJECTED`, `CANCELED` |
| origin | VARCHAR(20) | NOT NULL — enum `REQUEST`, `BULK_IMPORT` |
| approved_by_id | BIGINT | FK → `users.id`, NULLABLE |
| rejection_reason | VARCHAR(255) | NULLABLE |
| requested_at | TIMESTAMP | NOT NULL |
| responded_at | TIMESTAMP | NULLABLE |

- UNIQUE (`student_id`, `school_class_id`)

### ACADEMIC_EVENT *(evento do calendário)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| type | VARCHAR(30) | NOT NULL — enum `EXAM`, `ASSIGNMENT`, `PRESENTATION`, `MAKEUP_CLASS`, `TEACHER_ABSENCE`, `HOLIDAY`, `EVENT`, `LECTURE`, `NO_CLASS_DAY` |
| title | VARCHAR(150) | NOT NULL |
| description | VARCHAR(500) | NULLABLE |
| start_date | TIMESTAMP | NOT NULL |
| end_date | TIMESTAMP | NULLABLE |
| school_class_id | BIGINT | FK → `school_class.id`, NULLABLE |
| campus_id | BIGINT | FK → `campus.id`, NULLABLE |
| city_id | BIGINT | FK → `city.id`, NULLABLE |
| created_by_id | BIGINT | FK → `users.id`, NOT NULL |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | NOT NULL |
| canceled_at | TIMESTAMP | NULLABLE |

- Regra de negócio: ao menos um entre `school_class_id`, `campus_id` ou `city_id` deve estar preenchido (validação na camada de serviço e por `CHECK` no banco).
- `CHECK` (`end_date >= start_date`).

### ACADEMIC_EVENT_HISTORY *(histórico de alterações)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK |
| event_id | BIGINT | FK → `academic_event.id`, NOT NULL |
| user_id | BIGINT | FK → `users.id`, NOT NULL |
| action | VARCHAR(20) | NOT NULL — enum `CREATED`, `UPDATED`, `CANCELED` |
| occurred_at | TIMESTAMP | NOT NULL |
| details | TEXT | NULLABLE — snapshot/descrição da alteração |

### AUTH_SESSION *(sessão de login)*

| Campo | Tipo | Restrições |
|---|---|---|
| id | UUID | PK |
| user_id | BIGINT | FK → `users.id`, NOT NULL |
| token_hash | VARCHAR(64) | NOT NULL — SHA-256 do refresh token atual |
| created_at | TIMESTAMP | NOT NULL |
| expires_at | TIMESTAMP | NOT NULL |
| revoked_at | TIMESTAMP | NULLABLE |

### LOGIN_ATTEMPT *(tentativas de login)*

| Campo | Tipo | Restrições |
|---|---|---|
| ra | VARCHAR(20) | PK — sem FK, pois RAs inexistentes também são contados |
| failed_count | INTEGER | NOT NULL |
| locked_until | TIMESTAMP | NULLABLE |

## Observações e pontos em aberto

- O SGBD é o PostgreSQL (`DP-BD-001`). O esquema é criado pela migration `V1__create_initial_schema.sql`.
- Os campos de enum têm `CHECK` no banco; um novo valor exige nova migration.
- As chaves estrangeiras são indexadas.
- Em aberto: como tratar, no cadastro em massa, um RA que ainda não tem conta (`email` e `password_hash` são obrigatórios).
- O primeiro administrador é criado na inicialização, a partir das variáveis `ADMIN_*` (`RN-CAD-001`).
- `DISCIPLINE.campus_id` torna a disciplina já escopada por campus/cidade (via `CAMPUS.city_id`); `SCHOOL_CLASS` herda esse escopo por meio de `DISCIPLINE`, evitando duplicar a referência de campus/cidade na turma.
- O sistema não rastreia "período do curso" do aluno (ex: 3º período) em nenhuma entidade. A composição de uma turma não é restrita por período — ela reflete apenas a matrícula real registrada em `CLASS_ENROLLMENT`, contemplando naturalmente casos de dependência, adiantamento e disciplinas eletivas sem necessidade de regra adicional.
