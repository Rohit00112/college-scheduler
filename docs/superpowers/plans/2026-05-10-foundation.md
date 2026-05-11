# College Scheduler — Slice 1: Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a deployable Spring Boot 3.4 service with Postgres + Flyway, JWT auth (rotating refresh), 5-role RBAC, admin-only user CRUD, RFC-7807 errors, OpenAPI, Docker, and CI.

**Architecture:** Single stateless Spring Boot service. Feature-sliced packages (`auth`, `user`, `common`). JWT access (15m) + opaque refresh (7d, SHA-256 hashed in DB, rotated on use). Postgres via JPA + Flyway. Tested with Testcontainers.

**Tech Stack:** Java 21, Spring Boot 3.4, Spring Security 6, jjwt 0.12, Spring Data JPA, Hibernate 6, Postgres 16, Flyway, MapStruct, springdoc-openapi 2, Maven, JUnit 5, AssertJ, MockMvc, Testcontainers, GitHub Actions.

**Spec:** `docs/superpowers/specs/2026-05-10-foundation-design.md`

---

## File Structure

```
college-scheduler/
├── pom.xml                                     # T2
├── mvnw, mvnw.cmd, .mvn/                       # T1
├── Dockerfile                                  # T22
├── docker-compose.yml                          # T5
├── .github/workflows/ci.yml                    # T23
├── README.md                                   # T24
├── src/main/java/com/scheduler/
│   ├── SchedulerApp.java                       # T4
│   ├── common/
│   │   ├── config/
│   │   │   ├── SecurityConfig.java             # T12
│   │   │   ├── CorsConfig.java                 # T12
│   │   │   ├── OpenApiConfig.java              # T21
│   │   │   └── JwtSecretValidator.java         # T10
│   │   ├── error/
│   │   │   ├── GlobalExceptionHandler.java     # T13
│   │   │   ├── ApiError.java                   # T13
│   │   │   └── ProblemDetailFactory.java       # T13
│   │   ├── security/
│   │   │   ├── JwtService.java                 # T10
│   │   │   ├── JwtAuthFilter.java              # T11
│   │   │   ├── UserPrincipal.java              # T11
│   │   │   └── CurrentUser.java                # T11
│   │   └── web/
│   │       ├── PageResponse.java               # T19
│   │       ├── StrongPassword.java             # T14
│   │       └── StrongPasswordValidator.java    # T14
│   ├── auth/
│   │   ├── AuthController.java                 # T15,T16,T17,T18
│   │   ├── AuthService.java                    # T15
│   │   ├── RefreshTokenService.java            # T16
│   │   ├── dto/
│   │   │   ├── LoginRequest.java               # T15
│   │   │   ├── RefreshRequest.java             # T16
│   │   │   ├── TokenResponse.java              # T15
│   │   │   └── MeResponse.java                 # T18
│   │   ├── entity/RefreshToken.java            # T9
│   │   └── repo/RefreshTokenRepository.java    # T9
│   └── user/
│       ├── UserController.java                 # T19,T20
│       ├── UserService.java                    # T19,T20
│       ├── dto/
│       │   ├── CreateUserRequest.java          # T19
│       │   ├── UpdateUserRequest.java          # T19
│       │   ├── UserResponse.java               # T19
│       │   ├── AssignRolesRequest.java         # T20
│       │   └── ResetPasswordRequest.java       # T20
│       ├── entity/{User.java,Role.java}        # T8
│       ├── mapper/UserMapper.java              # T19
│       └── repo/{UserRepository.java,RoleRepository.java} # T8
├── src/main/resources/
│   ├── application.yml                         # T3
│   ├── application-dev.yml                     # T3
│   ├── application-prod.yml                    # T3
│   └── db/migration/
│       ├── V0__extensions.sql                  # T6
│       ├── V1__init.sql                        # T6
│       └── V2__seed_roles_and_admin.sql        # T7
└── src/test/java/com/scheduler/
    ├── auth/{AuthFlowIT.java,JwtServiceTest.java,RefreshRotationIT.java} # T10,T15,T16,T17
    ├── user/UserAdminIT.java                   # T19,T20
    ├── common/GlobalExceptionHandlerTest.java  # T13
    ├── support/PostgresTestContainer.java      # T6
    └── support/IntegrationTestBase.java        # T6
```

---

## Task 1: Initialize repo + Maven wrapper

**Files:**
- Create: `.gitignore`
- Create: `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`

- [ ] **Step 1: Init git repo**

```bash
cd /Users/sujansubedi/dev/college-scheduler
git init
git branch -M main
```

- [ ] **Step 2: Write `.gitignore`**

```gitignore
target/
.idea/
*.iml
.vscode/
.DS_Store
*.log
.env
.env.*
!.env.example
HELP.md
```

- [ ] **Step 3: Generate Maven wrapper**

Run: `mvn -N io.takari:maven:wrapper -Dmaven=3.9.9` (or download from `https://maven.apache.org/wrapper/`)

If `mvn` unavailable locally: `curl -L https://github.com/takari/maven-wrapper/archive/refs/tags/maven-wrapper-3.3.2.tar.gz | tar xz` then copy `mvnw`, `mvnw.cmd`, `.mvn/` from extracted folder.

Expected files exist: `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`. `chmod +x mvnw`.

- [ ] **Step 4: Commit**

```bash
git add .gitignore mvnw mvnw.cmd .mvn/
git commit -m "chore: init repo with maven wrapper"
```

---

## Task 2: Write `pom.xml`

**Files:**
- Create: `pom.xml`

- [ ] **Step 1: Write pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.4.0</version>
    <relativePath/>
  </parent>

  <groupId>com.scheduler</groupId>
  <artifactId>scheduler</artifactId>
  <version>0.1.0-SNAPSHOT</version>
  <name>college-scheduler</name>

  <properties>
    <java.version>21</java.version>
    <jjwt.version>0.12.6</jjwt.version>
    <mapstruct.version>1.6.3</mapstruct.version>
    <springdoc.version>2.6.0</springdoc.version>
    <testcontainers.version>1.20.4</testcontainers.version>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-database-postgresql</artifactId>
    </dependency>
    <dependency>
      <groupId>org.postgresql</groupId>
      <artifactId>postgresql</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-api</artifactId>
      <version>${jjwt.version}</version>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-impl</artifactId>
      <version>${jjwt.version}</version>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt-jackson</artifactId>
      <version>${jjwt.version}</version>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.mapstruct</groupId>
      <artifactId>mapstruct</artifactId>
      <version>${mapstruct.version}</version>
    </dependency>
    <dependency>
      <groupId>org.springdoc</groupId>
      <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
      <version>${springdoc.version}</version>
    </dependency>

    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.security</groupId>
      <artifactId>spring-security-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.testcontainers</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>${testcontainers.version}</version>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.testcontainers</groupId>
      <artifactId>postgresql</artifactId>
      <version>${testcontainers.version}</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <configuration>
          <source>21</source>
          <target>21</target>
          <annotationProcessorPaths>
            <path>
              <groupId>org.mapstruct</groupId>
              <artifactId>mapstruct-processor</artifactId>
              <version>${mapstruct.version}</version>
            </path>
          </annotationProcessorPaths>
          <compilerArgs>
            <arg>-parameters</arg>
          </compilerArgs>
        </configuration>
      </plugin>
      <plugin>
        <groupId>com.diffplug.spotless</groupId>
        <artifactId>spotless-maven-plugin</artifactId>
        <version>2.43.0</version>
        <configuration>
          <java>
            <googleJavaFormat>
              <version>1.24.0</version>
              <style>GOOGLE</style>
            </googleJavaFormat>
            <removeUnusedImports/>
          </java>
        </configuration>
      </plugin>
    </plugins>
  </build>
</project>
```

- [ ] **Step 2: Verify build**

Run: `./mvnw -B -q -DskipTests package`
Expected: BUILD SUCCESS. (App won't run yet — no main class — that is fine.)

If failure for missing main class: ignore at this step, T4 adds it. To force success here add `<mainClass>com.scheduler.SchedulerApp</mainClass>` already (file added in T4).

- [ ] **Step 3: Commit**

```bash
git add pom.xml
git commit -m "build: add pom with spring-boot 3.4, jjwt, jpa, flyway"
```

---

## Task 3: Application config

**Files:**
- Create: `src/main/resources/application.yml`
- Create: `src/main/resources/application-dev.yml`
- Create: `src/main/resources/application-prod.yml`

- [ ] **Step 1: Write `application.yml`**

```yaml
spring:
  application:
    name: scheduler
  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false
    properties:
      hibernate.jdbc.time_zone: UTC
  flyway:
    enabled: true
    baseline-on-migrate: false
    placeholders:
      admin.email: ${BOOTSTRAP_ADMIN_EMAIL:admin@local}
      admin.password.hash: ${BOOTSTRAP_ADMIN_PASSWORD_HASH:}
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}

server:
  port: 8080
  error:
    include-message: never
    include-binding-errors: never

management:
  endpoints:
    web:
      exposure:
        include: health
  endpoint:
    health:
      show-details: never

springdoc:
  swagger-ui:
    path: /swagger-ui.html

