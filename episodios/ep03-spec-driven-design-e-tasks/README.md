# Ep. 03 — Spec-Driven Design (SDD) com IA: Da Demanda Vaga à Spec e Tasks

Laboratório oficial do **Episódio 03** da *Saga do Severino na LTMV Soluções* (**Na Prática, Dev** / **In Practice, Dev**).

## Como reproduzir em 1 comando

```bash
cd episodios/ep03-spec-driven-design-e-tasks
npm test && npm run verify
```

## Branches didáticas do episódio

1. `ep03/01-problema` — Código gerado direto de um prompt vago de 1 frase ("faz um módulo de pedidos com desconto e cancelamento"), sem spec nem critérios de aceite. Falha em 4 edge cases críticos.
2. `ep03/02-caminho-a` — Tentativa com documentação burocrática longa em prosa vaga (`docs/PRD-modulo-pedidos-v1.md`), sem contratos objetivos, sem `Given/When/Then` e sem `tasks.md`. Ainda falha em regras de borda.
3. `ep03/03-solucao-final` — **Spec-Driven Design (Spec-Anchored)** com `.agents/specs/orders-module/spec.md` (Contrato, Regras, Given/When/Then e Não-Objetivos) + `.agents/specs/orders-module/tasks.md` (tasks atômicas verificáveis) + implementação e testes 100% verdes.
