#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8147

echo "# initial status (IDLE, stocked)"
curl -s "$BASE/vending/status"; echo

echo "# insert ₹20 then ₹10 (IDLE -> HAS_MONEY)"
curl -s --request POST "$BASE/vending/money" \
  --header 'Content-Type: application/json' --data '{"denomination":"NOTE_20"}'; echo
curl -s --request POST "$BASE/vending/money" \
  --header 'Content-Type: application/json' --data '{"denomination":"COIN_10"}'; echo

echo "# select A1 Coke ₹25 -> dispense + ₹5 change, back to IDLE"
curl -s --request POST "$BASE/vending/select/A1"; echo

echo "# select A1 while IDLE (409 illegal_transition: insert money first)"
curl -s --request POST "$BASE/vending/select/A1"; echo

echo "# insert ₹10 then select A1 (409 insufficient_funds)"
curl -s --request POST "$BASE/vending/money" \
  --header 'Content-Type: application/json' --data '{"denomination":"COIN_10"}'; echo
curl -s --request POST "$BASE/vending/select/A1"; echo

echo "# cancel -> refund, back to IDLE"
curl -s --request POST "$BASE/vending/cancel"; echo

echo "# bad request (400, invalid denomination)"
curl -s --request POST "$BASE/vending/money" \
  --header 'Content-Type: application/json' --data '{"denomination":"COIN_3"}'; echo