app:
  jwt:
    secret: ${APP_JWT_SECRET}
    access-ttl: PT15M
    refresh-ttl: P7D
    issuer: scheduler
  cors:
    allowed-origins: ${APP_CORS_ALLOWED_ORIGINS:http://localhost:4200}
```

- [ ] **Step 2: Write `application-dev.yml`**

```yaml
logging:
  level:
    com.scheduler: DEBUG
    org.springframework.security: DEBUG
```

- [ ] **Step 3: Write `application-prod.yml`**

```yaml
logging:
  level:
    com.scheduler: INFO
server:
  error:
    include-stacktrace: never
```

- [ ] **Step 4: Commit**

```bash
git add src/main/resources/application*.yml
git commit -m "config: add application yml + dev/prod profiles"
```

---

## Task 4: Main class + smoke test

**Files:**
- Create: `src/main/java/com/scheduler/SchedulerApp.java`
- Create: `src/test/java/com/scheduler/SchedulerAppTest.java`

- [ ] **Step 1: Write failing context-load test**

```java
package com.scheduler;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SchedulerAppTest {
  @Test
  void contextLoads() {}
}
```

- [ ] **Step 2: Run test (will fail)**

Run: `./mvnw -B -q test -Dtest=SchedulerAppTest`
Expected: FAIL — no main class / no datasource.

- [ ] **Step 3: Add main class**

```java
package com.scheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SchedulerApp {
  public static void main(String[] args) {
    SpringApplication.run(SchedulerApp.class, args);
  }
}
```

- [ ] **Step 4: Add `application-test.yml`** (`src/test/resources/application-test.yml`)

```yaml
spring:
  flyway:
    enabled: false
  datasource:
    url: jdbc:h2:mem:smoke;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: none
app:
  jwt:
    secret: 0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef
```

Add H2 dep (test-scope) to `pom.xml`:
```xml
<dependency>
  <groupId>com.h2database</groupId>
  <artifactId>h2</artifactId>
  <scope>test</scope>
</dependency>
```

Note: this smoke profile only loads context. Real integration tests (T6+) use Testcontainers.

- [ ] **Step 5: Run test**

Run: `./mvnw -B -q test -Dtest=SchedulerAppTest`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/scheduler/SchedulerApp.java \
        src/test/java/com/scheduler/SchedulerAppTest.java \
        src/test/resources/application-test.yml \
        pom.xml
git commit -m "feat: add SpringBootApplication entry + smoke context test"
```

---

## Task 5: docker-compose for local Postgres

**Files:**
- Create: `docker-compose.yml`
- Create: `.env.example`

- [ ] **Step 1: Write `docker-compose.yml`**

```yaml
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: scheduler
      POSTGRES_USER: scheduler
      POSTGRES_PASSWORD: scheduler
    ports: ["5432:5432"]
    volumes: [pgdata:/var/lib/postgresql/data]
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U scheduler -d scheduler"]
      interval: 5s
      timeout: 3s
      retries: 10

  app:
    build: .
    depends_on:
      postgres:
        condition: service_healthy
    environment:
      SPRING_PROFILES_ACTIVE: dev
      DB_URL: jdbc:postgresql://postgres:5432/scheduler
      DB_USER: scheduler
      DB_PASSWORD: scheduler
      APP_JWT_SECRET: ${APP_JWT_SECRET}
      BOOTSTRAP_ADMIN_EMAIL: ${BOOTSTRAP_ADMIN_EMAIL:-admin@local}
      BOOTSTRAP_ADMIN_PASSWORD_HASH: ${BOOTSTRAP_ADMIN_PASSWORD_HASH}
    ports: ["8080:8080"]

volumes:
  pgdata:
```

- [ ] **Step 2: Write `.env.example`**

```bash
# 32+ random bytes hex; generate: openssl rand -hex 32
APP_JWT_SECRET=replace-with-openssl-rand-hex-32

# Email of seeded super admin
BOOTSTRAP_ADMIN_EMAIL=admin@local

# BCrypt-12 hash; generate via:
#   docker run --rm epicsoft/bcrypt-cli "yourPassword" 12
# or any BCrypt utility. Must be 60 chars starting with $2a$ / $2b$.
BOOTSTRAP_ADMIN_PASSWORD_HASH=
```

- [ ] **Step 3: Commit**

```bash
git add docker-compose.yml .env.example
git commit -m "infra: add docker-compose with postgres 16 + app service"
```

---

## Task 6: Migration V0 + V1 + integration test base

**Files:**
- Create: `src/main/resources/db/migration/V0__extensions.sql`
- Create: `src/main/resources/db/migration/V1__init.sql`
- Create: `src/test/java/com/scheduler/support/PostgresTestContainer.java`
- Create: `src/test/java/com/scheduler/support/IntegrationTestBase.java`
- Create: `src/test/java/com/scheduler/support/MigrationsIT.java`

- [ ] **Step 1: Write failing migration test**

```java
package com.scheduler.support;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class MigrationsIT extends IntegrationTestBase {
  @Autowired DataSource ds;

  @Test
  void schemaHasUsersAndRolesAndRefreshTokens() {
    var jdbc = new JdbcTemplate(ds);
    var tables = jdbc.queryForList(
        "SELECT table_name FROM information_schema.tables WHERE table_schema='public'",
        String.class);
    assertThat(tables).contains("users", "roles", "user_roles", "refresh_tokens");
  }
}
```

- [ ] **Step 2: Write `PostgresTestContainer.java`**

```java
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
```

- [ ] **Step 3: Write `IntegrationTestBase.java`**

```java
package com.scheduler.support;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class IntegrationTestBase {
  @DynamicPropertySource
  static void props(DynamicPropertyRegistry r) {
    var pg = PostgresTestContainer.INSTANCE;
    r.add("spring.datasource.url", pg::getJdbcUrl);
    r.add("spring.datasource.username", pg::getUsername);
    r.add("spring.datasource.password", pg::getPassword);
    r.add("spring.flyway.enabled", () -> "true");
    r.add("spring.flyway.placeholders.admin\\.email", () -> "admin@test");
    r.add(
        "spring.flyway.placeholders.admin\\.password\\.hash",
        () -> "$2a$12$abcdefghijklmnopqrstuvwxyz012345abcdefghijklmnopqrstuvwx");
    r.add(
        "app.jwt.secret",
        () -> "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
  }
}
```

- [ ] **Step 4: Run test (will fail)**

Run: `./mvnw -B -q test -Dtest=MigrationsIT`
Expected: FAIL — Flyway finds no migrations or schema empty.

- [ ] **Step 5: Write `V0__extensions.sql`**

```sql
CREATE EXTENSION IF NOT EXISTS citext;
```

- [ ] **Step 6: Write `V1__init.sql`**

```sql
CREATE TABLE users (
  id            BIGSERIAL PRIMARY KEY,
  email         CITEXT UNIQUE NOT NULL,
  password_hash VARCHAR(72) NOT NULL,
  full_name     VARCHAR(120) NOT NULL,
  active        BOOLEAN NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE roles (
  id   SMALLSERIAL PRIMARY KEY,
  code VARCHAR(32) UNIQUE NOT NULL
);

CREATE TABLE user_roles (
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id SMALLINT NOT NULL REFERENCES roles(id),
  PRIMARY KEY (user_id, role_id)
);

CREATE TABLE refresh_tokens (
  id         BIGSERIAL PRIMARY KEY,
  user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token_hash CHAR(64) UNIQUE NOT NULL,
  expires_at TIMESTAMPTZ NOT NULL,
  revoked_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  user_agent VARCHAR(255),
  ip         INET
);
CREATE INDEX idx_refresh_user    ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_expires ON refresh_tokens(expires_at);
```

- [ ] **Step 7: Run test (still fails — V2 not present, but migration should pass; placeholder hash filler used)**

V2 referenced by hash placeholder runs in T7. For now `MigrationsIT` passes if V0+V1 apply.
Run: `./mvnw -B -q test -Dtest=MigrationsIT`
Expected: PASS (Flyway applies V0+V1; tables exist).

- [ ] **Step 8: Commit**

```bash
git add src/main/resources/db/migration/V0__extensions.sql \
        src/main/resources/db/migration/V1__init.sql \
        src/test/java/com/scheduler/support/PostgresTestContainer.java \
        src/test/java/com/scheduler/support/IntegrationTestBase.java \
        src/test/java/com/scheduler/support/MigrationsIT.java
git commit -m "db: add V0 citext + V1 init schema; integration test base"
```

---

## Task 7: Migration V2 — seed roles + super admin

**Files:**
- Create: `src/main/resources/db/migration/V2__seed_roles_and_admin.sql`
- Create: `src/test/java/com/scheduler/support/SeedDataIT.java`

- [ ] **Step 1: Write failing seed test**

```java
package com.scheduler.support;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class SeedDataIT extends IntegrationTestBase {
  @Autowired DataSource ds;

  @Test
  void rolesSeededAndSuperAdminExists() {
    var jdbc = new JdbcTemplate(ds);
    var roles = jdbc.queryForList("SELECT code FROM roles ORDER BY code", String.class);
    assertThat(roles)
        .containsExactly("FACULTY", "HOD", "SCHEDULER", "STUDENT", "SUPER_ADMIN");

    var adminCount =
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM users u "
                + "JOIN user_roles ur ON ur.user_id = u.id "
                + "JOIN roles r ON r.id = ur.role_id "
                + "WHERE r.code = 'SUPER_ADMIN'",
            Integer.class);
    assertThat(adminCount).isEqualTo(1);
  }
}
```

- [ ] **Step 2: Run test (fails)**

Run: `./mvnw -B -q test -Dtest=SeedDataIT`
Expected: FAIL — no rows in `roles`.

- [ ] **Step 3: Write `V2__seed_roles_and_admin.sql`**

```sql
INSERT INTO roles(code) VALUES
  ('SUPER_ADMIN'),('SCHEDULER'),('FACULTY'),('HOD'),('STUDENT');

INSERT INTO users(email, password_hash, full_name)
VALUES ('${admin.email}', '${admin.password.hash}', 'Super Admin');

INSERT INTO user_roles(user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.email = '${admin.email}' AND r.code = 'SUPER_ADMIN';
```

- [ ] **Step 4: Run test**

Run: `./mvnw -B -q test -Dtest=SeedDataIT`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/resources/db/migration/V2__seed_roles_and_admin.sql \
        src/test/java/com/scheduler/support/SeedDataIT.java
git commit -m "db: V2 seed 5 roles + super-admin user via flyway placeholders"
```

---

## Task 8: User + Role entities + repos

**Files:**
- Create: `src/main/java/com/scheduler/user/entity/User.java`
- Create: `src/main/java/com/scheduler/user/entity/Role.java`
- Create: `src/main/java/com/scheduler/user/repo/UserRepository.java`
- Create: `src/main/java/com/scheduler/user/repo/RoleRepository.java`
- Create: `src/test/java/com/scheduler/user/UserRepositoryIT.java`

- [ ] **Step 1: Write failing repo test**

```java
package com.scheduler.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.scheduler.support.IntegrationTestBase;
import com.scheduler.user.repo.RoleRepository;
import com.scheduler.user.repo.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class UserRepositoryIT extends IntegrationTestBase {
  @Autowired UserRepository users;
  @Autowired RoleRepository roles;

  @Test
  void seedAdminLoadsWithRole() {
    var admin = users.findByEmail("admin@test").orElseThrow();
    assertThat(admin.getFullName()).isEqualTo("Super Admin");
    assertThat(admin.isActive()).isTrue();
    assertThat(admin.getRoles()).extracting("code").contains("SUPER_ADMIN");
  }

  @Test
  void allFiveRolesPresent() {
    assertThat(roles.findAll())
        .extracting("code")
        .containsExactlyInAnyOrder("SUPER_ADMIN", "SCHEDULER", "FACULTY", "HOD", "STUDENT");
  }
}
```

- [ ] **Step 2: Run test (fails — entities don't exist)**

Run: `./mvnw -B -q test -Dtest=UserRepositoryIT`
Expected: FAIL — compile errors.

- [ ] **Step 3: Write `Role.java`**

```java
package com.scheduler.user.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "roles")
public class Role {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Short id;

