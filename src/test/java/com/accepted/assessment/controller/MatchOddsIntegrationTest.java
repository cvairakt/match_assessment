package com.accepted.assessment.controller;

import tools.jackson.databind.json.JsonMapper;
import com.accepted.assessment.dto.request.MatchOddsCreateRequest;
import com.accepted.assessment.dto.request.MatchOddsUpdateRequest;
import com.accepted.assessment.dto.request.MatchRequest;
import com.accepted.assessment.entity.Match;
import com.accepted.assessment.entity.Sport;
import com.accepted.assessment.repository.MatchRepository;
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
class MatchOddsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper objectMapper;

    @Autowired
    private MatchRepository matchRepository;

    private long createMatch() throws Exception {
        MatchRequest request = new MatchRequest();
        request.setDescription("OSFP-PAO");
        request.setMatchDate(LocalDate.now().plusDays(30));
        request.setMatchTime(LocalTime.MAX);
        request.setTeamA("OSFP");
        request.setTeamB("PAO");
        request.setSport("1");

        String body = mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private String createOddsBody(String specifier, String odd){
        MatchOddsCreateRequest request = new MatchOddsCreateRequest();
        request.setSpecifier(specifier);
        request.setOdd(new BigDecimal(odd));
        return objectMapper.writeValueAsString(request);
    }

    private long createOdds(long matchId, String specifier, String odd) throws Exception {
        String body = mockMvc.perform(post("/api/v1/matches/{matchId}/odds", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody(specifier, odd)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private String updateOddsBody(String odd) throws Exception {
        MatchOddsUpdateRequest request = new MatchOddsUpdateRequest();
        request.setOdd(new BigDecimal(odd));
        return objectMapper.writeValueAsString(request);
    }

    private long createPastMatch() {
        Match match = new Match();
        match.setDescription("PAST-MATCH");
        match.setMatchDate(LocalDate.now().minusDays(1));
        match.setMatchTime(LocalTime.NOON);
        match.setTeamA("AEL");
        match.setTeamB("NIK");
        match.setSport(Sport.FOOTBALL);
        return matchRepository.save(match).getId();
    }

    private void makeMatchPast(long matchId) {
        Match match = matchRepository.findById(matchId).orElseThrow();
        match.setMatchDate(LocalDate.now().minusDays(1));
        matchRepository.save(match);
    }

    private long createSecondMatch() throws Exception {
        MatchRequest request = new MatchRequest();
        request.setDescription("AEK-OSFP");
        request.setMatchDate(LocalDate.now().plusDays(30));
        request.setMatchTime(LocalTime.MAX);
        request.setTeamA("AEK");
        request.setTeamB("OSFP");
        request.setSport("2");

        String body = mockMvc.perform(post("/api/v1/matches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void create_createsOdds() throws Exception {
        long matchId = createMatch();

        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody("X", "1.50")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.matchId").value(matchId))
                .andExpect(jsonPath("$.specifier").value("X"))
                .andExpect(jsonPath("$.odd").value(1.50));

        mockMvc.perform(get("/api/v1/matches/{matchId}/odds", matchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void create_whenMatchInPast_returns400() throws Exception {
        long matchId = createPastMatch();

        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody("X", "1.50")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Odds cannot be edited for a match in the past"));
    }

    @Test
    void create_whenMatchMissing_returns404() throws Exception {
        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody("X", "1.50")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Match not found"));
    }

    @Test
    void create_invalidSpecifier_returns400() throws Exception {
        long matchId = createMatch();

        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody("5", "1.50")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("specifier must be one of 1, X, 2")));
    }

    @Test
    void create_oddAtOrBelowOne_returns400() throws Exception {
        long matchId = createMatch();

        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody("X", "1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("odd must be greater than 1")));
    }

    @Test
    void create_duplicateSpecifier_returns409() throws Exception {
        long matchId = createMatch();
        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody("X", "1.50")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/matches/{matchId}/odds", matchId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOddsBody("X", "2.10")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already exist")));

        mockMvc.perform(get("/api/v1/matches/{matchId}/odds", matchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void update_updatesOdd() throws Exception {
        long matchId = createMatch();
        long oddsId = createOdds(matchId, "X", "1.50");

        mockMvc.perform(put("/api/v1/matches/{matchId}/odds/{oddsId}", matchId, oddsId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateOddsBody("2.10")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(oddsId))
                .andExpect(jsonPath("$.specifier").value("X"))
                .andExpect(jsonPath("$.odd").value(2.10));

        mockMvc.perform(get("/api/v1/matches/{matchId}/odds", matchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void update_whenMatchInPast_returns400() throws Exception {
        long matchId = createMatch();
        long oddsId = createOdds(matchId, "X", "1.50");
        makeMatchPast(matchId);

        mockMvc.perform(put("/api/v1/matches/{matchId}/odds/{oddsId}", matchId, oddsId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateOddsBody("2.10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Odds cannot be edited for a match in the past"));
    }

    @Test
    void update_whenMissing_returns404() throws Exception {
        long matchId = createMatch();

        mockMvc.perform(put("/api/v1/matches/{matchId}/odds/{oddsId}", matchId, 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateOddsBody("2.10")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Match odds not found"));
    }

    @Test
    void update_whenOwnedByAnotherMatch_returns404() throws Exception {
        long matchAId = createMatch();
        long matchBId = createSecondMatch();
        long oddsId = createOdds(matchAId, "X", "1.50");

        mockMvc.perform(put("/api/v1/matches/{matchId}/odds/{oddsId}", matchBId, oddsId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateOddsBody("2.10")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Match odds not found"));
    }

    @Test
    void update_oddAtOrBelowOne_returns400() throws Exception {
        long matchId = createMatch();
        long oddsId = createOdds(matchId, "X", "1.50");

        mockMvc.perform(put("/api/v1/matches/{matchId}/odds/{oddsId}", matchId, oddsId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateOddsBody("1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("odd must be greater than 1")));
    }

    @Test
    void delete_whenMatchInPast_returns400() throws Exception {
        long matchId = createMatch();
        long oddsId = createOdds(matchId, "X", "1.50");
        makeMatchPast(matchId);

        mockMvc.perform(delete("/api/v1/matches/{matchId}/odds/{oddsId}", matchId, oddsId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Odds cannot be edited for a match in the past"));
    }

    @Test
    void delete_returns204() throws Exception {
        long matchId = createMatch();
        long oddsId = createOdds(matchId, "X", "1.50");

        mockMvc.perform(delete("/api/v1/matches/{matchId}/odds/{oddsId}", matchId, oddsId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/matches/{matchId}/odds", matchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void delete_whenMissing_returns404() throws Exception {
        long matchId = createMatch();

        mockMvc.perform(delete("/api/v1/matches/{matchId}/odds/{oddsId}", matchId, 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Match odds not found"));
    }

    @Test
    void delete_whenOwnedByAnotherMatch_returns404() throws Exception {
        long matchAId = createMatch();
        long matchBId = createSecondMatch();
        long oddsId = createOdds(matchAId, "X", "1.50");

        mockMvc.perform(delete("/api/v1/matches/{matchId}/odds/{oddsId}", matchBId, oddsId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Match odds not found"));
    }

    @Test
    void getOddsByMatchId_returnsMatchOdds() throws Exception {
        long matchId = createMatch();
        createOdds(matchId, "X", "1.50");

        mockMvc.perform(get("/api/v1/matches/{matchId}/odds", matchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].matchId").value(matchId));
    }

    @Test
    void getOddsByMatchId_whenMatchMissing_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/matches/{matchId}/odds", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Match not found"));
    }
}