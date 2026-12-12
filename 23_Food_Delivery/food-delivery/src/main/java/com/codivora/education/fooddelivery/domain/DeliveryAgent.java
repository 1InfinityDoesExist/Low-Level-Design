package com.codivora.education.fooddelivery.domain;

import java.util.concurrent.atomic.AtomicReference;

public final class DeliveryAgent {
  private final String id;
  private final String name;
  private final double rating;
  private final AtomicReference<AgentStatus> status;
  private volatile Location location;
  private volatile long idleSinceMillis;

  public DeliveryAgent(String id, String name, Location location, double rating) {
    this.id = id;
    this.name = name;
    this.location = location;
    this.rating = rating;
    this.status = new AtomicReference<>(AgentStatus.OFFLINE);
    this.idleSinceMillis = System.currentTimeMillis();
  }

  public String id() {
    return id;
  }

  public String name() {
    return name;
  }

  public double rating() {
    return rating;
  }

  public Location location() {
    return location;
  }

  public AgentStatus status() {
    return status.get();
  }

  public boolean isAvailable() {
    return status.get() == AgentStatus.AVAILABLE;
  }

  public long idleMillis() {
    return System.currentTimeMillis() - idleSinceMillis;
  }

  public void goOnline() {
    status.set(AgentStatus.AVAILABLE);
    idleSinceMillis = System.currentTimeMillis();
  }

  public boolean claim() {
    return status.compareAndSet(AgentStatus.AVAILABLE, AgentStatus.BUSY);
  }

  public void release() {
    status.set(AgentStatus.AVAILABLE);
    idleSinceMillis = System.currentTimeMillis();
  }

  public void moveTo(Location newLocation) {
    this.location = newLocation;
  }
}