  @Column(nullable = false, unique = true, length = 32)
  private String code;

  protected Role() {}

  public Short getId() { return id; }
  public String getCode() { return code; }

  @Override public boolean equals(Object o) {
    return o instanceof Role r && Objects.equals(id, r.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
```

- [ ] **Step 4: Write `User.java`**

```java
package com.scheduler.user.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(name = "password_hash", nullable = false, length = 72)
  private String passwordHash;

  @Column(name = "full_name", nullable = false, length = 120)
  private String fullName;

  @Column(nullable = false)
  private boolean active = true;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(
      name = "user_roles",
      joinColumns = @JoinColumn(name = "user_id"),
      inverseJoinColumns = @JoinColumn(name = "role_id"))
  private Set<Role> roles = new HashSet<>();

  protected User() {}

  public User(String email, String passwordHash, String fullName) {
    this.email = email;
    this.passwordHash = passwordHash;
    this.fullName = fullName;
  }

  @PrePersist
  void onCreate() {
    var now = OffsetDateTime.now();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = OffsetDateTime.now();
  }

  public Long getId() { return id; }
  public String getEmail() { return email; }
  public void setEmail(String e) { this.email = e; }
  public String getPasswordHash() { return passwordHash; }
  public void setPasswordHash(String h) { this.passwordHash = h; }
  public String getFullName() { return fullName; }
  public void setFullName(String n) { this.fullName = n; }
  public boolean isActive() { return active; }
  public void setActive(boolean a) { this.active = a; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public OffsetDateTime getUpdatedAt() { return updatedAt; }
  public Set<Role> getRoles() { return roles; }
  public void setRoles(Set<Role> r) { this.roles = r; }

  @Override public boolean equals(Object o) {
    return o instanceof User u && Objects.equals(id, u.id);
  }
  @Override public int hashCode() { return Objects.hashCode(id); }
}
```

- [ ] **Step 5: Write `RoleRepository.java`**

```java
package com.scheduler.user.repo;

import com.scheduler.user.entity.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Short> {
  Optional<Role> findByCode(String code);
  List<Role> findByCodeIn(List<String> codes);
}
```

- [ ] **Step 6: Write `UserRepository.java`**

```java
package com.scheduler.user.repo;

import com.scheduler.user.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String email);
  boolean existsByEmail(String email);

  @Query("""
      SELECT u FROM User u
      WHERE (:q IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%')))
      """)
  Page<User> search(String q, Pageable pageable);
}
```

- [ ] **Step 7: Run test**

Run: `./mvnw -B -q test -Dtest=UserRepositoryIT`
Expected: PASS.

- [ ] **Step 8: Commit**

```bash
git add src/main/java/com/scheduler/user/ \
        src/test/java/com/scheduler/user/UserRepositoryIT.java
git commit -m "feat(user): User+Role entities, repositories, search query"
```

---

## Task 9: RefreshToken entity + repo

**Files:**
- Create: `src/main/java/com/scheduler/auth/entity/RefreshToken.java`
- Create: `src/main/java/com/scheduler/auth/repo/RefreshTokenRepository.java`
- Create: `src/test/java/com/scheduler/auth/RefreshTokenRepositoryIT.java`

- [ ] **Step 1: Write failing test**

```java
package com.scheduler.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.scheduler.auth.entity.RefreshToken;
import com.scheduler.auth.repo.RefreshTokenRepository;
import com.scheduler.support.IntegrationTestBase;
import com.scheduler.user.repo.UserRepository;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class RefreshTokenRepositoryIT extends IntegrationTestBase {
  @Autowired RefreshTokenRepository repo;
  @Autowired UserRepository users;

  @Test
  void persistAndLookupByHash() {
    var admin = users.findByEmail("admin@test").orElseThrow();
    var rt = new RefreshToken();
    rt.setUserId(admin.getId());
    rt.setTokenHash("a".repeat(64));
    rt.setExpiresAt(OffsetDateTime.now().plusDays(7));
    repo.save(rt);

    var found = repo.findByTokenHashAndRevokedAtIsNull("a".repeat(64));
    assertThat(found).isPresent();
    assertThat(found.get().getUserId()).isEqualTo(admin.getId());
  }
}
```

- [ ] **Step 2: Run (fails)**

Run: `./mvnw -B -q test -Dtest=RefreshTokenRepositoryIT`
Expected: FAIL — class missing.

- [ ] **Step 3: Write `RefreshToken.java`**

```java
package com.scheduler.auth.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Column(name = "token_hash", nullable = false, unique = true, length = 64)
  private String tokenHash;

  @Column(name = "expires_at", nullable = false)
  private OffsetDateTime expiresAt;

  @Column(name = "revoked_at")
  private OffsetDateTime revokedAt;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "user_agent", length = 255)
  private String userAgent;

  @Column(columnDefinition = "inet")
  private String ip;

  @PrePersist
  void onCreate() {
    if (createdAt == null) createdAt = OffsetDateTime.now();
  }

  public Long getId() { return id; }
  public Long getUserId() { return userId; }
  public void setUserId(Long u) { this.userId = u; }
  public String getTokenHash() { return tokenHash; }
  public void setTokenHash(String h) { this.tokenHash = h; }
  public OffsetDateTime getExpiresAt() { return expiresAt; }
  public void setExpiresAt(OffsetDateTime e) { this.expiresAt = e; }
  public OffsetDateTime getRevokedAt() { return revokedAt; }
  public void setRevokedAt(OffsetDateTime r) { this.revokedAt = r; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public String getUserAgent() { return userAgent; }
  public void setUserAgent(String ua) { this.userAgent = ua; }
  public String getIp() { return ip; }
  public void setIp(String ip) { this.ip = ip; }
}
```

- [ ] **Step 4: Write `RefreshTokenRepository.java`**

```java
package com.scheduler.auth.repo;

import com.scheduler.auth.entity.RefreshToken;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByTokenHashAndRevokedAtIsNull(String tokenHash);
  Optional<RefreshToken> findByTokenHash(String tokenHash);

  @Modifying
  @Transactional
  @Query("UPDATE RefreshToken r SET r.revokedAt = :now WHERE r.userId = :userId AND r.revokedAt IS NULL")
  int revokeAllForUser(Long userId, OffsetDateTime now);
}
```

- [ ] **Step 5: Run test**

Run: `./mvnw -B -q test -Dtest=RefreshTokenRepositoryIT`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/scheduler/auth/entity/ \
        src/main/java/com/scheduler/auth/repo/ \
        src/test/java/com/scheduler/auth/RefreshTokenRepositoryIT.java
git commit -m "feat(auth): RefreshToken entity + repository with revoke-all"
```

---

## Task 10: JwtService + JwtSecretValidator

**Files:**
- Create: `src/main/java/com/scheduler/common/security/JwtService.java`
- Create: `src/main/java/com/scheduler/common/config/JwtSecretValidator.java`
- Create: `src/test/java/com/scheduler/auth/JwtServiceTest.java`

- [ ] **Step 1: Write failing JwtService unit test**

```java
package com.scheduler.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.scheduler.common.security.JwtService;
import io.jsonwebtoken.JwtException;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtServiceTest {
  static final String SECRET =
      "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
  static final String OTHER =
      "ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff";

  JwtService svc(String secret, Duration ttl) {
    return new JwtService(secret, ttl, "scheduler");
  }

  @Test
  void signAndVerifyRoundTrip() {
    var s = svc(SECRET, Duration.ofMinutes(15));
    var token = s.issue(42L, List.of("SUPER_ADMIN"));
    var claims = s.parse(token);
    assertThat(claims.getSubject()).isEqualTo("42");
    assertThat(claims.get("roles", List.class)).containsExactly("SUPER_ADMIN");
  }

  @Test
  void expiredTokenRejected() {
    var s = svc(SECRET, Duration.ofMillis(-1));
    var token = s.issue(1L, List.of());
    assertThatThrownBy(() -> s.parse(token)).isInstanceOf(JwtException.class);
  }

  @Test
  void wrongSecretRejected() {
    var token = svc(SECRET, Duration.ofMinutes(15)).issue(1L, List.of());
    var other = svc(OTHER, Duration.ofMinutes(15));
    assertThatThrownBy(() -> other.parse(token)).isInstanceOf(JwtException.class);
  }

  @Test
  void tamperedSignatureRejected() {
    var s = svc(SECRET, Duration.ofMinutes(15));
    var token = s.issue(1L, List.of());
    var tampered = token.substring(0, token.length() - 4) + "AAAA";
    assertThatThrownBy(() -> s.parse(tampered)).isInstanceOf(JwtException.class);
  }
}
```

- [ ] **Step 2: Run (fails — JwtService missing)**

Run: `./mvnw -B -q test -Dtest=JwtServiceTest`
Expected: FAIL.

- [ ] **Step 3: Write `JwtService.java`**

```java
package com.scheduler.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {
  private final SecretKey key;
  private final Duration accessTtl;
  private final String issuer;

  public JwtService(
      @Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.access-ttl}") Duration accessTtl,
      @Value("${app.jwt.issuer}") String issuer) {
    var bytes = decodeSecret(secret);
    if (bytes.length < 32) {
      throw new IllegalStateException("app.jwt.secret must be ≥ 32 bytes (256 bits)");
    }
    this.key = Keys.hmacShaKeyFor(bytes);
    this.accessTtl = accessTtl;
    this.issuer = issuer;
  }

  public String issue(Long userId, List<String> roles) {
    var now = Instant.now();
    return Jwts.builder()
        .issuer(issuer)
        .subject(String.valueOf(userId))
        .claim("roles", roles)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plus(accessTtl)))
        .signWith(key, Jwts.SIG.HS256)
        .compact();
  }

  public Claims parse(String token) {
    return Jwts.parser()
        .verifyWith(key)
        .requireIssuer(issuer)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private static byte[] decodeSecret(String s) {
    try {
      return HexFormat.of().parseHex(s);
    } catch (IllegalArgumentException e) {
      return s.getBytes(StandardCharsets.UTF_8);
    }
  }
}
```

- [ ] **Step 4: Run test**

Run: `./mvnw -B -q test -Dtest=JwtServiceTest`
Expected: PASS.

- [ ] **Step 5: Add `JwtSecretValidator.java` (prod-only fail-fast)**

