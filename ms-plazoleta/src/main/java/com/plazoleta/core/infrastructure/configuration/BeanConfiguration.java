package com.plazoleta.core.infrastructure.configuration;

import com.plazoleta.core.domain.api.*;
import com.plazoleta.core.domain.spi.*;
import com.plazoleta.core.domain.usecase.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public IRestaurantServicePort restaurantServicePort(IPlazoletaPersistencePort p, IExternalIntegrationPort e) {
        return new RestaurantUseCase(p, e);
    }

    @Bean
    public IDishServicePort dishServicePort(IPlazoletaPersistencePort p) {
        return new DishUseCase(p);
    }

    @Bean
    public IOrderServicePort orderServicePort(IPlazoletaPersistencePort p, IExternalIntegrationPort e) {
        return new OrderUseCase(p, e);
    }
}
