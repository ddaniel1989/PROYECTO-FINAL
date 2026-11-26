package com.plazoleta.core.infrastructure.out.jpa.repository;

import com.plazoleta.core.infrastructure.out.jpa.entity.DishEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IDishRepository extends JpaRepository<DishEntity, Long> {
    List<DishEntity> findByIdRestaurante(Long idRestaurante);
}
