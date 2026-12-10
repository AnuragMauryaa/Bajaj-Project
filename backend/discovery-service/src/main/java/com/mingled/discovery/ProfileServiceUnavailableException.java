package com.mingled.discovery;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class ProfileServiceUnavailableException extends RuntimeException {
    public ProfileServiceUnavailableException(Throwable cause) {
        super("Profile service is unavailable", cause);
    }
}
