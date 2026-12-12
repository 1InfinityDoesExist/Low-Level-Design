#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8165
KEY="idem-$(date +%s)"

echo "# charge a card (201) with a client-generated idempotency key"
RESP=$(curl -s --request POST "$BASE/payments" \
  --header 'Content-Type: application/json' \
  --data "{\"idempotencyKey\":\"$KEY\",\"merchantId\":\"m1\",\"amount\":500.00,\"currency\":\"INR\",\"method\":\"CARD\",\"methodToken\":\"tok_visa\"}")
echo "$RESP"
ID=$(echo "$RESP" | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')

echo "# retry the SAME idempotency key -> replays the stored result (no double charge)"
curl -s --request POST "$BASE/payments" \
  --header 'Content-Type: application/json' \
  --data "{\"idempotencyKey\":\"$KEY\",\"merchantId\":\"m1\",\"amount\":500.00,\"currency\":\"INR\",\"method\":\"CARD\",\"methodToken\":\"tok_visa\"}"; echo

echo "# track the transaction"
curl -s "$BASE/payments/$ID"; echo

echo "# partial refund of 200"
curl -s --request POST "$BASE/payments/$ID/refund?amount=200.00"; echo

echo "# duplicate webhook (second apply ignored by event id)"
curl -s --request POST "$BASE/webhooks" \
  --header 'Content-Type: application/json' \
  --data "{\"eventId\":\"evt-1\",\"type\":\"payment.refunded\",\"transactionId\":\"$ID\"}"; echo
curl -s --request POST "$BASE/webhooks" \
  --header 'Content-Type: application/json' \
  --data "{\"eventId\":\"evt-1\",\"type\":\"payment.refunded\",\"transactionId\":\"$ID\"}"; echo

echo "# UPI charge routes to Razorpay"
curl -s --request POST "$BASE/payments" \
  --header 'Content-Type: application/json' \
  --data "{\"idempotencyKey\":\"idem-upi-$(date +%s)\",\"merchantId\":\"m1\",\"amount\":300.00,\"currency\":\"INR\",\"method\":\"UPI\",\"methodToken\":\"vpa@bank\"}"; echo

echo "# unknown transaction (404)"
curl -s "$BASE/payments/does-not-exist"; echo
