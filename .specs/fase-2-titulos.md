# Feature: Criação e consulta de Títulos a Receber

> Fase 2 do PRD.md — depende da Fase 1 (Clientes).

## Objetivo

Registrar títulos a receber (com uma ou mais parcelas) vinculados a um cliente e consultá-los.

## Contexto

O título representa o direito de crédito contra um cliente. Ele estrutura o valor e o cronograma de vencimentos (parcelas) sobre os quais, na Fase 3, os recebimentos serão registrados.

## Domínio

- `Receivable` (agregado): `id` (UUID), `clienteId` (UUID — referência por identificador, **sem associação JPA entre domínios**), `numeroDocumento`, `valorTotal`, `dataEmissao`, `situacao`.
- `Installment` (entidade dentro do agregado): `id` (UUID), `numero` (1..n), `valor`, `dataVencimento`, `valorRecebido` (default 0), `situacao`.
- `situacao` do título nesta fase: nasce `EM_ABERTO`. Transições de recebimento pertencem à Fase 3.

## Endpoints

```http
POST /api/titulos
GET  /api/titulos/{id}
GET  /api/titulos?clienteId=&situacao=&vencimentoInicio=&vencimentoFim=
POST /api/titulos/{id}/cancelamento
```

## Request

`POST /api/titulos`

```json
{
  "clienteId": "0c8f...uuid",
  "numeroDocumento": "FAT-2026-001",
  "dataEmissao": "2026-08-13",
  "parcelas": [
    { "numero": 1, "valor": 100.00, "dataVencimento": "2026-09-13" },
    { "numero": 2, "valor": 150.00, "dataVencimento": "2026-10-13" }
  ]
}
```

`valorTotal` é derivado da soma das parcelas.

## Regras de negócio

- `clienteId` obrigatório e deve referenciar cliente existente e `ativo`.
- Deve haver ≥ 1 parcela; parcela única representa pagamento à vista.
- Cada parcela: `valor` > 0 e `dataVencimento` obrigatória; `numero` sequencial iniciando em 1, sem duplicidade.
- `valorTotal` = soma dos valores das parcelas (`BigDecimal`, escala 2, `HALF_UP`).
- Título é criado com `situacao = EM_ABERTO` e cada parcela `EM_ABERTO` com `valorRecebido = 0`.
- **Cancelamento** (`POST /api/titulos/{id}/cancelamento`): permitido apenas se não houver nenhum recebimento em nenhuma parcela → `situacao = CANCELADO`.

## Response de sucesso

Status:

```text
201 Created
```

Body:

```json
{
  "id": "1a2b...uuid",
  "clienteId": "0c8f...uuid",
  "numeroDocumento": "FAT-2026-001",
  "valorTotal": 250.00,
  "dataEmissao": "2026-08-13",
  "situacao": "EM_ABERTO",
  "parcelas": [
    { "id": "p1", "numero": 1, "valor": 100.00, "dataVencimento": "2026-09-13", "valorRecebido": 0.00, "situacao": "EM_ABERTO" },
    { "id": "p2", "numero": 2, "valor": 150.00, "dataVencimento": "2026-10-13", "valorRecebido": 0.00, "situacao": "EM_ABERTO" }
  ]
}
```

`GET /api/titulos/{id}` → `200 OK` com o mesmo corpo. `GET /api/titulos` (com filtros) → `200 OK` lista. Cancelamento bem-sucedido → `200 OK` com `situacao = CANCELADO`.

## Erros

### Cliente inexistente ou inativo

Status:

```text
400 Bad Request
```

### Soma das parcelas inconsistente / parcela inválida

Condição:

```text
lista de parcelas vazia, valor <= 0, numero duplicado ou fora de sequência
```

Status:

```text
400 Bad Request
```

### Título não encontrado

Status:

```text
404 Not Found
```

### Cancelamento não permitido

Condição:

```text
título com ao menos um recebimento, ou já RECEBIDO/CANCELADO
```

Status:

```text
409 Conflict
```

## Persistência

- `receivable` (id UUID PK, cliente_id UUID, numero_documento varchar, valor_total numeric(15,2), data_emissao date, situacao varchar)
- `installment` (id UUID PK, receivable_id UUID FK, numero int, valor numeric(15,2), data_vencimento date, valor_recebido numeric(15,2), situacao varchar)

## Critérios de aceite

- [ ] Criar título com 1 parcela (à vista) retorna `201` e `situacao = EM_ABERTO`.
- [ ] Criar título parcelado retorna `201` com `valorTotal` = soma das parcelas.
- [ ] `clienteId` inexistente/inativo retorna `400`.
- [ ] Lista de parcelas vazia retorna `400`.
- [ ] Parcela com `valor <= 0` retorna `400`.
- [ ] `GET /api/titulos/{id}` inexistente retorna `404`.
- [ ] Filtro por `clienteId`, `situacao` e faixa de vencimento retorna resultados corretos.
- [ ] Cancelar título sem recebimentos retorna `200` e `CANCELADO`.

## Fora de escopo

- Registro de recebimentos e transições `PARCIALMENTE_RECEBIDO`/`RECEBIDO`/`VENCIDO` (Fase 3).
- Consultas de posição/inadimplência (Fase 4).
- Edição de título após criação.
