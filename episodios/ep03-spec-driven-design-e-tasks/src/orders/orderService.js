// Branch ep03/01-problema: gerado direto de um prompt vago ("crie um modulo de pedidos com desconto e cancelamento")
export function createOrder({ customerId, items = [], discountPercent = 0 }) {
  const subtotal = items.reduce((acc, item) => acc + item.price * item.qty, 0);
  const total = subtotal - subtotal * (discountPercent / 100);

  return {
    id: `ORD-${Date.now()}`,
    customerId,
    items,
    subtotal,
    discountPercent,
    total,
    status: 'PENDING',
  };
}

export function cancelOrder(order) {
  return {
    ...order,
    status: 'CANCELLED',
  };
}

export function transitionOrderStatus(order, nextStatus) {
  return {
    ...order,
    status: nextStatus,
  };
}
