package com.waguri.study_auth.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class ErrorController {

     @ExceptionHandler(ConstraintViolationException.class)
     public ResponseEntity<Object> handleValidationException(ConstraintViolationException ex) {
          Map<String, List<String>> errors = new HashMap<>();

          for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
               String field = violation.getPropertyPath().toString();
               String message = violation.getMessage();

               errors.computeIfAbsent(field, key -> new ArrayList<>()).add(message);
          }

          return ResponseEntity.badRequest()
               .body(errors);
     }

     @ExceptionHandler(DataIntegrityViolationException.class)
     public ResponseEntity<Object> handleDuplicateKey(DataIntegrityViolationException ex) {
          if (ex.getCause() instanceof ConstraintViolationException){
               return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Email already exists"));
          }

          return ResponseEntity
               .status(HttpStatus.BAD_REQUEST)
               .body(Map.of("message", "Invalid data"));
     }

     @ExceptionHandler(Exception.class)
     public ResponseEntity<Object> handleOtherExceptions(Exception ex) {
          ex.printStackTrace();
          return ResponseEntity
               .status(HttpStatus.INTERNAL_SERVER_ERROR)
               .body(Map.of("message", "An unexpected error occurred"));
     }     
}
