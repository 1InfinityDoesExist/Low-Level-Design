package com.codivora.education.filesystem;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public final class DirectoryNode extends Node {
  private final Map<String, Node> children = new ConcurrentHashMap<>();

  public DirectoryNode(String name) {
    super(name);
  }

  @Override
  public boolean isDirectory() {
    return true;
  }

  public DirectoryNode getOrCreateDirectory(String childName) {
    Node existing = children.computeIfAbsent(childName, DirectoryNode::new);
    if (!existing.isDirectory()) {
      throw new FileSystemException(childName + " exists and is a file, not a directory");
    }
    return (DirectoryNode) existing;
  }

  public FileNode getOrCreateFile(String fileName) {
    Node existing = children.computeIfAbsent(fileName, FileNode::new);
    if (existing.isDirectory()) {
      throw new FileSystemException(fileName + " exists and is a directory, not a file");
    }
    return (FileNode) existing;
  }

  public Node child(String childName) {
    return children.get(childName);
  }

  public Node remove(String childName) {
    return children.remove(childName);
  }

  public Map<String, Node> children() {
    return new TreeMap<>(children);
  }

  @Override
  public int size() {
    return children.values().stream().mapToInt(Node::size).sum();
  }
}
