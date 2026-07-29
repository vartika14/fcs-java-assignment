package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseAlreadyExistsException;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new WarehouseAlreadyExistsException(
          "A warehouse with business unit code '" + warehouse.businessUnitCode + "' already exists.");
    }

    Location location = WarehouseLocationPolicy.resolveValidLocation(locationResolver, warehouse.location);

    List<Warehouse> activeWarehousesAtLocation =
        WarehouseLocationPolicy.activeWarehousesAtLocation(warehouseStore, location.identification, null);

    WarehouseLocationPolicy.ensureCreationIsFeasible(activeWarehousesAtLocation, location);
    WarehouseLocationPolicy.ensureStockFitsCapacity(warehouse);
    WarehouseLocationPolicy.ensureCapacityFits(activeWarehousesAtLocation, location, warehouse.capacity);

    warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;

    warehouseStore.create(warehouse);
  }
}
