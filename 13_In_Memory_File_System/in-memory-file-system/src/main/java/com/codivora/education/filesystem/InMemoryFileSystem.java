package com.codivora.education.filesystem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class InMemoryFileSystem {
  private final DirectoryNode root = new DirectoryNode("/");

  public void mkdir(String path) {
    DirectoryNode current = root;
    for (String segment : segments(path)) {
      current = current.getOrCreateDirectory(segment);
    }
  }

  public void writeFile(String path, String content) {
    fileForWrite(path).write(content);
  }

  public void appendFile(String path, String content) {
    fileForWrite(path).append(content);
  }

  public String readFile(String path) {
    List<String> parts = segments(path);
    if (parts.isEmpty()) {
      throw new FileSystemException("a file path is required");
    }
    DirectoryNode parent = existingDirectory(parts.subList(0, parts.size() - 1), path);
    Node node = parent.child(parts.get(parts.size() - 1));
    if (node == null || node.isDirectory()) {
      throw new FileSystemException("no such file: " + path);
    }
    return ((FileNode) node).read();
  }

  public List<String> ls(String path) {
    Node node = resolve(path);
    if (node == null) {
      throw new FileSystemException("no such path: " + path);
    }
    if (!node.isDirectory()) {
      return List.of(node.name());
    }
    return new ArrayList<>(((DirectoryNode) node).children().keySet());
  }

  public void delete(String path) {
    List<String> parts = segments(path);
    if (parts.isEmpty()) {
      throw new FileSystemException("cannot delete the root directory");
    }
    DirectoryNode parent = existingDirectory(parts.subList(0, parts.size() - 1), path);
    if (parent.remove(parts.get(parts.size() - 1)) == null) {
      throw new FileSystemException("no such path: " + path);
    }
  }

  public int size(String path) {
    Node node = resolve(path);
    if (node == null) {
      throw new FileSystemException("no such path: " + path);
    }
    return node.size();
  }

  public List<String> find(String glob) {
    SearchStrategy strategy = new GlobSearchStrategy(glob);
    List<String> matches = new ArrayList<>();
    walk(root, "", strategy, matches);
    return matches;
  }

  public DirectoryNode root() {
    return root;
  }

  private FileNode fileForWrite(String path) {
    List<String> parts = segments(path);
    if (parts.isEmpty()) {
      throw new FileSystemException("a file path is required");
    }
    DirectoryNode parent = root;
    for (String segment : parts.subList(0, parts.size() - 1)) {
      parent = parent.getOrCreateDirectory(segment);
    }
    return parent.getOrCreateFile(parts.get(parts.size() - 1));
  }

  private DirectoryNode existingDirectory(List<String> parts, String original) {
    DirectoryNode current = root;
    for (String segment : parts) {
      Node next = current.child(segment);
      if (next == null) {
        throw new FileSystemException("no such directory in path: " + original);
      }
      if (!next.isDirectory()) {
        throw new FileSystemException(
            segment + " is a file, not a directory (in " + original + ")");
      }
      current = (DirectoryNode) next;
    }
    return current;
  }

  private Node resolve(String path) {
    Node current = root;
    for (String segment : segments(path)) {
      if (!current.isDirectory()) {
        return null;
      }
      current = ((DirectoryNode) current).child(segment);
      if (current == null) {
        return null;
      }
    }
    return current;
  }

  private void walk(DirectoryNode dir, String prefix, SearchStrategy strategy, List<String> out) {
    for (Node child : dir.children().values()) {
      String full = prefix + "/" + child.name();
      if (strategy.matches(child.name())) {
        out.add(full);
      }
      if (child.isDirectory()) {
        walk((DirectoryNode) child, full, strategy, out);
      }
    }
  }

  private static List<String> segments(String path) {
    if (path == null) {
      return new ArrayList<>();
    }
    return Arrays.stream(path.split("/"))
        .filter(segment -> !segment.isBlank())
        .collect(Collectors.toList());
  }
}
