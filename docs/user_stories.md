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
- [ ] RA (Registro Acadêmico) obrigatório e único
- [ ] Nome, e-mail e senha obrigatórios
- [ ] E-mail único
- [ ] Usuário criado com papel `ADMIN` e status `ATIVO`
- [ ] Exibir mensagem de sucesso

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAD-014
- Regras de negócio: RN-CAD-001, RN-ACS-001

## Tasks
- [ ] **feat:** criar `RegisterAdminService` (reutiliza `RegisterUserRequest`)
- [ ] **feat:** criar endpoint `POST /users/administradores`
- [ ] **feat:** validar RA e e-mail únicos no service
- [ ] **feat:** escrever testes unitários do `RegisterAdminService`
- [ ] **feat:** escrever teste de integração do endpoint
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Solicitar cadastro de estudante

## User Story
Como estudante, quero solicitar meu próprio cadastro no sistema
para poder acompanhar minhas disciplinas.

## Critérios de aceitação
- [ ] Nome obrigatório
- [ ] E-mail obrigatório, em formato válido e único
- [ ] RA (Registro Acadêmico) obrigatório e único
- [ ] Senha obrigatória
- [ ] Usuário criado com papel `ESTUDANTE` e status `PENDENTE`
- [ ] Exibir mensagem informando que o cadastro está em análise

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CAD-003
- Regras de negócio: RN-CAD-002

## Tasks
- [ ] **feat:** criar `RegisterStudentRequest` (`name`, `email`, `ra`, `password`)
- [ ] **feat:** criar `RequestStudentRegistrationService`
- [ ] **feat:** criar endpoint público `POST /users/estudantes/solicitacoes`
- [ ] **feat:** validar RA único
- [ ] **feat:** escrever testes unitários e de integração
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Aprovar cadastro de estudante

## User Story
Como administrador, quero aprovar o cadastro de um estudante
para liberar o acesso dele ao sistema.

## Critérios de aceitação
- [ ] Listar apenas usuários com status `PENDENTE`
- [ ] Alterar status do usuário para `ATIVO`
- [ ] Registrar quem aprovou e quando
- [ ] Exibir mensagem de sucesso

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-APR-001
- Regras de negócio: RN-CAD-002, RN-ACS-001

## Tasks
- [ ] **feat:** criar `ApproveUserRegistrationService`
- [ ] **feat:** criar endpoint `GET /users?status=PENDENTE` (fila de aprovação)
- [ ] **feat:** criar endpoint `PATCH /users/{id}/aprovar`
- [ ] **feat:** escrever testes cobrindo a aprovação
- [ ] **docs:** documentar os endpoints no Swagger/OpenAPI

---

### Rejeitar cadastro de estudante

## User Story
Como administrador, quero rejeitar o cadastro de um estudante, informando o motivo
para impedir o acesso de cadastros inválidos ou duplicados.

## Critérios de aceitação
- [ ] Justificativa obrigatória ao rejeitar
- [ ] Alterar status do usuário para `REJEITADO`
- [ ] Usuário rejeitado não deve conseguir autenticar
- [ ] Exibir mensagem de sucesso

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-APR-003
- Regras de negócio: RN-APR-001

## Tasks
- [ ] **feat:** criar `RejectUserRequest` (`rejectionReason`)
- [ ] **feat:** criar `RejectUserRegistrationService`
- [ ] **feat:** criar endpoint `PATCH /users/{id}/rejeitar`
- [ ] **feat:** escrever testes cobrindo rejeição com e sem justificativa
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Aprovar cadastro de estudantes em massa (por RA)

## User Story
Como administrador, quero aprovar o cadastro de vários estudantes de uma vez, por meio de uma lista de RA
para agilizar o processo em turmas grandes.

## Critérios de aceitação
- [ ] Aceitar uma lista de RAs como entrada
- [ ] Aprovar apenas os cadastros com status `PENDENTE` encontrados
- [ ] Retornar um resumo de quantos foram aprovados e quais RAs não foram encontrados ou já estavam em outro status
- [ ] Exibir mensagem de sucesso com o resumo da operação

## Prioridade
Baixa

## Rastreabilidade
- Requisitos: RF-APR-005
- Regras de negócio: RN-CAD-002, RN-ACS-001

