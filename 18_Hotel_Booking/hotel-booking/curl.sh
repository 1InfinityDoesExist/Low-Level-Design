#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8158

echo "# search availability for a Deluxe over a date range (half-open [in, out))"
curl -s "$BASE/hotel/availability?roomTypeId=deluxe&checkIn=2026-08-12&checkOut=2026-08-15"; echo

echo "# book a Deluxe for the range (201, status HELD) with an idempotency key"
BOOKING=$(curl -s --request POST "$BASE/hotel/bookings" \
  --header 'Content-Type: application/json' \
  --data '{"guestName":"Alice","roomTypeId":"deluxe","checkIn":"2026-08-12","checkOut":"2026-08-15","idempotencyKey":"idem-1"}')
echo "$BOOKING"
BOOKING_ID=$(echo "$BOOKING" | sed -n 's/.*"bookingId":"\([^"]*\)".*/\1/p')

echo "# retry the SAME idempotency key -> same booking, inventory taken once"
curl -s --request POST "$BASE/hotel/bookings" \
  --header 'Content-Type: application/json' \
  --data '{"guestName":"Alice","roomTypeId":"deluxe","checkIn":"2026-08-12","checkOut":"2026-08-15","idempotencyKey":"idem-1"}'; echo

echo "# confirm (pay) the booking -> CONFIRMED"
curl -s --request POST "$BASE/hotel/bookings/$BOOKING_ID/confirm"; echo

echo "# a same-day check-in stay [Aug-15, Aug-18) does NOT clash with the checkout day"
curl -s --request POST "$BASE/hotel/bookings" \
  --header 'Content-Type: application/json' \
  --data '{"guestName":"Bob","roomTypeId":"deluxe","checkIn":"2026-08-15","checkOut":"2026-08-18","idempotencyKey":"idem-2"}'; echo

echo "# cancel the confirmed booking -> refund per policy"
curl -s --request POST "$BASE/hotel/bookings/$BOOKING_ID/cancel"; echo

echo "# book with checkOut before checkIn (400)"
curl -s --request POST "$BASE/hotel/bookings" \
  --header 'Content-Type: application/json' \
  --data '{"guestName":"Bad","roomTypeId":"deluxe","checkIn":"2026-08-15","checkOut":"2026-08-12","idempotencyKey":"idem-3"}'; echo
