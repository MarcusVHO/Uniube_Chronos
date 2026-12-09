# User Stories — Chronos

## Módulo: Usuário (Cadastro e Aprovação)

> Nomenclatura de classes/endpoints alinhada a `docs/decisoes_de_projeto.md` (DP-MOD-002 a DP-MOD-005) e ao modelo definido em `docs/modelagem_banco_dados.md`. Tasks prefixadas por tipo (`build`, `infra`, `feat`, `docs`), no mesmo padrão usado nos commits do projeto.

### Fundação do módulo `user` (pré-requisito comum a todas as stories abaixo)

- [ ] **feat:** criar entidade `User` (JPA) com todos os campos da tabela `users`: `name`, `email`, `passwordHash`, `role`, `ra`, `status`, `approvedBy`, `approvedAt`, `rejectionReason`, `createdAt`, `updatedAt`
- [ ] **feat:** atualizar enum `UserRole` — adicionar `GESTOR`
- [ ] **feat:** criar enum `UserStatus` (`PENDENTE`, `ATIVO`, `INATIVO`, `REJEITADO`)
- [ ] **feat:** criar `UserRepository` com `findByEmail`, `findByRa`, `findByStatus`, `existsByEmail`, `existsByRa`
- [ ] **feat:** criar `UserResponse` (DTO de saída, sem expor `passwordHash`)
- [ ] **feat:** criar `UserMapper` (entidade → `UserResponse`)
- [ ] **build:** adicionar dependência de segurança ao `pom.xml` para hashing de senha (ex: `spring-boot-starter-security`, que já traz `BCryptPasswordEncoder`)
- [ ] **feat:** configurar bean de `PasswordEncoder` (BCrypt) e aplicar no fluxo de cadastro (ver RNF-SEG-001)
- [ ] **feat:** criar exceções do módulo em `shared/exception` (`EmailAlreadyRegisteredException`, `RaAlreadyRegisteredException`, `UserNotFoundException`)

---

### Cadastrar professor

## User Story
Como administrador, quero cadastrar professores
para que eles possam acessar o sistema e gerenciar suas disciplinas.

## Critérios de aceitação
- [ ] RA (Registro Acadêmico) obrigatório e único
- [ ] Nome obrigatório
- [ ] E-mail obrigatório, em formato válido e único
- [ ] Senha obrigatória
- [ ] Usuário criado com papel `DOCENTE` e status `ATIVO`
- [ ] Exibir mensagem de sucesso

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-001
- Regras de negócio: RN-CAD-001, RN-ACS-001

## Tasks
- [ ] **feat:** criar `RegisterUserRequest` (`ra`, `name`, `email`, `password`) — reutilizado nas stories "Cadastrar gestor de curso" e "Cadastrar administrador"
- [ ] **feat:** criar `RegisterProfessorService`
- [ ] **feat:** criar endpoint `POST /users/professores`
- [ ] **feat:** validar RA e e-mail únicos no service
- [ ] **feat:** escrever testes unitários do `RegisterProfessorService`
- [ ] **feat:** escrever teste de integração do endpoint
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Cadastrar gestor de curso

## User Story
Como administrador, quero cadastrar gestores de curso
para que eles possam gerenciar feriados, eventos e palestras do curso.

## Critérios de aceitação
- [x] RA (Registro Acadêmico) obrigatório e único
- [x] Nome obrigatório
- [x] E-mail obrigatório, em formato válido e único
- [x] Senha obrigatória
- [x] Usuário criado com papel `GESTOR` e status `ATIVO`
- [x] Exibir mensagem de sucesso

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-002
- Regras de negócio: RN-CAD-001, RN-ACS-001

## Tasks
- [x] **feat:** criar `RegisterManagerService` (reutiliza `RegisterUserRequest`)
- [x] **feat:** criar endpoint `POST /users/gestores`
- [x] **feat:** validar RA e e-mail únicos no service
- [x] **feat:** escrever testes unitários do `RegisterManagerService`
- [x] **feat:** escrever teste de integração do endpoint
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Cadastrar administrador

