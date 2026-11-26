package com.plazoleta.core.infrastructure.out.jpa.repository;

import com.plazoleta.core.domain.model.OrderStatus;
import com.plazoleta.core.infrastructure.out.jpa.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IOrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByIdRestauranteAndEstado(Long idRestaurante, OrderStatus estado);
    List<OrderEntity> findByIdRestaurante(Long idRestaurante);
    List<OrderEntity> findByIdCliente(Long idCliente);
    boolean existsByIdClienteAndEstadoIn(Long idCliente, List<OrderStatus> estados);
}
