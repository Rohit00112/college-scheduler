package com.scheduler.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scheduler.support.IntegrationTestBase;
import com.scheduler.user.entity.User;
import com.scheduler.user.repo.RoleRepository;
import com.scheduler.user.repo.UserRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.assertj.core.api.Assertions;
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
      u.setRoles(new HashSet<>(List.of(faculty)));
      users.save(u);
    }
  }

  @Test
  void loginHappyReturnsTokens() throws Exception {
    var body =
        om.writeValueAsString(Map.of("email", "alice@test", "password", "password12"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").exists())
        .andExpect(jsonPath("$.refreshToken").exists())
        .andExpect(jsonPath("$.expiresIn").exists());
  }

  @Test
  void loginWrongPasswordReturns401() throws Exception {
    var body =
        om.writeValueAsString(Map.of("email", "alice@test", "password", "wrongpass1"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("invalid_credentials"));
  }

  @Test
  void loginUnknownEmailReturns401() throws Exception {
    var body =
        om.writeValueAsString(Map.of("email", "nobody@test", "password", "password12"));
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
      var body =
          om.writeValueAsString(Map.of("email", "alice@test", "password", "password12"));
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

  @Test
  void refreshHappyRotatesTokens() throws Exception {
    var loginBody =
        om.writeValueAsString(Map.of("email", "alice@test", "password", "password12"));
    var loginRes =
        mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
            .andExpect(status().isOk())
            .andReturn();
    var first = om.readTree(loginRes.getResponse().getContentAsString());
    var refresh1 = first.get("refreshToken").asText();

    var refBody = om.writeValueAsString(Map.of("refreshToken", refresh1));
    var refRes =
        mvc.perform(
                post("/api/v1/auth/refresh").contentType("application/json").content(refBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").exists())
            .andExpect(jsonPath("$.refreshToken").exists())
            .andReturn();
    var refresh2 =
        om.readTree(refRes.getResponse().getContentAsString()).get("refreshToken").asText();
    Assertions.assertThat(refresh2).isNotEqualTo(refresh1);

    // reuse old refresh -> 401
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(refBody))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void refreshWithBogusTokenReturns401() throws Exception {
    var body = om.writeValueAsString(Map.of("refreshToken", "not-a-real-token"));
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void logoutRevokesProvidedRefresh() throws Exception {
    var loginBody =
        om.writeValueAsString(Map.of("email", "alice@test", "password", "password12"));
    var loginRes =
        mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(loginBody))
            .andExpect(status().isOk())
            .andReturn();
    var tok = om.readTree(loginRes.getResponse().getContentAsString());
    var refresh = tok.get("refreshToken").asText();
    var access = tok.get("accessToken").asText();

    var body = om.writeValueAsString(Map.of("refreshToken", refresh));
    mvc.perform(
            post("/api/v1/auth/logout")
                .header("Authorization", "Bearer " + access)
                .contentType("application/json")
                .content(body))
        .andExpect(status().isNoContent());

    // refresh after logout -> 401
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void logoutAllRevokesEverySession() throws Exception {
    var loginBody =
        om.writeValueAsString(Map.of("email", "alice@test", "password", "password12"));
    var r1 =
        om.readTree(
            mvc.perform(
                    post("/api/v1/auth/login").contentType("application/json").content(loginBody))
                .andReturn()
                .getResponse()
                .getContentAsString());
    var r2 =
        om.readTree(
            mvc.perform(
                    post("/api/v1/auth/login").contentType("application/json").content(loginBody))
                .andReturn()
                .getResponse()
                .getContentAsString());
    var access = r2.get("accessToken").asText();

    mvc.perform(post("/api/v1/auth/logout-all").header("Authorization", "Bearer " + access))
        .andExpect(status().isNoContent());

    var body1 = om.writeValueAsString(Map.of("refreshToken", r1.get("refreshToken").asText()));
    var body2 = om.writeValueAsString(Map.of("refreshToken", r2.get("refreshToken").asText()));
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body1))
        .andExpect(status().isUnauthorized());
    mvc.perform(post("/api/v1/auth/refresh").contentType("application/json").content(body2))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void meReturnsCurrentUser() throws Exception {
    var loginBody =
        om.writeValueAsString(Map.of("email", "alice@test", "password", "password12"));
    var access =
        om.readTree(
                mvc.perform(
                        post("/api/v1/auth/login")
                            .contentType("application/json")
                            .content(loginBody))
                    .andReturn()
                    .getResponse()
                    .getContentAsString())
            .get("accessToken")
            .asText();

    mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + access))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("alice@test"))
        .andExpect(jsonPath("$.roles[0]").value("FACULTY"));
  }
}
