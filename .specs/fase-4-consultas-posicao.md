# Feature: Consultas e Posição de Contas a Receber

> Fase 4 do PRD.md — depende das Fases 1–3.

## Objetivo

Fornecer a posição de contas a receber (em aberto, vencido e a vencer) por cliente e/ou período, além de filtros de consulta consolidados.

## Contexto

Gestores precisam enxergar a situação financeira e a inadimplência sem inspecionar título a título. Esta fase agrega os dados já registrados nas fases anteriores em uma visão de posição.

## Domínio

- Cálculo derivado sobre parcelas em aberto:
  - **a vencer**: saldo > 0 e `dataVencimento` ≥ `dataBase`.
  - **vencido**: saldo > 0 e `dataVencimento` < `dataBase`.
  - **em aberto (total)**: soma de todos os saldos > 0 (a vencer + vencido).
- Saldo da parcela = `valor - valorRecebido`.

## Endpoint

```http
GET /api/contas-a-receber/posicao?clienteId=&dataBase=
```

- `clienteId` (opcional): restringe a um cliente; ausente = todos.
- `dataBase` (opcional): data de referência para classificar vencido/a vencer; ausente = data atual.

## Request

Sem corpo (query params).

Exemplo:

```http
GET /api/contas-a-receber/posicao?clienteId=0c8f...uuid&dataBase=2026-09-30
```

## Regras de negócio

- Considera apenas parcelas com saldo > 0 (ignora `RECEBIDO` totalmente quitadas e títulos `CANCELADO`).
- Classificação vencido/a vencer usa `dataBase` (default: data atual).
- Valores em `BigDecimal`, escala 2, `HALF_UP`.
- `totalEmAberto` = `totalVencido` + `totalAVencer`.

## Response de sucesso

Status:

```text
200 OK
```

Body:

```json
{
  "dataBase": "2026-09-30",
  "clienteId": "0c8f...uuid",
  "totalEmAberto": 190.00,
  "totalVencido": 40.00,
  "totalAVencer": 150.00,
  "quantidadeTitulosEmAberto": 1,
  "quantidadeParcelasVencidas": 1
}
```

Quando `clienteId` ausente, `clienteId` no corpo vem `null` e os totais são consolidados de todos os clientes.

## Erros

### Cliente inexistente

Condição:

```text
clienteId informado não existe
```

Status:

```text
404 Not Found
```

### Parâmetro inválido

Condição:

```text
dataBase em formato inválido
```

Status:

```text
400 Bad Request
```

## Persistência

Nenhuma alteração de schema. Consultas de leitura (agregação) sobre `receivable`/`installment`, seguindo a abordagem de repositório já adotada no projeto (Query Methods/JPQL conforme padrão local).

## Critérios de aceite

- [ ] Posição por cliente retorna `totalEmAberto`, `totalVencido` e `totalAVencer` corretos para a `dataBase`.
- [ ] `totalEmAberto` == `totalVencido` + `totalAVencer`.
- [ ] Parcelas totalmente recebidas e títulos cancelados são ignorados.
- [ ] Sem `dataBase`, usa a data atual como referência.
- [ ] Sem `clienteId`, consolida todos os clientes.
- [ ] `clienteId` inexistente retorna `404`.
- [ ] `dataBase` inválida retorna `400`.

## Fora de escopo

- Relatórios de aging detalhado por faixas (30/60/90 dias).
- Exportação (CSV/PDF).
- Dashboards/visualização.