## User Story
Como administrador, quero cadastrar outros administradores
para compartilhar a gestão do sistema com outras pessoas de confiança.

## Critérios de aceitação
- [x] RA (Registro Acadêmico) obrigatório e único
- [x] Nome, e-mail e senha obrigatórios
- [x] E-mail único
- [x] Usuário criado com papel `ADMIN` e status `ATIVO`
- [x] Exibir mensagem de sucesso

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAD-014
- Regras de negócio: RN-CAD-001, RN-ACS-001

## Tasks
- [x] **feat:** criar `RegisterAdminService` (reutiliza `RegisterUserRequest`)
- [x] **feat:** criar endpoint `POST /users/administradores`
- [x] **feat:** validar RA e e-mail únicos no service
- [x] **feat:** escrever testes unitários do `RegisterAdminService`
- [x] **feat:** escrever teste de integração do endpoint
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Solicitar cadastro de estudante

## User Story
Como estudante, quero solicitar meu próprio cadastro no sistema
para poder acompanhar minhas disciplinas.

## Critérios de aceitação
- [x] Nome obrigatório
- [x] E-mail obrigatório, em formato válido e único
- [x] RA (Registro Acadêmico) obrigatório e único
- [x] Senha obrigatória
- [x] Usuário criado com papel `ESTUDANTE` e status `PENDENTE`
- [x] Exibir mensagem informando que o cadastro está em análise

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-003
- Regras de negócio: RN-CAD-002

## Tasks
- [x] **feat:** reutilizar `RegisterUserRequest` (`ra`, `name`, `email`, `password`)
- [x] **feat:** criar `RequestStudentRegistrationService`
- [x] **feat:** criar endpoint público `POST /users/estudantes/solicitacoes`
- [x] **feat:** validar RA único
- [x] **feat:** escrever testes unitários e de integração
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Aprovar cadastro de estudante

## User Story
Como administrador, quero aprovar o cadastro de um estudante
para liberar o acesso dele ao sistema.

## Critérios de aceitação
- [x] Listar apenas usuários com status `PENDENTE`
- [x] Alterar status do usuário para `ATIVO`
- [x] Registrar quem aprovou e quando
- [x] Exibir mensagem de sucesso

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-APR-001
- Regras de negócio: RN-CAD-002, RN-ACS-001, RN-ACS-005

## Tasks
- [x] **feat:** criar `ApproveUserRegistrationService`
- [x] **feat:** criar endpoint `GET /users?status=PENDENTE` (fila de aprovação)
- [x] **feat:** criar endpoint `PATCH /users/{id}/aprovar`
- [x] **feat:** escrever testes cobrindo a aprovação
- [x] **docs:** documentar os endpoints no Swagger/OpenAPI

---

### Rejeitar cadastro de estudante

## User Story
Como administrador, quero rejeitar o cadastro de um estudante, informando o motivo
para impedir o acesso de cadastros inválidos ou duplicados.

## Critérios de aceitação
- [x] Justificativa obrigatória ao rejeitar
- [x] Alterar status do usuário para `REJEITADO`
- [x] Usuário rejeitado não deve conseguir autenticar
- [x] Exibir mensagem de sucesso

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-APR-003
- Regras de negócio: RN-APR-001

## Tasks
- [x] **feat:** criar `RejectUserRequest` (`rejectionReason`)
- [x] **feat:** criar `RejectUserRegistrationService`
- [x] **feat:** criar endpoint `PATCH /users/{id}/rejeitar`
- [x] **feat:** escrever testes cobrindo rejeição com e sem justificativa
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Aprovar cadastro de estudantes em massa (por RA)

## User Story
Como administrador, quero aprovar o cadastro de vários estudantes de uma vez, por meio de uma lista de RA
para agilizar o processo em turmas grandes.

