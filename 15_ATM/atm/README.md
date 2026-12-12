# ATM (LLD)

Runnable module for the ATM deep-dive. It models the transaction-focused **State machine**,
the inventory-constrained **denomination dispenser**, and the **transaction-integrity**
ordering (debit-then-dispense with a compensating reversal) the chapter teaches.

## What it demonstrates
- **State pattern (marquee)**: `ATMState` + `IdleState`, `CardInsertedState`,
  `AuthenticatedState`, `TransactionSelectedState`, `DispensingState`. `AbstractAtmState`
  defaults every action to reject, so illegal transitions (withdraw before PIN) are
  impossible by construction — a new state is a new class, never a `switch` edit.
- **Denomination dispensing**: `GreedyDispenseStrategy` (largest-first, bounded by cassette
  stock, refuse-if-no-exact) and `BoundedDpDispenseStrategy` (the bounded change-making DP
  that solves the greedy-fails case, e.g. 600 from {500x1, 200x3}).
- **Transaction integrity**: `WithdrawTransaction` does debit-then-dispense; a
  `DispenseJamException` after the debit fires a **compensating reversal** (idempotent via
  the tx id) so ledger and cash never disagree. `DispensingState` refuses cancel mid-dispense.
- **Chain of Responsibility**: `WithdrawalHandler` chain runs precise checks — daily limit,
  funds, cash-availability — each throwing its own rejection (funds vs cash are different).
- **Strategy + Factory**: `Transaction` family (`Withdraw`/`Deposit`/`BalanceInquiry`) built
  by `TransactionFactory`; `AuthStrategy`/`PinAuthStrategy` forwards the PIN to the bank
  (never stored on the ATM). **DIP**: `Atm` depends on the `BankService` interface.
- **Money** as `BigDecimal`; the atomic **conditional debit** at the ledger prevents
  overdraw when two ATMs race the same account (concurrency lives at the bank, not the ATM).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.atm.AtmDemo
```
