package com.plazoleta.core.domain.api;

import com.plazoleta.core.domain.model.Restaurant;
import java.util.List;

public interface IRestaurantServicePort {
    Restaurant createRestaurant(Restaurant restaurant);
    List<Restaurant> listRestaurants();
    Restaurant getRestaurantById(Long id);
}
