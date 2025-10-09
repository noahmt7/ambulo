package org.example.exceptions;

public class InvalidInputException extends RuntimeException {

    /**
     * This custom exception is used in a couple places for handling incorrect user input.
     **/
    public InvalidInputException(String message) {
        super(message);
    }

}
