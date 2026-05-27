package com.digitalsociety.society.util;

public final class ValidationConstants {
    private ValidationConstants() {}

    public static final int NAME_MAX_LENGTH = 100;
    public static final int CITY_MAX_LENGTH = 50;
    public static final int STATE_MAX_LENGTH = 50;
    public static final String PINCODE_PATTERN = "^[1-9][0-9]{5}$";
    public static final String VEHICLE_NUMBER_PATTERN = "^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$";

    // Cache keys
    public static final String SOCIETY_CACHE = "societies";
    public static final String ALL_SOCIETIES_CACHE_KEY = "all";
}