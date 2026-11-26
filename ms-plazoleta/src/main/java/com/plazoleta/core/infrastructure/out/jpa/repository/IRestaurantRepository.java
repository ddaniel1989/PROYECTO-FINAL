package com.plazoleta.core.infrastructure.out.jpa.repository;

import com.plazoleta.core.infrastructure.out.jpa.entity.RestaurantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRestaurantRepository extends JpaRepository<RestaurantEntity, Long> {}
