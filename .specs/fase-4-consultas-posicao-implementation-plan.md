# Implementation Plan — Fase 4: Consultas e Posição

Spec: `.specs/fase-4-consultas-posicao.md` — depende das Fases 1–3.

## Padrões de referência
- Fases 1–3 (controller/service/adapter, `GlobalExceptionHandler`).
- Reutilizar `ReceivableRepository` e a função de derivação de `VENCIDO` da Fase 3.
- Consulta de leitura/agregação — sem novo schema.

## Estrutura de pacotes / arquivos a criar

```
domain/model/
  ReceivablePosition.java       (record: dataBase, clienteId, totalEmAberto, totalVencido,
                                 totalAVencer, quantidadeTitulosEmAberto, quantidadeParcelasVencidas)
domain/ports/out/
  (reutiliza ReceivableRepository; adicionar método de leitura para parcelas em aberto)
application/ports/in/
  GetReceivablePositionUseCase.java  (execute(clienteId?, dataBase?) -> ReceivablePosition)
application/service/
  GetReceivablePositionService.java
infrastructure/persistence/
  (novo método no ReceivableJpaRepository / adapter para buscar parcelas em aberto,
   opcionalmente filtradas por clienteId)
api/
  ReceivablePositionController.java  (@RequestMapping("/api/contas-a-receber"))
api/dto/
  ReceivablePositionResponse.java    (from(ReceivablePosition))
```

## Lógica de cálculo (domínio)

Dado o conjunto de parcelas com `saldo = valor - valorRecebido > 0` (ignorando títulos `CANCELADO`):
- `dataBase` = parâmetro ou data atual (resolvida na borda/serviço, injetada no domínio — não usar relógio no cálculo puro);
- **a vencer**: `dataVencimento >= dataBase` → soma em `totalAVencer`;
- **vencido**: `dataVencimento < dataBase` → soma em `totalVencido`; conta `quantidadeParcelasVencidas`;
- `totalEmAberto = totalVencido + totalAVencer`;
- `quantidadeTitulosEmAberto` = distintos títulos com ao menos uma parcela com saldo > 0.

Função pura `ReceivablePosition.calcular(parcelasEmAberto, dataBase, clienteId)` — testável com `dataBase` fixa. `BigDecimal` escala 2, `HALF_UP`.

## Aplicação
- `GetReceivablePositionService`:
  1. se `clienteId` informado, validar existência via `CustomerLookup` (Fase 2) → `404` se ausente;
  2. `dataBase` default = hoje (resolvido no serviço);
  3. carregar parcelas em aberto (filtradas por cliente quando houver);
  4. `ReceivablePosition.calcular(...)`.

## Infraestrutura
- Adicionar consulta de leitura em `ReceivableJpaRepository` (Query Method/JPQL, padrão local) para parcelas com saldo > 0, opcionalmente por `clienteId`.
- Evitar N+1: buscar parcelas necessárias em uma query (JPQL com join fetch, se aplicável).

## API
- `GET /api/contas-a-receber/posicao?clienteId=&dataBase=` → `200` com `ReceivablePositionResponse`.
- `clienteId` ausente ⇒ consolidado (campo `clienteId` = `null` na resposta).

## Tratamento de erro
- `clienteId` inexistente → `404` (reutiliza `CustomerNotFoundException`).
- `dataBase` em formato inválido → `400` (conversão de tipo tratada no `GlobalExceptionHandler`).

## Tarefas ordenadas
1. [ ] `ReceivablePosition` + `calcular(...)` + testes com `dataBase` fixa.
2. [ ] Método de leitura no repositório/adapter (parcelas em aberto).
3. [ ] `GetReceivablePositionUseCase` + serviço.
4. [ ] `ReceivablePositionResponse` + `ReceivablePositionController`.
5. [ ] Mapear conversão inválida de `dataBase` → `400` no handler.
6. [ ] Compilar + testes.

## Testes
- Domínio: cenários vencido/a vencer/misto para `dataBase` fixa; `totalEmAberto == vencido + aVencer`.
- Domínio: parcelas quitadas e títulos cancelados ignorados.
- Serviço: sem `dataBase` usa hoje; sem `clienteId` consolida; `clienteId` inexistente → `404`.
- Controller: use case lambda (padrão `SystemStatusControllerTest`).

## Riscos / decisões
- Aging por faixas (30/60/90) e exportação ficam fora da v1.
- Em base grande, agregação no banco (SQL/JPQL de soma) pode substituir o cálculo em memória — otimização futura, manter função pura como fonte de verdade nos testes.
