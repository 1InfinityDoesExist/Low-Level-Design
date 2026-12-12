#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost:8160

echo "# book room R1 for 10:00-11:00 (201)"
M1=$(curl -s --request POST "$BASE/rooms/R1/meetings" \
  --header 'Content-Type: application/json' \
  --data '{"organizer":"alice","start":"2026-03-02T10:00:00","end":"2026-03-02T11:00:00"}')
echo "$M1"
MEETING_ID=$(echo "$M1" | sed -n 's/.*"meetingId":"\([^"]*\)".*/\1/p')

echo "# overlapping 10:30-11:30 on R1 -> conflict (409)"
curl -s --request POST "$BASE/rooms/R1/meetings" \
  --header 'Content-Type: application/json' \
  --data '{"organizer":"bob","start":"2026-03-02T10:30:00","end":"2026-03-02T11:30:00"}'; echo

echo "# back-to-back 11:00-12:00 on R1 -> ok (half-open, no clash)"
curl -s --request POST "$BASE/rooms/R1/meetings" \
  --header 'Content-Type: application/json' \
  --data '{"organizer":"bob","start":"2026-03-02T11:00:00","end":"2026-03-02T12:00:00"}'; echo

echo "# auto-find a room for 6 people + projector, best-fit by capacity"
curl -s --request POST "$BASE/meetings/find-and-book" \
  --header 'Content-Type: application/json' \
  --data '{"organizer":"alice","start":"2026-03-02T14:00:00","end":"2026-03-02T15:00:00","capacity":6,"features":["PROJECTOR"]}'; echo

echo "# which rooms are free 14:00-15:00 for cap 6 + projector?"
curl -s "$BASE/rooms/availability?start=2026-03-02T14:00:00&end=2026-03-02T15:00:00&capacity=6&features=PROJECTOR"; echo

echo "# minimum rooms needed for a set of meetings (LeetCode 253)"
curl -s --request POST "$BASE/meetings/min-rooms" \
  --header 'Content-Type: application/json' \
  --data '{"intervals":[
    {"start":"2026-03-02T01:00:00","end":"2026-03-02T05:00:00"},
    {"start":"2026-03-02T02:00:00","end":"2026-03-02T04:00:00"},
    {"start":"2026-03-02T03:00:00","end":"2026-03-02T08:00:00"},
    {"start":"2026-03-02T06:00:00","end":"2026-03-02T09:00:00"}]}'; echo

echo "# cancel the first meeting (204)"
curl -s -o /dev/null -w "%{http_code}\n" --request DELETE "$BASE/meetings/$MEETING_ID"

echo "# book with end before start (400)"
curl -s --request POST "$BASE/rooms/R1/meetings" \
  --header 'Content-Type: application/json' \
  --data '{"organizer":"bad","start":"2026-03-02T11:00:00","end":"2026-03-02T10:00:00"}'; echo
