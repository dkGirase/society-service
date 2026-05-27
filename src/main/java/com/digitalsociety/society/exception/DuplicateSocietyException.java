package com.digitalsociety.society.exception;

public class DuplicateSocietyException extends RuntimeException {
    public DuplicateSocietyException(String name, String city) {
        super("Society '" + name + "' already exists in " + city);
    }
}