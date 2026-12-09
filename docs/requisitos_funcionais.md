# Requisitos Funcionais — Chronos

## Autenticação (AUTH)

- **RF-AUTH-001** — O sistema deve permitir que os usuários realizem login com RA e senha, através de autenticação baseada em tokens.
- **RF-AUTH-002** — O sistema deve permitir que os usuários realizem logout, invalidando o token de autenticação.
- **RF-AUTH-003** — O sistema deve permitir que os usuários solicitem recuperação e redefinição de senha.
- **RF-AUTH-004** — O sistema deve renovar automaticamente o token de autenticação (refresh token) antes da sua expiração.

## Cadastro (CAD)

- **RF-CAD-001** — O sistema deve permitir que administradores cadastrem professores.
- **RF-CAD-002** — O sistema deve permitir que administradores cadastrem gestores de curso.
- **RF-CAD-003** — O sistema deve permitir que estudantes solicitem seu próprio cadastro através do site.
- **RF-CAD-004** — O sistema deve permitir que administradores cadastrem disciplinas.
- **RF-CAD-005** — O sistema deve permitir que administradores cadastrem turmas vinculadas às disciplinas.
- **RF-CAD-006** — O sistema deve permitir que disciplinas e turmas sejam cadastradas separadamente por campus e cidade.
- **RF-CAD-007** — O sistema deve permitir que disciplinas sejam cadastradas como teóricas ou práticas.
- **RF-CAD-008** — O sistema deve permitir que a disciplina teórica e a disciplina prática de uma mesma matéria sejam ministradas por professores diferentes.
- **RF-CAD-009** — O sistema deve permitir que administradores vinculem professores às disciplinas.
- **RF-CAD-010** — O sistema deve permitir que administradores deleguem turmas aos professores vinculados às disciplinas.
- **RF-CAD-011** — O sistema deve permitir que estudantes solicitem o acompanhamento das disciplinas/turmas nas quais têm aula.
- **RF-CAD-012** — O sistema deve permitir que administradores editem os dados cadastrais de usuários (professores, gestores e estudantes).
- **RF-CAD-013** — O sistema deve permitir que administradores inativem e reativem usuários, e que gestores de curso inativem e reativem professores e estudantes, sem exclusão definitiva dos dados.
- **RF-CAD-014** — O sistema deve permitir que administradores cadastrem outros administradores.
- **RF-CAD-015** — O sistema deve permitir que mais de um professor seja associado a uma mesma turma/disciplina.
- **RF-CAD-016** — O sistema deve permitir que o estudante cancele/remova o acompanhamento de uma disciplina.
- **RF-CAD-017** — O sistema deve permitir que professores cadastrem estudantes em massa em suas disciplinas/turmas, por meio de uma lista de RA (Registro Acadêmico), sem necessidade de aprovação por parte do estudante.
- **RF-CAD-018** — O sistema deve permitir que administradores cadastrem cidades e campi.

## Consulta (CON)

- **RF-CON-001** — O sistema deve permitir que administradores e gestores de curso listem os usuários por perfil (professores, gestores, administradores e estudantes), com paginação.
- **RF-CON-002** — O sistema deve permitir que administradores e gestores de curso filtrem a listagem de usuários por nome, RA e situação do cadastro.
- **RF-CON-003** — O sistema deve permitir que administradores e gestores de curso consultem os dados de um usuário específico, sem exibir a senha.

## Aprovação (APR)

- **RF-APR-001** — O sistema deve permitir que administradores aprovem as solicitações de cadastro realizadas pelos estudantes.
- **RF-APR-002** — O sistema deve permitir que professores aprovem as solicitações de acompanhamento de disciplinas feitas pelos estudantes.
- **RF-APR-003** — O sistema deve permitir que administradores rejeitem solicitações de cadastro de estudantes, com justificativa.
- **RF-APR-004** — O sistema deve permitir que professores rejeitem solicitações de acompanhamento de disciplina, com justificativa.
- **RF-APR-005** — O sistema deve permitir que administradores aprovem o cadastro de estudantes no sistema em massa, por meio de uma lista de RA.

## Calendário / Agendamento (CAL)

- **RF-CAL-001** — O sistema deve permitir que professores agendem provas.
- **RF-CAL-002** — O sistema deve permitir que professores agendem trabalhos acadêmicos.
- **RF-CAL-003** — O sistema deve permitir que professores agendem apresentações.
- **RF-CAL-004** — O sistema deve permitir que professores agendem reposições de aula.
- **RF-CAL-005** — O sistema deve permitir que professores marquem dias em que estarão ausentes.
- **RF-CAL-006** — O sistema deve permitir que gestores de curso cadastrem feriados locais.
- **RF-CAL-007** — O sistema deve permitir que gestores de curso cadastrem eventos acadêmicos.
- **RF-CAL-008** — O sistema deve permitir que gestores de curso cadastrem palestras.
- **RF-CAL-009** — O sistema deve permitir que gestores de curso marquem dias sem aula por problemas técnicos.
- **RF-CAL-010** — O sistema deve disponibilizar aos estudantes um calendário didático com as informações cadastradas por professores e gestores.
- **RF-CAL-011** — O sistema deve permitir que o professor edite ou cancele um evento do calendário que ele mesmo criou.
- **RF-CAL-012** — O sistema deve notificar os estudantes quando um evento for criado, alterado ou cancelado.
- **RF-CAL-013** — O sistema deve permitir que o estudante visualize o calendário filtrado por disciplina/turma específica.
- **RF-CAL-015** — O sistema deve manter um histórico/log das alterações realizadas nos eventos do calendário.
- **RF-CAL-016** — O sistema deve permitir que o gestor de curso visualize o calendário consolidado de todas as turmas do curso.

---

## Backlog (pós-MVP)

- Exportação do calendário para formatos externos (ex: Google Calendar, .ics) — referenciado como RF-CAL-014, a ser incluído em versão futura.
