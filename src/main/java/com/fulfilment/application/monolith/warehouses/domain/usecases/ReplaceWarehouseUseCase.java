package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseCapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    Warehouse previousWarehouse = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (previousWarehouse == null) {
      throw new WarehouseNotFoundException(
          "There is no active warehouse with business unit code '"
              + newWarehouse.businessUnitCode
              + "' to replace.");
    }

    Location location = WarehouseLocationPolicy.resolveValidLocation(locationResolver, newWarehouse.location);

    if (newWarehouse.stock == null || !newWarehouse.stock.equals(previousWarehouse.stock)) {
      throw new WarehouseCapacityExceededException(
          "The new warehouse's stock ("
              + newWarehouse.stock
              + ") must match the stock of the warehouse being replaced ("
              + previousWarehouse.stock
              + ").");
    }

    if (newWarehouse.capacity < previousWarehouse.stock) {
      throw new WarehouseCapacityExceededException(
          "The new warehouse's capacity ("
              + newWarehouse.capacity
              + ") cannot accommodate the stock of the warehouse being replaced ("
              + previousWarehouse.stock
              + ").");
    }

    List<Warehouse> activeWarehousesAtLocation =
        WarehouseLocationPolicy.activeWarehousesAtLocation(
            warehouseStore, location.identification, previousWarehouse.businessUnitCode);

    WarehouseLocationPolicy.ensureCreationIsFeasible(activeWarehousesAtLocation, location);
    WarehouseLocationPolicy.ensureCapacityFits(activeWarehousesAtLocation, location, newWarehouse.capacity);

    previousWarehouse.archivedAt = LocalDateTime.now();
    warehouseStore.update(previousWarehouse);

    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);
  }
}
