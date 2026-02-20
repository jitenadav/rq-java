package com.reliaquest.api.exception;

public class EmployeeDeletionException extends RuntimeException {

    public EmployeeDeletionException(String id) {
        super("Failed to delete employee for id: " + id);
    }
}
