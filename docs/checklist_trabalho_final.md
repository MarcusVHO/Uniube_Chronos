# Checklist — Trabalho Final (Engenharia de Software)

Baseado no enunciado *"Trabalho Final – Desenvolvimento e Apresentação de um MVP de Software"* (prof. clenio.silva@uniube.br).

## Informações gerais

- **Pontuação:** 15 pontos
- **Datas de apresentação:** 26/11, 27/11, 09/12, 10/12 e 11/12
- **Entregáveis:** slides da apresentação, link do repositório no GitHub, demonstração funcional do MVP
- **Foco da avaliação:** não é só o software pronto — é a capacidade do grupo de demonstrar como as práticas de Engenharia de Software (requisitos, Git, ágil, prototipação, UML, arquitetura, testes) guiaram a construção do produto.
- Todos os integrantes do grupo devem participar da apresentação e demonstrar conhecimento sobre o projeto.

---

## 1. Contextualização do projeto

- [x] Problema identificado — descrito no `README.md` ("Sobre o projeto")
- [x] Solução proposta e público-alvo — descrito no `README.md` e em `docs/requisitos_funcionais.md`
- [x] Principais funcionalidades do MVP descritas — seção "Funcionalidades" do `README.md`

## 2. Trabalho em equipe e versionamento de código

- [x] Repositório criado no GitHub — [MarcusVHO/Uniube_Chronos](https://github.com/MarcusVHO/Uniube_Chronos)
- [x] Uso de branches (`main`, `develope`, `feature/*`, `infra/*`) — evidenciado no histórico do Git
- [ ] Divisão de responsabilidades entre os integrantes — **não encontrada documentação** disso no repositório
- [ ] Fluxo de *Pull Requests* demonstrável — commits referenciam números (`#17`, `#19`, `#20`), mas não há confirmação de que o merge das branches foi feito via PR no GitHub
- [ ] Desafios e benefícios do desenvolvimento colaborativo relatados — ainda não documentado

## 3. Metodologias ágeis e gerenciamento de atividades

- [x] Metodologia ágil adotada pelo grupo (Scrum, Kanban etc.) — ainda não definida/documentada
- [x] User Stories elaboradas — iniciadas em `docs/user_stories.md` (módulo Usuário, 10 stories com critérios de aceitação, prioridade e estimativa); demais módulos ainda pendentes
- [x] Quadro de gerenciamento de tarefas (Trello, Jira, GitHub Projects etc.) — não evidenciado
- [x] Vantagens das práticas ágeis discutidas — pendente

## 4. Prototipação e modelagem de software

- [ ] Protótipos de interface (Figma ou outra ferramenta) — não iniciado
- [x] Modelo de dados / diagrama ER — `docs/modelagem_banco_dados.md`, já implementado como migration Flyway (`V1__create_initial_schema.sql`)
- [ ] Diagrama de classes UML — não elaborado (o ER cobre o banco, mas não as classes Java)
- [ ] Diagrama de casos de uso UML — não elaborado
- [ ] Explicação de como os artefatos contribuíram para o planejamento — parcialmente coberto pela narrativa dos docs, falta formalizar para a apresentação

## 5. Arquitetura e boas práticas de desenvolvimento

- [x] Arquitetura definida e documentada — `docs/decisoes_de_projeto.md` (camadas + MVC)
- [x] Organização do código-fonte por módulos de domínio — estrutura `academic`, `auth`, `calendar`, `enrollment`, `shared`, `user` já criada (pastas com `package-info.java`)
- [x] Padrões de projeto (Design Patterns) aplicados e identificados — Adapter (`PasswordHasher`/`BCryptPasswordHasher`, `DP-CONEC-002`), Repository, DTO e Mapper no módulo `user`
- [x] Decisões técnicas documentadas e justificadas — `docs/decisoes_de_projeto.md` e `docs/modelagem_banco_dados.md`

## 6. Qualidade e testes de software

- [ ] Estratégia de testes definida — há uma meta de cobertura (`RNF-MANUT-002`), mas sem estratégia detalhada (unitário, integração, e2e)
- [x] Testes implementados — unitários (`UserRegister`, `RegisterProfessorService`, `UserMapper`, `PasswordEncoder`, tratamento de erros) e de integração (entidade `User`, `UserRepository`, `POST /users/professores`)
- [ ] Resultados de testes demonstráveis — pendente

## 7. Demonstração do MVP

- [ ] Software em funcionamento — primeira funcionalidade implementada (cadastro de professores, gestores e administradores, solicitação, aprovação (individual e em massa) e rejeição de cadastro de estudante, consulta, edição, inativação e reativação de usuários), com login e permissões por perfil
- [ ] Principais funcionalidades demonstráveis — pendente
- [x] Rastreabilidade requisito → implementação — `docs/requisitos_funcionais.md` já numerado (`RF-GRUPO-NNN`), pronto para ser usado como referência quando as funcionalidades forem implementadas
- [x] Limitações e melhorias futuras identificadas — seção "Backlog" em `docs/requisitos_funcionais.md` e "Roadmap" no `README.md`

## 8. Considerações finais (apresentação)

- [ ] Desafios enfrentados durante o desenvolvimento — ainda não relatado
- [ ] Aprendizados adquiridos pelo grupo — ainda não relatado
- [ ] Reflexão sobre a importância da Engenharia de Software no projeto — ainda não relatado

## 9. Entregáveis finais

- [ ] Apresentação de slides — não iniciada
- [x] Link do repositório no GitHub — https://github.com/MarcusVHO/Uniube_Chronos
- [ ] Demonstração funcional do MVP — depende da implementação das funcionalidades (item 7)

---

## Resumo do estado atual do projeto (para referência)

| Camada | Status |
|---|---|
| Documentação de requisitos (RF/RNF/RN/DP) | ✅ Completa |
| Modelagem de banco de dados | ✅ Completa, já implementada via Flyway |
| Infraestrutura (Docker, PostgreSQL, Spring Boot, OpenAPI) | ✅ Configurada |
| Estrutura de módulos (pastas por tipo) | ✅ Criada; módulo `user` em implementação, demais vazios |
| User Stories (módulo Usuário) | ✅ Criadas em `docs/user_stories.md`, com tasks técnicas sugeridas |
| Implementação de regras de negócio/endpoints | 🟡 Iniciada (cadastro de professores, gestores e administradores, solicitação, aprovação (individual e em massa) e rejeição de cadastro de estudante, consulta, edição, inativação e reativação de usuários); demais pendentes |
| Autenticação (JWT) | ✅ Login, refresh token, logout, limite de tentativas e permissões por perfil; recuperação de senha pendente |
| Testes automatizados | 🟡 Unitários e de integração no módulo `user` |
| Protótipos de tela / diagramas UML | ❌ Pendente |
| Metodologia ágil / quadro de tarefas | ❌ Pendente |
