package com.codivora.education.library.config;

import com.codivora.education.library.catalog.Catalog;
import com.codivora.education.library.repo.MemberRegistry;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public final class SeedData implements CommandLineRunner {
  private final Catalog catalog;
  private final MemberRegistry members;

  public SeedData(Catalog catalog, MemberRegistry members) {
    this.catalog = catalog;
    this.members = members;
  }

  @Override
  public void run(String... args) {
    LibrarySeeder.seed(catalog, members);
  }
}
