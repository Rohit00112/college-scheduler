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
    var res =
        mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
            .andExpect(status().isOk())
            .andReturn();
    adminToken =
        om.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();
  }

  String auth() {
    return "Bearer " + adminToken;
  }

  @Test
  void createGetListPatchDelete() throws Exception {
    var body =
        om.writeValueAsString(
            Map.of(
                "email", "bob@test", "password", "password12", "fullName", "Bob", "roles",
                List.of("FACULTY")));
    var created =
        mvc.perform(
                post("/api/v1/users")
                    .header("Authorization", auth())
                    .contentType("application/json")
                    .content(body))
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

    var patchBody = om.writeValueAsString(Map.of("fullName", "Bobby"));
    mvc.perform(
            patch("/api/v1/users/" + id)
                .header("Authorization", auth())
                .contentType("application/json")
                .content(patchBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.fullName").value("Bobby"));

    mvc.perform(delete("/api/v1/users/" + id).header("Authorization", auth()))
        .andExpect(status().isNoContent());

    mvc.perform(get("/api/v1/users/" + id).header("Authorization", auth()))
        .andExpect(jsonPath("$.active").value(false));
  }

  @Test
  void duplicateEmailReturns409() throws Exception {
    var body =
        om.writeValueAsString(
            Map.of(
                "email", "dup@test", "password", "password12", "fullName", "Dup", "roles",
                List.of("FACULTY")));
    mvc.perform(
            post("/api/v1/users")
                .header("Authorization", auth())
                .contentType("application/json")
                .content(body))
        .andExpect(status().isCreated());
    mvc.perform(
            post("/api/v1/users")
                .header("Authorization", auth())
                .contentType("application/json")
                .content(body))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("conflict"));
  }

  @Test
  void weakPasswordReturns400() throws Exception {
    var body =
        om.writeValueAsString(
            Map.of(
                "email", "weak@test", "password", "short", "fullName", "W", "roles",
                List.of("FACULTY")));
    mvc.perform(
            post("/api/v1/users")
                .header("Authorization", auth())
                .contentType("application/json")
                .content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("validation_failed"));
  }

  @Test
  void unknownRoleReturns400() throws Exception {
    var body =
        om.writeValueAsString(
            Map.of(
                "email", "u@test", "password", "password12", "fullName", "U", "roles",
                List.of("WIZARD")));
    mvc.perform(
            post("/api/v1/users")
                .header("Authorization", auth())
                .contentType("application/json")
                .content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("bad_request"));
  }

  @Test
  void unauthenticatedReturns401() throws Exception {
    mvc.perform(get("/api/v1/users")).andExpect(status().isUnauthorized());
  }

  @Test
  void nonAdminReturns403() throws Exception {
    var body =
        om.writeValueAsString(
            Map.of(
                "email", "fac@test", "password", "password12", "fullName", "Fac", "roles",
                List.of("FACULTY")));
    mvc.perform(
            post("/api/v1/users")
                .header("Authorization", auth())
                .contentType("application/json")
                .content(body))
        .andExpect(status().isCreated());

    var loginBody = om.writeValueAsString(Map.of("email", "fac@test", "password", "password12"));
    var res =
        mvc.perform(
                post("/api/v1/auth/login").contentType("application/json").content(loginBody))
            .andExpect(status().isOk())
            .andReturn();
    var facToken =
        om.readTree(res.getResponse().getContentAsString()).get("accessToken").asText();

    mvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + facToken))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("forbidden"));
  }

  @Test
  void assignRolesReplacesSet() throws Exception {
    var body =
        om.writeValueAsString(
            Map.of(
                "email", "rr@test", "password", "password12", "fullName", "RR", "roles",
                List.of("FACULTY")));
    long id =
        om.readTree(
                mvc.perform(
                        post("/api/v1/users")
                            .header("Authorization", auth())
                            .contentType("application/json")
                            .content(body))
                    .andExpect(status().isCreated())
                    .andReturn()
                    .getResponse()
                    .getContentAsString())
            .get("id")
            .asLong();

    var assign = om.writeValueAsString(Map.of("roles", List.of("HOD", "SCHEDULER")));
    mvc.perform(
            post("/api/v1/users/" + id + "/roles")
                .header("Authorization", auth())
                .contentType("application/json")
                .content(assign))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.roles[0]").value("HOD"))
        .andExpect(jsonPath("$.roles[1]").value("SCHEDULER"));
  }

  @Test
  void adminResetPasswordEnablesNewLogin() throws Exception {
    var body =
        om.writeValueAsString(
            Map.of(
                "email", "rp@test", "password", "password12", "fullName", "RP", "roles",
                List.of("FACULTY")));
    long id =
        om.readTree(
                mvc.perform(
                        post("/api/v1/users")
                            .header("Authorization", auth())
                            .contentType("application/json")
                            .content(body))
                    .andExpect(status().isCreated())
                    .andReturn()
                    .getResponse()
                    .getContentAsString())
            .get("id")
            .asLong();

    var reset = om.writeValueAsString(Map.of("newPassword", "newpassword99"));
    mvc.perform(
            post("/api/v1/users/" + id + "/password")
                .header("Authorization", auth())
                .contentType("application/json")
                .content(reset))
        .andExpect(status().isNoContent());

    var login = om.writeValueAsString(Map.of("email", "rp@test", "password", "newpassword99"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(login))
        .andExpect(status().isOk());
  }
}
