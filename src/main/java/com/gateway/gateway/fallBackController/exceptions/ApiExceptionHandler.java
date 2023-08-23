package com.gateway.gateway.fallBackController.exceptions;
//TODO cette classe permet de customiser l'erreur renvoyée par le serveur

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@ControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(value = {com.gateway.gateway.fallBackController.exceptions.ApiRequestException.class})
    public ResponseEntity<Object> handleException(com.gateway.gateway.fallBackController.exceptions.ApiRequestException e){
        //TODO create payload containing exceptions details
         com.gateway.gateway.fallBackController.exceptions.ApiExceptions apiExceptions = new com.gateway.gateway.fallBackController.exceptions.ApiExceptions(
                e.getMessage(),
                HttpStatus.UNAUTHORIZED,
                ZonedDateTime.now(ZoneId.of("Z"))
        );
        //TODO return response
        return new ResponseEntity<>(apiExceptions,HttpStatus.UNAUTHORIZED);
    }
}