## Tasks
- [ ] **feat:** criar `BulkApproveUserRequest` (lista de RAs)
- [ ] **feat:** criar `BulkApproveUserResponse` (resumo: aprovados, não encontrados, já processados)
- [ ] **feat:** criar `BulkApproveStudentRegistrationService`
- [ ] **feat:** criar endpoint `POST /users/estudantes/aprovacao-em-massa`
- [ ] **feat:** escrever testes cobrindo lista mista (RAs válidos e inválidos)
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Editar dados cadastrais de usuário

## User Story
Como administrador, quero editar os dados cadastrais de um usuário
para corrigir informações incorretas ou desatualizadas.

## Critérios de aceitação
- [ ] Permitir alterar nome e e-mail
- [ ] Validar que o novo e-mail não está em uso por outro usuário
- [ ] Não permitir alterar o papel (role) por esta operação
- [ ] Exibir mensagem de sucesso

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAD-012
- Regras de negócio: RN-ACS-001

## Tasks
- [ ] **feat:** criar `UpdateUserRequest` (`name`, `email`)
- [ ] **feat:** criar `UpdateUserService`
- [ ] **feat:** criar endpoint `PUT /users/{id}`
- [ ] **feat:** escrever testes cobrindo e-mail duplicado na edição
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Inativar usuário

## User Story
Como administrador, quero inativar um usuário
para revogar o acesso dele sem apagar seu histórico.

## Critérios de aceitação
- [ ] Alterar status do usuário para `INATIVO`
- [ ] Usuário inativado não deve conseguir autenticar
- [ ] Dados do usuário permanecem no banco
- [ ] Exibir mensagem de sucesso

## Prioridade
Média

## Rastreabilidade
- Requisitos: RF-CAD-013
- Regras de negócio: RN-CAD-005, RN-ACS-001

## Tasks
- [ ] **feat:** criar `DeactivateUserService`
- [ ] **feat:** criar endpoint `PATCH /users/{id}/inativar`
- [ ] **feat:** escrever testes cobrindo a transição para `INATIVO` e o bloqueio de autenticação
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Reativar usuário

## User Story
Como administrador, quero reativar um usuário previamente inativado
para restaurar o acesso dele ao sistema.

## Critérios de aceitação
- [ ] Alterar status do usuário de `INATIVO` para `ATIVO`
- [ ] Exibir mensagem de sucesso

## Prioridade
Baixa

## Rastreabilidade
- Requisitos: RF-CAD-013
- Regras de negócio: RN-CAD-005 *(inversa — reativação não tem regra específica; aplicado por simetria)*, RN-ACS-001

## Tasks
- [ ] **feat:** criar `ReactivateUserService`
- [ ] **feat:** criar endpoint `PATCH /users/{id}/reativar`
- [ ] **feat:** escrever testes cobrindo a transição de `INATIVO` para `ATIVO`
- [ ] **docs:** documentar o endpoint no Swagger/OpenAPI

---

### Consultar professores

## User Story
Como administrador, quero consultar os professores cadastrados
para encontrar e conferir os dados de cada um.

## Critérios de aceitação
- [x] Lista paginada e ordenada por nome (20 por página, máximo 100)
- [x] Filtros opcionais e combináveis por nome, RA e situação
- [x] Consulta de um professor por id, com erro 404 se não existir ou não for professor
- [x] A senha nunca é exibida

## Prioridade
Alta

## Rastreabilidade
- Requisitos: RF-CON-001, RF-CON-002, RF-CON-003
- Regras de negócio: RN-ACS-001 *(pendente até existir autenticação)*

## Tasks
- [x] **feat:** criar `ListUsersService` e `FindUserService`
- [x] **feat:** criar endpoints `GET /users/professores` e `GET /users/professores/{id}`
- [x] **feat:** escrever testes das consultas
- [x] **docs:** documentar os endpoints no Swagger/OpenAPI

---

## Pendências transversais (não pertencem a uma story específica)

- [ ] **infra:** proteger todos os endpoints de `user` com autenticação/autorização por papel assim que o módulo `auth` existir
- [ ] **infra:** revisar variáveis de ambiente (`.env.example`) caso a lib de segurança escolhida precise de novas configurações (ex: segredo de hash, política de senha)
