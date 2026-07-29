package com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions;

public class WarehouseCapacityExceededException extends WarehouseValidationException {

  public WarehouseCapacityExceededException(String message) {
    super(message);
  }
}
