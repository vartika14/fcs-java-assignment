package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Marks that a Warehouse acts as a fulfillment unit for a Product sold at a Store. */
@Entity
@Table(
    name = "product_store_warehouse",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_product_store_warehouse",
            columnNames = {"product_id", "store_id", "warehouseBusinessUnitCode"}))
public class ProductStoreWarehouse extends PanacheEntity {

  @ManyToOne(optional = false)
  public Product product;

  @ManyToOne(optional = false)
  public Store store;

  @Column(nullable = false)
  public String warehouseBusinessUnitCode;

  public ProductStoreWarehouse() {}

  public ProductStoreWarehouse(Product product, Store store, String warehouseBusinessUnitCode) {
    this.product = product;
    this.store = store;
    this.warehouseBusinessUnitCode = warehouseBusinessUnitCode;
  }
}
