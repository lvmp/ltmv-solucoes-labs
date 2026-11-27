# Ep. 05 — A Função de 400 Linhas com `if/else` Infinito: SOLID & Strategy Pattern em Java/Spring Boot

Laboratório oficial do episódio 05 do canal **Na Prática, Dev** (`@NaPraticaDev`) / **In Practice, Dev** (`@InPracticeDev`).

## Branches Passo a Passo

- `ep05/01-problema`: método monolítico com cadeia gigante de `if/else` misturando regras de frete, região, peso e cupons — mexer em um cupom provoca regressão no frete `STANDARD` (testes falham).
- `ep05/02-caminho-a`: extração de métodos privados na mesma classe (*Extract Method*) — melhora a leitura e corrige o bug, mas mantém o roteador central de `if/else` acoplado e viola o Princípio Aberto-Fechado (OCP).
- `ep05/03-solucao-final`: refatoração com **SOLID (SRP, OCP, DIP)** + **Strategy Pattern** com injeção automática de `Map<String, ShippingStrategy>` pelo Spring Boot + `DiscountPolicy` isolada + teste provando extensão sem modificar o serviço (100% dos testes verdes).

## Como Rodar em 1 Comando

```bash
cd episodios/ep05-solid-strategy-pattern
./gradlew test
```
