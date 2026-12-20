package com.example.Jonossor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

// Full flow on H2: register, issue, approve, claim, verdict, evidence,
// report, hide. Demo accounts come from DataSeeder.
@SpringBootTest
@AutoConfigureMockMvc
class SmokeFlowTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private String tokenOf(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    private long idOf(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return tokenOf(result);
    }

    @Test
    void fullPhaseTwoFlow() throws Exception {
        // register a citizen
        MvcResult registered = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Smoke Citizen\",\"email\":\"smoke@example.com\","
                                + "\"password\":\"Smoke@12345\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String citizenToken = tokenOf(registered);
        String adminToken = login("admin@jonoshor.com", "Admin@12345");
        String verifierToken = login("verifier@jonoshor.com", "Verifier@12345");

        // citizen submits an issue, admin approves it
        MvcResult issue = mockMvc.perform(post("/api/issues")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"PUBLIC_SERVICE\",\"title\":\"Smoke test water supply issue\","
                                + "\"description\":\"Water supply has been irregular in the smoke test area "
                                + "for several days and residents want an update.\",\"district\":\"Dhaka\","
                                + "\"affectedAuthority\":\"Smoke Water Authority\",\"affectedPeopleCount\":500}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"))
                .andReturn();
        long issueId = idOf(issue);

        mockMvc.perform(put("/api/admin/issues/" + issueId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REPORTED"));

        // citizen submits a claim linked to the issue
        MvcResult claim = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Water supply will be restored tomorrow\","
                                + "\"statement\":\"A post says water supply in the area will be fully "
                                + "restored tomorrow morning.\",\"issueId\":" + issueId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("UNVERIFIED"))
                .andReturn();
        long claimId = idOf(claim);

        // verdict before review must be rejected with 409
        mockMvc.perform(put("/api/verifier/claims/" + claimId + "/verdict")
                        .header("Authorization", "Bearer " + verifierToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verdict\":\"VERIFIED\",\"level\":\"EXPERT\","
                                + "\"rationale\":\"Checked against the authority notice.\",\"sourceLinks\":[]}"))
                .andExpect(status().isConflict());

        // verifier starts review, then gives a verdict
        mockMvc.perform(put("/api/verifier/claims/" + claimId + "/start-review")
                        .header("Authorization", "Bearer " + verifierToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(put("/api/verifier/claims/" + claimId + "/verdict")
                        .header("Authorization", "Bearer " + verifierToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verdict\":\"VERIFIED\",\"level\":\"EXPERT\","
                                + "\"rationale\":\"The authority notice confirms restoration tomorrow.\","
                                + "\"sourceLinks\":[\"https://news.example.invalid/water-notice\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verdict").value("VERIFIED"))
                .andExpect(jsonPath("$.level").value("EXPERT"));

        mockMvc.perform(get("/api/claims/" + claimId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VERIFIED"));

        mockMvc.perform(get("/api/claims/" + claimId + "/verifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].verdict").value("VERIFIED"));

        // evidence upload + list + download
        MockMultipartFile file = new MockMultipartFile("file", "notice.txt",
                "text/plain", "authority notice text".getBytes());
        MvcResult evidence = mockMvc.perform(multipart("/api/evidence")
                        .file(file)
                        .param("claimId", String.valueOf(claimId))
                        .param("description", "Authority notice")
                        .header("Authorization", "Bearer " + citizenToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fileName").value("notice.txt"))
                .andReturn();
        long evidenceId = idOf(evidence);

        mockMvc.perform(get("/api/evidence").param("claimId", String.valueOf(claimId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(evidenceId));

        mockMvc.perform(get("/api/evidence/" + evidenceId + "/download"))
                .andExpect(status().isOk());

        // report the claim, duplicate report is 409, admin hides it
        MvcResult report = mockMvc.perform(post("/api/reports")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetType\":\"CLAIM\",\"targetId\":" + claimId
                                + ",\"reason\":\"Testing the report flow\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long reportId = idOf(report);

        mockMvc.perform(post("/api/reports")
                        .header("Authorization", "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetType\":\"CLAIM\",\"targetId\":" + claimId
                                + ",\"reason\":\"Testing the report flow again\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/admin/reports/" + reportId + "/resolve")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"action\":\"HIDE_CONTENT\",\"note\":\"Hidden in smoke test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // hidden claim is not public anymore
        mockMvc.perform(get("/api/claims/" + claimId))
                .andExpect(status().isNotFound());

        // health is public, unknown API route needs auth, SPA route serves index
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/does-not-exist"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/claims"))
                .andExpect(status().isOk());
    }
}
