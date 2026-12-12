# In-Memory File System

A runnable low-level design of an in-memory file system built on the **Composite pattern**.

## Design

- **Composite** — `Node` is the base; `FileNode` (leaf) and `DirectoryNode` (composite, holds
  children) are treated uniformly. Recursive operations like `size()` fall out of the structure.
- **Path resolution** — a path is split into segments and walked one directory at a time;
  resolution fails if an intermediate segment is missing or is a file, not a directory.
- **`mkdir -p`** — walking with `getOrCreateDirectory` creates every intermediate directory.
- **Glob search (Strategy)** — `SearchStrategy` / `GlobSearchStrategy` compiles a glob to a regex;
  `find` runs a DFS over the tree and collects matches.
- **Concurrency fix** — children live in a `ConcurrentHashMap` and are created with atomic
  `computeIfAbsent`, so many threads racing to `mkdir` the same path never create duplicates.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.filesystem.FileSystemApplication
```

## What the demo shows

- **A** — `mkdir -p` creating intermediate directories.
- **B** — create / write / append / read on files.
- **C** — recursive `size` via the Composite tree.
- **D** — glob search (`*.txt`, `*.sh`) as a DFS Strategy.
- **E** — edge cases: missing file, mkdir under a file, delete of a missing path.
- **F** — 8 threads racing to `mkdir` the same path resolve to a single directory (no duplicates).