```java
package com.scheduler.common.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
public class JwtSecretValidator {
  @Value("${app.jwt.secret:}")
  private String secret;

  @PostConstruct
  void validate() {
    if (secret == null || secret.isBlank() || secret.length() < 64) {
      throw new IllegalStateException(
          "APP_JWT_SECRET missing or too short for prod (need ≥32 bytes / 64 hex chars)");
    }
  }
}
```

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/scheduler/common/security/JwtService.java \
        src/main/java/com/scheduler/common/config/JwtSecretValidator.java \
        src/test/java/com/scheduler/auth/JwtServiceTest.java
git commit -m "feat(security): JwtService HS256 + prod fail-fast validator"
```

---

## Task 11: UserPrincipal + JwtAuthFilter + CurrentUser

**Files:**
- Create: `src/main/java/com/scheduler/common/security/UserPrincipal.java`
- Create: `src/main/java/com/scheduler/common/security/JwtAuthFilter.java`
- Create: `src/main/java/com/scheduler/common/security/CurrentUser.java`

(no test in this task — exercised by AuthFlowIT in T15.)

- [ ] **Step 1: Write `UserPrincipal.java`**

```java
package com.scheduler.common.security;

import java.util.List;

public record UserPrincipal(Long id, String email, List<String> roles) {}
```

- [ ] **Step 2: Write `CurrentUser.java`**

```java
package com.scheduler.common.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@AuthenticationPrincipal
public @interface CurrentUser {}
```

- [ ] **Step 3: Write `JwtAuthFilter.java`**

```java
package com.scheduler.common.security;

import com.scheduler.user.repo.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
  private final JwtService jwt;
  private final UserRepository users;

  public JwtAuthFilter(JwtService jwt, UserRepository users) {
    this.jwt = jwt;
    this.users = users;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    var header = req.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      var token = header.substring(7);
      try {
        var claims = jwt.parse(token);
        var userId = Long.parseLong(claims.getSubject());
        @SuppressWarnings("unchecked")
        var roles = (List<String>) claims.get("roles");

        var user = users.findById(userId).filter(u -> u.isActive()).orElse(null);
        if (user != null) {
          var principal = new UserPrincipal(user.getId(), user.getEmail(), roles);
          var authorities =
              roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
          var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
          auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
          SecurityContextHolder.getContext().setAuthentication(auth);
        }
      } catch (JwtException | NumberFormatException ignored) {
        // unauthenticated; let downstream return 401 if endpoint requires auth
      }
    }
    chain.doFilter(req, res);
  }
}
```

- [ ] **Step 4: Compile**

Run: `./mvnw -B -q compile`
Expected: SUCCESS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/scheduler/common/security/UserPrincipal.java \
        src/main/java/com/scheduler/common/security/CurrentUser.java \
        src/main/java/com/scheduler/common/security/JwtAuthFilter.java
git commit -m "feat(security): UserPrincipal, JwtAuthFilter, @CurrentUser"
```

---

## Task 12: SecurityConfig + CorsConfig

**Files:**
- Create: `src/main/java/com/scheduler/common/config/SecurityConfig.java`
- Create: `src/main/java/com/scheduler/common/config/CorsConfig.java`

- [ ] **Step 1: Write `CorsConfig.java`**

```java
package com.scheduler.common.config;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {
  @Bean
  UrlBasedCorsConfigurationSource corsConfigurationSource(
      @Value("${app.cors.allowed-origins}") String origins) {
    var c = new CorsConfiguration();
    c.setAllowedOrigins(List.of(origins.split(",")));
    c.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
    c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    c.setAllowCredentials(false);
    c.setMaxAge(3600L);
    var src = new UrlBasedCorsConfigurationSource();
    src.registerCorsConfiguration("/**", c);
    return src;
  }
}
```

- [ ] **Step 2: Write `SecurityConfig.java`**

```java
package com.scheduler.common.config;

import com.scheduler.common.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  AuthenticationManager authManager(AuthenticationConfiguration cfg) throws Exception {
    return cfg.getAuthenticationManager();
  }

  @Bean
  SecurityFilterChain chain(
      HttpSecurity http, JwtAuthFilter jwtFilter, CorsConfigurationSource cors) throws Exception {
    http.cors(c -> c.configurationSource(cors))
        .csrf(c -> c.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/api/v1/auth/login",
                        "/api/v1/auth/refresh",
                        "/actuator/health",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
    return http.build();
  }
}
```

- [ ] **Step 3: Compile + run all tests so far**

Run: `./mvnw -B -q test`
Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add src/main/java/com/scheduler/common/config/SecurityConfig.java \
        src/main/java/com/scheduler/common/config/CorsConfig.java
git commit -m "feat(security): SecurityFilterChain stateless + CORS + BCrypt(12)"
```

---

## Task 13: Global error handler (RFC 7807)

**Files:**
- Create: `src/main/java/com/scheduler/common/error/ApiError.java`
- Create: `src/main/java/com/scheduler/common/error/ProblemDetailFactory.java`
- Create: `src/main/java/com/scheduler/common/error/GlobalExceptionHandler.java`
- Create: `src/test/java/com/scheduler/common/GlobalExceptionHandlerTest.java`

- [ ] **Step 1: Write failing test**

```java
package com.scheduler.common;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.scheduler.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

class GlobalExceptionHandlerTest extends IntegrationTestBase {
  @Autowired WebApplicationContext ctx;

