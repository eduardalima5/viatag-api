
# ViaTag API 🚗

**Sistema de gerenciamento de TAGs de pedágio, carteiras digitais e recargas automáticas.**

O ViaTag é um projeto independente de portfólio desenvolvido em Java e Spring Boot, inspirado nas funcionalidades de sistemas de pagamento eletrônico de pedágios.

O objetivo é demonstrar conhecimentos em desenvolvimento backend, arquitetura REST, persistência de dados, regras de negócio financeiras e testes automatizados.

> Projeto educacional, sem vínculo com a Estapar ou a Tag Zul+. Todas as transações financeiras são simuladas.

## Tecnologias utilizadas

- Java 21
- Spring Boot 4.2
- Spring Data JPA e Hibernate
- PostgreSQL 17
- H2 Database
- Docker e Docker Compose
- Flyway
- JUnit
- Swagger / OpenAPI
- Maven
- GitHub Actions

## Funcionalidades

### Gestão de veículos e TAGs
- Cadastro de veículos.
- Criação e ativação de TAGs.
- Associação entre veículo, TAG e carteira digital.

### Carteira digital
- Consulta de saldo.
- Recargas simuladas.
- Cobranças de pedágio.
- Histórico de movimentações.
- Validação de saldo insuficiente.

### Recarga automática
- Configuração de saldo mínimo e valor de recarga.
- Identificação de saldo baixo após cobranças.
- Criação de solicitações de recarga.
- Confirmação simulada de pagamento.
- Controle dos estados `PENDING`, `COMPLETED` e `FAILED`.

### Segurança e consistência financeira
- Idempotência para evitar cobranças duplicadas.
- Operações transacionais com Spring.
- Controle de concorrência com bloqueios pessimistas.
- Validação de valores monetários com `BigDecimal`.
- Restrições de integridade no PostgreSQL.

## Arquitetura

A aplicação utiliza uma arquitetura em camadas:

```text
Controller
    |
Service
    |
Repository
    |
PostgreSQL
```

- **Controller:** recebe e responde às requisições HTTP.
- **Service:** implementa as regras de negócio.
- **Repository:** realiza operações de persistência.
- **Domain:** representa as entidades e seus comportamentos.
- **DTOs:** definem os contratos de entrada e saída da API.

## Como executar

### Pré-requisitos

- JDK 21 ou superior compatível
- Maven
- Docker Desktop

### 1. Iniciar o PostgreSQL

```bash
docker compose up -d db
```

O banco PostgreSQL será disponibilizado na porta `5433`.

### 2. Configurar as variáveis de ambiente

Configure:

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://127.0.0.1:5433/viatag
SPRING_DATASOURCE_USERNAME=viatag
SPRING_DATASOURCE_PASSWORD=<senha_local>
```

Utilize as credenciais definidas na configuração local do Docker.

### 3. Executar a aplicação

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

A API estará disponível em:

`http://localhost:8080`

## Documentação da API

A documentação interativa é gerada com Swagger/OpenAPI.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

### Principais endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/v1/vehicles` | Cadastrar veículo |
| POST | `/api/v1/vehicles/{id}/tags` | Criar TAG |
| PATCH | `/api/v1/tags/{id}/activate` | Ativar TAG |
| GET | `/api/v1/tags/{id}/wallet` | Consultar saldo |
| POST | `/api/v1/tags/{id}/recharges` | Realizar recarga |
| POST | `/api/v1/toll-passages` | Registrar pedágio |
| GET | `/api/v1/tags/{id}/movements` | Consultar histórico |
| PUT | `/api/v1/tags/{id}/auto-recharge-settings` | Configurar recarga automática |
| GET | `/api/v1/tags/{id}/auto-recharge-requests` | Consultar solicitações |
| POST | `/api/v1/auto-recharge-requests/{id}/confirm` | Confirmar pagamento simulado |

## Testes automatizados

O projeto possui testes utilizando JUnit e Spring Boot Test.

Os principais cenários incluem:

- Processamento de pedágios.
- Proteção contra cobranças duplicadas.
- Validação de saldo insuficiente.
- Configuração de recarga automática.
- Criação de solicitações pendentes.
- Confirmação de pagamento sem créditos duplicados.

Para executar:

```bash
mvn clean verify
```

Os testes locais utilizam H2 em memória.

## Versionamento do banco de dados

O Flyway gerencia a evolução do PostgreSQL por migrations SQL versionadas.

- **V1:** criação da estrutura inicial.
- **V2:** índice de otimização do histórico financeiro.
- **V3:** configurações de recarga automática.
- **V4:** solicitações de recarga automática.

## Integração contínua

O projeto inclui configuração de GitHub Actions para compilar e executar testes automaticamente durante o processo de integração contínua.

## Limitações e futuras melhorias

Esta versão é uma implementação educacional. Os pagamentos são simulados e não existe integração com operadoras reais de pedágio ou gateways financeiros.

Melhorias planejadas:

- Autenticação e autorização com JWT.
- Webhooks autenticados para confirmação de pagamentos.
- Testes de integração com PostgreSQL utilizando Testcontainers.
- Monitoramento e métricas.
- Deploy em ambiente de nuvem.

## Licença

Projeto desenvolvido para fins educacionais e demonstração de competências técnicas em desenvolvimento backend.
