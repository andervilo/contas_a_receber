# Implementation Plan — Fase 2: Títulos a Receber

Spec: `.specs/fase-2-titulos.md` — depende da Fase 1.

## Padrões de referência
- Mesmos da Fase 1 (controller/dto/use case/service/adapter).
- Reutilizar `api/error/GlobalExceptionHandler` e `domain/exception/DomainException` criados na Fase 1.
- Referência ao cliente **por identificador** (`clienteId: UUID`), sem `@ManyToOne` — regra de relacionamento entre módulos do AGENTS.md.

## Estrutura de pacotes / arquivos a criar

```
domain/model/
  Receivable.java               (record/agregado: id, clienteId, numeroDocumento, valorTotal, dataEmissao, situacao, parcelas)
  Installment.java              (record: id, numero, valor, dataVencimento, valorRecebido, situacao)
  SituacaoTitulo.java           (enum: EM_ABERTO, PARCIALMENTE_RECEBIDO, RECEBIDO, VENCIDO, CANCELADO)
  SituacaoParcela.java          (enum: EM_ABERTO, PARCIALMENTE_RECEBIDO, RECEBIDO, VENCIDO)
domain/exception/
  CustomerNotActiveException.java
  InvalidReceivableException.java     (parcelas vazias, valor<=0, numero duplicado/fora de sequência)
  ReceivableNotFoundException.java
  ReceivableNotCancelableException.java
domain/ports/out/
  ReceivableRepository.java     (save, findById, search(filtro))
  CustomerLookup.java           (existsActive(UUID)) — porta para checar cliente sem acoplar repositórios
application/ports/in/
  CreateReceivableUseCase.java
  GetReceivableUseCase.java
  SearchReceivablesUseCase.java
  CancelReceivableUseCase.java
application/service/
  CreateReceivableService.java
  GetReceivableService.java
  SearchReceivablesService.java
  CancelReceivableService.java
infrastructure/persistence/
  ReceivableEntity.java         (@Entity)
  InstallmentEntity.java        (@Entity; FK receivable_id; @OneToMany DENTRO do mesmo agregado é aceitável)
  ReceivableJpaRepository.java
  ReceivableRepositoryAdapter.java
  CustomerLookupAdapter.java    (implementa CustomerLookup usando CustomerJpaRepository da Fase 1)
api/
  ReceivableController.java     (@RequestMapping("/api/titulos"))
api/dto/
  CreateReceivableRequest.java  (+ InstallmentRequest aninhado)
  ReceivableResponse.java       (+ InstallmentResponse; from(Receivable))
```

## Detalhamento por camada

### Domínio
- Fábrica `Receivable.novo(clienteId, numeroDocumento, dataEmissao, List<NovaParcela>)`:
  - exige ≥ 1 parcela; `numero` sequencial 1..n sem duplicidade; `valor` > 0;
  - `valorTotal` = soma (`BigDecimal`, escala 2, `HALF_UP`);
  - inicia `situacao = EM_ABERTO`; parcelas `EM_ABERTO`, `valorRecebido = 0`.
- Método `Receivable.cancelar()`: só se nenhuma parcela tem `valorRecebido > 0` e situação não é `RECEBIDO`/`CANCELADO`; caso contrário `ReceivableNotCancelableException`.
- Situação `VENCIDO` **não** é persistida nesta fase (derivada na leitura — detalhada na Fase 3/4).

### Aplicação
- `CreateReceivableService`: `customerLookup.existsActive(clienteId)` → falso ⇒ `CustomerNotActiveException` (mapeada em `400`); monta agregado; `save`.
- `CancelReceivableService`: `findById` (`404`), `cancelar()` (`409` se não permitido), `save`.
- `SearchReceivablesService`: filtros `clienteId`, `situacao`, faixa de `dataVencimento` (parcelas) — via Query Methods/JPQL conforme padrão local.

### Infraestrutura
- `ReceivableEntity` (1) — `InstallmentEntity` (n) via `@OneToMany`/`@ManyToOne` **internos ao agregado** (permitido; o desacoplamento por id é entre domínios distintos, ex.: título↔cliente).
- `CustomerLookupAdapter` reaproveita `CustomerJpaRepository` da Fase 1 (checagem de existência/ativo) sem expor a entidade de cliente ao domínio de títulos.
- Adapters mapeiam entity <-> records.

### API
- Endpoints da spec: `POST /api/titulos` (`201`), `GET /{id}` (`200`), `GET` com filtros (`200`), `POST /{id}/cancelamento` (`200`).

## Tratamento de erro
Registrar no `GlobalExceptionHandler` da Fase 1:
- `InvalidReceivableException`, `CustomerNotActiveException` → `400`;
- `ReceivableNotFoundException` → `404`;
- `ReceivableNotCancelableException` → `409`.

## Tarefas ordenadas
1. [ ] Enums + `Installment` + `Receivable` (fábrica, cálculo do total, `cancelar`) + testes de domínio.
2. [ ] Exceções.
3. [ ] Portas `ReceivableRepository`, `CustomerLookup`.
4. [ ] Use cases + serviços.
5. [ ] Entities + JpaRepository + adapters (incl. `CustomerLookupAdapter`).
6. [ ] DTOs + `ReceivableController`.
7. [ ] Novos mapeamentos no `GlobalExceptionHandler`.
8. [ ] Compilar + testes.

## Testes
- Domínio: soma de parcelas, validações (vazia, valor<=0, numero duplicado), `cancelar` permitido/negado.
- Serviço: cliente inativo → `400`; cancelamento com/sem recebimento.
- Controller: criação e cancelamento com use cases lambda (padrão `SystemStatusControllerTest`).

## Riscos / decisões
- Definir se `dataVencimento` no filtro busca por qualquer parcela dentro da faixa (assumido: sim).
- Precisão monetária centralizada em util/`BigDecimal` com escala 2 — reutilizar na Fase 3.
