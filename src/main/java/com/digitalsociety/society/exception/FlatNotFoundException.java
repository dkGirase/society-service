package com.digitalsociety.society.exception;

public class FlatNotFoundException extends RuntimeException {
    public FlatNotFoundException(Long id) {
        super("Flat not found with id: " + id);
    }
}