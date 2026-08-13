# Agent Workflow

## Fluxo completo

```text
Developer
   |
   | cria feature spec
   v
specs/feature.md
   |
   v
+----------------+
| Planning Agent |
+----------------+
   |
   v
implementation-plan.md
   |
   v
+---------------+
| Feature Agent |
+---------------+
   |
   v
código de produção
   |
   v
+-----------------+
| Unit Test Agent |
+-----------------+
   |
   v
testes
   |
   v
+--------------+
| Review Agent |
+--------------+
   |
   +---- CHANGES_REQUESTED -----+
   |                            |
   |                     +------v-------+
   |                     | Feature/Test |
   |                     |    Agents    |
   |                     +------+-------+
   |                            |
   +----------------------------+
   |
   v
+------------------+
| Validation Agent |
+------------------+
   |
   +---- FAIL ---> correção
   |
   v
DONE
```

---

## Contrato entre agentes

Agentes devem se comunicar por artefatos persistidos no repositório, e não apenas por contexto de chat.

Exemplo:

```text
specs/cliente.md
specs/cliente-implementation-plan.md
specs/cliente-review.md
```

Isso permite:

- auditoria;
- repetibilidade;
- retomada do trabalho;
- execução por agentes diferentes;
- revisão humana.

---

## Loop de correção

Quando o Review Agent encontrar problema:

```text
Review Agent
   |
   v
CHANGES_REQUESTED
   |
   +--> produção --> Feature Agent
   |
   +--> testes ----> Unit Test Agent
```

Depois da correção:

```text
Review Agent -> Validation Agent
```

Evitar loops infinitos.

Recomendação: limitar cada rodada automatizada a até 3 ciclos de correção. Após isso, solicitar revisão humana.

---

## Human in the loop

Revisão humana deve ser obrigatória para:

- alteração de autenticação/autorização;
- dados financeiros;
- dados pessoais sensíveis;
- migration destrutiva;
- exclusão de dados;
- mudança arquitetural;
- breaking change;
- alteração de dependência central;
- mudanças em infraestrutura de produção.

---

## Forma recomendada de pedir uma feature

```text
Implemente a feature definida em specs/cadastrar-fornecedor.md.

Siga AGENTS.md e o workflow de agentes.

Execute:
Planning -> Feature -> Unit Test -> Review -> Validation.

Não realize mudanças fora do escopo.
```
