package com.charvie.jobtracker;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Runs real HTTP-style requests through every layer down to H2; each test rolls back. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class JobTrackerApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void tracksAnApplicationFromAppliedToOffer() throws Exception {
        long id = createApplication(createCompany("Acme"));

        changeStatus(id, "INTERVIEW", 200);
        changeStatus(id, "OFFER", 200);

        mvc.perform(get("/api/applications").param("status", "OFFER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].companyName").value("Acme"));
        mvc.perform(get("/api/applications/summary"))
                .andExpect(jsonPath("$.OFFER").value(1))
                .andExpect(jsonPath("$.APPLIED").value(0));
    }

    @Test
    void rejectsSkippedStage() throws Exception {
        long id = createApplication(createCompany("Acme"));
        changeStatus(id, "OFFER", 409);
    }

    @Test
    void reportsEachInvalidField() throws Exception {
        mvc.perform(post("/api/applications").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roleTitle\":\" \",\"appliedOn\":\"2999-01-01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.companyId").exists())
                .andExpect(jsonPath("$.errors.roleTitle").exists())
                .andExpect(jsonPath("$.errors.appliedOn").exists());
    }

    @Test
    void rejectsDuplicateCompanyIgnoringCase() throws Exception {
        createCompany("Acme");
        mvc.perform(post("/api/companies").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ACME\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void keepsCompanyThatStillHasApplications() throws Exception {
        long companyId = createCompany("Acme");
        long applicationId = createApplication(companyId);

        mvc.perform(delete("/api/companies/" + companyId)).andExpect(status().isConflict());
        mvc.perform(delete("/api/applications/" + applicationId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/companies/" + companyId)).andExpect(status().isNoContent());
    }

    @Test
    void returnsClientErrorsForBadLookups() throws Exception {
        mvc.perform(get("/api/applications/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/applications").param("status", "NOPE")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/applications").param("sort", "nope")).andExpect(status().isBadRequest());
    }

    private void changeStatus(long id, String next, int expectedHttpStatus) throws Exception {
        mvc.perform(patch("/api/applications/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"" + next + "\"}"))
                .andExpect(status().is(expectedHttpStatus));
    }

    private long createCompany(String name) throws Exception {
        return create("/api/companies", "{\"name\":\"" + name + "\",\"location\":\"Pune\"}");
    }

    private long createApplication(long companyId) throws Exception {
        return create("/api/applications", "{\"companyId\":" + companyId
                + ",\"roleTitle\":\"Java Developer\",\"appliedOn\":\"2026-01-05\"}");
    }

    private long create(String url, String body) throws Exception {
        String response = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }
}
