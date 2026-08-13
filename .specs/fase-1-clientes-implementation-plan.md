# Implementation Plan — Fase 1: Clientes (PF/PJ)

Spec: `.specs/fase-1-clientes.md`

## Padrões de referência (inspecionar antes de codar)

- `api/SystemStatusController.java` — controller fino, injeção por construtor, sem regra de negócio.
- `api/dto/SystemStatusResponse.java` — record de response com factory `from(...)`.
- `application/ports/in/GetSystemStatusUseCase.java` — porta de entrada com `execute(...)`.
- `application/service/GetSystemStatusService.java` — `@Service` implementando a porta.
- `domain/model/SystemStatus.java` — modelo de domínio como `record` puro.
- `domain/ports/out/SystemStatusProvider.java` — porta de saída.
- `infrastructure/provider/DefaultSystemStatusProvider.java` — adaptador `@Component`.

**Observação:** o domínio atual é livre de framework. Manter `domain/model` como records puros; JPA fica no adaptador de infraestrutura.

## Estrutura de pacotes / arquivos a criar

```
domain/model/
  Customer.java                 (record: id, tipoPessoa, documento, nome, email, ativo)
  TipoPessoa.java               (enum: PF, PJ)
  Document.java                 (value object: valida CPF/CNPJ por tipoPessoa)
domain/exception/
  DomainException.java          (base, abstrata)
  InvalidDocumentException.java
  DuplicateDocumentException.java
  CustomerNotFoundException.java
domain/ports/out/
  CustomerRepository.java       (save, findById, existsByDocumento, search)
application/ports/in/
  CreateCustomerUseCase.java    (execute(CreateCustomerCommand) -> Customer)
  GetCustomerUseCase.java       (execute(UUID) -> Customer)
  SearchCustomersUseCase.java   (execute(filtro) -> List<Customer>)
application/service/
  CreateCustomerService.java
  GetCustomerService.java
  SearchCustomersService.java
infrastructure/persistence/
  CustomerEntity.java           (@Entity JPA)
  CustomerJpaRepository.java    (extends JpaRepository)
  CustomerRepositoryAdapter.java(@Component implements CustomerRepository; mapeia entity<->record)
api/
  CustomerController.java       (@RequestMapping("/api/clientes"))
api/dto/
  CreateCustomerRequest.java
  CustomerResponse.java         (from(Customer))
api/error/
  ApiError.java
  GlobalExceptionHandler.java   (@RestControllerAdvice) — infra transversal reutilizada nas Fases 2–4
```

## Detalhamento por camada

### Domínio
- `TipoPessoa` enum com comprimento esperado do documento.
- `Document` valida somente-dígitos, comprimento e dígitos verificadores de CPF/CNPJ; lança `InvalidDocumentException` quando inválido.
- `Customer` record; criação sempre com `ativo = true`. Fábrica estática `Customer.novo(tipoPessoa, documento, nome, email)` centraliza a validação via `Document`.

### Aplicação
- `CreateCustomerCommand` (record de entrada). `CreateCustomerService`:
  1. valida documento (via `Customer.novo` / `Document`);
  2. `existsByDocumento` → se sim, `DuplicateDocumentException`;
  3. `repository.save(...)`.
- `GetCustomerService`: `findById` → `CustomerNotFoundException` se ausente.
- `SearchCustomersService`: filtro opcional por `documento` e `tipoPessoa`.

### Infraestrutura (persistência)
- `CustomerEntity` com `@Table(name="customer")`, `documento` com `unique = true`.
- Adapter mapeia `CustomerEntity` <-> `Customer` (record). Não expor entidade fora da infra.
- Reforço de unicidade também na aplicação (`existsByDocumento`) para retornar `409` amigável; constraint no banco é rede de segurança.

### API
- `CustomerController`: `POST` (`201`), `GET /{id}` (`200`), `GET` com query params (`200`).
- `CreateCustomerRequest` com validações (`@NotNull`, `@NotBlank`, `@Email`); `CustomerResponse.from(...)`.

### Tratamento de erro (transversal)
- `GlobalExceptionHandler`:
  - `InvalidDocumentException` / validação de bean → `400`;
  - `CustomerNotFoundException` → `404`;
  - `DuplicateDocumentException` → `409`.
- `ApiError` padroniza o corpo (timestamp, status, mensagem, campo). **Este é o único padrão de erro** — Fases 2–4 apenas registram novas exceções aqui.

## Persistência / configuração
- Sem ferramenta de migração no projeto. Para H2, usar `spring.jpa.hibernate.ddl-auto: update` (ou `create-drop` em teste) em `application.yaml`.
- Adicionar `spring-boot-starter-validation` **somente se** ainda não resolvido transitivamente (verificar antes de incluir — regra do AGENTS.md).

## Tarefas ordenadas
1. [ ] `TipoPessoa`, `Document`, `Customer` + testes de domínio.
2. [ ] Exceções de domínio.
3. [ ] Porta `CustomerRepository`.
4. [ ] Use cases (portas in) + serviços.
5. [ ] `CustomerEntity`, `CustomerJpaRepository`, `CustomerRepositoryAdapter`.
6. [ ] DTOs + `CustomerController`.
7. [ ] `ApiError` + `GlobalExceptionHandler`.
8. [ ] Ajustar `application.yaml`.
9. [ ] Compilar + rodar testes.

## Testes (padrão do projeto: JUnit 5 + AssertJ, unitário sem contexto Spring)
- Domínio: `Document` (CPF/CNPJ válidos e inválidos), `Customer.novo`.
- Serviço: `CreateCustomerService` com `CustomerRepository` fake/mock (duplicado → `409`; ok → salva).
- Controller: instanciar `CustomerController` com use case lambda, como em `SystemStatusControllerTest`.

## Riscos / decisões
- **Stack divergente** (Maven+H2 vs AGENTS Gradle+PostgreSQL): plano assume o `pom.xml` real (Maven+H2+JPA). Confirmar antes de codar.
- `id` UUID gerado na aplicação (`Customer.novo`) para manter o domínio independente da persistência.
