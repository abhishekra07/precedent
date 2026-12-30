---
doc_id: rb-payment-charge-errors
type: runbook
service: payment
status: draft
updated_at: "2026-12-30"
---
# Payment service rejects the charge

## Symptoms when payment rejects the charge
Checkout fails and the browser request returns status 422. Shipping, cart emptying and email do not run.

## Confirming that payment rejected the charge
- The trace has a payment span under checkout's Charge call, and it is marked as an error.
- The payment error reads "Payment request failed" with a reason, for example "Invalid token".
- The stack trace points to charge.js in the payment service.
- Checkout's Charge call shows gRPC status code 2 (Unknown).

## Likely causes of a rejected charge
The request reaches payment and fails while being processed, for example because of a rejected token, a defect or a bad recent change.

## Actions for a rejected charge
1. Record the error message and the share of charges failing.
2. Check for a recent deployment or configuration change to payment.
3. Roll back the change if the errors started with it.
4. Escalate to the payment owner with a failing trace ID.
