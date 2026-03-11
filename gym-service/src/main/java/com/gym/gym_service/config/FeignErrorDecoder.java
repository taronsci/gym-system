package com.gym.gym_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.gym_service.exception.InvalidCredentialsException;
import feign.Response;
import feign.codec.ErrorDecoder;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();
    private final ObjectMapper objectMapper;

    public FeignErrorDecoder(ObjectMapper objectMapper){
        this.objectMapper = objectMapper;
    }

    @Override
    public Exception decode(String s, Response response) {

        ProblemDetail msg = Optional.ofNullable(response.body())
                .map(body -> {
                    try (InputStream is = body.asInputStream()){
                        return objectMapper.readValue(is, ProblemDetail.class);
                    } catch (IOException e) {
                        return ProblemDetail.forStatusAndDetail(
                                HttpStatusCode.valueOf(response.status()),
                                "Failed to read error message"
                        );
                    }
                })
                .orElse(ProblemDetail.forStatusAndDetail(
                        HttpStatusCode.valueOf(response.status()),
                        "Missing or invalid API key"));

        String message = String.format("Downstream service: %s", msg.getDetail());

        switch(response.status()){
            case 404:
                return new EntityNotFoundException(message);

            case 401:
                return new InvalidCredentialsException(message);

            default:
                return defaultDecoder.decode(s, response);
        }
    }
}
