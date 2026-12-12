# Food Delivery — Spring Boot Examples

Aggregator for the food-delivery LLD. One module:

- **food-delivery** — order state machine (transitions-as-data + atomic CAS), three-actor
  lifecycle, geo-indexed partner assignment with an atomic claim, composed pricing, item
  availability, and transition-event observers. Ships both a `main()` trace demo and a REST
  service with `curl.sh`.

```
mvn -q -o compile
java -cp food-delivery/target/classes com.codivora.education.fooddelivery.FoodDeliveryDemo
mvn -q -o spring-boot:run   # then ./food-delivery/curl.sh
```
