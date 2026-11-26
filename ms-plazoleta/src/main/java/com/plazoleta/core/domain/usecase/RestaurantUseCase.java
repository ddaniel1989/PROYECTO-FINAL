package com.plazoleta.core.domain.usecase;

import com.plazoleta.core.domain.api.IRestaurantServicePort;
import com.plazoleta.core.domain.exception.DomainException;
import com.plazoleta.core.domain.model.Restaurant;
import com.plazoleta.core.domain.spi.IExternalIntegrationPort;
import com.plazoleta.core.domain.spi.IPlazoletaPersistencePort;

import java.util.List;
import java.util.regex.Pattern;

public class RestaurantUseCase implements IRestaurantServicePort {

    private final IPlazoletaPersistencePort persistencePort;
    private final IExternalIntegrationPort externalPort;

    private static final Pattern NIT_PATTERN = Pattern.compile("^\\d+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d{1,12}$");
    private static final Pattern ONLY_NUMBERS = Pattern.compile("^\\d+$");

    public RestaurantUseCase(IPlazoletaPersistencePort persistencePort, IExternalIntegrationPort externalPort) {
        this.persistencePort = persistencePort;
        this.externalPort = externalPort;
    }

    @Override
    public Restaurant createRestaurant(Restaurant restaurant) {
        if (restaurant.getNit() == null || !NIT_PATTERN.matcher(restaurant.getNit()).matches()) {
            throw new DomainException("El NIT debe ser únicamente numérico.");
        }
        if (restaurant.getTelefono() == null || !PHONE_PATTERN.matcher(restaurant.getTelefono()).matches()) {
            throw new DomainException("El teléfono del restaurante debe ser numérico y máximo 13 caracteres.");
        }
        if (restaurant.getNombre() == null || ONLY_NUMBERS.matcher(restaurant.getNombre().trim()).matches()) {
            throw new DomainException("El nombre del restaurante no puede contener solo números.");
        }
        if (!externalPort.isUserOwner(restaurant.getIdPropietario())) {
            throw new DomainException("El ID proporcionado no corresponde a un usuario con rol PROPIETARIO.");
        }
        return persistencePort.saveRestaurant(restaurant);
    }

    @Override
    public List<Restaurant> listRestaurants() {
        return persistencePort.findAllRestaurants();
    }

    @Override
    public Restaurant getRestaurantById(Long id) {
        return persistencePort.findRestaurantById(id)
                .orElseThrow(() -> new DomainException("Restaurante no encontrado."));
    }
}
