// Branch ep03/02-caminho-a: implementado a partir de PRD burocratico em prosa vaga (sem Given/When/Then nem limites claros)
export function createOrder({ customerId, items = [], discountPercent = 0 }) {
  if (!Array.isArray(items) || items.length === 0) {
    throw new Error('EMPTY_ITEMS: pedido precisa de pelo menos um item');
  }
  for (const item of items) {
    if (!item.qty || item.qty <= 0) {
      throw new Error('INVALID_QUANTITY: quantidade deve ser maior que zero');
    }
  }
  // Prosa dizia apenas "desconto razoavel": agente chutou 0..100 em vez do teto corporativo de 30%
  if (discountPercent < 0 || discountPercent > 100) {
    throw new Error('DISCOUNT_OUT_OF_RANGE: desconto deve ficar entre 0 e 100');
  }

  const subtotal = items.reduce((acc, item) => acc + item.price * item.qty, 0);
  const total = Number((subtotal - subtotal * (discountPercent / 100)).toFixed(2));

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
  // Prosa vaga nao definiu que SHIPPED bloqueia cancelamento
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
