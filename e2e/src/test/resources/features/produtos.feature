# language: pt
@produtos
Funcionalidade: Gestão de produtos
  Como operador da logística
  Quero manter o catálogo de produtos
  Para que os pedidos usem preço e dimensões corretos

  Contexto:
    Dado que a API está disponível

  @smoke @positivo
  Cenário: Cadastrar um produto
    Quando eu cadastrar um produto válido
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E a resposta deve seguir o contrato "produto"

  @positivo
  Cenário: Buscar um produto pelo SKU
    Dado que existe um produto cadastrado
    Quando eu buscar o produto pelo SKU
    Então o status da resposta deve ser 200
    E a resposta deve ser do produto cadastrado

  @positivo
  Cenário: Atualizar o nome de um produto informando o SKU atual
    Dado que existe um produto cadastrado
    Quando eu atualizar o nome do produto para "Produto E2E Atualizado" mantendo o SKU
    Então o status da resposta deve ser 200
    E o campo "nome" deve ser "Produto E2E Atualizado"
    E o SKU do produto não deve ter mudado

  @positivo
  Cenário: Atualizar parcialmente um produto sem enviar o SKU
    Dado que existe um produto cadastrado
    Quando eu atualizar o nome do produto para "Produto E2E Atualizado"
    Então o status da resposta deve ser 200
    E o campo "nome" deve ser "Produto E2E Atualizado"
    E o SKU do produto não deve ter mudado

  @positivo
  Cenário: Manter as dimensões ao atualizar parcialmente um produto
    Dado que existe um produto cadastrado
    Quando eu atualizar o nome do produto para "Produto E2E Atualizado"
    Então o status da resposta deve ser 200
    E as dimensões do produto não devem ter mudado

  @positivo
  Cenário: Atualizar somente a largura de um produto
    Dado que existe um produto cadastrado
    Quando eu atualizar a largura do produto para "42.5"
    Então o status da resposta deve ser 200
    E a largura do produto deve ser "42.5"
    E o SKU do produto não deve ter mudado

  @positivo
  Cenário: Excluir um produto
    Dado que existe um produto cadastrado
    Quando eu excluir o produto
    Então o status da resposta deve ser 204
    Quando eu buscar o produto pelo id
    Então o status da resposta deve ser 404

  @negativo
  Cenário: Não permitir dois produtos com o mesmo SKU
    Dado que existe um produto cadastrado
    Quando eu cadastrar outro produto com o mesmo SKU
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O produto com esse sku já existe na base de dados!"

  @negativo
  Esquema do Cenário: Rejeitar produto com <campo> igual a <valor>
    Quando eu cadastrar um produto com "<campo>" igual a "<valor>"
    Então o status da resposta deve ser 400
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo | valor | detalhe                                  |
      | peso  | 0     | peso: Peso deve ser maior que zero       |
      | valor | -10   | valor: Valor deve ser maior que zero     |
