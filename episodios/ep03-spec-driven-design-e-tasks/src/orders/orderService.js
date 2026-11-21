// Branch ep03/03-solucao-final: implementado seguindo .agents/specs/orders-module/spec.md e tasks.md
const MAX_DISCOUNT_PERCENT = 30;

const ALLOWED_TRANSITIONS = Object.freeze({
  PENDING: ['PAID', 'CANCELLED'],
  PAID: ['SHIPPED', 'CANCELLED'],
  SHIPPED: [],
  CANCELLED: [],
});

export function createOrder({ customerId, items = [], discountPercent = 0 }) {
  if (!Array.isArray(items) || items.length === 0) {
    throw new Error('EMPTY_ITEMS: pedido precisa de pelo menos um item');
  }
  for (const item of items) {
    if (!item || typeof item.qty !== 'number' || item.qty <= 0) {
      throw new Error('INVALID_QUANTITY: quantidade do item deve ser maior que zero');
    }
  }
  if (typeof discountPercent !== 'number' || discountPercent < 0 || discountPercent > MAX_DISCOUNT_PERCENT) {
    throw new Error(`DISCOUNT_OUT_OF_RANGE: desconto deve ficar entre 0% e ${MAX_DISCOUNT_PERCENT}%`);
  }

  const subtotal = items.reduce((acc, item) => acc + item.price * item.qty, 0);
  const total = Number((subtotal * (1 - discountPercent / 100)).toFixed(2));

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

export function transitionOrderStatus(order, nextStatus) {
  const allowed = ALLOWED_TRANSITIONS[order.status] || [];
  if (!allowed.includes(nextStatus)) {
    throw new Error(`INVALID_STATUS_TRANSITION: nao e permitido ir de ${order.status} para ${nextStatus}`);
  }
  return {
    ...order,
    status: nextStatus,
  };
}

export function cancelOrder(order) {
  if (order.status === 'SHIPPED') {
    throw new Error('CANNOT_CANCEL_SHIPPED: pedido ja enviado nao pode ser cancelado');
  }
  return transitionOrderStatus(order, 'CANCELLED');
}
