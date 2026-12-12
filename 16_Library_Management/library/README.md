# Library Management (LLD)

Runnable Spring Boot module for the Library Management deep-dive. Its crux is the
**Book (catalog title) vs BookCopy (physical, borrowable item)** split — loans reference a
copy, reservations queue on a title — and everything else hangs off that.

## What it demonstrates
- **Book(1) -> BookCopy(N)** with a copy **status state machine** (`AVAILABLE`, `LOANED`,
  `RESERVED`, `LOST`) whose transitions are guarded; illegal moves throw.
- **Atomic last-copy allocation**: `BookCopy.claim()` is a `compareAndSet` on the status, so
  when two members race the last copy exactly one wins and the loser reserves.
- **Reservations**: a FIFO queue on the `Book` (title). On return, a waiting title hands the
  copy to the **front waiter** (`RESERVED`, held) instead of the shelf — the **Observer**
  (`ReturnEventPublisher` -> `NotificationListener` + `AuditListener`) notifies them.
- **Fines as a Strategy**: `FineStrategy` with `FlatPerDayFineStrategy` and
  `CappedFineStrategy` (grace + cap), `BigDecimal` money — swap policy without touching
  checkout (OCP/DIP).
- **Search** via a small **inverted index** in `Catalog` (author/title-word -> books), O(1)
  lookup instead of a scan. **Renew** refused when reserved or over the limit. **Lost**
  copy -> `LOST` + replacement charge; the title is untouched. Borrow/fine limits block
  checkout.
- **Layers**: `controller` -> `LendingService` -> `Catalog`/repositories/`domain`, DTO
  records, `@Valid`, `@RestControllerAdvice`. `LoanFactory` (Factory), single `Catalog`
  (Singleton registry).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.library.LibraryDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `POST /library/checkout`, `POST /library/return`, `POST /library/reserve`,
`POST /library/renew/{loanId}`, `POST /library/lost/{loanId}`, `GET /library/search`,
`GET /library/members/{id}`.
