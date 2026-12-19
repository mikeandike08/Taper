package io.github.mikeandike08.taper.exceptions;

public class GeoServiceUnavailableException extends RuntimeException{
    public GeoServiceUnavailableException(String message) {
        super(message);
    }

    public GeoServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
