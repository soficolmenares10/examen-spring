package com.campustech.hub.exception;

/** Regla de negocio violada (taller no PROGRAMADO, capacidad menor a inscritos, etc.). */
public class InvalidWorkshopStateException extends RuntimeException {
    public InvalidWorkshopStateException(String message) { super(message); }
}
