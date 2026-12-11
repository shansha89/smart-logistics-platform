package com.karthick.logistics.shipment.exception;

public class ShipmentNotFoundException  extends RuntimeException{

    public ShipmentNotFoundException(String message){
        super(message);
    }
}
