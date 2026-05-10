package com.scheduler.support;

import org.testcontainers.containers.PostgreSQLContainer;

public final class PostgresTestContainer {
  public static final PostgreSQLContainer<?> INSTANCE =
      new PostgreSQLContainer<>("postgres:16-alpine")
          .withDatabaseName("scheduler")
          .withUsername("scheduler")
          .withPassword("scheduler");

  static {
    INSTANCE.start();
  }

  private PostgresTestContainer() {}
}
