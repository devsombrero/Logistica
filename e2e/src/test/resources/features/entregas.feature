# language: pt
@entregas
Funcionalidade: Ciclo de vida da entrega
  Como operador da logística
  Quero acompanhar cada entrega desde a saída até a conclusão
  Para manter pedido, motorista e veículo coerentes entre si

  Contexto:
    Dado que a API está disponível
    E que existe um cliente cadastrado
    E que existe um produto cadastrado com valor "80.00"
    E que existe um pedido pendente
    E que existe um motorista cadastrado com status "ATIVO"
    E que existe um veículo cadastrado com status "DISPONIVEL"

  @smoke @positivo
  Cenário: Entrega percorre o fluxo completo
    Quando eu cadastrar a entrega do pedido
    Então o status da resposta deve ser 201
    E a resposta deve seguir o contrato "entrega"
    E o status da entrega deve ser "AGUARDANDO"
    E o endereço da entrega deve ser o do cliente
    E a entrega ainda não deve ter data de saída
    Quando eu iniciar a entrega
    Então o status da resposta deve ser 200
    E o status da entrega deve ser "EM_TRANSITO"
    E a data de saída deve estar preenchida
    E o veículo deve estar com status "EM_USO"
    Quando eu concluir a entrega
    Então o status da resposta deve ser 200
    E o status da entrega deve ser "ENTREGUE"
    E a data de entrega deve estar preenchida
    E o veículo deve estar com status "DISPONIVEL"

  @positivo
  Cenário: Buscar a entrega pelo pedido
    Dado que existe uma entrega aguardando saída
    Quando eu buscar a entrega do pedido
    Então o status da resposta deve ser 200
    E a resposta deve ser da entrega cadastrada

  @positivo
  Cenário: Listar as entregas do motorista
    Dado que existe uma entrega aguardando saída
    Quando eu listar as entregas do motorista
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E a página deve conter o entrega criado

  @positivo
  Cenário: Cancelar uma entrega em trânsito libera o veículo
    Dado que existe uma entrega aguardando saída
    E que a entrega já saiu para entrega
    Quando eu cancelar a entrega
    Então o status da resposta deve ser 200
    E o status da entrega deve ser "CANCELADA"
    E o veículo deve estar com status "DISPONIVEL"

  @negativo
  Cenário: Um pedido aceita apenas uma entrega
    Dado que existe uma entrega aguardando saída
    Quando eu cadastrar a entrega do pedido
    Então o status da resposta deve ser 422

  @negativo
  Cenário: Pedido cancelado não pode ser entregue
    Dado que o pedido foi cancelado
    Quando eu cadastrar a entrega do pedido
    Então o status da resposta deve ser 422

  @negativo
  Cenário: Não concluir uma entrega que ainda não saiu
    Dado que existe uma entrega aguardando saída
    Quando eu concluir a entrega
    Então o status da resposta deve ser 422

  @negativo
  Cenário: Não iniciar uma entrega com o veículo em manutenção
    Dado que existe uma entrega aguardando saída
    E que o veículo foi enviado para manutenção
    Quando eu iniciar a entrega
    Então o status da resposta deve ser 422
    E o veículo deve estar com status "MANUTENCAO"

  @negativo
  Esquema do Cenário: Motorista com status <status> não pode ser designado
    Dado que existe um motorista cadastrado com status "<status>"
    Quando eu cadastrar a entrega do pedido
    Então o status da resposta deve ser 422

    Exemplos:
      | status   |
      | INATIVO  |
      | FERIAS   |
      | AFASTADO |

  @negativo
  Esquema do Cenário: Veículo com status <status> não pode ser designado
    Dado que existe um veículo cadastrado com status "<status>"
    Quando eu cadastrar a entrega do pedido
    Então o status da resposta deve ser 422

    Exemplos:
      | status     |
      | MANUTENCAO |
      | INATIVO    |
