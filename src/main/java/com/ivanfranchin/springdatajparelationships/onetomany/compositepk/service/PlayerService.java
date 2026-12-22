package com.ivanfranchin.springdatajparelationships.onetomany.compositepk.service;

import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.exception.PlayerNotFoundException;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.model.Player;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class PlayerService {

  private final PlayerRepository playerRepository;

  public Player validateAndGetPlayer(Long id) {
    return playerRepository.findById(id).orElseThrow(() -> new PlayerNotFoundException(id));
  }

  public Player savePlayer(Player player) {
    return playerRepository.save(player);
  }

  public void deletePlayer(Player player) {
    playerRepository.delete(player);
  }
}
