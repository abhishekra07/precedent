---
doc_id: arch-checkout-path
type: architecture
service: checkout
status: draft
updated_at: "2026-12-30"
---
# Checkout path

## Checkout request flow
A browser order goes through frontend-proxy to frontend, which calls PlaceOrder on the checkout service over gRPC.

## Checkout order sequence
1. Checkout reads the cart, fetches product details, converts currency and gets a shipping quote.
2. Checkout calls Charge on the payment service over gRPC.
3. Only if the charge succeeds, checkout ships the order, empties the cart and sends the confirmation email.

## Checkout services and dependencies
Checkout depends on cart, product-catalog, currency, shipping, payment and email. An order cannot complete without a successful charge.

## Reading a healthy checkout trace
The browser request returns status 200. Under checkout's Charge call there is a payment span with the attribute demo.payment.charged set to true, followed by calls to shipping, cart and email.

## How checkout errors propagate
An error is wrapped at each layer as it travels upwards. Checkout reports "could not charge the card" and frontend reports "13 INTERNAL: failed to charge card". The innermost message is the one that identifies the cause.
