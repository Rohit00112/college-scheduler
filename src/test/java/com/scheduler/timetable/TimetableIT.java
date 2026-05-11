package com.scheduler.timetable;

import com.scheduler.support.IntegrationTestBase;
import com.scheduler.timetable.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@AutoConfigureMockMvc
public class TimetableIT extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "SUPER_ADMIN")
    void shouldDetectConflicts() throws Exception {
        // 1. Setup Resources
        Integer deptId = createDepartment("CS", "CS");
        Integer progId = createProgram(deptId, "BIT", "BIT");
        Integer levelId = createLevel(progId, "L4");
        Integer cohortId = createCohort(progId, levelId, "C1", "L4C1");
        Integer moduleId = createModule(deptId, "CS101", "Java");
        Integer facultyId = createFaculty(1, deptId); // admin user
        Integer roomId = createRoom("Lab 1", "LAB");
        Integer slotId = createTimeslot("MON-9-12", 1, "09:00", "12:00");

        // 2. Schedule first entry
        String entry1 = String.format("""
            {
                "moduleId": %d,
                "facultyId": %d,
                "roomId": %d,
                "cohortId": %d,
                "timeslotId": %d,
                "published": true
            }
            """, moduleId, facultyId, roomId, cohortId, slotId);

        mockMvc.perform(post("/api/v1/timetable")
                .contentType(MediaType.APPLICATION_JSON)
                .content(entry1))
            .andExpect(status().isCreated());

        // 3. Try to schedule second entry in SAME room and SAME slot (Room Conflict)
        Integer cohort2 = createCohort(progId, levelId, "C2", "L4C2");
        String entry2 = String.format("""
            {
                "moduleId": %d,
                "facultyId": %d,
                "roomId": %d,
                "cohortId": %d,
                "timeslotId": %d,
                "published": true
            }
            """, moduleId, facultyId, roomId, cohort2, slotId);

        mockMvc.perform(post("/api/v1/timetable")
                .contentType(MediaType.APPLICATION_JSON)
                .content(entry2))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("scheduling_conflict"))
            .andExpect(jsonPath("$.errors[0].msg").value(containsString("Room is already occupied")));

        // 4. Try to schedule third entry for SAME Faculty in SAME slot in DIFFERENT room (Faculty Conflict)
        Integer roomId2 = createRoom("Room 2", "LECTURE");
        String entry3 = String.format("""
            {
                "moduleId": %d,
                "facultyId": %d,
                "roomId": %d,
                "cohortId": %d,
                "timeslotId": %d,
                "published": true
            }
            """, moduleId, facultyId, roomId2, cohort2, slotId);

        mockMvc.perform(post("/api/v1/timetable")
                .contentType(MediaType.APPLICATION_JSON)
                .content(entry3))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].msg").value(containsString("Faculty is already busy")));

        // 5. Try to schedule fourth entry for SAME Cohort in SAME slot (Cohort Conflict)
        Integer userId2 = createUser("Faculty 2", "Pass123456", "faculty2@test.com");
        Integer facultyId2 = createFaculty(userId2, deptId);
        String entry4 = String.format("""
            {
                "moduleId": %d,
                "facultyId": %d,
                "roomId": %d,
                "cohortId": %d,
                "timeslotId": %d,
                "published": true
            }
            """, moduleId, facultyId2, roomId2, cohortId, slotId);

        mockMvc.perform(post("/api/v1/timetable")
                .contentType(MediaType.APPLICATION_JSON)
                .content(entry4))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].msg").value(containsString("Cohort has another class")));
    }

    private Integer createUser(String name, String password, String email) throws Exception {
        String json = String.format("{\"email\":\"%s\", \"password\":\"%s\", \"fullName\":\"%s\", \"roles\":[\"FACULTY\"]}", 
            email, password, name);
        String response = mockMvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    // Helper methods to setup data
    private Integer createDepartment(String name, String code) throws Exception {
        String json = String.format("{\"name\":\"%s\", \"code\":\"%s\"}", name, code);
        String response = mockMvc.perform(post("/api/departments").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    private Integer createProgram(Integer deptId, String name, String code) throws Exception {
        String json = String.format("{\"departmentId\":%d, \"name\":\"%s\", \"code\":\"%s\"}", deptId, name, code);
        String response = mockMvc.perform(post("/api/programs").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    private Integer createLevel(Integer progId, String code) throws Exception {
        String json = String.format("{\"programId\":%d, \"levelCode\":\"%s\", \"yearNo\":1}", progId, code);
        String response = mockMvc.perform(post("/api/programs/" + progId + "/levels").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    private Integer createCohort(Integer progId, Integer levelId, String group, String display) throws Exception {
        String json = String.format("{\"programId\":%d, \"levelId\":%d, \"groupCode\":\"%s\", \"displayCode\":\"%s\", \"capacity\":30}", progId, levelId, group, display);
        String response = mockMvc.perform(post("/api/cohorts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    private Integer createModule(Integer deptId, String code, String title) throws Exception {
        String json = String.format("{\"departmentId\":%d, \"code\":\"%s\", \"title\":\"%s\", \"creditHours\":3}", deptId, code, title);
        String response = mockMvc.perform(post("/api/modules").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    private Integer createFaculty(Integer userId, Integer deptId) throws Exception {
        String json = String.format("{\"userId\":%d, \"departmentId\":%d, \"maxHours\":18}", userId, deptId);
        String response = mockMvc.perform(post("/api/faculty").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    private Integer createRoom(String name, String type) throws Exception {
        String json = String.format("{\"roomName\":\"%s\", \"roomCode\":\"%s\", \"roomType\":\"%s\", \"capacity\":30}", name, name.replace(" ", ""), type);
        String response = mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }

    private Integer createTimeslot(String code, int day, String start, String end) throws Exception {
        String json = String.format("{\"displayCode\":\"%s\", \"dayOfWeek\":%d, \"startTime\":\"%s\", \"endTime\":\"%s\"}", code, day, start, end);
        String response = mockMvc.perform(post("/api/timeslots").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.id");
    }
}
