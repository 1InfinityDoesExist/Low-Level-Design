# Expense Splitting (Splitwise)

Runnable Spring Boot module for the Splitwise design deep-dive: flexible split types, a
correct paise-accurate balance ledger, idempotent + race-safe expense entry, and settle-up
via the sibling `debt-simplification` module.

## What it demonstrates
- **Strategy + Factory**: `SplitStrategy` with `EqualSplit` / `ExactSplit` / `PercentSplit`
  / `ShareSplit`, selected by `SplitFactory`. Adding a new split type is a new class plus
  one factory line (OCP) - `ExpenseManager` is never touched.
- **The penny problem**: `WeightedAllocator` divides in integer paise and hands the
  leftover paise out by largest-remainder, so shares always sum EXACTLY to the total
  (INR 100 / 3 -> 34/33/33, never 33/33/33).
- **Balance model**: `BalanceSheet` keeps both the net-per-user ledger and the pairwise
  who-owes-whom map; payer credited, participants debited their share, payer's own share
  cancels; nets always sum to zero.
- **Debt simplification**: settle-up delegates to `DebtSimplifier` (net + greedy heap,
  `<= N-1` transfers).
- **Idempotency**: an expense carries a client key; a retry with the same key applies once.
- **Concurrency**: writes to a group are serialized with a per-group `ReentrantLock`
  (the lost-update fix); the demo contrasts it with a naive read-modify-write race.
- **Event sourcing**: expenses are an append-only log; an edit voids the old event, appends
  the corrected one, and re-derives balances.
- **Observer**: `ActivityFeed` and `NotificationService` react to every added expense.

## Patterns
Strategy, Factory, Observer, Singleton (one injected `ExpenseManager` bean guarding the
ledgers).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes:../debt-simplification/target/classes \
  com.codivora.education.splitwise.ExpenseSplittingDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `POST /groups`, `GET /groups/{id}`, `POST /groups/{id}/expenses`,
`PUT /groups/{id}/expenses/{expenseId}`, `GET /groups/{id}/expenses`,
`GET /groups/{id}/balances`, `GET /groups/{id}/settlement`.
