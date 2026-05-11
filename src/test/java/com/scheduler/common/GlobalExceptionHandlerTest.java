package com.scheduler.common;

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
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
        .andExpect(jsonPath("$.code").value("validation_failed"));
  }
}