## Critérios de aceitação
- [x] Aceitar uma lista de RAs como entrada
- [x] Aprovar apenas os cadastros com status `PENDENTE` encontrados
- [x] Retornar um resumo de quantos foram aprovados e quais RAs não foram encontrados ou já estavam em outro status
- [x] Exibir mensagem de sucesso com o resumo da operação

## Prioridade
Baixa

## Rastreabilidade
- Requisitos: RF-APR-005
- Regras de negócio: RN-CAD-002, RN-ACS-001

## Tasks
- [x] **feat:** criar `BulkApproveUserRequest` (lista de RAs)
- [x] **feat:** criar `BulkApproveUserResponse` (resumo: aprovados, não encontrados, já processados)
- [x] **feat:** criar `BulkApproveStudentRegistrationService`
- [x] **feat:** criar endpoint `POST /users/estudantes/aprovacao-em-massa`
- [x] **feat:** escrever testes cobrindo lista mista (RAs válidos e inválidos)
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Editar dados cadastrais de usuário

## User Story
Como administrador, quero editar os dados cadastrais de um usuário
para corrigir informações incorretas ou desatualizadas.

## Critérios de aceitação
- [x] Permitir alterar nome e e-mail
- [x] Validar que o novo e-mail não está em uso por outro usuário
- [x] Não permitir alterar o papel (role) por esta operação
- [x] Exibir mensagem de sucesso
- [x] Apenas administrador pode editar

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAD-012
- Regras de negócio: RN-ACS-001, RN-ACS-002, RN-ACS-004

## Tasks
- [x] **feat:** criar `UpdateUserRequest` (`name`, `email`)
- [x] **feat:** criar `UpdateUserService`
- [x] **feat:** criar endpoint `PUT /users/{id}`
- [x] **feat:** escrever testes cobrindo e-mail duplicado na edição
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Inativar usuário

## User Story
Como administrador ou gestor de curso, quero inativar um usuário
para revogar o acesso dele sem apagar seu histórico.

## Critérios de aceitação
- [x] Alterar status do usuário para `INATIVO`
- [x] Usuário inativado não deve conseguir autenticar
- [x] Dados do usuário permanecem no banco
- [x] Exibir mensagem de sucesso
- [x] Administrador pode inativar qualquer usuário; gestor de curso, apenas professor ou estudante

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAD-013
- Regras de negócio: RN-CAD-005, RN-ACS-001, RN-ACS-003, RN-ACS-004

## Tasks
- [x] **feat:** criar `DeactivateUserService`
- [x] **feat:** criar endpoint `PATCH /users/{id}/inativar`
- [x] **feat:** escrever testes cobrindo a transição para `INATIVO` e o bloqueio de autenticação
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Reativar usuário

## User Story
Como administrador ou gestor de curso, quero reativar um usuário previamente inativado
para restaurar o acesso dele ao sistema.

## Critérios de aceitação
- [x] Alterar status do usuário de `INATIVO` para `ATIVO`
- [x] Exibir mensagem de sucesso
- [x] Administrador pode reativar qualquer usuário; gestor de curso, apenas professor ou estudante

## Prioridade
Baixa

## Rastreabilidade
- Requisitos: RF-CAD-013
- Regras de negócio: RN-CAD-005 *(inversa — reativação não tem regra específica; aplicado por simetria)*, RN-ACS-001, RN-ACS-003, RN-ACS-004

## Tasks
- [x] **feat:** criar `ReactivateUserService`
- [x] **feat:** criar endpoint `PATCH /users/{id}/reativar`
- [x] **feat:** escrever testes cobrindo a transição de `INATIVO` para `ATIVO`
- [x] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Consultar usuários

## User Story
Como administrador, quero consultar os usuários cadastrados
para encontrar e conferir os dados de cada um.

## Critérios de aceitação
- [x] Lista paginada e ordenada por nome (20 por página, máximo 100)
- [x] Filtros opcionais e combináveis por perfil, nome, RA e situação
- [x] Consulta de um usuário por id, com erro 404 se não existir
- [x] A senha nunca é exibida

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CON-001, RF-CON-002, RF-CON-003
- Regras de negócio: RN-ACS-001

