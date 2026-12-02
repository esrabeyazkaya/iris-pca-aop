package com.iris.exception;

import java.io.IOException;

public class DataLoadException extends IOException {

    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
