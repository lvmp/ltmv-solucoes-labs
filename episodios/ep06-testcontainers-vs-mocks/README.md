# Ep. 06 — Mocks Enganosos vs H2 vs Testcontainers com PostgreSQL Real

Laboratório oficial do Episódio 06 do canal **Na Prática, Dev** (`@NaPraticaDev`) / **In Practice, Dev** (`@InPracticeDev`).

## Branches do Passo a Passo
1. `ep06/01-problema` — Apenas testes com **Mockito**: 100% verdes em milissegundos, mas o SQL nativo PostgreSQL (`jsonb` + `ON CONFLICT`) contém um bug de cast que explode em produção.
2. `ep06/02-caminho-a` — Tentativa com **H2 em memória (`MODE=PostgreSQL`)**: falha ao executar DDL/operadores `jsonb` (`->>`) e `ON CONFLICT` nativos do PostgreSQL.
3. `ep06/03-solucao-final` — **Pirâmide Equilibrada**: testes unitários rápidos de domínio + **Testcontainers (`postgres:16-alpine`) com `@ServiceConnection`** validando o SQL real no PostgreSQL.

## Como Rodar
```bash
cd episodios/ep06-testcontainers-vs-mocks
./gradlew test
```
