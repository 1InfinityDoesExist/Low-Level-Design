# Library Management — Spring Boot Examples

Aggregator for the Library Management LLD chapter.

## Modules
- `library` — a layered library system built on the Book/BookCopy split: copy-status state
  machine with atomic last-copy allocation, FIFO reservations with return-handoff (Observer),
  fine Strategy (BigDecimal), inverted-index search, and renew/lost/limit rules.

## Build
```
mvn -q -o compile
```
Then see `library/README.md` to run the demo or the REST service.
