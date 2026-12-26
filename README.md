
# ViaTag API 🚗

**API REST para gerenciamento de veículos, TAGs de pedágio, carteiras digitais e recargas automáticas.**

O **ViaTag** é um sistema backend desenvolvido com Java e Spring Boot para gerenciar operações de pagamento eletrônico de pedágios.

A aplicação oferece funcionalidades de cadastro de veículos, ativação de TAGs, controle de saldo, processamento de passagens, histórico de transações e gerenciamento de recargas automáticas.

A arquitetura utiliza Spring Boot, persistência com PostgreSQL, versionamento do banco de dados com Flyway e testes automatizados com JUnit.

As operações financeiras são simuladas, com regras para garantir consistência transacional e evitar cobranças ou créditos duplicados.

---

## Tecnologias e ferramentas

| Categoria | Tecnologia | Utilização |
|---|---|---|
| Linguagem | Java 21 | Implementação do backend |
| Framework | Spring Boot 4.2 | Estrutura principal da aplicação |
| API REST | Spring Web MVC | Controllers e endpoints HTTP |
| Persistência | Spring Data JPA | Acesso e gerenciamento dos dados |
| ORM | Hibernate | Mapeamento objeto-relacional |
| Validação | Jakarta Validation | Validação dos dados de entrada |
| Banco de dados | PostgreSQL 17 | Persistência das informações |
| Banco de testes | H2 Database | Testes em memória |
| Migrations | Flyway | Versionamento do esquema SQL |
| Containerização | Docker e Docker Compose | Execução do PostgreSQL |
| Build | Apache Maven | Dependências e compilação |
| Testes | JUnit 5 e Spring Boot Test | Testes unitários e de integração |
| Documentação | Springdoc OpenAPI e Swagger UI | Documentação interativa |
| Integração contínua | GitHub Actions | Build e testes automatizados |
| Versionamento | Git e GitHub | Controle de versões |

## Funcionalidades

### Gerenciamento de veículos e TAGs

- Cadastro de veículos com placa, marca e modelo.
- Criação e associação de TAGs aos veículos.
- Ativação de TAGs.
- Consulta das informações e do status de cada TAG.
- Validação para impedir placas e associações duplicadas.

### Carteira digital

Cada TAG possui uma carteira para gerenciamento de saldo e movimentações financeiras.

A carteira permite:

- Consultar o saldo disponível.
- Realizar recargas simuladas.
- Processar cobranças de pedágio.
- Consultar o histórico de movimentações.
- Impedir cobranças superiores ao saldo disponível.
- Registrar o saldo resultante de cada operação.

Os valores monetários são tratados com `BigDecimal`, evitando problemas de precisão associados a tipos de ponto flutuante.

### Processamento de pedágios

Ao receber uma passagem, a API verifica se a TAG está ativa e se a carteira possui saldo suficiente.

Se as condições forem atendidas, a transação é registrada e o valor é descontado da carteira.

Cada passagem possui um identificador externo utilizado para impedir cobranças duplicadas.

### Recarga automática

O sistema permite configurar um limite mínimo de saldo e um valor de recarga para cada TAG.

Quando uma cobrança reduz o saldo até o limite configurado, uma solicitação de recarga é gerada automaticamente.

**Fluxo da recarga:**

```text
Passagem de pedágio
        |
        v
Verificação do saldo
        |
        v
Saldo <= limite configurado?
        |
      Sim
        |
        v
Verificar solicitação pendente
        |
        v
Criar solicitação PENDING
        |
        v
Confirmação simulada do pagamento
        |
        v
Creditar valor na carteira
        |
        v
Registrar movimentação
        |
        v
Atualizar status para COMPLETED
```

Os estados possíveis de uma solicitação são:

- `PENDING`: aguardando confirmação.
- `COMPLETED`: pagamento simulado confirmado e crédito realizado.
- `FAILED`: estado previsto para uma solicitação malsucedida.

O processamento utiliza controle transacional e idempotência para impedir que uma confirmação repetida gere créditos adicionais.

### Consistência das operações

O ViaTag implementa mecanismos para preservar a integridade dos dados financeiros:

- Transações com `@Transactional`.
- Bloqueio pessimista em operações críticas.
- Identificadores únicos para movimentações financeiras.
- Verificação de idempotência.
- Validação de saldo e valores monetários.
- Restrições de unicidade e integridade referencial no banco de dados.

---

## Arquitetura

A aplicação utiliza uma arquitetura em camadas, separando responsabilidades de comunicação HTTP, regras de negócio e persistência.

```text
              HTTP Client
                   |
                   v
           REST Controller
                   |
                   v
             Service Layer
                   |
           Regras de negócio
                   |
                   v
             Repository
                   |
            Spring Data JPA
                   |
                Hibernate
                   |
                   v
              PostgreSQL
```

