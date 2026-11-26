package com.plazoleta.core.domain.api;

import com.plazoleta.core.domain.model.Dish;
import java.util.List;

public interface IDishServicePort {
    Dish createDish(Dish dish, Long ownerId);
    Dish updateDish(Long dishId, Integer precio, String descripcion, Long ownerId);
    Dish toggleDishStatus(Long dishId, Boolean activo, Long ownerId);
    List<Dish> listDishesByRestaurant(Long restaurantId, String categoria);
}
