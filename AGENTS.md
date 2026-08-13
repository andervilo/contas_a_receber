# AGENTS.md

## Objetivo

Este repositório usa agentes de IA para apoiar a evolução do sistema sem quebrar os padrões já estabelecidos.

A regra principal é:

> Antes de criar uma solução nova, procure uma implementação equivalente no próprio repositório e siga o padrão existente.

O código atual é uma fonte primária de contexto arquitetural.

---

## Stack padrão

- Java 21
- Spring Boot
- Gradle
- PostgreSQL
- JPA / Hibernate, quando já utilizado pelo módulo
- JUnit 5
- Mockito
- AssertJ, quando já utilizado no projeto

Não adicionar bibliotecas ou frameworks sem necessidade explícita.

---

## Princípios gerais

1. Preservar a arquitetura existente.
2. Alterar somente o necessário para a feature solicitada.
3. Não realizar refatorações paralelas sem necessidade.
4. Não alterar contratos públicos existentes sem justificativa.
5. Não remover testes existentes.
6. Não criar novas abstrações quando o projeto já possui uma solução equivalente.
7. Preferir consistência local a preferências pessoais do agente.
8. Antes de implementar, estudar funcionalidades semelhantes.
9. Toda feature nova deve possuir testes compatíveis com os padrões existentes.
10. Todo código deve compilar e toda a suíte afetada deve permanecer verde.
11. Usar Clean Code e princípios SOLID quando aplicável.
12 Usar Clean Archtecture.
13. Usa DDD, KISS

---

## Descoberta de padrões

Antes de implementar qualquer feature, pesquisar no repositório por exemplos semelhantes.

O agente deve procurar:

- controllers equivalentes;
- services equivalentes;
- repositories equivalentes;
- DTOs de request/response equivalentes;
- mappers equivalentes;
- tratamento de exceções;
- validações;
- nomenclatura;
- organização de packages;
- logs;
- testes da mesma camada.

A implementação encontrada no projeto deve ter prioridade sobre convenções genéricas.

---

## Regras para produção

### Controllers

- Devem manter o estilo já utilizado pelo projeto.
- Não implementar regra de negócio no controller.
- Reutilizar convenções existentes de status HTTP, validação e responses.
- Não mudar URLs existentes.

### Services

- Devem concentrar regras de negócio quando esse for o padrão atual.
- Não acessar detalhes HTTP.
- Devem preservar transações e tratamento de erro existentes.
- Não criar dependências desnecessárias entre domínios.

### Repositories

- Utilizar a mesma abordagem já adotada pelo projeto.
- Evitar queries nativas quando não forem necessárias.
- Se o projeto usar Specification, Query Methods, JPQL ou Native Query para determinado tipo de problema, preferir o padrão local.

### DTOs

- Não expor entidades de persistência diretamente na API.
- Preservar estilo de nomes, validações e serialização.

### Mappers

- Utilizar a tecnologia já existente no projeto.
- Não trocar MapStruct por mapeamento manual, ou vice-versa, sem necessidade.

### Exceções

- Reutilizar o modelo de exceções e tratamento global já existente.
- Não criar um segundo padrão de erro para a mesma aplicação.

---

## Relacionamento entre módulos

Quando módulos forem desacoplados:

- usar identificadores em vez de acoplamento JPA, se esse for o padrão existente;
- não criar relacionamento `@OneToOne`, `@ManyToOne`, `@OneToMany` ou similar apenas por conveniência;
- respeitar os limites de domínio existentes.

---

## Definition of Done

Uma feature só está concluída quando:

- requisitos da spec foram atendidos;
- implementação segue padrões existentes;
- projeto compila;
- testes novos passam;
- testes existentes afetados passam;
- nenhuma API pública foi quebrada sem necessidade;
- não foram adicionadas dependências desnecessárias;
- não existem alterações fora do escopo;
- revisão técnica foi realizada.

---

## Sequência padrão de agentes

1. Planning Agent
2. Feature Agent
3. Unit Test Agent
4. Review Agent
5. Correção, se necessário
6. Validation Agent

Fluxo:

```text
spec.md
   |
   v
Planning Agent
   |
   v
implementation-plan.md
   |
   v
Feature Agent
   |
   v
Unit Test Agent
   |
   v
Review Agent
   |
   +---- problemas ----> Feature Agent / Unit Test Agent
   |
   v
Validation Agent
   |
   v
DONE
```
