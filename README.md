# MotorLog

Sistema de gestão e histórico de manutenção mecânica de veículos.

A oficina registra ordens de serviço (peças, mão de obra, quilometragem) e cada veículo acumula um histórico confiável, que acompanha o carro mesmo quando ele troca de dono. Numa fase futura, o proprietário poderá consultar esse histórico e receber lembretes de manutenção pelo celular.

> Projeto de portfólio em desenvolvimento, construído como se fosse um produto.

## Funcionalidades

### Fase 1 (em andamento): oficina

- [x] Cadastro de clientes e veículos (placa, chassi, quilometragem)
- [ ] Ordem de serviço com fluxo de status: orçamento → aprovada → em execução → concluída
- [ ] Itens de peça e de mão de obra, com cálculo do total
- [ ] Histórico de manutenção por veículo
- [ ] Sugestão da próxima revisão por km ou por data
- [ ] Comprovante da ordem de serviço em PDF
- [ ] Autenticação com JWT, com cada oficina vendo apenas os próprios dados

### Fase 2: proprietário

- [ ] App Android para o dono consultar o histórico do veículo
- [ ] Lembretes de manutenção por notificação
- [ ] Compartilhamento do histórico na venda do veículo

### Regras de negócio

- A quilometragem de um veículo nunca diminui.
- Uma ordem de serviço concluída não pode ser editada.
- O histórico pertence ao veículo, não ao proprietário.

## Arquitetura

Cliente-servidor com uma API REST central. Desktop e mobile nunca acessam o banco diretamente, então as regras de negócio ficam num único lugar.

```
desktop (JavaFX) ──┐
                   ├──► api (Spring Boot) ──► PostgreSQL
mobile (Android) ──┘          │
                              ▼
                        core (Java puro)
```

Dentro da API, a arquitetura é em camadas com o domínio isolado: `controller → service → repository`, e as regras de negócio ficam no módulo `core`, sem dependência de framework. Isso deixa as regras testáveis sem banco e reutilizáveis no app Android.

## Tecnologias

| Módulo | Tecnologias |
|---|---|
| `core` | Java 17, JUnit 6 |
| `api` | Java 21, Spring Boot 4, Spring Data JPA, Flyway, Bean Validation, Testcontainers |
| `desktop` | JavaFX (planejado) |
| `mobile` | Kotlin, Jetpack Compose (fase 2) |
| Infra | PostgreSQL 17, Docker Compose, Gradle (Kotlin DSL) |

## Estrutura do repositório

```
oficina-manutencao/
├── core/                 # domínio e regras de negócio (Java puro)
├── api/                  # API REST (Spring Boot)
├── desktop/              # aplicação da oficina (JavaFX, planejado)
├── docker-compose.yml    # banco de dados para desenvolvimento
├── build.gradle.kts      # configuração comum dos módulos
└── settings.gradle.kts   # declaração dos módulos
```

## Como executar

### Pré-requisitos

- JDK 21
- Docker Desktop
- Git

### Passos

```bash
# 1. Clonar o repositório
git clone https://github.com/Eduardo-Moraiis/oficina-manutencao.git
cd oficina-manutencao

# 2. Subir o banco de dados (PostgreSQL na porta 5433)
docker compose up -d

# 3. Rodar a API
./gradlew :api:bootRun
```

No Windows, use `.\gradlew.bat` no lugar de `./gradlew`.

O banco do container é exposto na porta **5433** do computador (e não na 5432 padrão), para não conflitar com um PostgreSQL que já esteja instalado localmente. A API fica disponível em `http://localhost:8080`.

### Testes

```bash
./gradlew test
```

O projeto tem dois tipos de teste:

- **Unitários (`core`):** regras de negócio puras (transições de status, quilometragem, ano do veículo, itens e total da OS), sem banco nem Spring. Rodam com `./gradlew :core:test`.
- **Integração (`api`):** sobem a aplicação inteira e fazem requisições HTTP reais aos endpoints, conferindo status e JSON, incluindo os casos de erro. Usam **Testcontainers**, que cria um PostgreSQL descartável só para os testes, então **precisam do Docker em execução**, mas não do banco do Docker Compose. Rodam com `./gradlew :api:test`.

### Coleção do Postman

A pasta `postman/` tem uma coleção com todas as requisições da API, incluindo os casos de erro. Para usar, importe o arquivo `MotorLog.postman_collection.json` no Postman e rode a coleção com o *Collection Runner*, com a API no ar. CPF, placa e chassi são gerados a cada execução, então a coleção pode ser repetida sem limpar o banco.

## Roadmap

- [x] Estrutura multi-módulo (Gradle)
- [x] Banco de dados com Docker Compose
- [x] Modelo de domínio e regras no `core`
- [x] CRUD de clientes e veículos
- [ ] Ordens de serviço
- [ ] Autenticação
- [ ] Aplicação desktop
- [ ] PDF e lembretes de manutenção
- [ ] CI com GitHub Actions
- [ ] App Android

## Autor

**Eduardo Morais Silva Martins**

- GitHub: [Eduardo-Moraiis](https://github.com/Eduardo-Moraiis)
- LinkedIn: [eduardo-morais-silva-martins](https://www.linkedin.com/in/eduardo-morais-silva-martins)
