package com.gym.gym_service.config;

import feign.Response;
import feign.codec.ErrorDecoder;
import jakarta.persistence.EntityNotFoundException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String s, Response response) {

        String msg = Optional.ofNullable(response.body())
                .map(body -> {
                    try (InputStream is = body.asInputStream()){
                        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
                    } catch (IOException e) {
                        return "Failed to read error message";
                    }
                })
                .orElse("Unknown error");

        String message = String.format("Downstream service: %s", msg);

        switch(response.status()){
            case 404:
                return new EntityNotFoundException(message);

            default:
                return defaultDecoder.decode(s, response);
        }
    }
}
