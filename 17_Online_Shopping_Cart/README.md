# Online Shopping Cart — Spring Boot Examples

Aggregator for the Shopping Cart LLD deep-dive.

- **shopping-cart** — Cart/CartItem/Product split, the ordered Strategy pricing
  pipeline (discounts -> shipping -> tax), checkout Facade with atomic stock claim and
  idempotent orders, config-driven rule Factory, and guest-cart merge.

```
mvn -q -o compile
java -cp shopping-cart/target/classes com.codivora.education.cart.CartDemo
```
