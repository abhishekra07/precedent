---
doc_id: rb-payment-charge-errors
type: runbook
service: payment
status: draft
updated_at: "2026-12-27"
---
# Payment service returns errors on charge

## Symptoms
Some or all checkouts fail. The failure rate may be partial, with other orders succeeding.

## How to confirm
- In Jaeger, open a failed checkout trace. A span from the Payment service is present and marked as an error.
- In the Payment service logs, look for errors at the same time as the failed request.

## Likely causes
The request reaches Payment and Payment fails to process the charge. Causes include a defect in the service, a bad recent change or a failing downstream dependency.

## Actions
1. Record the error message and the share of requests failing.
2. Check for a recent deployment or configuration change to Payment.
3. Roll back the change if the errors started with it.
4. Escalate to the Payment owner with a failing trace ID.

## Not this problem
If the trace has no span from the Payment service, follow the runbook for Payment being unreachable.