**Organização das camadas:**

| Camada | Responsabilidade |
|---|---|
| `api` | Controllers, DTOs e contratos REST |
| `service` | Regras de negócio e transações |
| `domain` | Entidades, estados e comportamentos |
| `repository` | Persistência e consultas |
| `config` | Configurações da aplicação |

O Spring Data JPA e o Hibernate realizam o mapeamento entre as entidades Java e as tabelas do banco.

## Estrutura do projeto

```text
viatag-api/
├── .github/
│   └── workflows/
│       └── ci.yml
├── docs/
│   └── images/
│       ├── swagger.png
│       ├── auto-recharge.png
│       └── github-actions.png
├── requests/
│   ├── viatag.http
│   ├── auto-recharge.http
│   └── demo.ps1
├── src/
│   ├── main/
│   │   ├── java/br/com/portfolio/viatag/
│   │   │   ├── api/
│   │   │   ├── config/
│   │   │   ├── domain/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── ViaTagApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   │           ├── V1__create_initial_schema.sql
│   │           ├── V2__add_wallet_movement_index.sql
│   │           ├── V3__create_auto_recharge_settings.sql
│   │           └── V4__create_auto_recharge_requests.sql
│   └── test/
├── .env.example
├── .gitignore
├── compose.yaml
├── pom.xml
└── README.md
```

---

## Instalação e execução

### Pré-requisitos

Para executar a aplicação localmente, é necessário ter:

- JDK 21 ou superior compatível.
- Apache Maven.
- Docker com suporte a Docker Compose.
- Git.

### 1. Clonar o repositório

```bash
git clone https://github.com/eduardalima5/viatag-api.git
cd viatag-api
```

### 2. Iniciar o PostgreSQL

```bash
docker compose up -d db
```

O Docker Compose inicializa um contêiner PostgreSQL 17 com um volume persistente para armazenar os dados.

**Configuração padrão de desenvolvimento:**

| Propriedade | Valor |
|---|---|
| Host | localhost |
| Porta | 5433 |
| Banco | viatag |
| Usuário | viatag |
| Serviço Docker | db |

As credenciais de desenvolvimento estão definidas no `compose.yaml`. Elas não devem ser reutilizadas em ambientes públicos ou de produção.

### 3. Configurar a conexão

O perfil `postgres` possui valores padrão para a conexão local definidos em `application.yml`.

Se necessário, essas configurações podem ser sobrescritas com variáveis de ambiente.

**Exemplo no PowerShell:**

```powershell
$env:DB_URL="jdbc:postgresql://127.0.0.1:5433/viatag"
$env:DB_USER="viatag"
$env:DB_PASSWORD="viatag_dev"
```

O arquivo `.env.example` contém valores de referência. Ele não é carregado automaticamente pelo Spring Boot; as variáveis devem ser configuradas no ambiente de execução quando necessário.

### 4. Executar o Spring Boot

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

Na inicialização, o Flyway verifica o histórico do banco e executa as migrations pendentes.

A aplicação estará disponível em:

`http://localhost:8080`

### 5. Verificar o funcionamento

```http
GET http://localhost:8080/api/v1/health
```

Resposta esperada:

```json
{
  "status": "ok"
}
```

### 6. Encerrar os serviços

Para interromper a aplicação, utilize `Ctrl + C` no terminal do Spring Boot.

Para parar o PostgreSQL:

```bash
docker compose down
```

Esse comando preserva o volume de dados.

---

## API REST

A API disponibiliza endpoints HTTP para gerenciamento de veículos, TAGs, movimentações financeiras e recargas automáticas.

**Base URL:** `http://localhost:8080/api/v1`

### Endpoints disponíveis

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/health` | Verificar funcionamento da API |
| POST | `/vehicles` | Cadastrar veículo |
| POST | `/vehicles/{vehicleId}/tags` | Criar TAG |
| PATCH | `/tags/{tagId}/activate` | Ativar TAG |
| GET | `/tags/{tagId}` | Consultar TAG |
| GET | `/tags/{tagId}/wallet` | Consultar saldo |
| GET | `/tags/{tagId}/movements` | Consultar movimentações |
| POST | `/tags/{tagId}/recharges` | Realizar recarga |
| POST | `/toll-passages` | Processar passagem |
| PUT | `/tags/{tagId}/auto-recharge-settings` | Configurar recarga automática |
| GET | `/tags/{tagId}/auto-recharge-settings` | Consultar configuração |
| GET | `/tags/{tagId}/auto-recharge-requests` | Listar solicitações |
| POST | `/auto-recharge-requests/{requestId}/confirm` | Confirmar recarga simulada |

### Exemplo: cadastrar veículo

**Request**

```http
POST /api/v1/vehicles
Content-Type: application/json

