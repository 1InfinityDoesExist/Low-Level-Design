package com.codivora.education.lru.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class LruCache<K, V> {
  private final int capacity;
  private final Map<K, Node<K, V>> index = new HashMap<>();
  private final Node<K, V> head = new Node<>(null, null);
  private final Node<K, V> tail = new Node<>(null, null);

  public LruCache(int capacity) {
    if (capacity < 1) {
      throw new IllegalArgumentException("capacity must be >= 1");
    }
    this.capacity = capacity;
    head.next = tail;
    tail.prev = head;
  }

  public Optional<V> get(K key) {
    Node<K, V> node = index.get(key);
    if (node == null) {
      return Optional.empty();
    }
    moveToFront(node);
    return Optional.of(node.value);
  }

  public Optional<K> put(K key, V value) {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(value, "value");
    Node<K, V> existing = index.get(key);
    if (existing != null) {
      existing.value = value;
      moveToFront(existing);
      return Optional.empty();
    }
    Optional<K> evicted = Optional.empty();
    if (index.size() == capacity) {
      Node<K, V> lru = tail.prev;
      unlink(lru);
      index.remove(lru.key);
      evicted = Optional.of(lru.key);
    }
    Node<K, V> node = new Node<>(key, value);
    insertFront(node);
    index.put(key, node);
    return evicted;
  }

  public boolean remove(K key) {
    Node<K, V> node = index.remove(key);
    if (node == null) {
      return false;
    }
    unlink(node);
    return true;
  }

  public boolean containsKey(K key) {
    return index.containsKey(key);
  }

  public int size() {
    return index.size();
  }

  public int capacity() {
    return capacity;
  }

  public List<K> recencyOrder() {
    return Stream.iterate(head.next, node -> node != tail, node -> node.next)
        .map(node -> node.key)
        .collect(Collectors.toCollection(ArrayList::new));
  }

  private void moveToFront(Node<K, V> node) {
    unlink(node);
    insertFront(node);
  }

  private void insertFront(Node<K, V> node) {
    node.next = head.next;
    node.prev = head;
    head.next.prev = node;
    head.next = node;
  }

  private void unlink(Node<K, V> node) {
    node.prev.next = node.next;
    node.next.prev = node.prev;
  }
}
