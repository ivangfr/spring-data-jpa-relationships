package com.ivanfranchin.springdatajparelationships.onetomany.compositepk.rest;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.springdatajparelationships.MyContainers;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.model.Player;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.model.Weapon;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.model.WeaponPk;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.repository.PlayerRepository;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.repository.WeaponRepository;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.rest.dto.CreatePlayerRequest;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.rest.dto.CreateWeaponRequest;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.rest.dto.PlayerResponse;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.rest.dto.WeaponResponse;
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
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties =
        "spring.jpa.properties.hibernate.enable_lazy_load_no_trans=true") // NOTE: Hibernate
// workaround for tests;
// not for production
@ImportTestcontainers(MyContainers.class)
class PlayerWeaponControllerTests implements MyContainers {

  @Autowired private RestTestClient restTestClient;

  @Autowired private PlayerRepository playerRepository;

  @Autowired private WeaponRepository weaponRepository;

  @BeforeEach
  void setUp() {
    playerRepository.deleteAll();
    weaponRepository.deleteAll();
  }

  @Test
  void testGetPlayer() {
    Player player = playerRepository.save(getDefaultPlayer());

    String url = String.format(API_PLAYERS_PLAYER_ID_URL, player.getId());
    PlayerResponse playerResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(PlayerResponse.class)
            .getResponseBody();

    assertThat(playerResponse.id()).isEqualTo(player.getId());
    assertThat(playerResponse.name()).isEqualTo(player.getName());
    assertThat(playerResponse.weapons().size()).isEqualTo(0);
  }

  @Test
  void testCreatePlayer() {
    CreatePlayerRequest createPlayerRequest = new CreatePlayerRequest("Ivan Franchin");
    PlayerResponse playerResponse =
        restTestClient
            .post()
            .uri(API_PLAYERS_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createPlayerRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(PlayerResponse.class)
            .getResponseBody();

    assertThat(playerResponse.id()).isNotNull();
    assertThat(playerResponse.name()).isEqualTo(createPlayerRequest.name());
    assertThat(playerResponse.weapons().size()).isEqualTo(0);

    Optional<Player> playerOptional = playerRepository.findById(playerResponse.id());
    assertThat(playerOptional.isPresent()).isTrue();
    playerOptional.ifPresent(p -> assertThat(p.getName()).isEqualTo(createPlayerRequest.name()));
  }

  @Test
  void testDeletePlayer() {
    Player player = playerRepository.save(getDefaultPlayer());

    String url = String.format("/api/players/%s", player.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Player> playerOptional = playerRepository.findById(player.getId());
    assertThat(playerOptional.isPresent()).isFalse();
  }

  @Test
  void testGetWeapon() {
    Player player = playerRepository.save(getDefaultPlayer());

    Weapon weapon = getDefaultWeapon();
    weapon.setPlayer(player);
    weapon = weaponRepository.save(weapon);

    String url =
        String.format(API_PLAYERS_PLAYER_ID_WEAPONS_WEAPON_ID_URL, player.getId(), weapon.getId());
    WeaponResponse weaponResponse =
        restTestClient
            .get()
            .uri(url)
            .exchange()
            .expectStatus()
            .isOk()
            .returnResult(WeaponResponse.class)
            .getResponseBody();

    assertThat(weaponResponse.id()).isEqualTo(weapon.getId());
    assertThat(weaponResponse.name()).isEqualTo(weapon.getName());
  }

  @Test
  void testAddWeapon() {
    Player player = playerRepository.save(getDefaultPlayer());
    CreateWeaponRequest createWeaponRequest = new CreateWeaponRequest("Machine Gun");

    String url = String.format(API_PLAYERS_PLAYER_ID_WEAPONS_URL, player.getId());
    WeaponResponse weaponResponse =
        restTestClient
            .post()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .body(createWeaponRequest)
            .exchange()
            .expectStatus()
            .isCreated()
            .returnResult(WeaponResponse.class)
            .getResponseBody();

    assertThat(weaponResponse.id()).isNotNull();
    assertThat(weaponResponse.name()).isEqualTo(createWeaponRequest.name());

    Optional<Weapon> weaponOptional =
        weaponRepository.findById(new WeaponPk(weaponResponse.id(), player.getId()));
    assertThat(weaponOptional.isPresent()).isTrue();
    weaponOptional.ifPresent(w -> assertThat(w.getPlayer().getId()).isEqualTo(player.getId()));

    Optional<Player> playerOptional = playerRepository.findById(player.getId());
    assertThat(playerOptional.isPresent()).isTrue();
    playerOptional.ifPresent(p -> {
      assertThat(p.getWeapons().size()).isEqualTo(1);
      weaponOptional.ifPresent(w -> assertThat(p.getWeapons().contains(w)).isTrue());
    });
  }

  @Test
  void testRemoveWeapon() {
    Player player = playerRepository.save(getDefaultPlayer());

    Weapon weaponAux = getDefaultWeapon();
    weaponAux.setPlayer(player);
    final Weapon weapon = weaponRepository.save(weaponAux);

    String url =
        String.format(API_PLAYERS_PLAYER_ID_WEAPONS_WEAPON_ID_URL, player.getId(), weapon.getId());
    restTestClient.delete().uri(url).exchange().expectStatus().isNoContent();

    Optional<Weapon> weaponOptional =
        weaponRepository.findById(new WeaponPk(weapon.getId(), player.getId()));
    assertThat(weaponOptional.isPresent()).isFalse();

    Optional<Player> playerOptional = playerRepository.findById(player.getId());
    assertThat(playerOptional.isPresent()).isTrue();
    playerOptional.ifPresent(p -> {
      assertThat(p.getWeapons().size()).isEqualTo(0);
      assertThat(p.getWeapons().contains(weapon)).isFalse();
    });
  }

  private Player getDefaultPlayer() {
    Player player = new Player();
    player.setName("Ivan Franchin");
    return player;
  }

  private Weapon getDefaultWeapon() {
    Weapon weapon = new Weapon();
    weapon.setId(0L);
    weapon.setName("Machine Gun");
    return weapon;
  }

  private static final String API_PLAYERS_URL = "/api/players";
  private static final String API_PLAYERS_PLAYER_ID_URL = "/api/players/%s";
  private static final String API_PLAYERS_PLAYER_ID_WEAPONS_URL = "/api/players/%s/weapons";
  private static final String API_PLAYERS_PLAYER_ID_WEAPONS_WEAPON_ID_URL =
      "/api/players/%s/weapons/%s";
}
