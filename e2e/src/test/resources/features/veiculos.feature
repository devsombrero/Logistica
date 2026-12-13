# language: pt
@veiculos
Funcionalidade: Gestão de veículos
  Como operador da logística
  Quero manter a frota cadastrada
  Para saber quais veículos podem sair para entrega

  Contexto:
    Dado que a API está disponível

  @smoke @positivo
  Cenário: Cadastrar um veículo
    Quando eu cadastrar um veículo válido
    Então o status da resposta deve ser 201
    E a resposta deve conter um id
    E a resposta deve seguir o contrato "veiculo"

  @positivo
  Cenário: Buscar um veículo pela placa
    Dado que existe um veículo cadastrado com status "DISPONIVEL"
    Quando eu buscar o veículo pela placa
    Então o status da resposta deve ser 200
    E a resposta deve ser do veículo cadastrado

  @positivo
  Cenário: Enviar um veículo para manutenção
    Dado que existe um veículo cadastrado com status "DISPONIVEL"
    Quando eu alterar o status do veículo para "MANUTENCAO"
    Então o status da resposta deve ser 200
    E o campo "status" deve ser "MANUTENCAO"
    E a placa do veículo não deve ter mudado

  @positivo
  Cenário: Filtrar veículos por status
    Dado que existe um veículo cadastrado com status "MANUTENCAO"
    Quando eu listar os veículos com status "MANUTENCAO"
    Então o status da resposta deve ser 200
    E a resposta deve seguir o contrato "pagina"
    E todos os itens da página devem ter "status" igual a "MANUTENCAO"

  @negativo
  Cenário: Não permitir dois veículos com a mesma placa
    Dado que existe um veículo cadastrado com status "DISPONIVEL"
    Quando eu cadastrar outro veículo com a mesma placa
    Então o status da resposta deve ser 422
