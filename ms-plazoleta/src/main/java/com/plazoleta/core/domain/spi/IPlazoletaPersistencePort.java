package com.plazoleta.core.domain.spi;

import com.plazoleta.core.domain.model.*;
import java.util.List;
import java.util.Optional;

public interface IPlazoletaPersistencePort {
    Restaurant saveRestaurant(Restaurant restaurant);
    Optional<Restaurant> findRestaurantById(Long id);
    List<Restaurant> findAllRestaurants();

    Dish saveDish(Dish dish);
    Optional<Dish> findDishById(Long id);
    List<Dish> findDishesByRestaurant(Long restaurantId);

    Order saveOrder(Order order);
    Optional<Order> findOrderById(Long id);
    List<Order> findOrdersByRestaurantAndStatus(Long restaurantId, OrderStatus status);
    List<Order> findOrdersByClient(Long clientId);
    boolean clientHasActiveOrder(Long clientId);
}
