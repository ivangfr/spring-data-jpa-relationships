package com.ivanfranchin.springdatajparelationships.onetoone.simplepk.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.springdatajparelationships.MyContainers;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.model.Team;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.model.TeamDetail;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.repository.TeamRepository;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.rest.dto.CreateTeamDetailRequest;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.rest.dto.CreateTeamRequest;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.rest.dto.TeamResponse;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.rest.dto.UpdateTeamDetailRequest;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.rest.dto.UpdateTeamRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ImportTestcontainers(MyContainers.class)
class TeamDetailControllerTests implements MyContainers {

  @Autowired private RestTestClient restTestClient;

  @Autowired private TeamRepository teamRepository;

  @BeforeEach
  void setUp() {
    teamRepository.deleteAll();
  }

  @Test
  void testGetTeam() {
    Team team = teamRepository.save(getDefaultTeam());

    String url = String.format(API_TEAMS_TEAM_ID_URL, team.getId());
    TeamResponse teamResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(TeamResponse.class)
            .getResponseBody();

    assertThat(teamResponse.id()).isEqualTo(team.getId());
    assertThat(teamResponse.name()).isEqualTo(team.getName());
    assertThat(teamResponse.teamDetail()).isNull();
  }

  @Test
  void testCreateTeam() {
    CreateTeamRequest createTeamRequest = new CreateTeamRequest("White Team");
    TeamResponse teamResponse =
        restTestClient
            .post()
            .uri(API_TEAMS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createTeamRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(TeamResponse.class)
            .getResponseBody();

    assertThat(teamResponse.id()).isNotNull();
    assertThat(teamResponse.name()).isEqualTo(createTeamRequest.name());
    assertThat(teamResponse.teamDetail()).isNull();

    Optional<Team> teamOptional = teamRepository.findById(teamResponse.id());
    assertThat(teamOptional.isPresent()).isTrue();
    teamOptional.ifPresent(t -> assertThat(t.getName()).isEqualTo(createTeamRequest.name()));
  }

  @Test
  void testUpdateTeam() {
    Team team = teamRepository.save(getDefaultTeam());
    UpdateTeamRequest updateTeamRequest = new UpdateTeamRequest("Black Team");

    String url = String.format(API_TEAMS_TEAM_ID_URL, team.getId());
    TeamResponse teamResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateTeamRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(TeamResponse.class)
            .getResponseBody();

    assertThat(teamResponse.name()).isEqualTo(updateTeamRequest.name());

    Optional<Team> teamOptional = teamRepository.findById(team.getId());
    assertThat(teamOptional.isPresent()).isTrue();
    teamOptional.ifPresent(t -> assertThat(t.getName()).isEqualTo(updateTeamRequest.name()));
  }

  @Test
  void testDeleteTeam() {
    Team team = teamRepository.save(getDefaultTeam());

    String url = String.format(API_TEAMS_TEAM_ID_URL, team.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Team> teamOptional = teamRepository.findById(team.getId());
    assertThat(teamOptional.isPresent()).isFalse();
  }

  @Test
  void testAddTeamDetail() {
    Team team = teamRepository.save(getDefaultTeam());
    CreateTeamDetailRequest createTeamDetailRequest =
        new CreateTeamDetailRequest("This team is awesome");

    String url = String.format(API_TEAMS_TEAM_ID_TEAMS_DETAILS_URL, team.getId());
    TeamResponse teamResponse =
        restTestClient
            .post()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createTeamDetailRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(TeamResponse.class)
            .getResponseBody();

    assertThat(teamResponse.teamDetail()).isNotNull();
    assertThat(teamResponse.teamDetail().description())
        .isEqualTo(createTeamDetailRequest.description());

    Optional<Team> teamOptional = teamRepository.findById(team.getId());
    assertThat(teamOptional.isPresent()).isTrue();
    teamOptional.ifPresent(t -> {
      assertThat(t.getTeamDetail()).isNotNull();
      assertThat(t.getTeamDetail().getDescription())
          .isEqualTo(createTeamDetailRequest.description());
    });
  }

  @Test
  void testUpdateTeamDetail() {
    Team team = getDefaultTeam();
    team.addTeamDetail(getDefaultTeamDetail());
    team = teamRepository.save(team);

    UpdateTeamDetailRequest updateTeamDetailRequest =
        new UpdateTeamDetailRequest("This team is excellent");

    String url = String.format(API_TEAMS_TEAM_ID_TEAMS_DETAILS_URL, team.getId());
    TeamResponse teamResponse =
        restTestClient
            .put()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(updateTeamDetailRequest)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(TeamResponse.class)
            .getResponseBody();

    assertThat(teamResponse.teamDetail()).isNotNull();
    assertThat(teamResponse.teamDetail().description())
        .isEqualTo(updateTeamDetailRequest.description());

    Optional<Team> teamOptional = teamRepository.findById(team.getId());
    assertThat(teamOptional.isPresent()).isTrue();
    teamOptional.ifPresent(t -> {
      assertThat(t.getTeamDetail()).isNotNull();
      assertThat(t.getTeamDetail().getDescription())
          .isEqualTo(updateTeamDetailRequest.description());
    });
  }

  @Test
  void testDeleteTeamDetail() {
    Team team = getDefaultTeam();
    team.addTeamDetail(getDefaultTeamDetail());
    team = teamRepository.save(team);

    String url = String.format(API_TEAMS_TEAM_ID_TEAMS_DETAILS_URL, team.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Team> teamOptional = teamRepository.findById(team.getId());
    assertThat(teamOptional.isPresent()).isTrue();
    teamOptional.ifPresent(t -> assertThat(t.getTeamDetail()).isNull());
  }

  private Team getDefaultTeam() {
    Team team = new Team();
    team.setName("White Team");
    return team;
  }

  private TeamDetail getDefaultTeamDetail() {
    TeamDetail teamDetail = new TeamDetail();
    teamDetail.setDescription("This team is awesome");
    return teamDetail;
  }

  private static final String API_TEAMS_URL = "/api/teams";
  private static final String API_TEAMS_TEAM_ID_URL = "/api/teams/%s";
  private static final String API_TEAMS_TEAM_ID_TEAMS_DETAILS_URL = "/api/teams/%s/team-details";
}
