# Implementation Plan — Fase 3: Recebimentos e Máquina de Estados

Spec: `.specs/fase-3-recebimentos.md` — depende da Fase 2. **Dados financeiros → revisão humana obrigatória (agent-workflow.md).**

## Padrões de referência
- Fases 1 e 2 (controller/service/adapter, `GlobalExceptionHandler`).
- Reutilizar `Receivable`/`Installment`/enums e `ReceivableRepository` da Fase 2.

## Estrutura de pacotes / arquivos a criar

```
domain/model/
  Payment.java                  (record: id, parcelaId, valor, dataRecebimento, formaRecebimento)
  FormaRecebimento.java         (enum: DINHEIRO, PIX, TRANSFERENCIA, CARTAO, OUTRO)
domain/exception/
  PaymentExceedsBalanceException.java   (valor > saldo da parcela)
  ReceivableNotReceivableException.java (título RECEBIDO/CANCELADO)
  InstallmentNotInReceivableException.java (parcela não pertence ao título)
domain/ports/out/
  PaymentRepository.java        (save)   — opcional se histórico ficar no agregado
application/ports/in/
  RegisterPaymentUseCase.java   (execute(RegisterPaymentCommand) -> PaymentResult)
application/service/
  RegisterPaymentService.java
infrastructure/persistence/
  PaymentEntity.java            (@Entity; FK installment_id)
  PaymentJpaRepository.java
  PaymentRepositoryAdapter.java
api/
  PaymentController.java        (@RequestMapping("/api/titulos/{tituloId}/parcelas/{parcelaId}/recebimentos"))
api/dto/
  RegisterPaymentRequest.java
  PaymentResponse.java          (recebimentoId, situações resultantes, saldoParcela)
```

## Lógica central (no domínio do agregado)

Método `Receivable.registrarRecebimento(parcelaId, valor, dataRecebimento, forma)`:
1. se `situacao ∈ {RECEBIDO, CANCELADO}` ⇒ `ReceivableNotReceivableException` (`409`);
2. localizar parcela; se não pertence ao título ⇒ `InstallmentNotInReceivableException` (`404`);
3. `saldo = parcela.valor - parcela.valorRecebido`; se `valor <= 0` ou `valor > saldo` ⇒ `PaymentExceedsBalanceException` (`400`);
4. `valorRecebido += valor`;
   - `valorRecebido == valor` da parcela ⇒ parcela `RECEBIDO`; senão `PARCIALMENTE_RECEBIDO`;
5. recomputar título: todas as parcelas `RECEBIDO` ⇒ `RECEBIDO`; senão, havendo qualquer recebimento ⇒ `PARCIALMENTE_RECEBIDO`;
6. produzir `Payment` + estado atualizado.

Cálculos em `BigDecimal` (escala 2, `HALF_UP`) — reutilizar util da Fase 2. Comparação de saldo por `compareTo`.

`VENCIDO` é **derivado na leitura** (parcela com saldo > 0 e `dataVencimento < hoje`); não é persistido por este endpoint. Manter a derivação em uma função de domínio reutilizável pela Fase 4.

## Aplicação
- `RegisterPaymentService` (**`@Transactional`** — atomicidade recebimento + estados):
  1. `receivableRepository.findById(tituloId)` (`404`);
  2. `receivable.registrarRecebimento(...)`;
  3. `paymentRepository.save(payment)` e `receivableRepository.save(receivable)`;
  4. retornar `PaymentResult` (situações + saldo).

## Infraestrutura
- `PaymentEntity` (FK `installment_id`); adapter mapeia entity<->record.
- Persistir também as mudanças de `installment.valor_recebido`/`situacao` e `receivable.situacao` (cascade do agregado da Fase 2).

## API
- `POST .../recebimentos` → `201` com `PaymentResponse`.

## Tratamento de erro
Registrar no `GlobalExceptionHandler`:
- `PaymentExceedsBalanceException` → `400`;
- `ReceivableNotReceivableException` → `409`;
- `InstallmentNotInReceivableException` / título ou parcela ausente → `404`.

## Tarefas ordenadas
1. [ ] `FormaRecebimento`, `Payment`.
2. [ ] `Receivable.registrarRecebimento(...)` + derivação de `VENCIDO` + testes de domínio.
3. [ ] Exceções.
4. [ ] Porta `PaymentRepository`.
5. [ ] `RegisterPaymentUseCase` + `RegisterPaymentService` (`@Transactional`).
6. [ ] `PaymentEntity` + JpaRepository + adapter.
7. [ ] DTOs + `PaymentController`.
8. [ ] Novos mapeamentos no `GlobalExceptionHandler`.
9. [ ] Compilar + testes.

## Testes (foco financeiro — cobertura reforçada)
- Domínio: parcial → `PARCIALMENTE_RECEBIDO`; quitação de parcela → `RECEBIDO`; quitação da última → título `RECEBIDO`.
- Domínio: `valor > saldo` → exceção; título `RECEBIDO`/`CANCELADO` → exceção.
- **Arredondamento:** dois parciais (ex.: 33.33 + 66.67 = 100.00) quitam sem resíduo.
- Derivação de `VENCIDO` com `dataBase` fixa (sem depender do relógio).
- Serviço: transação e persistência dos três níveis; parcela de outro título → `404`.
- Controller: use case lambda.

## Riscos / decisões
- Estorno de recebimento fora de escopo (v1).
- `dataRecebimento` recebida do cliente (não usar relógio no domínio) — mantém testes determinísticos.
- Concorrência em recebimentos simultâneos: considerar `@Version` (optimistic lock) no `ReceivableEntity` — decisão para revisão humana.
