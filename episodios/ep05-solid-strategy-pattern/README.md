# Ep. 05 — A Função de 400 Linhas com `if/else` Infinito: SOLID & Strategy Pattern em Java/Spring Boot

Laboratório oficial do episódio 05 do canal **Na Prática, Dev** (`@NaPraticaDev`) / **In Practice, Dev** (`@InPracticeDev`).

## Branches Passo a Passo (4 Etapas Didáticas)

1. `ep05/01-problema`: método monolítico com cadeia gigante de `if/else` misturando regras de frete, região, peso e cupons — mexer em um cupom provoca regressão no frete `STANDARD` (`2/2` testes falham).
2. `ep05/02-caminho-a`: extração de métodos privados (*Extract Method*) + `switch` Java 21 — melhora a leitura e corrige o bug, mas mantém o roteador central acoplado e viola o Princípio Aberto-Fechado (OCP) (`1/3` teste falha).
3. `ep05/03-caminho-b-enum`: **Enum Polimórfico (`ShippingMode`)** — elimina o `switch` para fórmulas matemáticas puras, porém trava quando uma transportadora precisa injetar beans Spring (`CarrierRateClient`) ou plugar novas regras sem editar o Enum (`1/4` teste falha).
4. `ep05/04-solucao-final`: **SOLID (SRP, OCP, DIP)** + **Strategy Pattern** com injeção automática de `Map<String, ShippingStrategy>` pelo Spring Boot + `DiscountPolicy` isolada + `CarrierApiShippingStrategy` com DI real + 5 testes unitários puros sem subir o Spring + prova de OCP (`11/11` testes verdes).

## Como Rodar em 1 Comando (Sem Instalar Java ou Gradle — Docker-First)

```bash
cd episodios/ep05-solid-strategy-pattern
docker compose run --rm lab
```

### Como Limpar o Ambiente Após os Testes (Máquina 100% Limpa)

```bash
docker compose down --rmi local -v
```

> **Com Java 21 local instalado:** basta rodar `./gradlew test`.
