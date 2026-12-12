package com.codivora.education.filesystem;

public abstract class Node {
  private final String name;

  protected Node(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("node name is required");
    }
    this.name = name;
  }

  public String name() {
    return name;
  }

  public abstract boolean isDirectory();

  public abstract int size();
}
