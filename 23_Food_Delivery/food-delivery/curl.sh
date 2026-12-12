#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8163

echo "# place an order (201) — seeded restaurant r1, agents a1/a2/a3 online"
ORDER=$(curl -s --request POST "$BASE/orders" \
  --header 'Content-Type: application/json' \
  --data '{"customerId":"priya","customerName":"Priya","customerLat":19.13,"customerLng":72.88,"restaurantId":"r1","items":[{"itemId":"m1","quantity":2},{"itemId":"m3","quantity":1}]}')
echo "$ORDER"
ID=$(echo "$ORDER" | sed -n 's/.*"orderId":"\([^"]*\)".*/\1/p')

echo "# drive the state machine: accept -> prepare -> assign -> ready -> pickup -> out -> deliver"
curl -s --request POST "$BASE/orders/$ID/accept"; echo
curl -s --request POST "$BASE/orders/$ID/prepare"; echo
curl -s --request POST "$BASE/orders/$ID/assign"; echo
curl -s --request POST "$BASE/orders/$ID/ready"; echo
curl -s --request POST "$BASE/orders/$ID/pickup"; echo
curl -s --request POST "$BASE/orders/$ID/out-for-delivery"; echo
curl -s --request POST "$BASE/orders/$ID/deliver" \
  --header 'Content-Type: application/json' \
  --data '{"distanceKm":3.5,"surgeMultiplier":1.5}'; echo

echo "# track final state + transition history"
curl -s "$BASE/orders/$ID"; echo

echo "# illegal transition after DELIVERED (409)"
curl -s --request POST "$BASE/orders/$ID/prepare"; echo

echo "# item out of stock, then order it (409 items_unavailable)"
curl -s --request POST "$BASE/restaurants/r1/items/m2/availability?available=false"; echo
curl -s --request POST "$BASE/orders" \
  --header 'Content-Type: application/json' \
  --data '{"customerId":"raj","customerName":"Raj","customerLat":19.12,"customerLng":72.87,"restaurantId":"r1","items":[{"itemId":"m2","quantity":1}]}'; echo
