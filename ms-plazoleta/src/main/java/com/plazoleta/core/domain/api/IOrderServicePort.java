package com.plazoleta.core.domain.api;

import com.plazoleta.core.domain.model.Order;
import com.plazoleta.core.domain.model.OrderStatus;
import java.util.List;

public interface IOrderServicePort {
    Order createOrder(Order order);
    List<Order> listOrdersByRestaurantAndStatus(Long restaurantId, OrderStatus status);
    List<Order> listOrdersByClient(Long clientId);
    Order assignOrderToChef(Long orderId, Long chefId, Long restaurantId);
    Order markOrderReady(Long orderId, Long chefId);
    Order deliverOrder(Long orderId, String pin);
    Order cancelOrder(Long orderId, Long clientId);
}
