package com.br.yourmenu.core.exception;

public class CustomerAlreadyExistsException extends RuntimeException {

    public CustomerAlreadyExistsException() {
        super("Customer already registered with this phone number");
    }
}
