# Feature: Cadastro e consulta de Clientes (PF/PJ)

> Fase 1 do PRD.md — base para as demais fases.

## Objetivo

Cadastrar e consultar clientes Pessoa Física (PF) e Pessoa Jurídica (PJ), com validação de documento (CPF/CNPJ).

## Contexto

Todo título a receber pertence a um cliente. Sem o cadastro de cliente validado e único por documento, as fases seguintes (títulos, recebimentos) não têm âncora de domínio. É o alicerce do módulo de contas a receber.

## Domínio

- `Customer` (agregado): `id` (UUID), `tipoPessoa` (`PF`|`PJ`), `documento`, `nome`, `email` (opcional), `ativo`.
- Documento: CPF (11 dígitos) para PF; CNPJ (14 dígitos) para PJ.
- Validação de dígitos verificadores no domínio, conforme `tipoPessoa`.

## Endpoints

```http
POST /api/clientes
GET  /api/clientes/{id}
GET  /api/clientes?documento=&tipoPessoa=
```

## Request

`POST /api/clientes`

```json
{
  "tipoPessoa": "PF",
  "documento": "39053344705",
  "nome": "Maria Silva",
  "email": "maria@exemplo.com"
}
```

Para PJ, `tipoPessoa: "PJ"`, `documento` com 14 dígitos e `nome` representando a razão social.

## Regras de negócio

- `tipoPessoa` obrigatório e ∈ {`PF`, `PJ`}.
- `documento` obrigatório; apenas dígitos; comprimento e dígitos verificadores válidos conforme `tipoPessoa`.
- `documento` é único no sistema (independente do tipo).
- `nome`/razão social obrigatório, não vazio.
- `email`, quando informado, deve ter formato válido.
- Cliente é criado com `ativo = true`.

## Response de sucesso

Status:

```text
201 Created
```

Body:

```json
{
  "id": "0c8f...uuid",
  "tipoPessoa": "PF",
  "documento": "39053344705",
  "nome": "Maria Silva",
  "email": "maria@exemplo.com",
  "ativo": true
}
```

`GET /api/clientes/{id}` retorna `200 OK` com o mesmo corpo. `GET /api/clientes` retorna `200 OK` com lista (array).

## Erros

### Validação de documento

Condição:

```text
documento inválido para o tipoPessoa (comprimento ou dígito verificador)
```

Status:

```text
400 Bad Request
```

### Documento duplicado

Condição:

```text
já existe cliente com o mesmo documento
```

Status:

```text
409 Conflict
```

### Cliente não encontrado

Condição:

```text
GET /api/clientes/{id} com id inexistente
```

Status:

```text
404 Not Found
```

## Persistência

Nova tabela `customer`:

- `id` (UUID, PK)
- `tipo_pessoa` (varchar)
- `documento` (varchar, **unique**)
- `nome` (varchar)
- `email` (varchar, nullable)
- `ativo` (boolean)

## Critérios de aceite

- [ ] Criar cliente PF válido retorna `201` e persiste com `ativo = true`.
- [ ] Criar cliente PJ válido retorna `201`.
- [ ] CPF/CNPJ com dígito verificador inválido retorna `400`.
- [ ] Documento com tamanho incompatível com `tipoPessoa` retorna `400`.
- [ ] Documento duplicado retorna `409`.
- [ ] `GET /api/clientes/{id}` inexistente retorna `404`.
- [ ] Filtro por `documento` e `tipoPessoa` retorna resultados corretos.

## Fora de escopo

- Atualização e exclusão de cliente.
- Autenticação/autorização.
- Endereço e demais dados cadastrais além dos listados.
