package com.codivora.education.library.domain;

import java.util.Objects;

public final class Member {
  private final String id;
  private final String name;
  private final Account account;

  public Member(String id, String name, Account account) {
    this.id = Objects.requireNonNull(id, "id");
    this.name = Objects.requireNonNull(name, "name");
    this.account = Objects.requireNonNull(account, "account");
  }

  public String id() {
    return id;
  }

  public String name() {
    return name;
  }

  public Account account() {
    return account;
  }
}
