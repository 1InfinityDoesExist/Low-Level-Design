package com.codivora.education.filesystem;

public final class FileNode extends Node {
  private final StringBuilder content = new StringBuilder();

  public FileNode(String name) {
    super(name);
  }

  @Override
  public boolean isDirectory() {
    return false;
  }

  public String read() {
    return content.toString();
  }

  public void write(String data) {
    content.setLength(0);
    content.append(data);
  }

  public void append(String data) {
    content.append(data);
  }

  @Override
  public int size() {
    return content.length();
  }
}
