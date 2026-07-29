package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseAlreadyExistsException;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseCapacityExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  private static final Location ZWOLLE = new Location("ZWOLLE-001", 1, 40);
  private static final Location AMSTERDAM = new Location("AMSTERDAM-001", 5, 100);

  private InMemoryWarehouseStore warehouseStore;
  private CreateWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    warehouseStore = new InMemoryWarehouseStore();
    useCase = new CreateWarehouseUseCase(warehouseStore, new FixedLocationResolver(ZWOLLE, AMSTERDAM));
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
  void createsWarehouseWhenAllValidationsPass() {
    Warehouse warehouse = warehouse("MWH.100", "AMSTERDAM-001", 50, 10);

    useCase.create(warehouse);

    assertEquals(1, warehouseStore.getAll().size());
    assertNotNull(warehouse.createdAt);
    assertEquals(warehouse, warehouseStore.findByBusinessUnitCode("MWH.100"));
  }

  @Test
  void rejectsDuplicateBusinessUnitCode() {
    useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 50, 10));

    assertThrows(
        WarehouseAlreadyExistsException.class,
        () -> useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 10, 5)));
  }

  @Test
  void rejectsUnknownLocation() {
    assertThrows(
        InvalidLocationException.class,
        () -> useCase.create(warehouse("MWH.200", "NOWHERE-999", 10, 5)));
  }

  @Test
  void rejectsCreationWhenLocationReachedMaxNumberOfWarehouses() {
    useCase.create(warehouse("MWH.001", "ZWOLLE-001", 30, 10)); // ZWOLLE-001 allows only 1 warehouse

    assertThrows(
        WarehouseCapacityExceededException.class,
        () -> useCase.create(warehouse("MWH.002", "ZWOLLE-001", 5, 1)));
  }

  @Test
  void rejectsWhenStockExceedsCapacity() {
    assertThrows(
        WarehouseCapacityExceededException.class,
        () -> useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 10, 20)));
  }

  @Test
  void rejectsWhenCapacityExceedsRemainingLocationCapacity() {
    useCase.create(warehouse("MWH.100", "AMSTERDAM-001", 90, 10)); // AMSTERDAM-001 max capacity is 100

    assertThrows(
        WarehouseCapacityExceededException.class,
        () -> useCase.create(warehouse("MWH.101", "AMSTERDAM-001", 20, 5)));
  }
}
