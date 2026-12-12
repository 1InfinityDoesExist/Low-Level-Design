# In-Memory File System — Spring Boot Examples

Low-level design of an in-memory file system, demonstrated as a runnable simulation.

## Modules

- `in-memory-file-system` — the full design (Composite `Node`/`File`/`Directory`, path resolution,
  recursive ops, glob-search Strategy, atomic-`mkdir` concurrency fix) with a `main()` demo.

## Build

```
mvn -q -o compile
```

Then run the demo:

```
cd in-memory-file-system
java -cp target/classes com.codivora.education.filesystem.FileSystemApplication
```
