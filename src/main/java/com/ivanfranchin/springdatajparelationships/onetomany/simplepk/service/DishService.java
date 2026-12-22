package com.ivanfranchin.springdatajparelationships.onetomany.simplepk.service;

import com.ivanfranchin.springdatajparelationships.onetomany.simplepk.exception.DishNotFoundException;
import com.ivanfranchin.springdatajparelationships.onetomany.simplepk.model.Dish;
import com.ivanfranchin.springdatajparelationships.onetomany.simplepk.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class DishService {

  private final DishRepository dishRepository;

  public Dish validateAndGetDish(Long dishId, Long restaurantId) {
    return dishRepository
        .findByIdAndRestaurantId(dishId, restaurantId)
        .orElseThrow(() -> new DishNotFoundException(dishId, restaurantId));
  }

  public Dish saveDish(Dish dish) {
    return dishRepository.save(dish);
  }

  public void deleteDish(Dish dish) {
    dishRepository.delete(dish);
  }
}
