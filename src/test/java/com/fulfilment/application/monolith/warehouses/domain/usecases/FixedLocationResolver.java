package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.util.List;

class FixedLocationResolver implements LocationResolver {

  private final List<Location> locations;

  FixedLocationResolver(Location... locations) {
    this.locations = List.of(locations);
  }

  @Override
  public Location resolveByIdentifier(String identifier) {
    return locations.stream()
        .filter(location -> location.identification.equals(identifier))
        .findFirst()
        .orElse(null);
  }
}
