# ATM — Spring Boot Examples

Aggregator for the ATM LLD chapter.

## Modules
- `atm` — a State-pattern ATM with an inventory-constrained denomination dispenser
  (greedy + bounded DP), debit-then-dispense integrity with a compensating reversal,
  precise rejections (funds vs cash vs daily limit), PIN retry/retain, and a
  conditional-debit ledger.

## Build
```
mvn -q -o compile
```
Then see `atm/README.md` to run the demo.
