package com.nic.mahaveer.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String notAvailable) {
        super(notAvailable);
    }
}
