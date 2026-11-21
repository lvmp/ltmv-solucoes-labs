# Tasks Atômicas — Módulo de Pedidos (SDD)

- [x] T1: Validar entrada de `createOrder` (`EMPTY_ITEMS` e `INVALID_QUANTITY`) e retornar contrato completo com `status: 'PENDING'`.
- [x] T2: Aplicar regra determinística de desconto com teto corporativo `[0..30%]` (`DISCOUNT_OUT_OF_RANGE`).
- [x] T3: Implementar tabela explícita de máquina de estados (`ALLOWED_TRANSITIONS`) e bloquear cancelamento de pedidos `SHIPPED` (`CANNOT_CANCEL_SHIPPED` e `INVALID_STATUS_TRANSITION`).
- [x] T4: Validar todos os 5 critérios de aceite (`AC-01` a `AC-05`) em `test/orders.test.js` e rodar `npm test && npm run verify`.
