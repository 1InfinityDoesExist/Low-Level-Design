# Ride-Sharing Matching — Spring Boot Examples

Aggregator for the ride-matching LLD. One module:

- **ride-matching** — grid spatial index, driver + trip state machines, atomic offer-accept
  claim, sequential offer protocol, and pluggable matching / surge-pricing strategies.

```
mvn -q -o compile
java -cp ride-matching/target/classes com.codivora.education.ridesharing.RideMatchingDemo
```
