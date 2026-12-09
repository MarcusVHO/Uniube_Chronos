# Decisões de Projeto — Chronos

## Arquitetura (ARQ)

- **DP-ARQ-001** — O projeto deve adotar arquitetura em camadas combinada com o padrão MVC (Model-View-Controller).

## Estrutura de Módulos (MOD)

- **DP-MOD-001** — O sistema deve ser dividido em módulos de domínio (ex: `user`), cada um encapsulando suas próprias camadas e artefatos internos.
- **DP-MOD-002** — Dentro de cada módulo, as classes devem ser organizadas em pastas por tipo: `controller`, `service`, `repository`, `entity`, `mapper`, `enums` e `dto`, permitindo múltiplas classes do mesmo tipo dentro de cada pasta.
- **DP-MOD-003** — A pasta `dto` de cada módulo deve ser subdividida em `request` e `response`.
- **DP-MOD-004** — Serviços devem ser nomeados por ação/caso de uso (ex: `RegisterUserService`), evitando um serviço único e genérico por entidade.
- **DP-MOD-005** — Deve haver mappers dedicados para conversão entre entidades e DTOs.
- **DP-MOD-006** — Os módulos de domínio são `user`, `auth`, `academic`, `enrollment` e `calendar`. O módulo `auth` contém apenas `controller`, `service`, `dto`, `entity` e `repository`. Código comum fica em `shared` e configurações em `config`.
- **DP-MOD-007** — Os controllers do módulo `user` são divididos por perfil (ex: `ProfessorController` em `/users/professores`). Consultas e ações comuns a todos os perfis ficam no `UserController`.
- **DP-MOD-008** — Quando a pasta `service` de um módulo crescer, as classes são agrupadas em subpastas por assunto (no `user`: `registration`, `approval`, `status` e `profile`).

## Conectores e Integrações Externas (CONEC)

- **DP-CONEC-001** — O acoplamento com bibliotecas e APIs externas deve ser limitado por meio de conectores (adapters/gateways), isolando o restante da aplicação de mudanças nessas dependências.
- **DP-CONEC-002** — O hash de senhas é acessado pela interface `PasswordHasher`, em `shared/connector`, implementada com BCrypt por `BCryptPasswordHasher`.
- **DP-CONEC-003** — A emissão de tokens e a identificação do usuário logado são acessadas pelas interfaces `TokenIssuer` e `CurrentUserProvider`, em `shared/connector`.

## Banco de Dados (BD)

- **DP-BD-001** — O sistema deve utilizar PostgreSQL como banco de dados.
- **DP-BD-002** — O esquema do banco deve ser versionado com Flyway, por meio de migrations em `src/main/resources/db/migration`. O Hibernate apenas valida o esquema (`ddl-auto: validate`).
- **DP-BD-003** — O banco de desenvolvimento e de testes deve rodar em container, com Docker Compose.

## Ambientes (AMB)

- **DP-AMB-001** — A aplicação deve ter os perfis `dev` (padrão), `test` e `prod`, cada um com sua própria configuração. Desenvolvimento e testes usam bancos separados.
- **DP-AMB-002** — Senhas e demais credenciais não devem ser versionadas, sendo fornecidas por variáveis de ambiente.

## Log (LOG)

- **DP-LOG-001** — O sistema de log deve utilizar SLF4J com Logback.
- **DP-LOG-002** — Em `dev`, o log vai para o console, com nível `DEBUG` para o código do Chronos e para o SQL; em `test`, para o console, com nível `WARN`; em `prod`, para o console e para arquivo, com nível `INFO`, rotação diária e retenção de 30 dias.
- **DP-LOG-003** — Os logs não devem conter senhas, tokens ou dados pessoais (ex: nome, e-mail, RA).

## API (API)

- **DP-API-001** — A API deve ser documentada com OpenAPI, por meio do springdoc (Swagger UI).
- **DP-API-002** — O Swagger UI e o `/v3/api-docs` devem estar disponíveis apenas no perfil `dev`.
- **DP-API-003** — Todo erro da API deve responder no formato `{ "mensagem", "descricao", "status" }`: `mensagem` é o código do erro (ex: `DADOS_INVALIDOS`), `descricao` é o texto legível (ex: "Campos inválidos") e `status` é o código HTTP. O tratamento é centralizado no `GlobalExceptionHandler`, em `shared/exception/handler`.
- **DP-API-004** — A API é protegida por token JWT (HS256), sem sessão. As regras por rota ficam em `config/SecurityConfig`, e rota sem regra é bloqueada. A cada requisição, o perfil e a situação do usuário são lidos do banco.
- **DP-API-005** — O token de acesso vale 15 minutos e pertence a uma sessão. O refresh token vale 7 dias, é trocado a cada uso e apenas o seu hash é armazenado. O logout e o reuso de um refresh token encerram a sessão; a inativação encerra todas as sessões do usuário.
