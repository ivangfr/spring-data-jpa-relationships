package com.ivanfranchin.springdatajparelationships.onetomany.compositepk.service;

import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.exception.WeaponNotFoundException;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.model.Weapon;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.model.WeaponPk;
import com.ivanfranchin.springdatajparelationships.onetomany.compositepk.repository.WeaponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class WeaponService {

  private final WeaponRepository weaponRepository;

  public Weapon validateAndGetWeapon(Long playerId, Long weaponId) {
    WeaponPk weaponPk = new WeaponPk(weaponId, playerId);
    return weaponRepository
        .findById(weaponPk)
        .orElseThrow(() -> new WeaponNotFoundException(weaponPk));
  }

  public Weapon saveWeapon(Weapon weapon) {
    return weaponRepository.save(weapon);
  }

  public void deleteWeapon(Weapon weapon) {
    weaponRepository.delete(weapon);
  }
}