{
  "plate": "ABC1D23",
  "brand": "Fiat",
  "model": "Argo"
}
```

**Response — 201 Created**

```json
{
  "id": "5599f7ea-21cc-4f4c-be37-5d7d2004498e",
  "plate": "ABC1D23",
  "brand": "Fiat",
  "model": "Argo"
}
```

### Exemplo: processar pedágio

**Request**

```http
POST /api/v1/toll-passages
Content-Type: application/json

{
  "tagId": "6a35c056-11a5-4f62-bb6c-35d76a0af929",
  "eventId": "PASSAGEM-DEMO-001",
  "plaza": "Praca de Pedagio Demo",
  "amount": 12.50
}
```

A API registra a movimentação e retorna o saldo após o desconto.

Se a mesma passagem for enviada novamente com o mesmo identificador e dados, a aplicação reconhece a operação existente e informa:

```json
{
  "replayed": true
}
```

O exemplo acima destaca apenas o campo de idempotência; a resposta completa também contém os dados da movimentação.

---

## Documentação com Swagger

A documentação interativa é gerada automaticamente a partir dos Controllers utilizando Springdoc OpenAPI.

**Swagger UI:** http://localhost:8080/swagger-ui.html

**Especificação OpenAPI:** http://localhost:8080/v3/api-docs

A interface permite consultar os endpoints, visualizar seus parâmetros e executar requisições diretamente pelo navegador.

![Documentação Swagger do ViaTag](docs/images/swagger.png)

## Demonstração da recarga automática

A aplicação identifica quando o saldo da carteira atinge o limite configurado e cria uma solicitação de recarga.

Após a confirmação simulada, o status da solicitação é atualizado para `COMPLETED` e o valor é creditado na carteira.

A imagem mostra uma solicitação de R$ 50,00 concluída, consultada através do Swagger.

![Recarga automática concluída](docs/images/auto-recharge.png)

---

## Banco de dados e migrations

O PostgreSQL é responsável pela persistência das informações, incluindo veículos, TAGs, carteiras e movimentações financeiras.

A evolução do esquema é controlada pelo Flyway.

| Migration | Descrição |
|---|---|
| V1 | Criação das tabelas e relacionamentos iniciais |
| V2 | Criação de índice para consultas do histórico financeiro |
| V3 | Criação da tabela de configuração de recarga automática |
| V4 | Criação da tabela de solicitações de recarga automática |

A aplicação utiliza `ddl-auto: validate` no perfil PostgreSQL, mantendo a definição do esquema sob responsabilidade das migrations.

O índice composto criado na V2 utiliza as colunas `wallet_id` e `created_at DESC`, permitindo ao PostgreSQL otimizar determinadas consultas ao histórico financeiro.

A aplicação também utiliza restrições de chave estrangeira, unicidade e validação de estados para preservar a integridade das informações.

---

## Testes automatizados

A suíte de testes utiliza JUnit 5 e Spring Boot Test.

Os testes executam cenários de negócio com o banco H2 em memória.

**Cenários cobertos:**

- Operações monetárias.
- Processamento de passagens.
- Validação de saldo insuficiente.
- Idempotência de cobranças.
- Configuração e atualização das preferências de recarga.
- Criação de solicitações de recarga automática.
- Prevenção de solicitações pendentes duplicadas.
- Confirmação de pagamento simulado.
- Prevenção de créditos duplicados.
- Verificação de saldo e histórico após operações.

### Executar os testes

```bash
mvn clean test
```

Para executar o ciclo completo de verificação do Maven:

```bash
mvn clean verify
```

Os testes padrão utilizam H2 e não precisam de um PostgreSQL em execução. Variáveis de ambiente que apontem para o PostgreSQL devem ser removidas ou isoladas antes de executá-los.

## Integração contínua

O projeto utiliza GitHub Actions para executar automaticamente a compilação e os testes.

O workflow está definido em:

`.github/workflows/ci.yml`

A automação é acionada por:

- Push no repositório.
- Abertura ou atualização de pull requests.
- Execução manual.

O pipeline configura Java 21 e executa:

```bash
mvn --batch-mode clean verify
```

![Execução dos testes no GitHub Actions](docs/images/github-actions.png)

---

## Escopo e limitações

O ViaTag implementa o processamento de cobranças e recargas em ambiente de simulação.

A versão atual não realiza transações financeiras reais nem possui integração com concessionárias de rodovias ou gateways de pagamento.

O endpoint de confirmação de pagamento é simulado e ainda não possui autenticação ou autorização. Portanto, a API não deve ser exposta publicamente como um serviço financeiro real.

### Evoluções previstas

- Autenticação e autorização com Spring Security e JWT.
- Confirmação de pagamentos por webhooks autenticados.
- Testes de integração com PostgreSQL utilizando Testcontainers.
- Métricas e observabilidade.
- Monitoramento de operações financeiras.
- Deploy em ambiente de nuvem.
