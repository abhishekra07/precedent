---
doc_id: arch-checkout-path
type: architecture
service: checkout
status: draft
updated_at: "2026-12-27"
---
# Checkout path

## Overview
A customer places an order in the web store. The frontend sends the order to the checkout service, which coordinates the other services and returns the result.

## Services
- Frontend: web application used by the customer. Calls checkout to place an order.
- Checkout: orchestrates the order. Written in Go.
- Payment: charges the customer's card. Written in JavaScript.
- Cart: holds the items selected by the customer.
- Product Catalog: provides product details and prices.
- Currency: converts prices to the customer's currency.
- Shipping: quotes and ships the order.
- Email: sends the order confirmation.

## Order sequence
1. Checkout reads the cart.
2. Checkout fetches product details, converts prices and gets a shipping quote.
3. Checkout calls Payment to charge the card.
4. If the charge succeeds, checkout ships the order, empties the cart and sends the confirmation.

## Dependency on Payment
An order cannot complete without a successful charge. A failure in Payment, or in the connection from Checkout to Payment, appears to the customer as a failed checkout.
