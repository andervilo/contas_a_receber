# PRD — Contas a Receber

## 1. Visão geral

Aplicação para gestão de **contas a receber**, permitindo registrar títulos a receber de
clientes **Pessoa Física (PF)** e **Pessoa Jurídica (PJ)**, controlar seus vencimentos,
parcelas e recebimentos, e acompanhar a posição financeira (em aberto, pago, vencido).

O módulo é exposto via API REST e segue a arquitetura já existente no repositório
(Hexagonal / Clean Architecture), reaproveitando os padrões de `SystemStatus`.

## 2. Objetivos

- Cadastrar e manter clientes PF e PJ.
- Registrar títulos a receber (com ou sem parcelamento).
- Registrar recebimentos (total ou parcial) contra os títulos/parcelas.
- Controlar o ciclo de vida do título: `EM_ABERTO`, `PARCIALMENTE_RECEBIDO`, `RECEBIDO`, `VENCIDO`, `CANCELADO`.
- Consultar a posição de contas a receber por cliente, período e situação.

### Fora de escopo (v1)

- Emissão de boleto/PIX ou integração bancária.
- Baixa automática por retorno bancário (CNAB).
- Cálculo fiscal / emissão de nota fiscal.
- Autenticação/autorização (assumido como responsabilidade de camada externa).
- Contas a pagar.

## 3. Personas

| Persona | Necessidade |
|---|---|
| Analista financeiro | Registrar títulos e dar baixa em recebimentos. |
| Gestor financeiro | Visualizar posição e inadimplência por cliente/período. |
| Sistema integrador | Criar títulos via API a partir de vendas de outro módulo. |

## 4. Conceitos de domínio

### 4.1 Cliente (Customer)

Quem deve o valor. Pode ser PF ou PJ.

- `id` (UUID)
- `tipoPessoa`: `PF` | `PJ`
- `documento`: CPF (11 dígitos) para PF, CNPJ (14 dígitos) para PJ — único no sistema
- `nome` (PF) / `razaoSocial` (PJ)
- `email` (opcional)
- `ativo` (boolean)

**Regras:**
- Documento validado conforme o `tipoPessoa` (dígitos verificadores de CPF/CNPJ).
- Documento é único; não é permitido duplicar cliente pelo mesmo documento.

### 4.2 Título a receber (Receivable)

Direito de crédito contra um cliente.

- `id` (UUID)
- `clienteId` (referência por identificador — sem acoplamento JPA entre domínios)
- `numeroDocumento` (identificador de negócio, ex.: nº da fatura)
- `valorTotal` (BigDecimal, > 0)
- `dataEmissao`
- `situacao`: `EM_ABERTO` | `PARCIALMENTE_RECEBIDO` | `RECEBIDO` | `VENCIDO` | `CANCELADO`
- `parcelas`: lista de parcelas (≥ 1)

**Regras:**
- `valorTotal` deve ser igual à soma das parcelas.
- Um título com parcela única representa pagamento à vista.
- Título `RECEBIDO` ou `CANCELADO` não aceita novos recebimentos.

### 4.3 Parcela (Installment)

- `id` (UUID)
- `numero` (1..n)
- `valor` (BigDecimal, > 0)
- `dataVencimento`
- `valorRecebido` (BigDecimal, default 0)
- `situacao`: `EM_ABERTO` | `PARCIALMENTE_RECEBIDO` | `RECEBIDO` | `VENCIDO`

### 4.4 Recebimento (Payment)

- `id` (UUID)
- `parcelaId`
- `valor` (BigDecimal, > 0)
- `dataRecebimento`
- `formaRecebimento`: `DINHEIRO` | `PIX` | `TRANSFERENCIA` | `CARTAO` | `OUTRO`

**Regras:**
- Soma dos recebimentos de uma parcela não pode exceder o valor da parcela.
- Ao quitar a parcela, sua situação passa a `RECEBIDO`; ao quitar todas as parcelas, o título passa a `RECEBIDO`.

## 5. Máquina de estados do título

```
EM_ABERTO ──recebimento parcial──> PARCIALMENTE_RECEBIDO ──quita tudo──> RECEBIDO
    │                                      │
    └──────────── vencimento sem quitação ─┴──> VENCIDO
    │
    └── cancelamento ──> CANCELADO   (somente se sem recebimentos)
```

