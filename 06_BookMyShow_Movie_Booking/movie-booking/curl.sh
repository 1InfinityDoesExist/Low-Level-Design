#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8406

echo "search shows in Mumbai for Dune 2"
curl -s "$BASE/shows?city=Mumbai&movie=Dune%202"
echo

echo "hold seats A1,A2 (write path begins)"
curl -s -X POST "$BASE/bookings/hold" -H 'Content-Type: application/json' \
  -d '{"showId":"show-dune-sat-1930","seatIds":["A1","A2"],"userId":"alice","idempotencyKey":"key-1"}'
echo

echo "retry the SAME hold (idempotency key -> same booking, no double claim)"
curl -s -X POST "$BASE/bookings/hold" -H 'Content-Type: application/json' \
  -d '{"showId":"show-dune-sat-1930","seatIds":["A1","A2"],"userId":"alice","idempotencyKey":"key-1"}'
echo

echo "another user tries A2 (already held) -> 409 conflict"
curl -s -X POST "$BASE/bookings/hold" -H 'Content-Type: application/json' \
  -d '{"showId":"show-dune-sat-1930","seatIds":["A2"],"userId":"bob","idempotencyKey":"key-2"}'
echo
