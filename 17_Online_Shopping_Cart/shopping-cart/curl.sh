#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8157

echo "# create a cart (201)"
CART=$(curl -s --request POST "$BASE/carts" \
  --header 'Content-Type: application/json' \
  --data '{"ownerId":"u-1","region":"KARNATAKA"}')
echo "$CART"
CART_ID=$(echo "$CART" | sed -n 's/.*"cartId":"\([^"]*\)".*/\1/p')

echo "# add 3 shirts (Buy-2-Get-1 auto promo kicks in)"
curl -s --request POST "$BASE/carts/$CART_ID/items" \
  --header 'Content-Type: application/json' \
  --data '{"productId":"p-shirt","quantity":3}'; echo

echo "# add 1 jeans"
curl -s --request POST "$BASE/carts/$CART_ID/items" \
  --header 'Content-Type: application/json' \
  --data '{"productId":"p-jeans","quantity":1}'; echo

echo "# apply coupon SAVE10 (stacks in pipeline order, tax last)"
curl -s --request POST "$BASE/carts/$CART_ID/coupons" \
  --header 'Content-Type: application/json' \
  --data '{"code":"SAVE10"}'; echo

echo "# view the priced cart"
curl -s "$BASE/carts/$CART_ID"; echo

echo "# update shirt quantity to 0 -> removes the line"
curl -s --request PUT "$BASE/carts/$CART_ID/items/p-shirt" \
  --header 'Content-Type: application/json' \
  --data '{"quantity":0}'; echo

echo "# checkout with an idempotency key -> Order"
curl -s --request POST "$BASE/carts/$CART_ID/checkout" \
  --header 'Content-Type: application/json' \
  --data '{"idempotencyKey":"idem-777"}'; echo

echo "# replay the SAME checkout key -> same order, no double charge"
curl -s --request POST "$BASE/carts/$CART_ID/checkout" \
  --header 'Content-Type: application/json' \
  --data '{"idempotencyKey":"idem-777"}'; echo

echo "# add an unknown product (400)"
curl -s --request POST "$BASE/carts/$CART_ID/items" \
  --header 'Content-Type: application/json' \
  --data '{"productId":"does-not-exist","quantity":1}'; echo
