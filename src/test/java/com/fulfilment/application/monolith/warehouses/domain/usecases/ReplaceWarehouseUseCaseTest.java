package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseCapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

  private static final Location ZWOLLE = new Location("ZWOLLE-001", 1, 40);
  private static final Location AMSTERDAM = new Location("AMSTERDAM-001", 5, 100);

  private InMemoryWarehouseStore warehouseStore;
  private ReplaceWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    warehouseStore = new InMemoryWarehouseStore();
    useCase = new ReplaceWarehouseUseCase(warehouseStore, new FixedLocationResolver(ZWOLLE, AMSTERDAM));
  }

  private static Warehouse warehouse(String buCode, String location, int capacity, int stock) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  @Test
  void replacesActiveWarehouseArchivingThePrevious() {
    Warehouse previous = warehouse("MWH.001", "ZWOLLE-001", 30, 10);
    warehouseStore.create(previous);

    Warehouse replacement = warehouse("MWH.001", "ZWOLLE-001", 35, 10);
    useCase.replace(replacement);

    assertNotNull(previous.archivedAt);
    assertNull(replacement.archivedAt);
    assertEquals(replacement, warehouseStore.findByBusinessUnitCode("MWH.001"));
    assertEquals(2, warehouseStore.getAll().size());
  }

  @Test
  void rejectsWhenNoActiveWarehouseWithThatBusinessUnitCode() {
    assertThrows(
        WarehouseNotFoundException.class,
        () -> useCase.replace(warehouse("MWH.999", "ZWOLLE-001", 30, 10)));
  }

  @Test
  void rejectsWhenStockDoesNotMatchThePreviousWarehouse() {
    warehouseStore.create(warehouse("MWH.001", "ZWOLLE-001", 30, 10));

    assertThrows(
        WarehouseCapacityExceededException.class,
        () -> useCase.replace(warehouse("MWH.001", "ZWOLLE-001", 35, 11)));
  }

  @Test
  void rejectsWhenNewCapacityCannotAccommodatePreviousStock() {
    warehouseStore.create(warehouse("MWH.001", "ZWOLLE-001", 30, 25));

    assertThrows(
        WarehouseCapacityExceededException.class,
        () -> useCase.replace(warehouse("MWH.001", "ZWOLLE-001", 20, 25)));
  }
}
