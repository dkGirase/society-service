package com.digitalsociety.society.exception;

public class ParkingNotFoundException extends RuntimeException {
    public ParkingNotFoundException(Long id) {
        super("Parking not found with id: " + id);
    }
}