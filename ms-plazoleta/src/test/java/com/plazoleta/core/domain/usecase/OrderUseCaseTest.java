package com.plazoleta.core.domain.usecase;

import com.plazoleta.core.domain.exception.DomainException;
import com.plazoleta.core.domain.model.*;
import com.plazoleta.core.domain.spi.IExternalIntegrationPort;
import com.plazoleta.core.domain.spi.IPlazoletaPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderUseCaseTest {

    private IPlazoletaPersistencePort persistencePort;
    private IExternalIntegrationPort externalPort;
    private OrderUseCase orderUseCase;

    @BeforeEach
    void setUp() {
        persistencePort = Mockito.mock(IPlazoletaPersistencePort.class);
        externalPort = Mockito.mock(IExternalIntegrationPort.class);
        orderUseCase = new OrderUseCase(persistencePort, externalPort);
    }

    @Test
    void createOrder_WhenClientAlreadyHasActiveOrder_ThrowsException() {
        when(persistencePort.clientHasActiveOrder(10L)).thenReturn(true);
        Order order = Order.builder().idCliente(10L).idRestaurante(1L).build();
        assertThrows(DomainException.class, () -> orderUseCase.createOrder(order));
    }

    @Test
    void deliverOrder_InvalidPin_ThrowsException() {
        Order order = Order.builder().id(1L).estado(OrderStatus.LISTO).pinSeguridad("123456").build();
        when(persistencePort.findOrderById(1L)).thenReturn(Optional.of(order));
        assertThrows(DomainException.class, () -> orderUseCase.deliverOrder(1L, "000000"));
    }

    @Test
    void cancelOrder_WhenPending_Success() {
        Order order = Order.builder().id(1L).idCliente(10L).estado(OrderStatus.PENDIENTE).build();
        when(persistencePort.findOrderById(1L)).thenReturn(Optional.of(order));
        when(persistencePort.saveOrder(any())).thenAnswer(i -> i.getArgument(0));

        Order canceled = orderUseCase.cancelOrder(1L, 10L);
        assertEquals(OrderStatus.CANCELADO, canceled.getEstado());
        verify(externalPort, times(1)).registerTraceability(any(), eq(OrderStatus.PENDIENTE), eq(OrderStatus.CANCELADO));
    }
}
