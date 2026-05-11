package com.scheduler.academic;

import com.scheduler.support.IntegrationTestBase;
import com.scheduler.academic.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@AutoConfigureMockMvc
public class AcademicResourcesIT extends IntegrationTestBase {

  @Autowired
  private MockMvc mockMvc;

  @Test
  @WithMockUser(roles = "SUPER_ADMIN")
  void shouldManageAcademicHierarchy() throws Exception {
    // 1. Create Department
    String deptJson = """
        {
          "name": "Computing",
          "code": "COMP"
        }
        """;
    var deptResult = mockMvc.perform(post("/api/departments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(deptJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Computing"))
        .andReturn();
    
    Integer deptId = com.jayway.jsonpath.JsonPath.read(deptResult.getResponse().getContentAsString(), "$.id");

    // 2. Create Program
    String programJson = String.format("""
        {
          "departmentId": %d,
          "name": "BSc Computing",
          "code": "BSCC"
        }
        """, deptId);
    var progResult = mockMvc.perform(post("/api/programs")
            .contentType(MediaType.APPLICATION_JSON)
            .content(programJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("BSc Computing"))
        .andReturn();
    
    Integer progId = com.jayway.jsonpath.JsonPath.read(progResult.getResponse().getContentAsString(), "$.id");

    // 3. Create Level (via Program sub-resource)
    String levelJson = String.format("""
        {
          "programId": %d,
          "levelCode": "L4",
          "yearNo": 1
        }
        """, progId);
    var levelResult = mockMvc.perform(post("/api/programs/" + progId + "/levels")
            .contentType(MediaType.APPLICATION_JSON)
            .content(levelJson))
        .andExpect(status().isCreated())
        .andReturn();
    
    Integer levelId = com.jayway.jsonpath.JsonPath.read(levelResult.getResponse().getContentAsString(), "$.id");

    // 4. Create Cohort
    String cohortJson = String.format("""
        {
          "programId": %d,
          "levelId": %d,
          "groupCode": "C1",
          "displayCode": "L4C1",
          "capacity": 30
        }
        """, progId, levelId);
    mockMvc.perform(post("/api/cohorts")
            .contentType(MediaType.APPLICATION_JSON)
            .content(cohortJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.displayCode").value("L4C1"));

    // Verify all
    mockMvc.perform(get("/api/cohorts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
  }

  @Test
  @WithMockUser(roles = "SUPER_ADMIN")
  void shouldManageFaculty() throws Exception {
    // 1. Need a user first. We can use the seeded admin user (ID 1)
    // In a real test we'd create a new user.
    // Let's create a new department first
    String deptJson = """
        {
          "name": "Engineering",
          "code": "ENG"
        }
        """;
    var deptResult = mockMvc.perform(post("/api/departments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(deptJson))
        .andExpect(status().isCreated())
        .andReturn();
    Integer deptId = com.jayway.jsonpath.JsonPath.read(deptResult.getResponse().getContentAsString(), "$.id");

    // 2. Create Faculty for user 1 (the admin user)
    String facultyJson = String.format("""
        {
          "userId": 1,
          "departmentId": %d,
          "maxHours": 18
        }
        """, deptId);
    mockMvc.perform(post("/api/faculty")
            .contentType(MediaType.APPLICATION_JSON)
            .content(facultyJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.fullName").exists())
        .andExpect(jsonPath("$.departmentName").value("Engineering"));
  }

  @Test
  @WithMockUser(roles = "SUPER_ADMIN")
  void shouldManageModules() throws Exception {
    String deptJson = """
        {
          "name": "Business",
          "code": "BUS"
        }
        """;
    var deptResult = mockMvc.perform(post("/api/departments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(deptJson))
        .andExpect(status().isCreated())
        .andReturn();
    Integer deptId = com.jayway.jsonpath.JsonPath.read(deptResult.getResponse().getContentAsString(), "$.id");

    String moduleJson = String.format("""
        {
          "departmentId": %d,
          "code": "BUS101",
          "title": "Introduction to Business",
          "creditHours": 3
        }
        """, deptId);
    mockMvc.perform(post("/api/modules")
            .contentType(MediaType.APPLICATION_JSON)
            .content(moduleJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.code").value("BUS101"));
  }

  @Test
  @WithMockUser(roles = "SUPER_ADMIN")
  void shouldManageRooms() throws Exception {
    String roomJson = """
        {
          "roomCode": "LAB-101",
          "roomName": "Computing Lab 1",
          "roomType": "LAB",
          "capacity": 30,
          "building": "Main Block"
        }
        """;
    mockMvc.perform(post("/api/rooms")
            .contentType(MediaType.APPLICATION_JSON)
            .content(roomJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.roomCode").value("LAB-101"));

    mockMvc.perform(get("/api/rooms"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
  }
}
