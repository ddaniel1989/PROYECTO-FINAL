package com.plazoleta.core.domain.spi;

import com.plazoleta.core.domain.model.Order;
import com.plazoleta.core.domain.model.OrderStatus;

public interface IExternalIntegrationPort {
    boolean isUserOwner(Long userId);
    void sendSmsNotification(String phone, String message);
    void registerTraceability(Order order, OrderStatus previousStatus, OrderStatus newStatus);
}
