package com.codivora.education.filesystem;

import java.util.ArrayList;
import java.util.List;

public final class FileSystemApplication {
  private FileSystemApplication() {}

  public static void main(String[] args) {
    InMemoryFileSystem fs = new InMemoryFileSystem();

    System.out.println("=== A. mkdir -p walks and creates intermediate directories ===");
    fs.mkdir("/usr/local/bin");
    fs.mkdir("/usr/local/share");
    fs.mkdir("/home/alice/projects");
    System.out.println("ls /usr/local -> " + fs.ls("/usr/local"));
    System.out.println("ls /usr       -> " + fs.ls("/usr"));

    System.out.println("\n=== B. create / write / append / read (Composite leaf) ===");
    fs.writeFile("/home/alice/projects/readme.txt", "hello");
    fs.appendFile("/home/alice/projects/readme.txt", " world");
    fs.writeFile("/home/alice/projects/notes.md", "# notes");
    System.out.println(
        "read readme.txt -> '" + fs.readFile("/home/alice/projects/readme.txt") + "'");
    System.out.println("ls /home/alice/projects -> " + fs.ls("/home/alice/projects"));

    System.out.println("\n=== C. recursive size via Composite ===");
    System.out.println("size /home/alice -> " + fs.size("/home/alice") + " bytes");
    System.out.println("size /          -> " + fs.size("/") + " bytes");

    System.out.println("\n=== D. glob search (DFS Strategy) ===");
    fs.writeFile("/usr/local/bin/run.sh", "echo hi");
    System.out.println("find *.txt -> " + fs.find("*.txt"));
    System.out.println("find *.sh  -> " + fs.find("*.sh"));

    System.out.println("\n=== E. edge cases ===");
    tryOp("read missing file", () -> fs.readFile("/nope/missing.txt"));
    tryOp("mkdir under a file", () -> fs.mkdir("/home/alice/projects/readme.txt/sub"));
    tryOp("delete missing path", () -> fs.delete("/home/bob"));
    fs.delete("/home/alice/projects/notes.md");
    System.out.println("after delete notes.md, ls projects -> " + fs.ls("/home/alice/projects"));

    System.out.println("\n=== F. concurrency: 8 threads race to mkdir the same path ===");
    concurrentMkdir(fs);
  }

  private static void tryOp(String label, Runnable op) {
    try {
      op.run();
      System.out.println(label + " -> unexpectedly succeeded");
    } catch (FileSystemException e) {
      System.out.println(label + " -> rejected: " + e.getMessage());
    }
  }

  private static void concurrentMkdir(InMemoryFileSystem fs) {
    List<Thread> threads = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
      threads.add(new Thread(() -> fs.mkdir("/shared/cache/tmp")));
    }
    for (Thread thread : threads) {
      thread.start();
    }
    for (Thread thread : threads) {
      try {
        thread.join();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
    System.out.println(
        "ls /shared/cache -> " + fs.ls("/shared/cache") + " (exactly one 'tmp', no duplicates)");
  }
}
