// src/main/java/org/example/goalinproject/common/exception/DataConflictException.java
package org.example.goalinproject.common.exception;

public class DataConflictException extends RuntimeException {
    public DataConflictException(String message) {
        super(message);
    }
}