# language: pt
@motoristas
Funcionalidade: Gestão de motoristas
  Como operador da logística
  Quero manter o cadastro de motoristas
  Para designá-los às entregas

  Contexto:
    Dado que a API está disponível

  @smoke @positivo
  Cenário: Cadastrar um motorista
    Quando eu cadastrar um motorista válido
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E a resposta deve seguir o contrato "motorista"
    E o campo "status" deve ser "ATIVO"

  @positivo
  Cenário: Buscar um motorista pelo CPF
    Dado que existe um motorista cadastrado com status "ATIVO"
    Quando eu buscar o motorista pelo CPF
    Então o status da resposta deve ser 200
    E a resposta deve ser do motorista cadastrado

  @positivo
  Cenário: Buscar um motorista pela CNH
    Dado que existe um motorista cadastrado com status "ATIVO"
    Quando eu buscar o motorista pela CNH
    Então o status da resposta deve ser 200
    E a resposta deve ser do motorista cadastrado

  @positivo
  Cenário: Colocar um motorista de férias
    Dado que existe um motorista cadastrado com status "ATIVO"
    Quando eu alterar o status do motorista para "FERIAS"
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "FERIAS"

  @negativo
  Cenário: Não permitir dois motoristas com o mesmo CPF
    Dado que existe um motorista cadastrado com status "ATIVO"
    Quando eu cadastrar outro motorista com o mesmo CPF
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "O motorista com esse cpf já existe na base de dados!"

  @negativo
  Cenário: Não permitir motorista com CNH vencida
    Quando eu cadastrar um motorista com a CNH vencida em "2020-01-01"
    Então o status da resposta deve ser 422
    E a mensagem de erro deve ser "Não é possível cadastrar um motorista com a CNH vencida ou sem validade!"
