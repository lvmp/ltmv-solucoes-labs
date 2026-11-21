# Spec: Módulo de Pedidos — LTMV Soluções (Spec-Anchored)

## 1. Objetivo
Permitir a criação, transição de status e cancelamento de pedidos de venda com regras determinísticas de desconto e integridade de ciclo de vida.

## 2. Contrato de Entrada e Saída
- `createOrder({ customerId, items, discountPercent = 0 })` → retorna `{ id, customerId, items, subtotal, discountPercent, total, status: 'PENDING' }`
- `transitionOrderStatus(order, nextStatus)` → transições válidas:
  - `PENDING` → `PAID` | `CANCELLED`
  - `PAID` → `SHIPPED` | `CANCELLED`
  - `SHIPPED` → *(estado final de envio; sem cancelamento)*
  - `CANCELLED` → *(estado terminal; sem reativação)*
- `cancelOrder(order)` → delega para `transitionOrderStatus(order, 'CANCELLED')`, lançando `CANNOT_CANCEL_SHIPPED` quando `order.status === 'SHIPPED'`.

## 3. Regras de Negócio & Edge Cases (Given / When / Then)

### AC-01: Criação válida com desconto corporativo
- **Given** um pedido com 1 ou mais itens válidos (`qty > 0`, `price >= 0`) e `discountPercent` entre `0` e `30`
- **When** `createOrder` é executado
- **Then** o pedido nasce com status `PENDING` e `total = subtotal * (1 - discountPercent / 100)`

### AC-02: Bloqueio de itens vazios ou quantidade inválida
- **Given** uma lista `items` vazia ou algum item com `qty <= 0`
- **When** `createOrder` é executado
- **Then** lança erro `EMPTY_ITEMS` ou `INVALID_QUANTITY`

### AC-03: Teto corporativo de desconto (0% a 30%)
- **Given** `discountPercent < 0` ou `discountPercent > 30`
- **When** `createOrder` é executado
- **Then** lança erro `DISCOUNT_OUT_OF_RANGE`

### AC-04: Proibição de cancelamento após envio
- **Given** um pedido já no status `SHIPPED`
- **When** `cancelOrder` é executado
- **Then** lança erro `CANNOT_CANCEL_SHIPPED`

### AC-05: Máquina de estados determinística
- **Given** um pedido no status `CANCELLED`
- **When** `transitionOrderStatus(order, 'PAID')` é executado
- **Then** lança erro `INVALID_STATUS_TRANSITION`

## 4. Não-Objetivos (Non-Goals)
- Não integrar gateway de pagamento real nesta entrega.
- Não emitir nota fiscal nem enviar e-mail de rastreio neste módulo.
