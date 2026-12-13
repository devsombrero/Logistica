<h1 align="center">Logística API - Testes E2E</h1>

<p align="center">
  <strong>Testes de API ponta a ponta da Logística API, escritos em português com REST Assured e Cucumber.</strong>
</p>

---

Este projeto valida a Logística API de fora para dentro: sobe a aplicação real com o MongoDB, envia
requisições HTTP e confere status, corpo, regras de negócio e contrato (JSON Schema) de cada recurso.
Os cenários são escritos em Gherkin, servindo ao mesmo tempo como especificação, documentação viva e
teste automatizado.

## Sumário

- [Cobertura](#cobertura)
- [Estrutura](#estrutura)
- [Como rodar](#como-rodar)
- [Tags](#tags)
- [Relatórios](#relatórios)
- [Integração contínua](#integração-contínua)

## Cobertura

| Funcionalidade | Arquivo | O que é validado |
|---|---|---|
| Clientes | `clientes.feature` | Cadastro, buscas por id, e-mail e documento, atualização parcial, exclusão, paginação, duplicidade e campos obrigatórios |
| Produtos | `produtos.feature` | Cadastro, busca por SKU, atualização parcial, exclusão, SKU duplicado e valores inválidos |
| Motoristas | `motoristas.feature` | Cadastro, buscas por CPF e CNH, mudança de status, CPF duplicado e CNH vencida |
| Veículos | `veiculos.feature` | Cadastro, busca por placa, manutenção, filtro por status e placa duplicada |
| Pedidos | `pedidos.feature` | Cálculo do valor total, listagem por cliente, cancelamento e pedidos inválidos |
| Entregas | `entregas.feature` | Fluxo completo `AGUARDANDO` > `EM_TRANSITO` > `ENTREGUE`, cancelamento, status do veículo e motorista e veículo indisponíveis |

Cada cenário cria os próprios dados com valores únicos, então a suíte pode rodar várias vezes sobre a
mesma base sem conflito.

## Estrutura

```text
e2e/src/test/
├── java/api/
│   ├── RunnerTest.java        # suíte do JUnit Platform com o motor do Cucumber
│   ├── config/Config.java     # lê api.url de -D, variável de ambiente ou config.properties
│   ├── context/ContextoApi.java  # estado compartilhado do cenário (resposta e ids criados)
│   ├── hooks/Hooks.java       # log de falhas e anexo da resposta no relatório
│   ├── model/                 # records enviados para a API
│   ├── steps/                 # passos por recurso
│   └── support/               # Specs base e factories de dados
└── resources/
    ├── config.properties
    ├── junit-platform.properties
    ├── features/              # cenários em Gherkin
    └── schemas/               # contratos JSON Schema
```

## Como rodar

Com a API rodando (veja o README da raiz), dentro da pasta `e2e`:

```bash
mvn test                                        # todos os cenários
mvn test -Dapi.url=http://outro-ambiente:8080   # outro ambiente
```

A URL também pode vir da variável de ambiente `API_URL`.

## Tags

| Tag | Significado |
|---|---|
| `@smoke` | O essencial de cada recurso |
| `@positivo` / `@negativo` | Caminho feliz e caminhos de erro |
| `@clientes`, `@produtos`, `@motoristas`, `@veiculos`, `@pedidos`, `@entregas` | Recurso testado |
| `@wip` | Em construção, não roda por padrão |

```bash
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@entregas and @negativo"
```

## Relatórios

Depois da execução, em `e2e/target`:

| Arquivo | Uso |
|---|---|
| `cucumber-report.html` | Relatório navegável por funcionalidade, cenário e passo |
| `cucumber.json` | Entrada para outras ferramentas de relatório |
| `cucumber.xml` | Formato JUnit, lido por pipelines |

Quando um cenário falha, a última resposta da API é anexada ao relatório.

## Integração contínua

O workflow `.github/workflows/testes-api.yml` roda a cada push na `main`, em todo pull request e
manualmente. Ele sobe o MongoDB com `database/docker-compose.yml`, empacota e inicia a API, executa
esta suíte e publica os relatórios como artefato `relatorio-cucumber`.
