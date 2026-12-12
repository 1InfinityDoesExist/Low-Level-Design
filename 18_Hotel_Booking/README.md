# Hotel Booking — Spring Boot Examples

Aggregator for the Hotel Booking LLD deep-dive.

- **hotel-booking** — half-open `DateRange` overlap, per-type availability with an atomic
  all-or-nothing per-night claim, overbooking margin, booking state machine with hold
  timeout, and pluggable pricing/cancellation strategies.

```
mvn -q -o compile
java -cp hotel-booking/target/classes com.codivora.education.hotel.HotelDemo
```
