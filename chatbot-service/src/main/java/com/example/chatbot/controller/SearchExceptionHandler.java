package com.example.chatbot.controller;

import com.example.chatbot.service.SearchUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class SearchExceptionHandler {

    @ExceptionHandler(SearchUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> searchUnavailable(SearchUnavailableException exception) {
        return Map.of("error", exception.getMessage());
    }
}
