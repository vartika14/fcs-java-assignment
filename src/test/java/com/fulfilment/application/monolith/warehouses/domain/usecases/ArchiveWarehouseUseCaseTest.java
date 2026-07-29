package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions.WarehouseNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

  private InMemoryWarehouseStore warehouseStore;
  private ArchiveWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    warehouseStore = new InMemoryWarehouseStore();
    useCase = new ArchiveWarehouseUseCase(warehouseStore);
  }

  private static Warehouse warehouse(String buCode) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = 30;
    warehouse.stock = 10;
    return warehouse;
  }

  @Test
  void setsArchivedAtOnActiveWarehouse() {
    Warehouse warehouse = warehouse("MWH.001");
    warehouseStore.create(warehouse);

    useCase.archive(warehouse);

    assertNotNull(warehouse.archivedAt);
  }

  @Test
  void rejectsArchivingAnAlreadyArchivedWarehouse() {
    Warehouse warehouse = warehouse("MWH.001");
    warehouseStore.create(warehouse);
    useCase.archive(warehouse);

    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(warehouse));
  }

  @Test
  void rejectsArchivingNull() {
    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(null));
  }
}
