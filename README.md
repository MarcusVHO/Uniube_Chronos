<div align="center">

# 📅 Chronos

**Calendário didático acadêmico — provas, trabalhos, reposições e eventos, organizados por disciplina e turma.**

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?style=flat-square&logo=springboot)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven)
![Status](https://img.shields.io/badge/Status-Em%20desenvolvimento-yellow?style=flat-square)
![License](https://img.shields.io/badge/License-Unlicensed-lightgrey?style=flat-square)

</div>

---

## 📖 Sobre o projeto

O calendário institucional de uma faculdade costuma ser genérico: ele não contempla provas, trabalhos, apresentações, reposições de aula ou ausências pontuais de professores, organizados por disciplina e turma.

O **Chronos** resolve esse problema oferecendo um calendário didático onde **professores** publicam suas atividades e **estudantes** acompanham, em tempo real, tudo o que é relevante para as disciplinas em que estão matriculados — organizado por campus, cidade, disciplina e turma.

## 📑 Sumário

- [Sobre o projeto](#-sobre-o-projeto)
- [Funcionalidades](#-funcionalidades)
- [Perfis de usuário](#-perfis-de-usuário)
- [Arquitetura e stack](#-arquitetura-e-stack)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Documentação](#-documentação)
- [Roadmap](#-roadmap)
- [Autor](#-autor)

## ✨ Funcionalidades

- 🔐 Autenticação baseada em tokens, com login e controle de acesso por perfil
- 🧑‍🏫 Agendamento de provas, trabalhos, apresentações e reposições por professores
- 📢 Comunicação de ausências de professores
- 🏫 Cadastro de disciplinas (teóricas e práticas) e turmas, segmentadas por **campus** e **cidade**
- 🎓 Solicitação de cadastro e de acompanhamento de disciplinas por estudantes, com fluxo de aprovação
- 👥 Cadastro em massa de estudantes por lista de RA (Registro Acadêmico)
- 📅 Cadastro de feriados locais, eventos, palestras e dias sem aula por gestores de curso
- 🗓️ Calendário didático consolidado, individual por estudante

> Lista completa e detalhada em [`docs/requisitos_funcionais.md`](./docs/requisitos_funcionais.md).

## 👥 Perfis de usuário

| Perfil | Principais ações |
|---|---|
| 🛡️ **Administrador** | Cadastra professores, gestores e outros administradores; cadastra disciplinas e turmas (por campus/cidade); vincula professores às disciplinas; aprova cadastros de estudantes. |
| 🧭 **Gestor de curso** | Cadastra feriados locais, eventos acadêmicos, palestras e dias sem aula por problemas técnicos. |
| 🧑‍🏫 **Professor** | Agenda provas, trabalhos, apresentações e reposições; marca ausências; aprova ou cadastra em massa estudantes em suas disciplinas/turmas. |
| 🎓 **Estudante** | Solicita cadastro e acompanhamento de disciplinas/turmas; visualiza o calendário didático consolidado. |

## 🏗️ Arquitetura e stack

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.1.2 |
| Persistência | Spring Data JPA |
| Banco de dados | PostgreSQL |
| Migrations | Flyway |
| Log | SLF4J + Logback |
| Documentação da API | OpenAPI / Swagger UI (springdoc) |
| Validação | Spring Validation |
| Boilerplate | Lombok |
| Build | Maven (`mvnw`) |
| Autenticação | Tokens (JWT) — *planejado* |
| Mobile | Aplicação mobile nativa/híbrida — *planejado* |

O projeto segue uma arquitetura em camadas por domínio (`controller` → `service` → `repository` → `entity`), facilitando a evolução incremental de novos módulos além do módulo de usuários.

## 📂 Estrutura do projeto

```
src/main/java/com/marcus/chronos/
 ├─ ChronosApplication.java
 ├─ config/              # Configurações da aplicação
 ├─ shared/exception/    # Tratamento de erros comum
 ├─ user/                # Usuários e aprovação de cadastro
 ├─ auth/                # Autenticação e tokens (controller, service, dto)
 ├─ academic/            # Cidade, campus, disciplina, turma e vínculos
 ├─ enrollment/          # Acompanhamento de turmas
 └─ calendar/            # Eventos acadêmicos e histórico

Cada módulo de domínio:
    ├─ controller/       # Endpoints REST
    ├─ dto/
    │  ├─ request/       # Objetos de entrada
    │  └─ response/      # Objetos de saída
    ├─ entity/           # Entidades JPA
    ├─ enums/            # Enumerações
    ├─ mapper/           # Conversão entre entidades e DTOs
    ├─ repository/       # Interfaces Spring Data JPA
    └─ service/          # Regras de negócio
```

## 🚀 Como executar

Pré-requisitos: Java 21, Maven e Docker.

```bash
cp .env.example .env              # defina DB_PASSWORD (apenas na primeira vez)
docker compose up -d --wait       # PostgreSQL na porta 5433
mvn spring-boot:run
```

Os perfis `dev` e `test` leem o `.env` da raiz do projeto. Em produção, use variáveis de ambiente.

Swagger UI (perfil `dev`): http://localhost:8080/swagger-ui.html

## 📚 Documentação

O levantamento de requisitos do projeto está versionado em [`docs/`](./docs):

| Documento | Conteúdo | Padrão |
|---|---|---|
| [`requisitos_funcionais.md`](./docs/requisitos_funcionais.md) | O que o sistema faz | `RF-GRUPO-NNN` |
| [`requisitos_nao_funcionais.md`](./docs/requisitos_nao_funcionais.md) | Atributos de qualidade (segurança, desempenho, usabilidade...) | `RNF-GRUPO-NNN` |
| [`regras_de_negocio.md`](./docs/regras_de_negocio.md) | Restrições e políticas de negócio | `RN-GRUPO-NNN` |
| [`decisoes_de_projeto.md`](./docs/decisoes_de_projeto.md) | Decisões de arquitetura, estrutura e padrões do código | `DP-GRUPO-NNN` |

## 🗺️ Roadmap

- [x] Levantamento de requisitos funcionais, não funcionais e regras de negócio
- [x] Módulo de usuários (cadastro, enums de papéis)
- [ ] Autenticação e autorização via token (JWT)
- [ ] Módulo de disciplinas, turmas, campus e cidade
- [ ] Módulo de calendário e eventos acadêmicos
- [ ] Fluxos de aprovação (cadastro de estudante e acompanhamento de disciplina)
- [ ] Aplicação mobile
- [ ] Exportação do calendário (Google Calendar / .ics)

## 👤 Autor

Projeto acadêmico desenvolvido por **Marcus**.
