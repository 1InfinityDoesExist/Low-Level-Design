#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8148

echo "# publish ORDER_SHIPPED for alice -> EMAIL + SMS + PUSH all SENT"
curl -s --request POST "$BASE/notifications/events" \
  --header 'Content-Type: application/json' \
  --data '{"eventType":"ORDER_SHIPPED","userId":"alice","name":"Alice",
           "email":"alice@shop.com","phone":"+15550001","deviceToken":"d-alice",
           "payload":{"orderId":"A12"}}'; echo

echo "# re-publish same event -> all channels SKIPPED (dedup, mark-before-send)"
curl -s --request POST "$BASE/notifications/events" \
  --header 'Content-Type: application/json' \
  --data '{"eventType":"ORDER_SHIPPED","userId":"alice","name":"Alice",
           "email":"alice@shop.com","phone":"+15550001","deviceToken":"d-alice",
           "payload":{"orderId":"A12"}}'; echo

echo "# bob opts out of SMS"
curl -s --request POST "$BASE/notifications/preferences" \
  --header 'Content-Type: application/json' \
  --data '{"userId":"bob","enabledChannels":["EMAIL","PUSH"]}'; echo

echo "# publish for bob -> SMS SKIPPED, EMAIL + PUSH SENT"
curl -s --request POST "$BASE/notifications/events" \
  --header 'Content-Type: application/json' \
  --data '{"eventType":"ORDER_SHIPPED","userId":"bob","name":"Bob",
           "email":"bob@shop.com","phone":"+15550002","deviceToken":"d-bob",
           "payload":{"orderId":"B7"}}'; echo

echo "# OTP for a user with no phone -> SMS dead-lettered (permanent failure)"
curl -s --request POST "$BASE/notifications/events" \
  --header 'Content-Type: application/json' \
  --data '{"eventType":"OTP_REQUESTED","userId":"dan","name":"Dan",
           "email":"dan@shop.com","phone":"","payload":{"code":"482913"}}'; echo

echo "# delivery log and dead-letter queue"
curl -s "$BASE/notifications/deliveries"; echo
curl -s "$BASE/notifications/dead-letters"; echo

echo "# bad request (400, missing eventType)"
curl -s --request POST "$BASE/notifications/events" \
  --header 'Content-Type: application/json' \
  --data '{"userId":"x"}'; echo
