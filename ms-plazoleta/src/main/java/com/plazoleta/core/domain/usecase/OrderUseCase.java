package com.plazoleta.core.domain.usecase;

import com.plazoleta.core.domain.api.IOrderServicePort;
import com.plazoleta.core.domain.exception.DomainException;
import com.plazoleta.core.domain.model.*;
import com.plazoleta.core.domain.spi.IExternalIntegrationPort;
import com.plazoleta.core.domain.spi.IPlazoletaPersistencePort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

public class OrderUseCase implements IOrderServicePort {

    private final IPlazoletaPersistencePort persistencePort;
    private final IExternalIntegrationPort externalPort;

    public OrderUseCase(IPlazoletaPersistencePort persistencePort, IExternalIntegrationPort externalPort) {
        this.persistencePort = persistencePort;
        this.externalPort = externalPort;
    }

    @Override
    public Order createOrder(Order order) {
        if (persistencePort.clientHasActiveOrder(order.getIdCliente())) {
            throw new DomainException("Ya tienes un pedido activo (PENDIENTE, EN_PREPARACION o LISTO). Debes finalizarlo o cancelarlo antes de pedir otro.");
        }
        persistencePort.findRestaurantById(order.getIdRestaurante())
                .orElseThrow(() -> new DomainException("El restaurante seleccionado no existe."));

        if (order.getPlatos() == null || order.getPlatos().isEmpty()) {
            throw new DomainException("El pedido debe contener al menos un plato.");
        }

        for (OrderItem item : order.getPlatos()) {
            Dish dish = persistencePort.findDishById(item.getIdPlato())
                    .orElseThrow(() -> new DomainException("Plato no encontrado ID: " + item.getIdPlato()));
            if (!dish.getIdRestaurante().equals(order.getIdRestaurante())) {
                throw new DomainException("Todos los platos del pedido deben pertenecer al mismo restaurante.");
            }
            if (!Boolean.TRUE.equals(dish.getActivo())) {
                throw new DomainException("El plato '" + dish.getNombre() + "' no está disponible actualmente.");
            }
            item.setNombrePlato(dish.getNombre());
            item.setPrecioUnitario(dish.getPrecio());
        }

        order.setFecha(LocalDateTime.now());
        order.setEstado(OrderStatus.PENDIENTE);
        Order saved = persistencePort.saveOrder(order);
        externalPort.registerTraceability(saved, null, OrderStatus.PENDIENTE);
        return saved;
    }

    @Override
    public List<Order> listOrdersByRestaurantAndStatus(Long restaurantId, OrderStatus status) {
        return persistencePort.findOrdersByRestaurantAndStatus(restaurantId, status);
    }

    @Override
    public List<Order> listOrdersByClient(Long clientId) {
        return persistencePort.findOrdersByClient(clientId);
    }

    @Override
    public Order assignOrderToChef(Long orderId, Long chefId, Long restaurantId) {
        Order order = persistencePort.findOrderById(orderId)
                .orElseThrow(() -> new DomainException("Pedido no encontrado."));
        if (!order.getIdRestaurante().equals(restaurantId)) {
            throw new DomainException("Este pedido pertenece a otro restaurante.");
        }
        if (order.getEstado() != OrderStatus.PENDIENTE) {
            throw new DomainException("Solo se pueden aceptar pedidos en estado PENDIENTE.");
        }
        OrderStatus prev = order.getEstado();
        order.setEstado(OrderStatus.EN_PREPARACION);
        order.setIdChef(chefId);
        Order saved = persistencePort.saveOrder(order);
        externalPort.registerTraceability(saved, prev, OrderStatus.EN_PREPARACION);
        return saved;
    }

    @Override
    public Order markOrderReady(Long orderId, Long chefId) {
        Order order = persistencePort.findOrderById(orderId)
                .orElseThrow(() -> new DomainException("Pedido no encontrado."));
        if (order.getEstado() != OrderStatus.EN_PREPARACION) {
            throw new DomainException("Solo se pueden marcar como LISTO pedidos en estado EN_PREPARACION.");
        }
        OrderStatus prev = order.getEstado();
        String pin = String.format("%06d", new Random().nextInt(999999));
        order.setEstado(OrderStatus.LISTO);
        order.setPinSeguridad(pin);
        Order saved = persistencePort.saveOrder(order);

        String smsMsg = "Plazoleta de Comidas: Tu pedido #" + order.getId() + " está LISTO. Reclámalo con el PIN: " + pin;
        externalPort.sendSmsNotification(order.getCelularCliente(), smsMsg);
        externalPort.registerTraceability(saved, prev, OrderStatus.LISTO);
        return saved;
    }

    @Override
    public Order deliverOrder(Long orderId, String pin) {
        Order order = persistencePort.findOrderById(orderId)
                .orElseThrow(() -> new DomainException("Pedido no encontrado."));
        if (order.getEstado() != OrderStatus.LISTO) {
            throw new DomainException("Solo se pueden entregar pedidos que estén en estado LISTO.");
        }
        if (order.getPinSeguridad() == null || !order.getPinSeguridad().equals(pin)) {
            throw new DomainException("El PIN de seguridad proporcionado es incorrecto.");
        }
        OrderStatus prev = order.getEstado();
        order.setEstado(OrderStatus.ENTREGADO);
        Order saved = persistencePort.saveOrder(order);
        externalPort.registerTraceability(saved, prev, OrderStatus.ENTREGADO);
        return saved;
    }

    @Override
    public Order cancelOrder(Long orderId, Long clientId) {
        Order order = persistencePort.findOrderById(orderId)
                .orElseThrow(() -> new DomainException("Pedido no encontrado."));
        if (!order.getIdCliente().equals(clientId)) {
            throw new DomainException("No tienes permiso para cancelar este pedido.");
        }
        if (order.getEstado() != OrderStatus.PENDIENTE) {
            externalPort.sendSmsNotification(order.getCelularCliente(),
                    "Lo sentimos, tu pedido #" + order.getId() + " ya está en preparación y no puede cancelarse.");
            throw new DomainException("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse.");
        }
        OrderStatus prev = order.getEstado();
        order.setEstado(OrderStatus.CANCELADO);
        Order saved = persistencePort.saveOrder(order);
        externalPort.registerTraceability(saved, prev, OrderStatus.CANCELADO);
        return saved;
    }
}
