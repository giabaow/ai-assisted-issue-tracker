package com.baonguyen.issuetracker.controller;

import com.baonguyen.issuetracker.model.Priority;
import com.baonguyen.issuetracker.model.Status;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end tests for the issues API, running against an in-memory H2
 * database. Covers the full request/response cycle including validation
 * and security.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IssueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllIssues_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/issues"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void createIssue_validPayload_returns201() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", "Payment webhook fails silently");
        payload.put("description", "Stripe webhook returns 200 but does not update order status");
        payload.put("priority", Priority.CRITICAL.name());
        payload.put("status", Status.OPEN.name());
        payload.put("assignee", "bao");

        mockMvc.perform(post("/api/issues")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Payment webhook fails silently"))
                .andExpect(jsonPath("$.priority").value("CRITICAL"));
    }

    @Test
    @WithMockUser
    void createIssue_missingTitle_returns400() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("priority", Priority.LOW.name());
        payload.put("status", Status.OPEN.name());

        mockMvc.perform(post("/api/issues")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
    }

    @Test
    @WithMockUser
    void getIssueById_nonExistent_returns404() throws Exception {
        mockMvc.perform(get("/api/issues/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @WithMockUser
    void fullCrudLifecycle_worksEndToEnd() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", "Dashboard chart mislabels Q3 as Q4");
        payload.put("description", "Off-by-one in quarter calculation");
        payload.put("priority", Priority.MEDIUM.name());
        payload.put("status", Status.OPEN.name());
        payload.put("assignee", "bao");

        String response = mockMvc.perform(post("/api/issues")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        // Update
        payload.put("status", Status.RESOLVED.name());
        mockMvc.perform(put("/api/issues/" + id)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // Delete
        mockMvc.perform(delete("/api/issues/" + id))
                .andExpect(status().isNoContent());

        // Confirm gone
        mockMvc.perform(get("/api/issues/" + id))
                .andExpect(status().isNotFound());
    }
}
