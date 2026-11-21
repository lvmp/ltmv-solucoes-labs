import test from 'node:test';
import assert from 'node:assert/strict';
import { createOrder, cancelOrder, transitionOrderStatus } from '../src/orders/orderService.js';

test('AC-01: cria pedido valido aplicando desconto dentro do teto corporativo (<= 30%)', () => {
  const order = createOrder({
    customerId: 'cust-01',
    items: [{ sku: 'DEV-01', price: 100, qty: 2 }],
    discountPercent: 15,
  });
  assert.equal(order.subtotal, 200);
  assert.equal(order.total, 170);
  assert.equal(order.status, 'PENDING');
});

test('AC-02: rejeita pedido sem itens ou com quantidade <= 0', () => {
  assert.throws(
    () => createOrder({ customerId: 'cust-01', items: [], discountPercent: 0 }),
    /EMPTY_ITEMS|INVALID_QUANTITY/
  );
  assert.throws(
    () => createOrder({ customerId: 'cust-01', items: [{ sku: 'DEV-01', price: 50, qty: 0 }] }),
    /EMPTY_ITEMS|INVALID_QUANTITY/
  );
});

test('AC-03: bloqueia desconto negativo ou acima do teto corporativo de 30%', () => {
  assert.throws(
    () => createOrder({ customerId: 'cust-01', items: [{ sku: 'DEV-01', price: 100, qty: 1 }], discountPercent: 150 }),
    /DISCOUNT_OUT_OF_RANGE/
  );
  assert.throws(
    () => createOrder({ customerId: 'cust-01', items: [{ sku: 'DEV-01', price: 100, qty: 1 }], discountPercent: 45 }),
    /DISCOUNT_OUT_OF_RANGE/
  );
});

test('AC-04: impede cancelamento de pedido que ja foi enviado (SHIPPED)', () => {
  const order = createOrder({
    customerId: 'cust-01',
    items: [{ sku: 'DEV-01', price: 100, qty: 1 }],
  });
  const paid = transitionOrderStatus(order, 'PAID');
  const shipped = transitionOrderStatus(paid, 'SHIPPED');

  assert.throws(() => cancelOrder(shipped), /CANNOT_CANCEL_SHIPPED/);
});

test('AC-05: impede transicao invalida de status (CANCELLED -> PAID)', () => {
  const order = createOrder({
    customerId: 'cust-01',
    items: [{ sku: 'DEV-01', price: 100, qty: 1 }],
  });
  const cancelled = cancelOrder(order);

  assert.throws(() => transitionOrderStatus(cancelled, 'PAID'), /INVALID_STATUS_TRANSITION/);
});
