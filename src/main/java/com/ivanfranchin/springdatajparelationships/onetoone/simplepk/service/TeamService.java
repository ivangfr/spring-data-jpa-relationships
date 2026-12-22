package com.ivanfranchin.springdatajparelationships.onetoone.simplepk.service;

import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.exception.TeamNotFoundException;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.model.Team;
import com.ivanfranchin.springdatajparelationships.onetoone.simplepk.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class TeamService {

  private final TeamRepository teamRepository;

  public Team validateAndGetTeam(Long id) {
    return teamRepository.findById(id).orElseThrow(() -> new TeamNotFoundException(id));
  }

  public Team saveTeam(Team team) {
    return teamRepository.save(team);
  }

  public void deleteTeam(Team team) {
    teamRepository.delete(team);
  }
}