## Tasks
- [x] **feat:** criar `ListUsersService` e `FindUserService`
- [x] **feat:** criar endpoints `GET /users` e `GET /users/{id}`
- [x] **feat:** escrever testes das consultas
- [x] **docs:** documentar os endpoints no Swagger/OpenAPI

---

## Pendências transversais (não pertencem a uma story específica)

- [x] **infra:** proteger todos os endpoints de `user` com autenticação/autorização por papel assim que o módulo `auth` existir
- [x] **infra:** revisar variáveis de ambiente (`.env.example`) caso a lib de segurança escolhida precise de novas configurações (ex: segredo de hash, política de senha)
- [x] **docs:** gestores de curso podem consultar usuários (`RF-CON`)
- [x] **docs:** um administrador não pode inativar a própria conta (`RN-ACS-006`)

---

## Módulo: Autenticação

### Autenticar no sistema

## User Story
Como usuário, quero entrar e sair do sistema com meu RA e senha
para acessar com segurança as funções do meu perfil.

## Critérios de aceitação
- [x] Login com RA e senha, retornando token de acesso e refresh token
- [x] Apenas usuários `ATIVO` conseguem autenticar
- [x] Refresh token trocado a cada uso
- [x] Logout encerra a sessão
- [x] RA bloqueado por 15 minutos após 5 tentativas seguidas sem sucesso

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-AUTH-001, RF-AUTH-002, RF-AUTH-004, RNF-SEG-005
- Regras de negócio: RN-CAD-005, RN-CAD-006, RN-ACS-001

## Tasks
- [x] **feat:** login, refresh e logout
- [x] **feat:** limite de tentativas
- [x] **infra:** permissões por perfil

---

### Recuperar e redefinir senha

## User Story
Como usuário, quero redefinir minha senha quando a esquecer
para recuperar o acesso ao sistema.

## Critérios de aceitação
- [x] Solicitação por RA, com envio do link ao e-mail cadastrado
- [x] A resposta não revela se o RA existe
- [x] Token de uso único e com validade
- [x] Redefinir a senha encerra todas as sessões do usuário

## Prioridade
Baixa

## Rastreabilidade
- Requisitos: RF-AUTH-003
- Regras de negócio: RN-CAD-006

## Tasks
- [x] **infra:** envio de e-mail
- [x] **build:** migration do token de redefinição
- [x] **feat:** solicitar e redefinir senha

---

## Módulo: Usuário (pendências)

### Reenviar cadastro rejeitado

## User Story
Como estudante com cadastro rejeitado, quero reenviar minha solicitação corrigida
para ter outra chance de acessar o sistema.

## Critérios de aceitação
- [x] A solicitação com o RA de um cadastro `REJEITADO` é aceita quando traz o mesmo e-mail ou a mesma senha do cadastro original
- [x] O cadastro volta a `PENDENTE`, com nome, e-mail e senha atualizados e sem a justificativa anterior
- [x] E-mail corrigido que já pertence a outro usuário é recusado
- [x] Sem o e-mail nem a senha originais, ou com o cadastro em outra situação, o RA repetido continua recusado

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAD-003
- Regras de negócio: RN-APR-001

## Tasks
- [x] **feat:** reabrir cadastro rejeitado na solicitação

---

## Módulo: Acadêmico

### Cadastrar cidades e campus

## User Story
Como administrador, quero cadastrar cidades e campi
para organizar onde as disciplinas são ofertadas.

## Critérios de aceitação
- [x] Cidade com nome e UF obrigatórios, sem repetição
- [x] Campus vinculado a uma cidade, com nome único nela
- [x] Listar cidades e campi
- [x] Apenas administrador cadastra

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-006, RF-CAD-018
- Regras de negócio: RN-CAD-003, RN-ACS-001

## Tasks
- [x] **feat:** cadastrar e listar cidades
- [x] **feat:** cadastrar e listar campi

---

### Cadastrar disciplinas

