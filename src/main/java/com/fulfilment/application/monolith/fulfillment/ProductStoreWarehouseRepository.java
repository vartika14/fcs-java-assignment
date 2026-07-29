package com.fulfilment.application.monolith.fulfillment;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ProductStoreWarehouseRepository implements PanacheRepository<ProductStoreWarehouse> {

  public List<ProductStoreWarehouse> forProductAndStore(Long productId, Long storeId) {
    return list("product.id = ?1 and store.id = ?2", productId, storeId);
  }

  public List<ProductStoreWarehouse> forStore(Long storeId) {
    return list("store.id = ?1", storeId);
  }

  public List<ProductStoreWarehouse> forWarehouse(String warehouseBusinessUnitCode) {
    return list("warehouseBusinessUnitCode = ?1", warehouseBusinessUnitCode);
  }

  public ProductStoreWarehouse find(Long productId, Long storeId, String warehouseBusinessUnitCode) {
    return find(
            "product.id = ?1 and store.id = ?2 and warehouseBusinessUnitCode = ?3",
            productId,
            storeId,
            warehouseBusinessUnitCode)
        .firstResult();
  }
}
