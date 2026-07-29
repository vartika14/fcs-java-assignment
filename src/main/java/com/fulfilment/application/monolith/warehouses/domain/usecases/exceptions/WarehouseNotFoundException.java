package com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions;

public class WarehouseNotFoundException extends RuntimeException {

  public WarehouseNotFoundException(String message) {
    super(message);
  }
}
