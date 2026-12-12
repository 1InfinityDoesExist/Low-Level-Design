#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8143

echo "# create a group (201) -> capture group id"
GROUP=$(curl -s --request POST "$BASE/groups" \
  --header 'Content-Type: application/json' \
  --data '{"name":"Goa","members":["A","B","C","D"]}')
echo "$GROUP"
GID=$(echo "$GROUP" | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')

echo "# add an EQUAL expense (201): A paid 4000 for all four"
curl -s --request POST "$BASE/groups/$GID/expenses" \
  --header 'Content-Type: application/json' \
  --data '{"idempotencyKey":"t1","description":"Flights","paidBy":"A","amountPaise":400000,"splitType":"EQUAL","participants":["A","B","C","D"]}'; echo

echo "# add a PERCENT expense (201): B paid 1000 split 50/30/20"
curl -s --request POST "$BASE/groups/$GID/expenses" \
  --header 'Content-Type: application/json' \
  --data '{"idempotencyKey":"t2","description":"Stay","paidBy":"B","amountPaise":100000,"splitType":"PERCENT","participants":["A","B","C"],"parts":[50,30,20]}'; echo

echo "# net balances"
curl -s "$BASE/groups/$GID/balances"; echo

echo "# simplified settle-up (<= N-1 transfers)"
curl -s "$BASE/groups/$GID/settlement"; echo

echo "# idempotent retry of t1 (same key -> not double counted)"
curl -s --request POST "$BASE/groups/$GID/expenses" \
  --header 'Content-Type: application/json' \
  --data '{"idempotencyKey":"t1","description":"Flights","paidBy":"A","amountPaise":400000,"splitType":"EQUAL","participants":["A","B","C","D"]}'; echo

echo "# bad EXACT split (400): shares do not sum to the total"
curl -s --request POST "$BASE/groups/$GID/expenses" \
  --header 'Content-Type: application/json' \
  --data '{"idempotencyKey":"bad","description":"x","paidBy":"A","amountPaise":100000,"splitType":"EXACT","participants":["A","B"],"parts":[40000,40000]}'; echo

echo "# unknown group (404)"
curl -s "$BASE/groups/does-not-exist/balances"; echo
