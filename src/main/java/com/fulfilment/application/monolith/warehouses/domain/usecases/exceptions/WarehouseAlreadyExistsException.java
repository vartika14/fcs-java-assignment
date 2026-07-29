package com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions;

public class WarehouseAlreadyExistsException extends WarehouseValidationException {

  public WarehouseAlreadyExistsException(String message) {
    super(message);
  }
}
