package com.fulfilment.application.monolith.warehouses.domain.usecases.exceptions;

public class InvalidLocationException extends WarehouseValidationException {

  public InvalidLocationException(String message) {
    super(message);
  }
}
