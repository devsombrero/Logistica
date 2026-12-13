<h1 align="center">Logística API</h1>

<p align="center">
  <strong>Gestão de operações logísticas: do cadastro de clientes e produtos à entrega do pedido.</strong>
</p>

<p align="center">
  <img alt="Versão" src="https://img.shields.io/badge/vers%C3%A3o-1.0.0-0284c7" />
  <img alt="Java" src="https://img.shields.io/badge/Java-25-0369a1" />
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-4.1-6db33f" />
  <img alt="MongoDB" src="https://img.shields.io/badge/MongoDB-8.0-47a248" />
  <img alt="Arquitetura" src="https://img.shields.io/badge/arquitetura-hexagonal-64748b" />
</p>

A **Logística API** centraliza o fluxo de uma operação de distribuição: cadastra clientes,
produtos, motoristas e veículos, registra pedidos com cálculo automático do valor total e
acompanha cada entrega desde a saída até a conclusão, mantendo motorista, veículo e pedido
sempre coerentes entre si.

---

## Sumário

- [Destaques](#destaques)
- [Jornadas de uso](#jornadas-de-uso)
- [Arquitetura](#arquitetura)
- [Endpoints REST](#endpoints-rest)
- [Regras de negócio](#regras-de-negócio)
- [Desenvolvimento](#desenvolvimento)
- [Testes de API (E2E)](#testes-de-api-e2e)

## Destaques

|                 |                                                                                                   |
| --------------- | ------------------------------------------------------------------------------------------------- |
| **Clientes**    | Cadastro com endereço completo e bloqueio de documento ou e-mail duplicado.                      |
| **Produtos**    | Identificação por SKU, dimensões, peso e valor unitário.                                          |
| **Motoristas**  | CPF e CNH únicos, validade da CNH e status operacional (ativo, férias, afastado, inativo).       |
| **Veículos**    | Placa única, capacidade de carga e disponibilidade (disponível, em uso, manutenção, inativo).    |
| **Pedidos**     | Itens com produtos, valor total calculado pelos itens e ciclo de vida até a conclusão.            |
| **Entregas**    | Um pedido por entrega, com motorista, veículo, endereço, saída e conclusão registradas.           |
| **Paginação**   | Todas as listagens são paginadas e as de pedidos e entregas aceitam filtros por status.           |
| **Documentação**| Contrato OpenAPI com Swagger UI gerado a partir do código.                                        |

## Jornadas de uso

### 1. Da venda à entrega

```mermaid
flowchart LR
    A([Cadastrar cliente<br/>e produtos]) --> B[Registrar pedido<br/>com itens]
    C([Cadastrar motorista<br/>e veículo]) --> D
    B --> D[Criar entrega<br/>para o pedido]
    D --> E[Iniciar entrega<br/>veículo em uso]
    E --> F[Concluir entrega<br/>veículo liberado]
```

### 2. Ciclo de vida do pedido

```mermaid
stateDiagram-v2
    direction LR
    [*] --> PENDENTE: cadastrar
    PENDENTE --> APROVADO
    APROVADO --> EM_SEPARACAO
    EM_SEPARACAO --> ENVIADO
    ENVIADO --> CONCLUIDO
    PENDENTE --> CANCELADO: cancelar
    APROVADO --> CANCELADO: cancelar
    CONCLUIDO --> [*]
```

Somente pedidos `PENDENTE` podem ser editados. Pela API, a única transição de status disponível
hoje é o cancelamento; os demais status existem no modelo e nos dados de exemplo.

### 3. Ciclo de vida da entrega

```mermaid
stateDiagram-v2
    direction LR
    [*] --> AGUARDANDO: cadastrar
    AGUARDANDO --> EM_TRANSITO: iniciar (veículo EM_USO)
    EM_TRANSITO --> ENTREGUE: concluir (veículo DISPONIVEL)
    AGUARDANDO --> CANCELADA: cancelar
    EM_TRANSITO --> CANCELADA: cancelar (veículo DISPONIVEL)
    ENTREGUE --> [*]
```

Somente entregas `AGUARDANDO` podem ser editadas.

## Arquitetura

```mermaid
flowchart LR
    C["Cliente HTTP"] --> R["Adaptadores de entrada<br/>controllers REST"]
    R --> S["Serviços de domínio"]
    S --> U["Casos de uso<br/>portas de entrada"]
    U --> P["Portas de saída"]
    P --> M["Adaptadores de persistência"]
    M --> DB[("MongoDB")]
```

- **Domínio isolado:** regras de negócio ficam nos modelos e casos de uso, sem depender do banco
  ou do protocolo HTTP.
- **Um módulo por entidade:** cada recurso tem suas portas, casos de uso, documento Mongo e
  controller próprios.

## Endpoints REST

Base local: `http://localhost:8080`. Documentação interativa em
`http://localhost:8080/swagger-ui.html`.

As listagens paginadas aceitam `tamanhoPagina` e `paginaAtual` (a primeira página é `0`) e
retornam `conteudo`, `paginaAtual`, `tamanhoPagina`, `totalPaginas` e `totalElementos`.

### Clientes `/v1/clientes`

| Método   | Rota                               | Descrição                         |
| -------- | ---------------------------------- | --------------------------------- |
| `GET`    | `/v1/clientes`                     | Lista clientes paginados          |
| `POST`   | `/v1/clientes`                     | Cadastra um cliente               |
| `GET`    | `/v1/clientes/{id}`                | Busca um cliente pelo ID          |
| `GET`    | `/v1/clientes/email?email=`        | Busca um cliente pelo e-mail      |
| `GET`    | `/v1/clientes/documento?documento=`| Busca um cliente pelo documento   |
| `PATCH`  | `/v1/clientes/{id}`                | Atualiza dados do cliente         |
| `DELETE` | `/v1/clientes/{id}`                | Exclui um cliente                 |

### Produtos `/v1/produtos`

| Método   | Rota                     | Descrição                    |
| -------- | ------------------------ | ---------------------------- |
| `GET`    | `/v1/produtos`           | Lista produtos paginados     |
| `POST`   | `/v1/produtos`           | Cadastra um produto          |
| `GET`    | `/v1/produtos/{id}`      | Busca um produto pelo ID     |
| `GET`    | `/v1/produtos/sku/{sku}` | Busca um produto pelo SKU    |
| `PATCH`  | `/v1/produtos/{id}`      | Atualiza dados do produto    |
| `DELETE` | `/v1/produtos/{id}`      | Exclui um produto            |

### Motoristas `/v1/motoristas`

| Método   | Rota                        | Descrição                       |
| -------- | --------------------------- | ------------------------------- |
| `GET`    | `/v1/motoristas`            | Lista motoristas paginados      |
| `POST`   | `/v1/motoristas`            | Cadastra um motorista           |
| `GET`    | `/v1/motoristas/{id}`       | Busca um motorista pelo ID      |
| `GET`    | `/v1/motoristas/cnh?cnh=`   | Busca um motorista pela CNH     |
| `GET`    | `/v1/motoristas/cpf?cpf=`   | Busca um motorista pelo CPF     |
| `PATCH`  | `/v1/motoristas/{id}`       | Atualiza dados do motorista     |
| `DELETE` | `/v1/motoristas/{id}`       | Exclui um motorista             |

### Veículos `/v1/veiculos`

| Método   | Rota                         | Descrição                                                                     |
| -------- | ---------------------------- | ----------------------------------------------------------------------------- |
| `GET`    | `/v1/veiculos`               | Lista veículos paginados, com filtros opcionais `modelo`, `marca`, `capacidadeCarga` e `status` |
| `POST`   | `/v1/veiculos`               | Cadastra um veículo                                                           |
| `GET`    | `/v1/veiculos/{id}`          | Busca um veículo pelo ID                                                      |
| `GET`    | `/v1/veiculos/placa/{placa}` | Busca um veículo pela placa                                                   |
| `PATCH`  | `/v1/veiculos/{id}`          | Atualiza dados do veículo                                                     |
| `DELETE` | `/v1/veiculos/{id}`          | Exclui um veículo                                                             |

### Pedidos `/v1/pedidos`

| Método  | Rota                              | Descrição                                     |
| ------- | --------------------------------- | --------------------------------------------- |
| `POST`  | `/v1/pedidos`                     | Cadastra um pedido com seus itens             |
| `GET`   | `/v1/pedidos`                     | Lista pedidos paginados, mais recentes antes  |
| `GET`   | `/v1/pedidos/{id}`                | Busca um pedido pelo ID                       |
| `GET`   | `/v1/pedidos/cliente/{clienteId}` | Lista os pedidos de um cliente                |
| `GET`   | `/v1/pedidos/status/{status}`     | Lista pedidos por status                      |
| `PATCH` | `/v1/pedidos/{id}`                | Edita observação e itens do pedido            |
| `PATCH` | `/v1/pedidos/{id}/cancelar`       | Cancela o pedido                              |

### Entregas `/v1/entregas`

| Método  | Rota                                   | Descrição                                          |
| ------- | -------------------------------------- | -------------------------------------------------- |
| `POST`  | `/v1/entregas`                         | Cadastra uma entrega para um pedido                |
| `GET`   | `/v1/entregas`                         | Lista entregas paginadas, mais recentes antes      |
| `GET`   | `/v1/entregas/{id}`                    | Busca uma entrega pelo ID                          |
| `GET`   | `/v1/entregas/pedido/{pedidoId}`       | Busca a entrega de um pedido                       |
| `GET`   | `/v1/entregas/motorista/{motoristaId}` | Lista as entregas de um motorista                  |
| `GET`   | `/v1/entregas/status/{status}`         | Lista entregas por status                          |
| `PATCH` | `/v1/entregas/{id}`                    | Edita motorista, veículo, endereço ou observação   |
| `PATCH` | `/v1/entregas/{id}/iniciar`            | Registra a saída e coloca o veículo em uso         |
| `PATCH` | `/v1/entregas/{id}/concluir`           | Registra a entrega e libera o veículo              |
| `PATCH` | `/v1/entregas/{id}/cancelar`           | Cancela a entrega                                  |

### Respostas de erro

| Código | Quando ocorre                                               |
| ------ | ----------------------------------------------------------- |
| `400`  | Dados obrigatórios ausentes ou parâmetros inválidos         |
| `404`  | Recurso não encontrado                                      |
| `422`  | Regra de negócio violada (duplicidade, status incompatível) |

## Regras de negócio

- Documento e e-mail de cliente, SKU de produto, CPF e CNH de motorista e placa de veículo são únicos.
- O valor total do pedido é calculado pelos itens; pedidos só podem ser editados enquanto `PENDENTE`
  e cancelados enquanto `PENDENTE` ou `APROVADO`.
- Cada pedido possui no máximo uma entrega, e pedidos cancelados não podem ser entregues.
- Somente motoristas `ATIVO` podem realizar entregas.
- Veículos em `MANUTENCAO` ou `INATIVO` não podem ser associados; para iniciar a entrega o veículo
  precisa estar `DISPONIVEL`.
- Sem endereço informado, a entrega usa o endereço do cliente do pedido.
- Datas de criação e atualização são preenchidas automaticamente.

## Desenvolvimento

Requer Java 25 e Docker.

```bash
docker compose -f database/docker-compose.yml up -d   # MongoDB na porta 27018 com dados de exemplo
./mvnw spring-boot:run                                 # API em http://localhost:8080
```

| Tarefa                                  | Comando               |
| --------------------------------------- | --------------------- |
| Testes unitários                        | `./mvnw test`         |
| Testes, integração e cobertura (JaCoCo) | `./mvnw verify`       |
| Gerar o pacote                          | `./mvnw package`      |

## Testes de API (E2E)

A pasta [`e2e`](e2e/README.md) contém a suíte de testes ponta a ponta com REST Assured e Cucumber,
com cenários em português para todos os recursos. Com a API rodando:

```bash
cd e2e
mvn test
```

O workflow `.github/workflows/testes-api.yml` executa a suíte a cada pull request e publica o relatório.
