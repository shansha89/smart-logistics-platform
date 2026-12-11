package com.karthick.logistics.shipment.exception;

public class InvalidShipmentStatusException extends RuntimeException{

    public InvalidShipmentStatusException(String message){
        super(message);
    }
}
