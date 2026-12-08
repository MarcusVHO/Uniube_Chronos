# Decisões de Projeto — Chronos

## Arquitetura (ARQ)

- **DP-ARQ-001** — O projeto deve adotar arquitetura em camadas combinada com o padrão MVC (Model-View-Controller).

## Estrutura de Módulos (MOD)

- **DP-MOD-001** — O sistema deve ser dividido em módulos de domínio (ex: `user`), cada um encapsulando suas próprias camadas e artefatos internos.
- **DP-MOD-002** — Dentro de cada módulo, as classes devem ser organizadas em pastas por tipo: `controller`, `service`, `entity`, `mapper`, `enums` e `dto`, permitindo múltiplas classes do mesmo tipo dentro de cada pasta.
- **DP-MOD-003** — A pasta `dto` de cada módulo deve ser subdividida em `request` e `response`.
- **DP-MOD-004** — Serviços devem ser nomeados por ação/caso de uso (ex: `RegisterUserService`), evitando um serviço único e genérico por entidade.
- **DP-MOD-005** — Deve haver mappers dedicados para conversão entre entidades e DTOs.

## Conectores e Integrações Externas (CONEC)

- **DP-CONEC-001** — O acoplamento com bibliotecas e APIs externas deve ser limitado por meio de conectores (adapters/gateways), isolando o restante da aplicação de mudanças nessas dependências.