- `VENCIDO` é derivado: parcela em aberto com `dataVencimento` < data atual.
- `CANCELADO` só é permitido enquanto não houver nenhum recebimento registrado.

## 6. Requisitos funcionais (API REST)

Convenções seguem o padrão do projeto: `RestController`, `@RequestMapping("/api/...")`,
DTOs de request/response separados das entidades, use cases em `application/ports/in`.

### Clientes
- `POST /api/clientes` — cria cliente PF ou PJ.
- `GET /api/clientes/{id}` — consulta cliente.
- `GET /api/clientes?documento=&tipoPessoa=` — lista/filtra clientes.

### Títulos a receber
- `POST /api/titulos` — cria título com uma ou mais parcelas.
- `GET /api/titulos/{id}` — consulta título com parcelas e recebimentos.
- `GET /api/titulos?clienteId=&situacao=&vencimentoInicio=&vencimentoFim=` — lista/filtra.
- `POST /api/titulos/{id}/cancelamento` — cancela título (se permitido).

### Recebimentos
- `POST /api/titulos/{tituloId}/parcelas/{parcelaId}/recebimentos` — registra recebimento (total/parcial).

### Posição / relatórios
- `GET /api/contas-a-receber/posicao?clienteId=&dataBase=` — total em aberto, vencido e a vencer.

## 7. Requisitos não funcionais

- **Arquitetura:** Hexagonal/Clean — `domain` sem dependências de framework; regras de negócio nos use cases/serviços; controllers sem regra de negócio.
- **Persistência:** JPA/Hibernate; relacionamento entre domínios (título → cliente) via identificador, não via associação JPA.
- **Validação:** DTOs de request validados; documento (CPF/CNPJ) validado no domínio.
- **Tratamento de erro:** reutilizar/estabelecer um único padrão de exceção e handler global.
- **Precisão monetária:** `BigDecimal` com escala 2, `RoundingMode.HALF_UP`.
- **Testes:** cada feature com testes (JUnit 5); domínio e use cases com testes unitários; controllers com testes de web layer, seguindo o padrão de `SystemStatusControllerTest`.
- **Idempotência/consistência:** operações de recebimento e cancelamento transacionais.

## 8. Modelo de dados (persistência)

- `customer` (id, tipo_pessoa, documento [único], nome, email, ativo)
- `receivable` (id, cliente_id, numero_documento, valor_total, data_emissao, situacao)
- `installment` (id, receivable_id, numero, valor, data_vencimento, valor_recebido, situacao)
- `payment` (id, installment_id, valor, data_recebimento, forma_recebimento)

## 9. Critérios de aceite (amostra)

1. Criar cliente PF com CPF inválido retorna erro de validação (`400`).
2. Criar cliente com documento já existente retorna conflito (`409`).
3. Criar título cujo `valorTotal` ≠ soma das parcelas retorna erro (`400`).
4. Registrar recebimento parcial move parcela para `PARCIALMENTE_RECEBIDO` e mantém título coerente.
5. Registrar recebimento que quita a última parcela move título para `RECEBIDO`.
6. Recebimento acima do saldo da parcela é rejeitado (`400`).
7. Cancelar título sem recebimentos → `CANCELADO`; com recebimentos → rejeitado (`409`).
8. Consulta de posição retorna corretamente valores em aberto, vencido e a vencer para uma `dataBase`.

## 10. Faseamento sugerido

- **Fase 1:** Cliente (PF/PJ) + validação de documento.
- **Fase 2:** Título + parcelas.
- **Fase 3:** Recebimentos + máquina de estados.
- **Fase 4:** Consultas/posição e filtros.

## 11. Riscos e questões em aberto

- Confirmar banco de dados alvo: o `pom.xml` usa **H2** e o `AGENTS.md` cita **PostgreSQL/Gradle**. Alinhar antes da Fase 1.
- Política de juros/multa sobre atraso não definida (assumido fora de escopo na v1; confirmar).
- Necessidade de multi-tenant / múltiplas empresas (assumido não na v1).
