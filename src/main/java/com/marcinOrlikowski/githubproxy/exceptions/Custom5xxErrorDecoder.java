package com.marcinOrlikowski.githubproxy.exceptions;

import feign.FeignException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import org.springframework.http.HttpStatus;

public class Custom5xxErrorDecoder implements ErrorDecoder {
    ErrorDecoder defaultDecoder = new ErrorDecoder.Default();
    @Override
    public Exception decode(String methodKey, Response response) {
        FeignException feignException = FeignException.errorStatus(methodKey, response);
        int status = feignException.status();
        switch (status) {
            case 500, 502, 504 -> {
                return new GithubException(feignException.getMessage(), HttpStatus.valueOf(status));
            }
            case 503 -> {
                return new RetryableException(
                        response.status(),
                        feignException.getMessage(),
                        response.request().httpMethod(),
                        feignException,
                        50L,
                        response.request());
            }
            default -> {
                return defaultDecoder.decode(methodKey, response);
            }
        }
    }
}
