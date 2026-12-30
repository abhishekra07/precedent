---
doc_id: rb-payment-unreachable
type: runbook
service: checkout
status: draft
updated_at: "2026-12-30"
---
# Checkout cannot reach the payment service

## Symptoms when payment is unreachable
Checkout fails and the browser request returns status 500. Shipping, cart emptying and email do not run.

## Confirming that payment is unreachable
- The trace has no payment span under checkout's Charge call. The request never arrived.
- Checkout's Charge call shows gRPC status code 14 (Unavailable).
- The error reads "name resolver error: produced zero addresses".

## Likely causes of payment being unreachable
Checkout could not resolve the payment address. Possible causes are a wrong payment address in checkout configuration, a DNS problem or no running payment instance behind the name.

## Actions when payment is unreachable
1. Check that the payment container is running.
2. Check the payment address configured for checkout.
3. Check for a recent deployment or configuration change to checkout.
4. Restore the last working configuration.
