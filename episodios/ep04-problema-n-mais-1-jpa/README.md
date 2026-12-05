# Ep. 04 — Problema N+1 no Spring Boot & JPA: De 501 para 1 Query SQL

Laboratório oficial do canal **Na Prática, Dev** (`@NaPraticaDev`) / **In Practice, Dev** (`@InPracticeDev`).

## Branches Didáticas Passo a Passo

1. **`ep04/01-problema`** — `findAll()` iterando relacionamento `LAZY` em 500 pedidos → **501 queries SQL** (`309ms`, teste falha).
2. **`ep04/02-caminho-a`** — Armadilha do `FetchType.EAGER` global → continua disparando **501 queries SQL** no `findAll()` (`368ms`, teste falha).
3. **`ep04/03-caminho-b-batchsize`** — Rede de segurança com `hibernate.default_batch_fetch_size=50` → reduz para **11 queries SQL** em cláusulas `IN (...)`.
4. **`ep04/04-entitygraph-escrita`** — `FetchType.LAZY` global + `open-in-view=false` + `@EntityGraph(attributePaths = "items")` → **1 query SQL** (`160ms`, ideal para escrita).
5. **`ep04/03-solucao-final`** *(e alias `ep04/05-solucao-final-dto-paginacao`)* — Solução completa: `@EntityGraph` (**1 query**) + **DTO Projection** com Java `record` (**1 query agregada**) + **Paginação segura em 2 queries** (sem `HHH90003004`) + guardrail de contagem SQL no CI (**3/3 testes verdes**).

---

## Como Rodar em 1 Comando

### Opção 1 — Docker-First (Zero instalação de JDK/Gradle na máquina)
```bash
cd episodios/ep04-problema-n-mais-1-jpa
docker compose run --rm lab
```

### Opção 2 — Local (Java 21 já instalado)
```bash
cd episodios/ep04-problema-n-mais-1-jpa
./gradlew test
```
