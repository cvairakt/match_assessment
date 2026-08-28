package com.accepted.assessment.controller;

import tools.jackson.databind.json.JsonMapper;
import com.accepted.assessment.dto.request.MatchOddsCreateRequest;
import com.accepted.assessment.dto.request.MatchRequest;
import com.accepted.assessment.dto.request.MatchUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MatchControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    private static final LocalDate MATCH_DATE = LocalDate.now().plusDays(30);
    private static final LocalTime MATCH_TIME = LocalTime.MAX;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private MatchRequest validRequest() {
        MatchRequest request = new MatchRequest();
        request.setDescription("OSFP-PAO");
        request.setMatchDate(MATCH_DATE);
        request.setMatchTime(MATCH_TIME);
        request.setTeamA("OSFP");
        request.setTeamB("PAO");
        request.setSport("1");
        return request;
    }

    @Test
    void createMatch_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.description").value("OSFP-PAO"))
                .andExpect(jsonPath("$.matchDate").value(MATCH_DATE.format(DATE_FORMAT)))
                .andExpect(jsonPath("$.matchTime").value(MATCH_TIME.format(TIME_FORMAT)))
                .andExpect(jsonPath("$.teamA").value("OSFP"))
                .andExpect(jsonPath("$.teamB").value("PAO"))
                .andExpect(jsonPath("$.sport").value("1"))
                .andExpect(jsonPath("$.odds").isArray());
    }

    @Test
    void getAllMatches_returnsList() throws Exception {
        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void getAllMatches_filtersByTeam() throws Exception {
        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated());

        MatchRequest other = validRequest();
        other.setDescription("AEK-GALATASARAY");
        other.setTeamA("AEK");
        other.setTeamB("GALATASARAY");
        other.setMatchDate(MATCH_DATE.plusDays(1));
        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(other)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/matches").param("team", "OSFP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description").value("OSFP-PAO"));

        mockMvc.perform(get("/api/v1/matches").param("team", "aek"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description").value("AEK-GALATASARAY"));
    }

    @Test
    void getMatchById_returnsMatch() throws Exception {
        String body = mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(body).get("id").asLong();

        mockMvc.perform(get("/api/v1/matches/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.description").value("OSFP-PAO"))
                .andExpect(jsonPath("$.odds").isArray());
    }

    @Test
    void getMatchById_includesNestedOddsWithoutMatchId() throws Exception {
        String body = mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        MatchOddsCreateRequest oddsRequest = new MatchOddsCreateRequest();
        oddsRequest.setSpecifier("X");
        oddsRequest.setOdd(new BigDecimal("1.50"));
        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(oddsRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/matches/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.odds", hasSize(1)))
                .andExpect(jsonPath("$.odds[0].id").isNumber())
                .andExpect(jsonPath("$.odds[0].specifier").value("X"))
                .andExpect(jsonPath("$.odds[0].odd").value(1.50))
                .andExpect(jsonPath("$.odds[0].matchId").doesNotExist());
    }

    @Test
    void getMatchById_whenMissing_returns404WithErrorBody() throws Exception {
        mockMvc.perform(get("/api/v1/matches/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Match not found"))
                .andExpect(jsonPath("$.path").value("/api/v1/matches/999"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void updateMatch_returnsUpdatedMatch() throws Exception {
        String body = mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        MatchUpdateRequest updated = new MatchUpdateRequest();
        updated.setDescription("GALATASARAY-FENBAHCE");
        updated.setMatchDate(LocalDate.now().plusDays(15));
        updated.setMatchTime(LocalTime.MAX);

        mockMvc.perform(put("/api/v1/matches/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.description").value("GALATASARAY-FENBAHCE"))
                .andExpect(jsonPath("$.teamA").value("OSFP"))
                .andExpect(jsonPath("$.teamB").value("PAO"))
                .andExpect(jsonPath("$.sport").value("1"));
    }

    @Test
    void updateMatch_withTeamsOrSport_returns400() throws Exception {
        String body = mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        String payload = """
                {"description":"GALATASARAY-FENBAHCE","sport":"2","teamA":"GALATASARAY","teamB":"FENBAHCE"}""";

        mockMvc.perform(put("/api/v1/matches/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateMatch_whenMissing_returns404() throws Exception {
        MatchUpdateRequest updated = new MatchUpdateRequest();
        updated.setDescription("GALATASARAY-FENBAHCE");
        updated.setMatchDate(LocalDate.now().plusDays(15));
        updated.setMatchTime(LocalTime.MAX);

        mockMvc.perform(put("/api/v1/matches/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMatch_returns204() throws Exception {
        String body = mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(body).get("id").asLong();

        mockMvc.perform(delete("/api/v1/matches/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/v1/matches/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void createMatch_missingDescription_returns400() throws Exception {
        MatchRequest request = validRequest();
        request.setDescription(null);

        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("description is required")));
    }

    @Test
    void createMatch_invalidSport_returns400() throws Exception {
        MatchRequest request = validRequest();
        request.setSport("9");

        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("sport must be one of 1, 2")));
    }

    @Test
    void createMatch_equalTeams_returns400() throws Exception {
        MatchRequest request = validRequest();
        request.setTeamB("OSFP");

        mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Team A and Team B cannot be the same")));
    }
}