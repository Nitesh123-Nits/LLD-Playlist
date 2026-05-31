package com.cache.Cache.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(EmployeeNotFoundException.class)
    public Map<String ,Object> handleEmployeeNotFoundException(EmployeeNotFoundException ex) {
        Map<String ,Object> map = Map.of(
                "status",404,
                "error",ex.getMessage(),
                "data",null
        );
        return map;
    }
    @ExceptionHandler(Exception.class)
    public Map<String ,Object> handleException(Exception ex) {
        Map<String ,Object> map = Map.of(
                "status",500,
                "error",ex.getMessage(),
                "data",null
        );
        return map;
    }
}
