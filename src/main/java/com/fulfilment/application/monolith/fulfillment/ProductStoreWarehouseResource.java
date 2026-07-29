package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Associates a Warehouse as a fulfillment unit for a Product sold at a Store, enforcing:
 * a Product may be fulfilled by at most 2 Warehouses per Store, a Store may be fulfilled by at
 * most 3 distinct Warehouses, and a Warehouse may stock at most 5 distinct Products.
 */
@Path("product/{productId}/store/{storeId}/warehouse")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class ProductStoreWarehouseResource {

  private static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  private static final int MAX_WAREHOUSES_PER_STORE = 3;
  private static final int MAX_PRODUCTS_PER_WAREHOUSE = 5;

  @Inject ProductStoreWarehouseRepository assignmentRepository;
  @Inject ProductRepository productRepository;
  @Inject WarehouseRepository warehouseRepository;

  @GET
  public List<String> listFulfillingWarehouses(
      @PathParam("productId") Long productId, @PathParam("storeId") Long storeId) {
    return assignmentRepository.forProductAndStore(productId, storeId).stream()
        .map(assignment -> assignment.warehouseBusinessUnitCode)
        .toList();
  }

  @POST
  @Path("{businessUnitCode}")
  @Transactional
  public Response assign(
      @PathParam("productId") Long productId,
      @PathParam("storeId") Long storeId,
      @PathParam("businessUnitCode") String businessUnitCode) {

    Product product = productRepository.findById(productId);
    if (product == null) {
      throw new WebApplicationException("Product with id of " + productId + " does not exist.", 404);
    }

    Store store = Store.findById(storeId);
    if (store == null) {
      throw new WebApplicationException("Store with id of " + storeId + " does not exist.", 404);
    }

    if (warehouseRepository.findByBusinessUnitCode(businessUnitCode) == null) {
      throw new WebApplicationException(
          "Warehouse with business unit code of " + businessUnitCode + " does not exist.", 404);
    }

    if (assignmentRepository.find(productId, storeId, businessUnitCode) != null) {
      throw new WebApplicationException(
          "Warehouse "
              + businessUnitCode
              + " already fulfills product "
              + productId
              + " at store "
              + storeId
              + ".",
          409);
    }

    List<ProductStoreWarehouse> forProductAtStore = assignmentRepository.forProductAndStore(productId, storeId);
    if (forProductAtStore.size() >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
      throw new WebApplicationException(
          "Product "
              + productId
              + " is already fulfilled by the maximum of "
              + MAX_WAREHOUSES_PER_PRODUCT_PER_STORE
              + " warehouses at store "
              + storeId
              + ".",
          422);
    }

    long distinctWarehousesForStore =
        assignmentRepository.forStore(storeId).stream()
            .map(assignment -> assignment.warehouseBusinessUnitCode)
            .filter(code -> !code.equals(businessUnitCode))
            .distinct()
            .count();
    if (distinctWarehousesForStore >= MAX_WAREHOUSES_PER_STORE) {
      throw new WebApplicationException(
          "Store " + storeId + " is already fulfilled by the maximum of " + MAX_WAREHOUSES_PER_STORE + " warehouses.",
          422);
    }

    long distinctProductsForWarehouse =
        assignmentRepository.forWarehouse(businessUnitCode).stream()
            .map(assignment -> assignment.product.id)
            .filter(id -> !id.equals(productId))
            .distinct()
            .count();
    if (distinctProductsForWarehouse >= MAX_PRODUCTS_PER_WAREHOUSE) {
      throw new WebApplicationException(
          "Warehouse "
              + businessUnitCode
              + " already stores the maximum of "
              + MAX_PRODUCTS_PER_WAREHOUSE
              + " distinct products.",
          422);
    }

    var assignment = new ProductStoreWarehouse(product, store, businessUnitCode);
    assignmentRepository.persist(assignment);

    return Response.status(201).build();
  }

  @DELETE
  @Path("{businessUnitCode}")
  @Transactional
  public Response unassign(
      @PathParam("productId") Long productId,
      @PathParam("storeId") Long storeId,
      @PathParam("businessUnitCode") String businessUnitCode) {

    ProductStoreWarehouse assignment = assignmentRepository.find(productId, storeId, businessUnitCode);
    if (assignment == null) {
      throw new WebApplicationException("No such fulfillment assignment exists.", 404);
    }

    assignmentRepository.delete(assignment);

    return Response.status(204).build();
  }
}
