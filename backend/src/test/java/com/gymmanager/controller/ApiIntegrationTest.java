package com.gymmanager.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void createMemberReturns201() throws Exception {
        mvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ana","email":"ana.create@test.com","phone":"600000000"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void invalidEmailReturns400() throws Exception {
        mvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ana","email":"no-es-un-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        String body = """
                {"name":"Pepe","email":"pepe.dup@test.com"}
                """;
        mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/members").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void unknownMemberReturns404() throws Exception {
        mvc.perform(get("/api/members/987654"))
                .andExpect(status().isNotFound());
    }

    @Test
    void fullBookingFlow() throws Exception {
        long memberId = createAndGetId("/api/members", """
                {"name":"Flow","email":"flow@test.com"}
                """);
        long classId = createAndGetId("/api/classes", """
                {"name":"Yoga","instructor":"Pablo","capacity":1,"scheduledAt":"2030-01-01T10:00:00"}
                """);

        MvcResult booking = mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"memberId\":" + memberId + ",\"classId\":" + classId + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        long bookingId = mapper.readTree(booking.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(get("/api/classes/" + classId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.booked").value(1))
                .andExpect(jsonPath("$.available").value(0));

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"memberId\":" + memberId + ",\"classId\":" + classId + "}"))
                .andExpect(status().isConflict());

        mvc.perform(delete("/api/bookings/" + bookingId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/classes/" + classId))
                .andExpect(jsonPath("$.available").value(1));
    }

    private long createAndGetId(String url, String json) throws Exception {
        MvcResult result = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode node = mapper.readTree(result.getResponse().getContentAsString());
        assertThat(node.get("id").asLong()).isPositive();
        return node.get("id").asLong();
    }
}
