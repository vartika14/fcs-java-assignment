package com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions;

/** Base type for any request that fails a Warehouse business rule (maps to HTTP 400). */
public class WarehouseValidationException extends RuntimeException {

  public WarehouseValidationException(String message) {
    super(message);
  }
}
