package com.digitalsociety.society.exception;

public class SocietyNotFoundException extends RuntimeException {
    public SocietyNotFoundException(Long id) {
        super("Society not found with id: " + id);
    }
}