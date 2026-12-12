#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8141

echo "# park a car (201, tight-fit-first spot)"
TICKET=$(curl -s --request POST "$BASE/parking/park" \
  --header 'Content-Type: application/json' \
  --data '{"vehicleType":"CAR","plate":"KA01-CAR"}')
echo "$TICKET"
TICKET_ID=$(echo "$TICKET" | sed -n 's/.*"ticketId":"\([^"]*\)".*/\1/p')

echo "# free spots by type"
curl -s "$BASE/parking/status"; echo

echo "# unpark by ticket id (fee by duration)"
curl -s --request POST "$BASE/parking/unpark/$TICKET_ID"; echo

echo "# unpark unknown ticket (404)"
curl -s --request POST "$BASE/parking/unpark/does-not-exist"; echo

echo "# bad request (400, blank plate)"
curl -s --request POST "$BASE/parking/park" \
  --header 'Content-Type: application/json' \
  --data '{"vehicleType":"CAR","plate":""}'; echo
