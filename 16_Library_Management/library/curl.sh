#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8163

echo "# search by author (inverted index)"
curl -s "$BASE/library/search?author=Robert%20C.%20Martin"; echo

echo "# checkout Clean Code for Priya (201, a specific copy)"
LOAN=$(curl -s --request POST "$BASE/library/checkout" \
  --header 'Content-Type: application/json' \
  --data '{"memberId":"m-priya","isbn":"9780132350884"}')
echo "$LOAN"
LOAN_ID=$(echo "$LOAN" | sed -n 's/.*"loanId":"\([^"]*\)".*/\1/p')

echo "# return it 20 days later (late fine, capped strategy)"
curl -s --request POST "$BASE/library/return" \
  --header 'Content-Type: application/json' \
  --data "{\"loanId\":\"$LOAN_ID\",\"returnedOn\":\"2026-12-31\"}"; echo

echo "# reserve Effective Java (single copy) for Sara"
curl -s --request POST "$BASE/library/reserve" \
  --header 'Content-Type: application/json' \
  --data '{"memberId":"m-sara","isbn":"9780134685991"}'; echo

echo "# member account snapshot (active loans + fines owed)"
curl -s "$BASE/library/members/m-priya"; echo

echo "# checkout unknown member (404)"
curl -s --request POST "$BASE/library/checkout" \
  --header 'Content-Type: application/json' \
  --data '{"memberId":"m-nobody","isbn":"9780132350884"}'; echo
