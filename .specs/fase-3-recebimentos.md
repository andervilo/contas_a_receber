# Feature: Registro de Recebimentos e Máquina de Estados

> Fase 3 do PRD.md — depende da Fase 2 (Títulos/Parcelas).

## Objetivo

Registrar recebimentos (totais ou parciais) contra as parcelas de um título e atualizar a situação de parcela e título conforme a máquina de estados.

## Contexto

É a fase que efetiva a "baixa" das contas a receber. Cada recebimento reduz o saldo da parcela e pode quitá-la; quitadas todas as parcelas, o título é quitado. Envolve dados financeiros — requer revisão humana (ver agent-workflow.md).

## Domínio

- `Payment` (entidade): `id` (UUID), `parcelaId` (UUID), `valor`, `dataRecebimento`, `formaRecebimento` (`DINHEIRO`|`PIX`|`TRANSFERENCIA`|`CARTAO`|`OUTRO`).
- Saldo da parcela = `valor - valorRecebido`.

### Máquina de estados

```
Parcela:  EM_ABERTO --parcial--> PARCIALMENTE_RECEBIDO --quita--> RECEBIDO
Título:   EM_ABERTO --parcial--> PARCIALMENTE_RECEBIDO --todas as parcelas RECEBIDO--> RECEBIDO
VENCIDO:  derivado — parcela EM_ABERTO/PARCIALMENTE_RECEBIDO com dataVencimento < data atual
```

## Endpoint

```http
POST /api/titulos/{tituloId}/parcelas/{parcelaId}/recebimentos
```

## Request

```json
{
  "valor": 60.00,
  "dataRecebimento": "2026-09-10",
  "formaRecebimento": "PIX"
}
```

## Regras de negócio

- Título deve existir e não estar `RECEBIDO` nem `CANCELADO`.
- Parcela deve pertencer ao título informado.
- `valor` > 0 e `valor` ≤ saldo da parcela (`valor - valorRecebido`). Excedente é rejeitado.
- `dataRecebimento` obrigatória; `formaRecebimento` ∈ enum.
- Após registrar:
  - incrementa `valorRecebido` da parcela;
  - se `valorRecebido == valor` da parcela → parcela `RECEBIDO`; senão → `PARCIALMENTE_RECEBIDO`;
  - se todas as parcelas `RECEBIDO` → título `RECEBIDO`; senão, se houver algum recebimento → título `PARCIALMENTE_RECEBIDO`.
- `VENCIDO` é derivado na leitura (não persiste transição por batch nesta fase); parcela com saldo > 0 e vencimento passado é apresentada como `VENCIDO`.
- Operação transacional: recebimento + atualização de estados são atômicos.
- Cálculos em `BigDecimal`, escala 2, `HALF_UP`.

## Response de sucesso

Status:

```text
201 Created
```

Body:

```json
{
  "recebimentoId": "r1...uuid",
  "tituloId": "1a2b...uuid",
  "parcelaId": "p1",
  "valor": 60.00,
  "dataRecebimento": "2026-09-10",
  "formaRecebimento": "PIX",
  "parcelaSituacao": "PARCIALMENTE_RECEBIDO",
  "tituloSituacao": "PARCIALMENTE_RECEBIDO",
  "saldoParcela": 40.00
}
```

## Erros

### Título/parcela não encontrado ou parcela não pertence ao título

Status:

```text
404 Not Found
```

### Valor acima do saldo da parcela

Condição:

```text
valor > (valor da parcela - valorRecebido)
```

Status:

```text
400 Bad Request
```

### Título não recebível

Condição:

```text
título RECEBIDO ou CANCELADO
```

Status:

```text
409 Conflict
```

## Persistência

Nova tabela `payment`:

- `id` (UUID, PK)
- `installment_id` (UUID, FK)
- `valor` (numeric(15,2))
- `data_recebimento` (date)
- `forma_recebimento` (varchar)

Atualiza `installment.valor_recebido` e `installment.situacao`; atualiza `receivable.situacao`.

## Critérios de aceite

- [ ] Recebimento parcial move parcela para `PARCIALMENTE_RECEBIDO` e título para `PARCIALMENTE_RECEBIDO`.
- [ ] Recebimento que quita a parcela move-a para `RECEBIDO`.
- [ ] Recebimento que quita a última parcela move título para `RECEBIDO`.
- [ ] Recebimento acima do saldo da parcela retorna `400`.
- [ ] Recebimento em título `RECEBIDO`/`CANCELADO` retorna `409`.
- [ ] Parcela com vencimento passado e saldo > 0 é lida como `VENCIDO`.
- [ ] Dois recebimentos parciais somando o valor da parcela a quitam corretamente (sem erro de arredondamento).

## Fora de escopo

- Estorno/cancelamento de recebimento.
- Juros, multa e correção por atraso.
- Consultas de posição/inadimplência (Fase 4).
