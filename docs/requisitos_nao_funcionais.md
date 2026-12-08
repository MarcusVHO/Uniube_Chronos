# Requisitos Não Funcionais — Chronos

## Segurança (SEG)

- **RNF-SEG-001** — Senhas devem ser armazenadas com hash (ex: bcrypt/argon2), nunca em texto plano.
- **RNF-SEG-002** — Tokens de autenticação devem ter tempo de expiração configurável.
- **RNF-SEG-003** — O sistema deve aplicar controle de acesso por perfil (RBAC), restringindo cada ação ao tipo de usuário correspondente (administrador, gestor de curso, professor, estudante).
- **RNF-SEG-004** — Todas as comunicações entre cliente e servidor devem ser feitas via HTTPS/TLS.
- **RNF-SEG-005** — O sistema deve registrar tentativas de login malsucedidas, com bloqueio temporário após um número definido de tentativas.

## Desempenho (DESEMP)

- **RNF-DESEMP-001** — O carregamento do calendário didático do estudante deve ocorrer em tempo adequado (valor de referência a ser definido) sob condições normais de uso.
- **RNF-DESEMP-002** — O sistema deve suportar operações de cadastro em massa (lista de RA) sem degradação perceptível de desempenho para outros usuários simultâneos.

## Disponibilidade (DISP)

- **RNF-DISP-001** — O sistema deve manter um percentual mínimo de disponibilidade (valor de referência a ser definido), considerando uso acadêmico.
- **RNF-DISP-002** — O sistema deve possuir rotina de backup automático dos dados em intervalo definido (ex: diário).

## Usabilidade (USA)

- **RNF-USA-001** — A interface do calendário deve ser responsiva, funcionando corretamente em desktop e dispositivos móveis.
- **RNF-USA-002** — Mensagens de erro e validação devem ser claras e em português, orientando o usuário sobre a correção necessária.
- **RNF-USA-003** — O cadastro de eventos pelo professor deve ser possível em um fluxo simplificado, com número reduzido de passos/cliques.

## Escalabilidade (ESC)

- **RNF-ESC-001** — A arquitetura deve suportar o crescimento do número de campi, cidades, disciplinas e turmas sem necessidade de redesenho do modelo de dados.

## Manutenibilidade (MANUT)

- **RNF-MANUT-001** — O código deve seguir padrão de arquitetura em camadas (controller/service/repository).
- **RNF-MANUT-002** — O sistema deve possuir cobertura de testes automatizados mínima nas regras de negócio críticas (valor de referência a ser definido).

## Privacidade / Compliance (PRIV)

- **RNF-PRIV-001** — O sistema deve estar em conformidade com a LGPD quanto ao tratamento de dados pessoais de estudantes e professores (ex: RA, nome, e-mail).
- **RNF-PRIV-002** — O sistema deve permitir que o usuário solicite a exclusão/anonimização de seus dados pessoais, respeitando a retenção mínima exigida pela instituição.

## Compatibilidade (COMPAT)

- **RNF-COMPAT-001** — O sistema deve ser compatível com os principais navegadores (Chrome, Firefox, Edge, Safari) em suas versões mais recentes.

## Plataforma (PLAT)

- **RNF-PLAT-001** — O sistema deve possuir uma aplicação mobile, além da versão web, para acesso ao calendário didático.
