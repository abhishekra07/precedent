---
doc_id: rb-payment-unreachable
type: runbook
service: checkout
status: draft
updated_at: "2026-12-27"
---
# Checkout cannot reach the Payment service

## Symptoms
Checkouts fail at the payment step. Payment itself may look healthy and show no new errors.

## How to confirm
- In Jaeger, open a failed checkout trace. Checkout shows a failed call to Payment with no matching span from the Payment service.
- In the Checkout logs, look for connection or name resolution errors, such as the gRPC status UNAVAILABLE.

## Likely causes
Wrong Payment address in Checkout configuration, Payment container stopped, or a network problem between the two services.

## Actions
1. Check that the Payment container is running.
2. Check the Payment address configured for Checkout.
3. Check for a recent deployment or configuration change to Checkout.
4. Restore the last working configuration.

## Not this problem
If the trace contains an error span from the Payment service, follow the runbook for charge errors.
