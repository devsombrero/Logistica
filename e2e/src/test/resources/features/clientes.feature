# language: pt
@clientes
Funcionalidade: Gestão de clientes
  Como operador da logística
  Quero manter o cadastro de clientes
  Para registrar pedidos e entregas para eles

  Contexto:
    Dado que a API está disponível

  @smoke @positivo
  Cenário: Cadastrar um cliente
    Quando eu cadastrar um cliente válido
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E a resposta deve seguir o contrato "cliente"

  @positivo
  Cenário: Buscar um cliente pelo id
    Dado que existe um cliente cadastrado
    Quando eu buscar o cliente pelo id
    Então o status da resposta deve ser 200
    E a resposta deve ser do cliente cadastrado

  @positivo
  Cenário: Buscar um cliente pelo e-mail
    Dado que existe um cliente cadastrado
    Quando eu buscar o cliente pelo e-mail
    Então o status da resposta deve ser 200
    E a resposta deve ser do cliente cadastrado

  @positivo
  Cenário: Buscar um cliente pelo documento
    Dado que existe um cliente cadastrado
    Quando eu buscar o cliente pelo documento
    Então o status da resposta deve ser 200
    E a resposta deve ser do cliente cadastrado

  @positivo
  Cenário: Atualizar parcialmente um cliente
    Dado que existe um cliente cadastrado
    Quando eu atualizar o telefone do cliente para "81911112222"
    Então o status da resposta deve ser 200
    E o campo "telefone" deve ser "81911112222"
    E o e-mail do cliente não deve ter mudado

  @positivo
  Cenário: Excluir um cliente
    Dado que existe um cliente cadastrado
    Quando eu excluir o cliente
    Então o status da resposta deve ser 204
    Quando eu buscar o cliente pelo id
    Então o status da resposta deve ser 404

  @positivo
  Cenário: Listar clientes com paginação
    Quando eu listar os clientes com 5 itens por página
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E a página deve ter no máximo 5 itens

  @negativo
  Cenário: Não permitir dois clientes com o mesmo e-mail
    Dado que existe um cliente cadastrado
    Quando eu cadastrar outro cliente com o mesmo e-mail
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Cliente já existe com esse e-mail/documento"

  @negativo
  Cenário: Buscar um cliente que não existe
    Quando eu buscar o cliente de id "000000000000000000000000"
    Então o status da resposta deve ser 404
    E a resposta deve seguir o contrato "erro"

  @negativo
  Esquema do Cenário: Rejeitar cliente sem <campo>
    Quando eu cadastrar um cliente sem o campo "<campo>"
    Então o status da resposta deve ser 400
    E a mensagem de erro deve ser "Erro de validação dos campos da requisição"
    E os detalhes do erro devem conter "<detalhe>"

    Exemplos:
      | campo     | detalhe                              |
      | nome      | nome: Nome é obrigatório             |
      | documento | documento: Documento é obrigatório   |
      | email     | email: E-mail é obrigatório          |
      | endereco  | endereco: Endereço é obrigatório     |
      | estado    | estado: Estado é obrigatório         |