## User Story
Como administrador, quero cadastrar disciplinas teóricas e práticas em cada campus
para montar a oferta acadêmica.

## Critérios de aceitação
- [x] Matéria ("disciplina mãe") com nome e código único
- [x] Disciplina vinculada a uma matéria e a um campus, do tipo teórica ou prática
- [x] Não repetir matéria, campus e tipo
- [x] Listar disciplinas por campus

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-004, RF-CAD-006, RF-CAD-007
- Regras de negócio: RN-CAD-003, RN-VIN-002, RN-ACS-001

## Tasks
- [x] **feat:** cadastrar matérias
- [x] **feat:** cadastrar e listar disciplinas

---

### Cadastrar turmas

## User Story
Como administrador, quero cadastrar turmas das disciplinas
para organizar os estudantes por período e turno.

## Critérios de aceitação
- [x] Turma vinculada a uma disciplina, com código, período (`AAAA.S`) e turno obrigatórios
- [x] Não repetir código e período na mesma disciplina
- [x] Campus e cidade herdados da disciplina
- [x] Listar turmas por disciplina e campus

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-005, RF-CAD-006
- Regras de negócio: RN-CAD-003, RN-ACS-001

## Tasks
- [x] **feat:** cadastrar e listar turmas

---

### Vincular professores a disciplinas e turmas

## User Story
Como administrador, quero vincular professores às disciplinas e delegar turmas a eles
para definir quem é responsável por cada turma.

## Critérios de aceitação
- [ ] Apenas usuário `DOCENTE` e `ATIVO` pode ser vinculado
- [ ] Turma só pode ser delegada a professor já vinculado à disciplina dela
- [ ] Permitir mais de um professor na mesma disciplina ou turma
- [ ] Teórica e prática da mesma matéria podem ter professores diferentes
- [ ] Não repetir o mesmo vínculo

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-008, RF-CAD-009, RF-CAD-010, RF-CAD-015
- Regras de negócio: RN-VIN-002, RN-VIN-003, RN-ACS-001

## Tasks
- [ ] **feat:** vincular professor à disciplina
- [ ] **feat:** delegar turma ao professor

---

## Módulo: Acompanhamento (`enrollment`)

### Solicitar e cancelar acompanhamento de turma

## User Story
Como estudante, quero solicitar e cancelar o acompanhamento de turmas
para ver no calendário apenas as aulas que curso.

## Critérios de aceitação
- [ ] Solicitação criada como `PENDING`, com origem `REQUEST`
- [ ] Permitir turmas de campi e cidades diferentes
- [ ] Não permitir solicitação repetida; rejeitada ou cancelada pode ser reenviada
- [ ] Estudante cancela apenas o próprio acompanhamento
- [ ] Estudante consulta a situação das suas solicitações

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-011, RF-CAD-016
- Regras de negócio: RN-CAL-004, RN-APR-001, RN-ACS-001

## Tasks
- [ ] **feat:** solicitar e listar acompanhamentos
- [ ] **feat:** cancelar acompanhamento

---

### Aprovar ou rejeitar acompanhamento

## User Story
Como professor, quero aprovar ou rejeitar as solicitações das minhas turmas
para garantir que só estudantes da turma tenham acesso.

## Critérios de aceitação
- [ ] Listar as solicitações `PENDING` das turmas do professor
- [ ] Apenas professor delegado à turma aprova ou rejeita
- [ ] Registrar quem respondeu e quando
- [ ] Justificativa obrigatória na rejeição

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-APR-002, RF-APR-004
- Regras de negócio: RN-VIN-004, RN-APR-001, RN-APR-002

## Tasks
- [ ] **feat:** listar solicitações pendentes
- [ ] **feat:** aprovar e rejeitar

---

### Matricular estudantes em massa (por RA)

## User Story
Como professor, quero adicionar vários estudantes à minha turma por uma lista de RA
para não aprovar um por um.

