# Debt Simplification (Splitwise centerpiece algorithm)

The "simplify debts" feature: turn a tangle of who-owes-whom into the fewest settle-up
payments. This is the graded core of the Splitwise interview.

## What it demonstrates
- **Net-out**: `net[u] = (owed to u) - (u owes)`; a chain `A->B->C` collapses because the
  middle party nets to zero and drops out.
- **Greedy max-heap match**: pop the biggest debtor and biggest creditor, settle
  `min(debt, credit)`, re-push the leftover, repeat until the heaps empty.
- **Bound**: at most `N-1` transactions for `N` parties (a spanning tree).
- **Honesty point**: exact minimization is NP-hard (LeetCode 465 optimal account
  balancing); greedy is the accepted near-optimal.
- **Money-correctness**: integer paise behind a `BigDecimal` `Money` value object; nets
  must sum to zero (money is conserved) or the input is rejected.

## Key types
`Money` (paise-backed value object), `RawDebt`, `NetBalance`, `Transaction`,
`DebtSimplifier` (`netFrom`, `simplify`, `simplifyDebts`).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.splitwise.simplify.DebtSimplificationDemo
```
