package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseCapacityExceededException;
import java.util.List;

/**
 * Shared location/capacity rules used by both warehouse creation and replacement, since a
 * replacement is really "create a new warehouse while retiring the one it replaces".
 */
final class WarehouseLocationPolicy {

  private WarehouseLocationPolicy() {}

  static Location resolveValidLocation(LocationResolver locationResolver, String locationIdentifier) {
    Location location = locationResolver.resolveByIdentifier(locationIdentifier);
    if (location == null) {
      throw new InvalidLocationException("Location '" + locationIdentifier + "' is not a valid location.");
    }
    return location;
  }

  /** Active (non-archived) warehouses at the given location, excluding the given business unit code. */
  static List<Warehouse> activeWarehousesAtLocation(
      WarehouseStore warehouseStore, String locationIdentifier, String excludedBusinessUnitCode) {
    return warehouseStore.getAll().stream()
        .filter(warehouse -> warehouse.archivedAt == null)
        .filter(warehouse -> locationIdentifier.equals(warehouse.location))
        .filter(
            warehouse ->
                excludedBusinessUnitCode == null
                    || !excludedBusinessUnitCode.equals(warehouse.businessUnitCode))
        .toList();
  }

  static void ensureCreationIsFeasible(List<Warehouse> activeWarehousesAtLocation, Location location) {
    if (activeWarehousesAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new WarehouseCapacityExceededException(
          "Location '"
              + location.identification
              + "' already has the maximum number of warehouses ("
              + location.maxNumberOfWarehouses
              + ").");
    }
  }

  static void ensureCapacityFits(
      List<Warehouse> activeWarehousesAtLocation, Location location, int newWarehouseCapacity) {
    int usedCapacity = activeWarehousesAtLocation.stream().mapToInt(warehouse -> warehouse.capacity).sum();
    if (usedCapacity + newWarehouseCapacity > location.maxCapacity) {
      throw new WarehouseCapacityExceededException(
          "Warehouse capacity of "
              + newWarehouseCapacity
              + " exceeds the remaining capacity of location '"
              + location.identification
              + "' ("
              + (location.maxCapacity - usedCapacity)
              + " available out of "
              + location.maxCapacity
              + ").");
    }
  }

  static void ensureStockFitsCapacity(Warehouse warehouse) {
    if (warehouse.stock > warehouse.capacity) {
      throw new WarehouseCapacityExceededException(
          "Warehouse stock of " + warehouse.stock + " exceeds its capacity of " + warehouse.capacity + ".");
    }
  }
}
