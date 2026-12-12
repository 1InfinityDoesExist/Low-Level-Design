# Rate Limiter Core (shared Strategy seam)

The one-line interface every algorithm implements, plus the shared config and clock.

## What it provides
- **`RateLimiter`**: `boolean allow(String clientId)` - the Strategy interface. Callers
  depend on this abstraction (DIP), never a concrete algorithm; adding a new algorithm is a
  new class implementing it (OCP), callers untouched.
- **`LimitConfig`**: `permitsPerSecond` (sustained rate), `capacity` (burst / limit /
  queue), `windowMillis` (for the window algorithms), with fail-fast validation.
- **`Clock`**: a monotonic clock abstraction so refill/window math never trusts wall-clock
  jumps. `SystemNanoClock` wraps `System.nanoTime()`; `ManualClock` is advanceable so the
  algorithm demos print deterministic, timestamped allow/deny traces.

The five algorithm modules (`token-bucket`, `leaky-bucket`, `fixed-window`,
`sliding-window-log`, `sliding-window-counter`) each depend on this module and keep
per-client state in a `ConcurrentHashMap` created atomically with `computeIfAbsent`.
