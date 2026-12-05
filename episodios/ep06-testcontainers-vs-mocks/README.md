# Ep. 06 — Mockito & H2 Mentem: Testcontainers com PostgreSQL 16 Real

Laboratório oficial do canal **Na Prática, Dev** (`@NaPraticaDev`) / **In Practice, Dev** (`@InPracticeDev`).

## Branches do Passo a Passo (Padrão da Série)
1. `ep06/01-problema` — Apenas testes com **Mockito**: 2/2 verdes em milissegundos, mas o SQL nativo PostgreSQL (`jsonb` + `ON CONFLICT`) omite `CAST(:metadata AS jsonb)` e quebra em produção.
2. `ep06/02-caminho-a` — Tentativa com **H2 em memória (`MODE=PostgreSQL`)**: falha no DDL com `Unknown data type: "JSONB"` (`4 tests completed, 2 failed`).
3. `ep06/03-solucao-final` — **Pirâmide Equilibrada**: testes unitários rápidos de domínio + **Testcontainers (`postgres:16-alpine`) com `@ServiceConnection`** e Singleton Container (`static`) validando o SQL real no PostgreSQL 16 (`4/4 verdes`).

## 1. Rodar a Suíte Automatizada (Testcontainers gerencia o Docker sozinho)
```bash
cd episodios/ep06-testcontainers-vs-mocks
./gradlew test
```

## 2. Setup Inicial Opcional com Docker Compose (Subir Postgres 16 Manualmente)
Caso prefira subir o banco localmente para rodar a aplicação ou inspecionar a tabela `shipping_audits` via `psql`:
```bash
docker compose up -d
./gradlew bootRun
```
Para encerrar e limpar o ambiente:
```bash
docker compose down -v
```

## 3. Experimentos Didáticos Recomendados (na `ep06/03-solucao-final`)
- **Ver o Testcontainers pegar o bug real:** remova `CAST(:metadata AS jsonb)` em `ShippingAuditRepository.java` e rode `./gradlew test` — o PostgreSQL 16 real falha na hora!
- **Comparar performance (`static` vs instância):** remova a palavra `static` de `PostgreSQLContainer` em `ShippingAuditIntegrationTest.java` e observe o tempo de execução subir ao criar 1 container por `@Test`.
