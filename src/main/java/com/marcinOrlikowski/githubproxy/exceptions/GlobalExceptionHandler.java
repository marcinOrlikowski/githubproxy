package com.marcinOrlikowski.githubproxy.exceptions;

import com.marcinOrlikowski.githubproxy.dto.ErrorDto;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler({
            GithubException.class
    })
    public ResponseEntity<ErrorDto> handleGithubException(GithubException ex) {
        ErrorDto errorDto = new ErrorDto(
                ex.getStatus().value(),
                ex.getStatus().getReasonPhrase(),
                ex.getMessage(),
                LocalDateTime.now()
        );
        log.error(ex.getMessage());
        return ResponseEntity.status(ex.getStatus()).body(errorDto);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorDto> handleGenericFeignException(FeignException ex) {

        HttpStatus status = HttpStatus.resolve(ex.status());

        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR; // Zabezpieczenie na wypadek nietypowych kodów
        }

        ErrorDto errorDto = new ErrorDto(
                ex.status(),
                status.getReasonPhrase(),
                ex.getMessage(),
                LocalDateTime.now()
        );

        log.error("Github API error: {}", ex.getMessage());
        return new ResponseEntity<>(errorDto, status);
    }
}
