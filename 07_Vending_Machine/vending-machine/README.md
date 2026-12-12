# Vending Machine (LLD)

Runnable Spring Boot module for the Vending Machine deep-dive. It models the full domain
and demonstrates the **State pattern** plus the coin-change sub-problem and inventory rules
the chapter teaches.

## What it demonstrates
- **State pattern (primary)**: `VendingState` with `IdleState`, `HasMoneyState`,
  `DispensingState`, `SoldOutState`, `OutOfServiceState`. The `VendingMachine` (Context)
  owns the data (balance, `Inventory`, `CoinBank`) and delegates every action to the current
  state. Illegal transitions (e.g. dispense before payment) are impossible by construction.
- **Three gates before a drink drops**: enough money (`InsufficientFundsException`), in stock
  (`OutOfStockException`), and can-make-change (`InsufficientChangeException`, refuse UP FRONT
  and full-refund — never short-change).
- **Change-making Strategy**: `ChangeStrategy` / `GreedyChangeStrategy` over the coin bank,
  with an inventory fallback when a denomination is missing. `CoinChange` shows greedy vs the
  DP minimum on the non-canonical set `[1,3,4]` making 6 (greedy 3 coins, optimal 2).
- **Factory**: `ProductFactory` / `VendingMachineFactory` centralize product and machine
  creation. **Singleton**: one `VendingMachine` bean backs the REST service.
- **Money** as `BigDecimal` fixed to 2 dp (never `double`), atomic check-and-decrement on
  `Slot`, cancel/refund path, sold-out + restock, and `OutOfServiceState` as the open-closed
  proof (new state, zero edits to existing states).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.vendingmachine.VendingMachineDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `POST /vending/money`, `POST /vending/select/{slotCode}`, `POST /vending/cancel`,
`POST /vending/restock/{slotCode}`, `GET /vending/status`.