  @Test
  void unknownPathReturnsNotFoundProblemJson() throws Exception {
    MockMvc mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
    mvc.perform(get("/api/v1/does-not-exist"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
        .andExpect(jsonPath("$.code").value("not_found"))
        .andExpect(jsonPath("$.traceId").exists());
  }

  @Test
  void invalidLoginPayloadReturnsValidationFailed() throws Exception {
    MockMvc mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
    mvc.perform(
            post("/api/v1/auth/login")
                .contentType("application/json")
                .content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
        .andExpect(jsonPath("$.code").value("validation_failed"));
  }
}
```

Note: this test depends on `AuthController` (T15) for the second case. Reorder if running strictly in order: keep first `@Test` only until T15, then enable second.

- [ ] **Step 2: Write `ApiError.java`**

```java
package com.scheduler.common.error;

import java.util.List;

public record ApiError(String field, String msg) {
  public static List<ApiError> of(String field, String msg) {
    return List.of(new ApiError(field, msg));
  }
}
```

- [ ] **Step 3: Write `ProblemDetailFactory.java`**

```java
package com.scheduler.common.error;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

public final class ProblemDetailFactory {
  private ProblemDetailFactory() {}

  public static ProblemDetail of(HttpStatus status, String code, String title) {
    return of(status, code, title, null);
  }

  public static ProblemDetail of(
      HttpStatus status, String code, String title, List<ApiError> errors) {
    var pd = ProblemDetail.forStatus(status);
    pd.setType(URI.create("about:blank"));
    pd.setTitle(title);
    pd.setProperty("code", code);
    pd.setProperty("traceId", UUID.randomUUID().toString());
    if (errors != null && !errors.isEmpty()) pd.setProperty("errors", errors);
    return pd;
  }
}
```

- [ ] **Step 4: Write `GlobalExceptionHandler.java`**

```java
package com.scheduler.common.error;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail validation(MethodArgumentNotValidException e) {
    var errors =
        e.getBindingResult().getFieldErrors().stream()
            .map(fe -> new ApiError(fe.getField(), fe.getDefaultMessage()))
            .toList();
    return ProblemDetailFactory.of(
        HttpStatus.BAD_REQUEST, "validation_failed", "Validation Failed", errors);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail constraint(ConstraintViolationException e) {
    var errors =
        e.getConstraintViolations().stream()
            .map(v -> new ApiError(v.getPropertyPath().toString(), v.getMessage()))
            .toList();
    return ProblemDetailFactory.of(
        HttpStatus.BAD_REQUEST, "validation_failed", "Validation Failed", errors);
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ProblemDetail badCreds(BadCredentialsException e) {
    return ProblemDetailFactory.of(
        HttpStatus.UNAUTHORIZED, "invalid_credentials", "Invalid Credentials");
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ProblemDetail forbidden(AccessDeniedException e) {
    return ProblemDetailFactory.of(HttpStatus.FORBIDDEN, "forbidden", "Forbidden");
  }

  @ExceptionHandler({EntityNotFoundException.class, NoHandlerFoundException.class, NoResourceFoundException.class})
  public ProblemDetail notFound(Exception e) {
    return ProblemDetailFactory.of(HttpStatus.NOT_FOUND, "not_found", "Not Found");
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail conflict(DataIntegrityViolationException e) {
    return ProblemDetailFactory.of(HttpStatus.CONFLICT, "conflict", "Conflict");
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ProblemDetail badRequest(IllegalArgumentException e) {
    return ProblemDetailFactory.of(
        HttpStatus.BAD_REQUEST, "bad_request", e.getMessage(), List.of());
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail fallback(Exception e) {
    return ProblemDetailFactory.of(
        HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Internal Server Error");
  }
}
```

Configure 404 dispatch: add to `application.yml`:

```yaml
spring:
  mvc:
    throw-exception-if-no-handler-found: true
  web:
    resources:
      add-mappings: false
```

- [ ] **Step 5: Run first test (skip second until T15)**

Run: `./mvnw -B -q test -Dtest=GlobalExceptionHandlerTest#unknownPathReturnsNotFoundProblemJson`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/scheduler/common/error/ \
        src/main/resources/application.yml \
        src/test/java/com/scheduler/common/GlobalExceptionHandlerTest.java
git commit -m "feat(error): RFC 7807 global handler + traceId"
```

---

## Task 14: StrongPassword validator

**Files:**
- Create: `src/main/java/com/scheduler/common/web/StrongPassword.java`
- Create: `src/main/java/com/scheduler/common/web/StrongPasswordValidator.java`
- Create: `src/test/java/com/scheduler/common/StrongPasswordValidatorTest.java`

- [ ] **Step 1: Write failing test**

```java
package com.scheduler.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.scheduler.common.web.StrongPassword;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.Test;

class StrongPasswordValidatorTest {
  record Holder(@NotNull @StrongPassword String pw) {}

  Validator v = Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void rejectsShortPassword() {
    assertThat(v.validate(new Holder("short1"))).hasSize(1);
  }

  @Test
  void rejectsNoDigits() {
    assertThat(v.validate(new Holder("alphabetsonly"))).hasSize(1);
  }

  @Test
  void rejectsNoLetters() {
    assertThat(v.validate(new Holder("1234567890"))).hasSize(1);
  }

  @Test
  void acceptsTenCharsWithLetterAndDigit() {
    assertThat(v.validate(new Holder("password12"))).isEmpty();
  }
}
```

- [ ] **Step 2: Run (fails)**

Run: `./mvnw -B -q test -Dtest=StrongPasswordValidatorTest`
Expected: FAIL — annotation missing.

- [ ] **Step 3: Write `StrongPassword.java`**

```java
package com.scheduler.common.web;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = StrongPasswordValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPassword {
  String message() default "must be ≥ 10 chars and contain at least one letter and one digit";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
```

- [ ] **Step 4: Write `StrongPasswordValidator.java`**

```java
package com.scheduler.common.web;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {
  @Override
  public boolean isValid(String value, ConstraintValidatorContext ctx) {
    if (value == null) return true; // pair with @NotNull where required
    if (value.length() < 10) return false;
    boolean hasLetter = false, hasDigit = false;
    for (var c : value.toCharArray()) {
      if (Character.isLetter(c)) hasLetter = true;
      else if (Character.isDigit(c)) hasDigit = true;
      if (hasLetter && hasDigit) return true;
    }
    return false;
  }
}
```

- [ ] **Step 5: Run test**

Run: `./mvnw -B -q test -Dtest=StrongPasswordValidatorTest`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/scheduler/common/web/StrongPassword.java \
        src/main/java/com/scheduler/common/web/StrongPasswordValidator.java \
        src/test/java/com/scheduler/common/StrongPasswordValidatorTest.java
git commit -m "feat(common): @StrongPassword constraint (>=10, letter+digit)"
```

---

## Task 15: Login endpoint + AuthService

**Files:**
- Create: `src/main/java/com/scheduler/auth/dto/LoginRequest.java`
- Create: `src/main/java/com/scheduler/auth/dto/TokenResponse.java`
- Create: `src/main/java/com/scheduler/auth/AuthService.java`
- Create: `src/main/java/com/scheduler/auth/RefreshTokenService.java` (login portion)
- Create: `src/main/java/com/scheduler/auth/AuthController.java` (login portion)
- Create: `src/test/java/com/scheduler/auth/AuthFlowIT.java` (login cases)

- [ ] **Step 1: Write failing login tests**

```java
package com.scheduler.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduler.support.IntegrationTestBase;
import com.scheduler.user.entity.User;
import com.scheduler.user.repo.RoleRepository;
import com.scheduler.user.repo.UserRepository;
import java.util.HashSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

class AuthFlowIT extends IntegrationTestBase {
  @Autowired WebApplicationContext ctx;
  @Autowired UserRepository users;
  @Autowired RoleRepository roles;
  @Autowired PasswordEncoder enc;
  ObjectMapper om = new ObjectMapper();
  MockMvc mvc;

  @BeforeEach
  void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
    if (users.findByEmail("alice@test").isEmpty()) {
      var u = new User("alice@test", enc.encode("password12"), "Alice");
      var faculty = roles.findByCode("FACULTY").orElseThrow();
      u.setRoles(new HashSet<>(java.util.List.of(faculty)));
      users.save(u);
    }
  }

  @Test
  void loginHappyReturnsTokens() throws Exception {
    var body = om.writeValueAsString(java.util.Map.of("email", "alice@test", "password", "password12"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").exists())
        .andExpect(jsonPath("$.refreshToken").exists())
        .andExpect(jsonPath("$.expiresIn").exists());
  }

  @Test
  void loginWrongPasswordReturns401() throws Exception {
    var body = om.writeValueAsString(java.util.Map.of("email", "alice@test", "password", "wrongpass1"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("invalid_credentials"));
  }

  @Test
  void loginUnknownEmailReturns401() throws Exception {
    var body = om.writeValueAsString(java.util.Map.of("email", "nobody@test", "password", "password12"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("invalid_credentials"));
  }

  @Test
  void loginInactiveUserReturns401() throws Exception {
    var u = users.findByEmail("alice@test").orElseThrow();
    u.setActive(false);
    users.save(u);
    try {
      var body = om.writeValueAsString(java.util.Map.of("email", "alice@test", "password", "password12"));
      mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
          .andExpect(status().isUnauthorized());
    } finally {
      u.setActive(true);
      users.save(u);
    }
  }

  @Test
  void loginMissingFieldsReturns400() throws Exception {
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("validation_failed"));
  }
}
```

- [ ] **Step 2: Run (fails — controller missing)**

Run: `./mvnw -B -q test -Dtest=AuthFlowIT`
Expected: FAIL.

- [ ] **Step 3: Write `LoginRequest.java`**

```java
package com.scheduler.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank @Email String email,
    @NotBlank String password) {}
```

- [ ] **Step 4: Write `TokenResponse.java`**

```java
package com.scheduler.auth.dto;

public record TokenResponse(String accessToken, String refreshToken, long expiresIn) {}
```

- [ ] **Step 5: Write `RefreshTokenService.java`**

```java
package com.scheduler.auth;

import com.scheduler.auth.entity.RefreshToken;
import com.scheduler.auth.repo.RefreshTokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {
  private final RefreshTokenRepository repo;
  private final Duration ttl;
  private static final SecureRandom RNG = new SecureRandom();

  public RefreshTokenService(
      RefreshTokenRepository repo, @Value("${app.jwt.refresh-ttl}") Duration ttl) {
    this.repo = repo;
    this.ttl = ttl;
  }

  @Transactional
  public Issued issue(Long userId, HttpServletRequest req) {
    var raw = generateRaw();
    var rt = new RefreshToken();
    rt.setUserId(userId);
    rt.setTokenHash(sha256(raw));
    rt.setExpiresAt(OffsetDateTime.now().plus(ttl));
    if (req != null) {
      rt.setUserAgent(truncate(req.getHeader("User-Agent"), 255));
      rt.setIp(req.getRemoteAddr());
    }
    repo.save(rt);
    return new Issued(raw, ttl.getSeconds());
  }

  @Transactional
  public RefreshToken consume(String raw) {
    var hash = sha256(raw);
    var rt =
        repo.findByTokenHashAndRevokedAtIsNull(hash)
            .filter(r -> r.getExpiresAt().isAfter(OffsetDateTime.now()))
            .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException("invalid refresh"));
    rt.setRevokedAt(OffsetDateTime.now());
    return rt;
  }

  @Transactional
  public void revoke(String raw) {
    repo.findByTokenHash(sha256(raw))
        .filter(r -> r.getRevokedAt() == null)
        .ifPresent(r -> r.setRevokedAt(OffsetDateTime.now()));
  }

  @Transactional
  public void revokeAll(Long userId) {
    repo.revokeAllForUser(userId, OffsetDateTime.now());
  }

  static String generateRaw() {
    var bytes = new byte[32];
    RNG.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  static String sha256(String s) {
    try {
      var md = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(md.digest(s.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  static String truncate(String s, int max) {
    if (s == null) return null;
    return s.length() > max ? s.substring(0, max) : s;
  }

  public record Issued(String raw, long ttlSeconds) {}
}
```

- [ ] **Step 6: Write `AuthService.java`**

```java
package com.scheduler.auth;

import com.scheduler.auth.dto.LoginRequest;
import com.scheduler.auth.dto.TokenResponse;
import com.scheduler.common.security.JwtService;
import com.scheduler.user.entity.User;
import com.scheduler.user.repo.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final UserRepository users;
  private final PasswordEncoder enc;
  private final JwtService jwt;
  private final RefreshTokenService refresh;
  private final Duration accessTtl;

  public AuthService(
      UserRepository users,
      PasswordEncoder enc,
      JwtService jwt,
      RefreshTokenService refresh,
      @Value("${app.jwt.access-ttl}") Duration accessTtl) {
    this.users = users;
    this.enc = enc;
    this.jwt = jwt;
    this.refresh = refresh;
    this.accessTtl = accessTtl;
  }

  public TokenResponse login(LoginRequest req, HttpServletRequest http) {
    var u = users.findByEmail(req.email()).orElse(null);
    if (u == null || !u.isActive() || !enc.matches(req.password(), u.getPasswordHash())) {
      throw new BadCredentialsException("invalid credentials");
    }
    var roles = u.getRoles().stream().map(r -> r.getCode()).toList();
    var access = jwt.issue(u.getId(), roles);
    var rt = refresh.issue(u.getId(), http);
    return new TokenResponse(access, rt.raw(), accessTtl.getSeconds());
  }

  public User loadActiveById(Long id) {
    return users.findById(id).filter(u -> u.isActive()).orElseThrow(
        () -> new BadCredentialsException("user inactive"));
  }

  public TokenResponse issueFor(User u, HttpServletRequest http) {
    var roles = u.getRoles().stream().map(r -> r.getCode()).toList();
    var access = jwt.issue(u.getId(), roles);
    var rt = refresh.issue(u.getId(), http);
    return new TokenResponse(access, rt.raw(), accessTtl.getSeconds());
  }
}
```

- [ ] **Step 7: Write `AuthController.java` (login only — refresh/logout/me added in T16-18)**

```java
package com.scheduler.auth;

import com.scheduler.auth.dto.LoginRequest;
import com.scheduler.auth.dto.TokenResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
  private final AuthService auth;

  public AuthController(AuthService auth) {
    this.auth = auth;
  }

  @PostMapping("/login")
  public TokenResponse login(@Valid @RequestBody LoginRequest req, HttpServletRequest http) {
    return auth.login(req, http);
  }
}
```

- [ ] **Step 8: Run tests**

Run: `./mvnw -B -q test -Dtest=AuthFlowIT`
Expected: PASS (all 5 login cases).

- [ ] **Step 9: Commit**

```bash
git add src/main/java/com/scheduler/auth/ \
        src/test/java/com/scheduler/auth/AuthFlowIT.java
git commit -m "feat(auth): POST /auth/login with BCrypt + JWT + opaque refresh"
```

---

## Task 16: Refresh endpoint with rotation

**Files:**
- Modify: `src/main/java/com/scheduler/auth/AuthController.java`
- Create: `src/main/java/com/scheduler/auth/dto/RefreshRequest.java`
- Modify: `src/test/java/com/scheduler/auth/AuthFlowIT.java`

- [ ] **Step 1: Add failing refresh tests to `AuthFlowIT`**

Append to existing class:

```java
  @Test
  void refreshHappyRotatesTokens() throws Exception {
    var loginBody = om.writeValueAsString(java.util.Map.of("email", "alice@test", "password", "password12"));
    var loginRes = mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
        .andExpect(status().isOk()).andReturn();
    var first = om.readTree(loginRes.getResponse().getContentAsString());
    var refresh1 = first.get("refreshToken").asText();

    var refBody = om.writeValueAsString(java.util.Map.of("refreshToken", refresh1));
    var refRes = mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(refBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").exists())
        .andExpect(jsonPath("$.refreshToken").exists())
        .andReturn();
    var refresh2 = om.readTree(refRes.getResponse().getContentAsString()).get("refreshToken").asText();
    org.assertj.core.api.Assertions.assertThat(refresh2).isNotEqualTo(refresh1);

    // reuse old refresh -> 401
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(refBody))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void refreshWithBogusTokenReturns401() throws Exception {
    var body = om.writeValueAsString(java.util.Map.of("refreshToken", "not-a-real-token"));
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized());
  }
```

(Imports: add `import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;` already present.)

- [ ] **Step 2: Run (fails — endpoint missing)**

Run: `./mvnw -B -q test -Dtest=AuthFlowIT#refreshHappyRotatesTokens`
Expected: FAIL.

- [ ] **Step 3: Write `RefreshRequest.java`**

```java
package com.scheduler.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank String refreshToken) {}
```

- [ ] **Step 4: Add refresh handler to `AuthController.java`**

Add method to existing class:

```java
  @PostMapping("/refresh")
  public TokenResponse refresh(
      @jakarta.validation.Valid @RequestBody com.scheduler.auth.dto.RefreshRequest req,
      HttpServletRequest http) {
    return auth.refresh(req.refreshToken(), http);
  }
```

- [ ] **Step 5: Add `refresh` method to `AuthService.java`**

```java
  public TokenResponse refresh(String rawRefresh, HttpServletRequest http) {
    var consumed = refresh.consume(rawRefresh);
    var u = loadActiveById(consumed.getUserId());
    return issueFor(u, http);
  }
```

(Inject `RefreshTokenService refresh` already present.)

- [ ] **Step 6: Run all auth tests**

Run: `./mvnw -B -q test -Dtest=AuthFlowIT`
Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add src/main/java/com/scheduler/auth/ \
        src/test/java/com/scheduler/auth/AuthFlowIT.java
git commit -m "feat(auth): POST /auth/refresh with rotation + reuse rejection"
```

---

## Task 17: Logout + logout-all

**Files:**
- Modify: `src/main/java/com/scheduler/auth/AuthController.java`
- Modify: `src/main/java/com/scheduler/auth/AuthService.java`
- Modify: `src/test/java/com/scheduler/auth/AuthFlowIT.java`

- [ ] **Step 1: Add failing logout tests**

Append to `AuthFlowIT`:

```java
  @Test
  void logoutRevokesProvidedRefresh() throws Exception {
    var loginBody = om.writeValueAsString(java.util.Map.of("email", "alice@test", "password", "password12"));
    var loginRes = mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
        .andExpect(status().isOk()).andReturn();
    var tok = om.readTree(loginRes.getResponse().getContentAsString());
    var refresh = tok.get("refreshToken").asText();
    var access = tok.get("accessToken").asText();

    var body = om.writeValueAsString(java.util.Map.of("refreshToken", refresh));
    mvc.perform(post("/api/v1/auth/logout")
            .header("Authorization", "Bearer " + access)
            .contentType("application/json").content(body))
        .andExpect(status().isNoContent());

    // refresh after logout -> 401
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void logoutAllRevokesEverySession() throws Exception {
    var loginBody = om.writeValueAsString(java.util.Map.of("email", "alice@test", "password", "password12"));
    var r1 = om.readTree(mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
        .andReturn().getResponse().getContentAsString());
    var r2 = om.readTree(mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
        .andReturn().getResponse().getContentAsString());
    var access = r2.get("accessToken").asText();

    mvc.perform(post("/api/v1/auth/logout-all").header("Authorization", "Bearer " + access))
        .andExpect(status().isNoContent());

    var body1 = om.writeValueAsString(java.util.Map.of("refreshToken", r1.get("refreshToken").asText()));
    var body2 = om.writeValueAsString(java.util.Map.of("refreshToken", r2.get("refreshToken").asText()));
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body1))
        .andExpect(status().isUnauthorized());
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body2))
        .andExpect(status().isUnauthorized());
  }
```

- [ ] **Step 2: Run (fails)**

Run: `./mvnw -B -q test -Dtest=AuthFlowIT#logoutRevokesProvidedRefresh`
Expected: FAIL.

- [ ] **Step 3: Add to `AuthService.java`**

```java
  public void logout(String rawRefresh) {
    refresh.revoke(rawRefresh);
  }

  public void logoutAll(Long userId) {
    refresh.revokeAll(userId);
  }
```

- [ ] **Step 4: Add handlers to `AuthController.java`**

```java
  @PostMapping("/logout")
  @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
  public void logout(
      @jakarta.validation.Valid @RequestBody com.scheduler.auth.dto.RefreshRequest req) {
    auth.logout(req.refreshToken());
  }

  @PostMapping("/logout-all")
  @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
  public void logoutAll(
      @com.scheduler.common.security.CurrentUser com.scheduler.common.security.UserPrincipal me) {
    auth.logoutAll(me.id());
  }
```

- [ ] **Step 5: Run tests**

Run: `./mvnw -B -q test -Dtest=AuthFlowIT`
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/scheduler/auth/ \
        src/test/java/com/scheduler/auth/AuthFlowIT.java
git commit -m "feat(auth): logout + logout-all (revoke single / all refresh)"
```

---

## Task 18: GET /auth/me

**Files:**
- Modify: `src/main/java/com/scheduler/auth/AuthController.java`
- Create: `src/main/java/com/scheduler/auth/dto/MeResponse.java`
- Modify: `src/test/java/com/scheduler/auth/AuthFlowIT.java`

- [ ] **Step 1: Add failing `me` test**

```java
  @Test
  void meReturnsCurrentUser() throws Exception {
    var loginBody = om.writeValueAsString(java.util.Map.of("email", "alice@test", "password", "password12"));
    var access = om.readTree(mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
        .andReturn().getResponse().getContentAsString()).get("accessToken").asText();

    mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/auth/me")
            .header("Authorization", "Bearer " + access))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("alice@test"))
        .andExpect(jsonPath("$.roles[0]").value("FACULTY"));
  }
```

- [ ] **Step 2: Write `MeResponse.java`**

```java
package com.scheduler.auth.dto;

import java.util.List;

public record MeResponse(Long id, String email, String fullName, List<String> roles) {}
```

- [ ] **Step 3: Add handler to `AuthController.java`**

```java
  @org.springframework.web.bind.annotation.GetMapping("/me")
  public com.scheduler.auth.dto.MeResponse me(
      @com.scheduler.common.security.CurrentUser com.scheduler.common.security.UserPrincipal me) {
    var u = auth.loadActiveById(me.id());
    return new com.scheduler.auth.dto.MeResponse(
        u.getId(), u.getEmail(), u.getFullName(),
        u.getRoles().stream().map(r -> r.getCode()).toList());
  }
```

- [ ] **Step 4: Run tests**

Run: `./mvnw -B -q test -Dtest=AuthFlowIT`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/scheduler/auth/ \
        src/test/java/com/scheduler/auth/AuthFlowIT.java
git commit -m "feat(auth): GET /auth/me"
```

---

## Task 19: User CRUD (create + list + get + patch + soft-delete)

**Files:**
- Create: `src/main/java/com/scheduler/common/web/PageResponse.java`
- Create: `src/main/java/com/scheduler/user/dto/CreateUserRequest.java`
- Create: `src/main/java/com/scheduler/user/dto/UpdateUserRequest.java`
- Create: `src/main/java/com/scheduler/user/dto/UserResponse.java`
- Create: `src/main/java/com/scheduler/user/mapper/UserMapper.java`
- Create: `src/main/java/com/scheduler/user/UserService.java`
- Create: `src/main/java/com/scheduler/user/UserController.java`
- Create: `src/test/java/com/scheduler/user/UserAdminIT.java`

- [ ] **Step 1: Write failing CRUD tests**

```java
package com.scheduler.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduler.support.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

class UserAdminIT extends IntegrationTestBase {
  @Autowired WebApplicationContext ctx;
  ObjectMapper om = new ObjectMapper();
  MockMvc mvc;
  String adminAccess;

  @BeforeEach
  void setUp() throws Exception {
    mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
    var body = om.writeValueAsString(java.util.Map.of("email", "admin@test", "password", "password12"));
    // login admin (bcrypt of password12 was seeded? — see note below)
    var res = mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body)).andReturn();
    if (res.getResponse().getStatus() == 200) {
      adminAccess = om.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
    }
  }

  @Test
  void nonAdminCannotCreateUser() throws Exception {
    var body = om.writeValueAsString(java.util.Map.of(
        "email", "x@test", "password", "password12", "fullName", "X", "roles", java.util.List.of("FACULTY")));
    mvc.perform(post("/api/v1/users").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized()); // no token at all
  }
}
```

Note on seeded admin password: the placeholder `${admin.password.hash}` in `IntegrationTestBase` was set to a fake bcrypt-shaped string (not a real hash of `password12`). To make admin login work in tests, replace the test placeholder with a real BCrypt hash of `password12`. Update `IntegrationTestBase`:

```java
    r.add(
        "spring.flyway.placeholders.admin\\.password\\.hash",
        () -> new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(4).encode("password12"));
```

(Use strength 4 in tests — fast.)

- [ ] **Step 2: Run (fails — controller missing + admin login needs hash fix)**

First update placeholder, then:
Run: `./mvnw -B -q test -Dtest=UserAdminIT`
Expected: FAIL — `POST /api/v1/users` 404.

- [ ] **Step 3: Write `PageResponse.java`**

```java
package com.scheduler.common.web;

import java.util.List;
import org.springframework.data.domain.Page;

public record PageResponse<T>(List<T> content, int page, int size, long total, int totalPages) {
  public static <T> PageResponse<T> from(Page<T> p) {
    return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
  }
}
```

- [ ] **Step 4: Write `CreateUserRequest.java`**

```java
package com.scheduler.user.dto;

import com.scheduler.common.web.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateUserRequest(
    @NotBlank @Email String email,
    @NotBlank @StrongPassword String password,
    @NotBlank @Size(max = 120) String fullName,
    @NotEmpty List<String> roles) {}
```

- [ ] **Step 5: Write `UpdateUserRequest.java`**

```java
package com.scheduler.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @Email String email,
    @Size(max = 120) String fullName,
    Boolean active) {}
```

- [ ] **Step 6: Write `UserResponse.java`**

```java
package com.scheduler.user.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record UserResponse(
    Long id, String email, String fullName, boolean active, List<String> roles,
    OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
```

- [ ] **Step 7: Write `UserMapper.java`**

```java
package com.scheduler.user.mapper;

import com.scheduler.user.dto.UserResponse;
import com.scheduler.user.entity.User;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface UserMapper {
  @org.mapstruct.Mapping(target = "roles", source = "roles", qualifiedByName = "rolesToCodes")
  UserResponse toResponse(User u);

  @Named("rolesToCodes")
  default java.util.List<String> rolesToCodes(java.util.Set<com.scheduler.user.entity.Role> roles) {
    return roles == null ? java.util.List.of() : roles.stream().map(r -> r.getCode()).sorted().collect(Collectors.toList());
  }
}
```

- [ ] **Step 8: Write `UserService.java`**

```java
package com.scheduler.user;

import com.scheduler.user.dto.CreateUserRequest;
import com.scheduler.user.dto.UpdateUserRequest;
import com.scheduler.user.entity.User;
import com.scheduler.user.repo.RoleRepository;
import com.scheduler.user.repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.HashSet;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
  private final UserRepository users;
  private final RoleRepository roles;
  private final PasswordEncoder enc;

  public UserService(UserRepository users, RoleRepository roles, PasswordEncoder enc) {
    this.users = users;
    this.roles = roles;
    this.enc = enc;
  }

  @Transactional
  public User create(CreateUserRequest req) {
    if (users.existsByEmail(req.email())) {
      throw new DataIntegrityViolationException("email exists");
    }
    var found = roles.findByCodeIn(req.roles());
    if (found.size() != req.roles().size()) {
      throw new IllegalArgumentException("unknown role code");
    }
    var u = new User(req.email(), enc.encode(req.password()), req.fullName());
    u.setRoles(new HashSet<>(found));
    return users.save(u);
  }

  @Transactional(readOnly = true)
  public Page<User> search(String q, Pageable p) {
    return users.search(q, p);
  }

  @Transactional(readOnly = true)
  public User get(Long id) {
    return users.findById(id).orElseThrow(() -> new EntityNotFoundException("user " + id));
  }

  @Transactional
  public User update(Long id, UpdateUserRequest req) {
    var u = get(id);
    if (req.email() != null) u.setEmail(req.email());
    if (req.fullName() != null) u.setFullName(req.fullName());
    if (req.active() != null) u.setActive(req.active());
    return u;
  }

  @Transactional
  public void softDelete(Long id) {
    var u = get(id);
    u.setActive(false);
  }
}
```

- [ ] **Step 9: Write `UserController.java`**

```java
package com.scheduler.user;

import com.scheduler.common.web.PageResponse;
import com.scheduler.user.dto.CreateUserRequest;
import com.scheduler.user.dto.UpdateUserRequest;
import com.scheduler.user.dto.UserResponse;
import com.scheduler.user.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class UserController {
  private final UserService svc;
  private final UserMapper mapper;

  public UserController(UserService svc, UserMapper mapper) {
    this.svc = svc;
    this.mapper = mapper;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse create(@Valid @RequestBody CreateUserRequest req) {
    return mapper.toResponse(svc.create(req));
  }

  @GetMapping
  public PageResponse<UserResponse> list(
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    var pg = svc.search(q, PageRequest.of(page, Math.min(size, 100)));
    return PageResponse.from(pg.map(mapper::toResponse));
  }

  @GetMapping("/{id}")
  public UserResponse get(@PathVariable Long id) {
    return mapper.toResponse(svc.get(id));
  }

  @PatchMapping("/{id}")
  public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
    return mapper.toResponse(svc.update(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    svc.softDelete(id);
    return ResponseEntity.noContent().build();
  }
}
```

- [ ] **Step 10: Expand `UserAdminIT` with full coverage**

Replace test file body with:

```java
package com.scheduler.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduler.support.IntegrationTestBase;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

class UserAdminIT extends IntegrationTestBase {
  @Autowired WebApplicationContext ctx;
  ObjectMapper om = new ObjectMapper();
  MockMvc mvc;
  String adminToken;

  @BeforeEach
  void setUp() throws Exception {
    mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
    var body = om.writeValueAsString(Map.of("email", "admin@test", "password", "password12"));
    var res = mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
        .andExpect(status().isOk()).andReturn();
    adminToken = om.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
  }

  String auth() { return "Bearer " + adminToken; }

  @Test
  void createGetListPatchDelete() throws Exception {
    var body = om.writeValueAsString(Map.of(
        "email", "bob@test", "password", "password12", "fullName", "Bob",
        "roles", List.of("FACULTY")));
    var created = mvc.perform(post("/api/v1/users").header("Authorization", auth())
            .contentType("application/json").content(body))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.email").value("bob@test"))
        .andReturn();
    long id = om.readTree(created.getResponse().getContentAsString()).get("id").asLong();

    mvc.perform(get("/api/v1/users/" + id).header("Authorization", auth()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.fullName").value("Bob"));

    mvc.perform(get("/api/v1/users?q=bob").header("Authorization", auth()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].email").value("bob@test"));

    var patch = om.writeValueAsString(Map.of("fullName", "Bobby"));
    mvc.perform(patch("/api/v1/users/" + id).header("Authorization", auth())
            .contentType("application/json").content(patch))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.fullName").value("Bobby"));

    mvc.perform(delete("/api/v1/users/" + id).header("Authorization", auth()))
        .andExpect(status().isNoContent());

    mvc.perform(get("/api/v1/users/" + id).header("Authorization", auth()))
        .andExpect(jsonPath("$.active").value(false));
  }

  @Test
  void duplicateEmailReturns409() throws Exception {
    var body = om.writeValueAsString(Map.of(
        "email", "dup@test", "password", "password12", "fullName", "Dup", "roles", List.of("FACULTY")));
    mvc.perform(post("/api/v1/users").header("Authorization", auth())
        .contentType("application/json").content(body)).andExpect(status().isCreated());
    mvc.perform(post("/api/v1/users").header("Authorization", auth())
            .contentType("application/json").content(body))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("conflict"));
  }

  @Test
  void weakPasswordReturns400() throws Exception {
    var body = om.writeValueAsString(Map.of(
        "email", "weak@test", "password", "short", "fullName", "W", "roles", List.of("FACULTY")));
    mvc.perform(post("/api/v1/users").header("Authorization", auth())
            .contentType("application/json").content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("validation_failed"));
  }

  @Test
  void unknownRoleReturns400() throws Exception {
    var body = om.writeValueAsString(Map.of(
        "email", "u@test", "password", "password12", "fullName", "U", "roles", List.of("WIZARD")));
    mvc.perform(post("/api/v1/users").header("Authorization", auth())
            .contentType("application/json").content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("bad_request"));
  }

  @Test
  void unauthenticatedReturns401() throws Exception {
    mvc.perform(get("/api/v1/users")).andExpect(status().isUnauthorized());
  }

  @Test
  void nonAdminReturns403() throws Exception {
    // log in alice (FACULTY) -- created in AuthFlowIT setUp; here we re-create if missing.
    // For isolation, create fresh user via admin first.
    var body = om.writeValueAsString(Map.of(
        "email", "fac@test", "password", "password12", "fullName", "Fac", "roles", List.of("FACULTY")));
    mvc.perform(post("/api/v1/users").header("Authorization", auth())
        .contentType("application/json").content(body)).andExpect(status().isCreated());

    var loginBody = om.writeValueAsString(Map.of("email", "fac@test", "password", "password12"));
    var res = mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
        .andExpect(status().isOk()).andReturn();
    var facToken = om.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();

    mvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + facToken))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("forbidden"));
  }
}
```

- [ ] **Step 11: Run tests**

Run: `./mvnw -B -q test -Dtest=UserAdminIT`
Expected: PASS (all 6 cases).

- [ ] **Step 12: Commit**

```bash
git add src/main/java/com/scheduler/common/web/PageResponse.java \
        src/main/java/com/scheduler/user/ \
        src/test/java/com/scheduler/support/IntegrationTestBase.java \
        src/test/java/com/scheduler/user/UserAdminIT.java
git commit -m "feat(user): admin CRUD with @PreAuthorize + paginated search"
```

---

## Task 20: Assign roles + admin password reset

**Files:**
- Create: `src/main/java/com/scheduler/user/dto/AssignRolesRequest.java`
- Create: `src/main/java/com/scheduler/user/dto/ResetPasswordRequest.java`
- Modify: `src/main/java/com/scheduler/user/UserService.java`
- Modify: `src/main/java/com/scheduler/user/UserController.java`
- Modify: `src/test/java/com/scheduler/user/UserAdminIT.java`

- [ ] **Step 1: Add failing tests**

Append to `UserAdminIT`:

```java
  @Test
  void assignRolesReplacesSet() throws Exception {
    var body = om.writeValueAsString(Map.of(
        "email", "rr@test", "password", "password12", "fullName", "RR", "roles", List.of("FACULTY")));
    long id = om.readTree(mvc.perform(post("/api/v1/users").header("Authorization", auth())
            .contentType("application/json").content(body))
        .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString())
        .get("id").asLong();

    var assign = om.writeValueAsString(Map.of("roles", List.of("HOD", "SCHEDULER")));
    mvc.perform(post("/api/v1/users/" + id + "/roles").header("Authorization", auth())
            .contentType("application/json").content(assign))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.roles[0]").value("HOD"))
        .andExpect(jsonPath("$.roles[1]").value("SCHEDULER"));
  }

  @Test
  void adminResetPasswordEnablesNewLogin() throws Exception {
    var body = om.writeValueAsString(Map.of(
        "email", "rp@test", "password", "password12", "fullName", "RP", "roles", List.of("FACULTY")));
    long id = om.readTree(mvc.perform(post("/api/v1/users").header("Authorization", auth())
            .contentType("application/json").content(body))
        .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString())
        .get("id").asLong();

    var reset = om.writeValueAsString(Map.of("newPassword", "newpassword99"));
    mvc.perform(post("/api/v1/users/" + id + "/password").header("Authorization", auth())
            .contentType("application/json").content(reset))
        .andExpect(status().isNoContent());

    var login = om.writeValueAsString(Map.of("email", "rp@test", "password", "newpassword99"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(login))
        .andExpect(status().isOk());
  }
```

- [ ] **Step 2: Run (fails)**

Run: `./mvnw -B -q test -Dtest=UserAdminIT#assignRolesReplacesSet`
Expected: FAIL.

- [ ] **Step 3: Write `AssignRolesRequest.java`**

```java
package com.scheduler.user.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AssignRolesRequest(@NotEmpty List<String> roles) {}
```

- [ ] **Step 4: Write `ResetPasswordRequest.java`**

```java
package com.scheduler.user.dto;

import com.scheduler.common.web.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(@NotBlank @StrongPassword String newPassword) {}
```

- [ ] **Step 5: Add to `UserService.java`**

```java
  @Transactional
  public User assignRoles(Long id, java.util.List<String> codes) {
    var u = get(id);
    var found = roles.findByCodeIn(codes);
    if (found.size() != codes.size()) {
      throw new IllegalArgumentException("unknown role code");
    }
    u.setRoles(new HashSet<>(found));
    return u;
  }

  @Transactional
  public void resetPassword(Long id, String newPassword) {
    var u = get(id);
    u.setPasswordHash(enc.encode(newPassword));
  }
```

- [ ] **Step 6: Add handlers to `UserController.java`**

```java
  @PostMapping("/{id}/roles")
  public UserResponse assignRoles(
      @PathVariable Long id,
      @Valid @RequestBody com.scheduler.user.dto.AssignRolesRequest req) {
    return mapper.toResponse(svc.assignRoles(id, req.roles()));
  }

  @PostMapping("/{id}/password")
  public ResponseEntity<Void> resetPassword(
      @PathVariable Long id,
      @Valid @RequestBody com.scheduler.user.dto.ResetPasswordRequest req) {
    svc.resetPassword(id, req.newPassword());
    return ResponseEntity.noContent().build();
  }
```

- [ ] **Step 7: Run tests**

Run: `./mvnw -B -q test -Dtest=UserAdminIT`
Expected: PASS (all 8 cases).

- [ ] **Step 8: Commit**

```bash
git add src/main/java/com/scheduler/user/ \
        src/test/java/com/scheduler/user/UserAdminIT.java
git commit -m "feat(user): assign roles + admin password reset"
```

---

## Task 21: OpenAPI / Swagger config

**Files:**
- Create: `src/main/java/com/scheduler/common/config/OpenApiConfig.java`
- Create: `src/test/java/com/scheduler/common/OpenApiIT.java`

- [ ] **Step 1: Write failing test**

```java
package com.scheduler.common;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.scheduler.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

class OpenApiIT extends IntegrationTestBase {
  @Autowired WebApplicationContext ctx;

  @Test
  void apiDocsServed() throws Exception {
    var mvc = MockMvcBuilders.webAppContextSetup(ctx).build();
    mvc.perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.openapi").exists())
        .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists());
  }
}
```

- [ ] **Step 2: Run (fails — `bearerAuth` missing)**

Run: `./mvnw -B -q test -Dtest=OpenApiIT`
Expected: FAIL.

- [ ] **Step 3: Write `OpenApiConfig.java`**

```java
package com.scheduler.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
  @Bean
  OpenAPI openApi() {
    return new OpenAPI()
        .info(new Info().title("College Scheduler API").version("0.1.0"))
        .components(
            new Components()
                .addSecuritySchemes(
                    "bearerAuth",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
        .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
  }
}
```

- [ ] **Step 4: Run test**

Run: `./mvnw -B -q test -Dtest=OpenApiIT`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/scheduler/common/config/OpenApiConfig.java \
        src/test/java/com/scheduler/common/OpenApiIT.java
git commit -m "feat(docs): OpenAPI config with bearerAuth scheme"
```

---

## Task 22: Dockerfile

**Files:**
- Create: `Dockerfile`
- Create: `.dockerignore`

- [ ] **Step 1: Write `.dockerignore`**

```
target/
.git/
.idea/
.mvn/wrapper/maven-wrapper.jar
.env
.env.*
!.env.example
docs/
```

- [ ] **Step 2: Write `Dockerfile`**

```dockerfile
# syntax=docker/dockerfile:1.7
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /b
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests package

FROM gcr.io/distroless/java21-debian12:nonroot
COPY --from=build /b/target/scheduler-*.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

- [ ] **Step 3: Build image locally**

Run: `docker build -t college-scheduler:dev .`
Expected: BUILD SUCCESS.

- [ ] **Step 4: Smoke run via docker compose**

Generate env first:
```bash
cp .env.example .env
echo "APP_JWT_SECRET=$(openssl rand -hex 32)" >> .env
# generate bcrypt hash for chosen admin password — example using python:
HASH=$(python3 -c 'import bcrypt; print(bcrypt.hashpw(b"changeme123", bcrypt.gensalt(12)).decode())')
echo "BOOTSTRAP_ADMIN_PASSWORD_HASH=$HASH" >> .env
```
(If `python3` lacks `bcrypt`: `pip install bcrypt`.)

Run: `docker compose up -d --build`
Then: `curl -fsS http://localhost:8080/actuator/health` → `{"status":"UP"}`.
Then: `curl -fsS -X POST http://localhost:8080/api/v1/auth/login -H 'content-type: application/json' -d '{"email":"admin@local","password":"changeme123"}'` → JSON with `accessToken`.

Tear down: `docker compose down -v`.

- [ ] **Step 5: Commit**

```bash
git add Dockerfile .dockerignore
git commit -m "infra: multi-stage Dockerfile to distroless java21"
```

---

## Task 23: GitHub Actions CI

**Files:**
- Create: `.github/workflows/ci.yml`

- [ ] **Step 1: Write workflow**

```yaml
name: ci

on:
  push:
    branches: [main]
  pull_request:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - name: Verify (compile + tests)
        run: ./mvnw -B -ntp verify

  lint:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - name: Spotless check
        run: ./mvnw -B -ntp spotless:check
```

- [ ] **Step 2: Run spotless locally to ensure code is formatted**

Run: `./mvnw -B spotless:apply` then `./mvnw -B spotless:check`
Expected: BUILD SUCCESS.

- [ ] **Step 3: Run full test suite locally**

Run: `./mvnw -B verify`
Expected: BUILD SUCCESS, all tests pass.

- [ ] **Step 4: Commit**

```bash
git add .github/workflows/ci.yml
git commit -m "ci: github actions build+test+lint on java 21"
```

---

## Task 24: README

**Files:**
- Create: `README.md`

- [ ] **Step 1: Write `README.md`**

```markdown
# College Scheduler

Spring Boot 3.4 / Java 21 backend for a College Schedule Management System.

This repo currently contains **slice 1 (foundation)**:

- JWT auth (access + rotating refresh)
- 5-role RBAC (`SUPER_ADMIN`, `SCHEDULER`, `FACULTY`, `HOD`, `STUDENT`)
- Admin-only user CRUD
- PostgreSQL 16 + Flyway migrations
- RFC 7807 error responses
- OpenAPI / Swagger UI
- Dockerfile + docker-compose + CI

Spec: `docs/superpowers/specs/2026-05-10-foundation-design.md`
Plan: `docs/superpowers/plans/2026-05-10-foundation.md`

## Run locally

```bash
cp .env.example .env
# edit .env — generate APP_JWT_SECRET and BOOTSTRAP_ADMIN_PASSWORD_HASH (BCrypt-12)
docker compose up -d --build
```

- App: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Health: <http://localhost:8080/actuator/health>

## Tests

```bash
./mvnw verify          # unit + integration (Testcontainers Postgres)
./mvnw spotless:apply  # format
```

## Endpoints (slice 1)

| Method | Path | Auth |
|---|---|---|
| POST | `/api/v1/auth/login` | public |
| POST | `/api/v1/auth/refresh` | public |
| POST | `/api/v1/auth/logout` | bearer |
| POST | `/api/v1/auth/logout-all` | bearer |
| GET  | `/api/v1/auth/me` | bearer |
| POST | `/api/v1/users` | SUPER_ADMIN |
| GET  | `/api/v1/users` | SUPER_ADMIN |
| GET  | `/api/v1/users/{id}` | SUPER_ADMIN |
| PATCH | `/api/v1/users/{id}` | SUPER_ADMIN |
| POST | `/api/v1/users/{id}/roles` | SUPER_ADMIN |
| POST | `/api/v1/users/{id}/password` | SUPER_ADMIN |
| DELETE | `/api/v1/users/{id}` | SUPER_ADMIN |

## Roadmap

| Slice | Focus |
|---|---|
| 1 (this) | Foundation — auth, RBAC, errors, infra |
| 2 | Academic Resources — programs, levels, cohorts, modules, faculty, rooms, timeslots |
| 3 | Scheduling Core — sessions + conflict engine |
| 4 | Frontend — Angular 17+ timetable UI |
| 5 | Workload + publish + reports + exports |
```

- [ ] **Step 2: Commit**

```bash
git add README.md
git commit -m "docs: README with run + endpoints + roadmap"
```

---

## Final verification

- [ ] **Step 1: Run full test suite**

Run: `./mvnw -B verify`
Expected: BUILD SUCCESS. All ITs and unit tests pass.

- [ ] **Step 2: Coverage gate (manual check)**

Run: `./mvnw -B verify` and inspect surefire reports under `target/surefire-reports`.

If JaCoCo desired, add to `pom.xml` build plugins:
```xml
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
  <version>0.8.12</version>
  <executions>
    <execution><goals><goal>prepare-agent</goal></goals></execution>
    <execution><id>report</id><phase>verify</phase><goals><goal>report</goal></goals></execution>
  </executions>
</plugin>
```
Then check `target/site/jacoco/index.html`. Target ≥80% line on `auth`, `user`, `common`.

- [ ] **Step 3: docker compose smoke**

```bash
docker compose down -v
docker compose up -d --build
curl -fsS http://localhost:8080/actuator/health
curl -fsS -X POST http://localhost:8080/api/v1/auth/login \
  -H 'content-type: application/json' \
  -d "{\"email\":\"$BOOTSTRAP_ADMIN_EMAIL\",\"password\":\"<plaintext you hashed>\"}"
docker compose down -v
```

- [ ] **Step 4: Tag**

```bash
git tag v0.1.0-foundation
```

---

## Acceptance criteria checklist (mirrors spec §11)

- [ ] `docker compose up` boots app + Postgres; migrations apply; super-admin seeded
- [ ] `POST /api/v1/auth/login` with seeded admin returns access + refresh
- [ ] Refresh rotation works; reusing prior refresh = 401
- [ ] Non-admin call to `POST /users` = 403
- [ ] Swagger UI live at `/swagger-ui.html`
- [ ] CI green: build + tests + lint
- [ ] ≥80% line coverage on `auth`, `user`, `common`
