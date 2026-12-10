%dw 2.0
%output application/json
---
{
  orderId: payload.id,
  total: payload.amount
}
