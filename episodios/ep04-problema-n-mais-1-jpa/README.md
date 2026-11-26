# Ep. 04 — A Sexta-Feira em que o Banco Travou: O Problema N+1 no Java/Spring Boot

Laboratório oficial do episódio 04 do canal **Na Prática, Dev** (`@NaPraticaDev`) / **In Practice, Dev** (`@InPracticeDev`).

## Branches Passo a Passo

- `ep04/01-problema`: `findAll()` iterando relacionamento `LAZY` em 500 pedidos → **501 queries SQL** (teste falha).
- `ep04/02-caminho-a`: armadilha do `FetchType.EAGER` global → continua disparando **501 queries SQL** em JPQL (`findAll()`) e carrega itens à toa quando só queremos o status.
- `ep04/03-solucao-final`: `FetchType.LAZY` em tudo + `@EntityGraph` / `JOIN FETCH` (**1 query**) + **DTO Projection** (**1 query agregada**) + paginação segura em **2 queries** (todos os testes verdes).

## Como Rodar em 1 Comando

```bash
cd episodios/ep04-problema-n-mais-1-jpa
./gradlew test
```

> Opcionalmente, suba o PostgreSQL 16 local com `docker compose up -d`.
