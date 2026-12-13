# language: pt
@pedidos
Funcionalidade: Gestão de pedidos
  Como vendedor
  Quero registrar pedidos dos clientes
  Para que eles sigam para separação e entrega

  Contexto:
    Dado que a API está disponível
    E que existe um cliente cadastrado
    E que existe um produto cadastrado com valor "150.00"

  @smoke @positivo
  Cenário: Cadastrar um pedido calcula o valor total
    Quando eu cadastrar um pedido com 3 unidades do produto
    Então o status da resposta deve ser 201
    E a resposta deve seguir o contrato "pedido"
    E o status do pedido deve ser "PENDENTE"
    E o valor total do pedido deve ser "450.00"

  @positivo
  Cenário: Listar os pedidos de um cliente
    Dado que existe um pedido pendente
    Quando eu listar os pedidos do cliente
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E a página deve conter o pedido criado

  @positivo
  Cenário: Cancelar um pedido pendente
    Dado que existe um pedido pendente
    Quando eu cancelar o pedido
    Então o status da resposta deve ser 200
    E o status do pedido deve ser "CANCELADO"

  @negativo
  Cenário: Não cancelar um pedido já cancelado
    Dado que existe um pedido pendente
    E que o pedido foi cancelado
    Quando eu cancelar o pedido
    Então o status da resposta deve ser 422

  @negativo
  Cenário: Não registrar pedido para cliente inexistente
    Quando eu cadastrar um pedido para o cliente "000000000000000000000000"
    Então o status da resposta deve ser 404
    E a resposta deve seguir o contrato "erro"

  @negativo
  Cenário: Não registrar pedido sem itens
    Quando eu cadastrar um pedido sem itens
    Então o status da resposta deve ser 400