## Critérios de aceitação
- [ ] Apenas professor delegado à turma
- [ ] Acompanhamento criado como `APPROVED`, com origem `BULK_IMPORT`
- [ ] RA sem conta ou de usuário que não é estudante `ATIVO` é informado como não encontrado
- [ ] Retornar resumo de adicionados, não encontrados e já matriculados

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-017
- Regras de negócio: RN-CAD-004, RN-VIN-004

## Tasks
- [ ] **feat:** matrícula em massa com resumo

---

## Módulo: Calendário

### Agendar eventos da turma

## User Story
Como professor, quero agendar provas, trabalhos, apresentações, reposições e ausências
para que os estudantes se programem.

## Critérios de aceitação
- [ ] Tipo, título, turma e data de início obrigatórios; fim não pode ser anterior ao início
- [ ] Apenas professor delegado à turma
- [ ] Não aceitar data retroativa, exceto em ausência do professor
- [ ] Registrar a criação no histórico

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAL-001 a RF-CAL-005, RF-CAL-015
- Regras de negócio: RN-VIN-001, RN-CAL-001, RN-CAL-005

## Tasks
- [ ] **feat:** criar evento da turma com histórico

---

### Editar ou cancelar evento da turma

## User Story
Como professor, quero editar ou cancelar um evento que criei
para manter o calendário correto.

## Critérios de aceitação
- [ ] Apenas o autor do evento, ainda delegado à turma
- [ ] Cancelamento preenche `canceledAt`, sem excluir o registro
- [ ] Toda alteração gera registro no histórico

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAL-011, RF-CAL-015
- Regras de negócio: RN-CAL-001, RN-CAL-005

## Tasks
- [ ] **feat:** editar e cancelar evento

---

### Cadastrar eventos do campus ou da cidade

## User Story
Como gestor de curso, quero cadastrar feriados, eventos, palestras e dias sem aula
para avisar todas as turmas afetadas.

## Critérios de aceitação
- [ ] Abrangência por campus ou cidade obrigatória
- [ ] Não aceitar data retroativa
- [ ] Apenas gestor de curso
- [ ] Registrar a criação no histórico

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAL-006 a RF-CAL-009, RF-CAL-015
- Regras de negócio: RN-CAL-002, RN-CAL-005, RN-ACS-001

## Tasks
- [ ] **feat:** criar evento do campus ou cidade

---

### Consultar o calendário didático

## User Story
Como estudante, quero ver o calendário das minhas turmas
para acompanhar provas, trabalhos e dias sem aula.

## Critérios de aceitação
- [ ] Eventos das turmas com acompanhamento `APPROVED`
- [ ] Eventos dos campi e cidades dessas turmas
- [ ] Filtro por turma e período de datas
- [ ] Eventos cancelados aparecem identificados

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAL-010, RF-CAL-013
- Regras de negócio: RN-CAL-003, RN-CAL-004, RN-APR-002

## Tasks
- [ ] **feat:** calendário do estudante com filtros

---

### Consultar o calendário consolidado

## User Story
Como gestor de curso, quero ver os eventos de todas as turmas de um campus
para identificar conflitos e planejar o período.

## Critérios de aceitação
- [ ] Filtro por campus e período de datas (o modelo não tem "curso")
- [ ] Incluir eventos das turmas, do campus e da cidade
- [ ] Apenas gestor de curso

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAL-016
- Regras de negócio: RN-ACS-001

## Tasks
- [ ] **feat:** calendário consolidado por campus

---

### Notificar estudantes sobre eventos (pós-MVP)

## User Story
Como estudante, quero ser avisado quando um evento for criado, alterado ou cancelado
para não perder mudanças.

## Critérios de aceitação
- [ ] Notificar apenas os estudantes afetados pelo evento
- [ ] Falha no envio não impede o cadastro do evento

## Prioridade
Baixa

## Rastreabilidade
- Requisitos: RF-CAL-012
- Regras de negócio: RN-APR-002

## Tasks
- [ ] **infra:** conector de notificação
- [ ] **feat:** notificar estudantes afetados
