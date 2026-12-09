# Regras de Negócio — Chronos

## Cadastro (CAD)

- **RN-CAD-001** — Apenas administradores podem cadastrar professores, gestores de curso e outros administradores.
- **RN-CAD-002** — O cadastro de um estudante só é efetivado após aprovação por um administrador.
- **RN-CAD-003** — Toda disciplina e toda turma devem obrigatoriamente estar vinculadas a um campus e a uma cidade.
- **RN-CAD-004** — Um estudante cadastrado em massa pelo professor (via lista de RA) tem seu acompanhamento da disciplina/turma efetivado automaticamente, sem necessidade de aprovação adicional.
- **RN-CAD-005** — Um usuário inativado não pode se autenticar no sistema, mas seus dados e histórico são preservados.
- **RN-CAD-006** — Todo usuário deve ter um RA único, usado com a senha para fazer login. O e-mail é obrigatório e único, mas não é usado para login.

## Vínculo Professor–Disciplina–Turma (VIN)

- **RN-VIN-001** — Um professor só pode agendar eventos (provas, trabalhos, apresentações, reposições, ausências) nas disciplinas/turmas às quais está formalmente vinculado pelo administrador.
- **RN-VIN-002** — A disciplina teórica e a disciplina prática de uma mesma matéria são tratadas como vínculos distintos, podendo ter professores diferentes, mas pertencem à mesma disciplina "mãe".
- **RN-VIN-003** — Mais de um professor pode estar vinculado à mesma turma/disciplina (ex: titular e substituto, ou teórica/prática).
- **RN-VIN-004** — Um professor só pode aprovar, rejeitar ou cadastrar em massa estudantes nas disciplinas/turmas às quais está vinculado.

## Calendário / Agendamento (CAL)

- **RN-CAL-001** — Somente o professor responsável por uma disciplina/turma pode criar, editar ou cancelar os eventos acadêmicos daquela turma.
- **RN-CAL-002** — Eventos cadastrados por gestores de curso (feriados, eventos, palestras, dias sem aula) têm abrangência por campus/cidade e podem afetar múltiplas disciplinas/turmas, independentemente de vínculo direto.
- **RN-CAL-003** — O estudante só visualiza, em seu calendário didático, eventos das disciplinas/turmas às quais está vinculado e aprovado.
- **RN-CAL-004** — Um estudante pode acompanhar disciplinas de diferentes campi e cidades, desde que aprovado (ou cadastrado em massa) nas respectivas turmas.
- **RN-CAL-005** — Eventos não podem ser cadastrados com data retroativa, exceto a marcação de ausência do professor, que pode ser registrada a posteriori para fins de justificativa.

## Aprovação (APR)

- **RN-APR-001** — Solicitações de cadastro ou de acompanhamento de disciplina rejeitadas devem registrar a justificativa informada e permitir reenvio pelo solicitante.
- **RN-APR-002** — Um estudante só tem acesso às informações da disciplina/turma (calendário, eventos) após sua solicitação ser aprovada (por administrador ou professor, conforme o caso) ou cadastrado em massa.

## Acesso e Perfis (ACS)

- **RN-ACS-001** — Cada perfil de usuário (administrador, gestor de curso, professor, estudante) possui permissões de acesso distintas e restritas às ações correspondentes ao seu papel no sistema.
- **RN-ACS-002** — Apenas administradores podem editar os dados cadastrais de usuários.
- **RN-ACS-003** — Administradores podem inativar e reativar usuários de qualquer perfil. Gestores de curso podem inativar e reativar apenas professores e estudantes.
- **RN-ACS-004** — Professores e estudantes não podem editar, inativar nem reativar usuários.
- **RN-ACS-005** — Apenas administradores podem aprovar o cadastro de estudantes.
- **RN-ACS-006** — Um administrador não pode inativar a própria conta.
