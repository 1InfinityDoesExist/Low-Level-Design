# Auction System — Spring Boot Examples

Aggregator for the auction LLD. One module:

- **auction-system** — the atomic-bid CAS retry loop (lost-update killer), immutable bid
  history, auction state machine, scheduled timed close with the timestamp law, anti-sniping,
  reserve + buy-now through one atomic gate, Observer alerts, and proxy-bidding duels.

```
mvn -q -o compile
java -cp auction-system/target/classes com.codivora.education.auction.AuctionDemo
```
