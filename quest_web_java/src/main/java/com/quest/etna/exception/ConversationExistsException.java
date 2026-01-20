package com.quest.etna.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

public class ConversationExistsException extends RuntimeException {

    public ConversationExistsException(String message) {
        super(message);
    }

    @ControllerAdvice
    public class GlobalExceptionHandler {
    
        @ExceptionHandler(ConversationExistsException.class)
        public ResponseEntity<String> handleConversationExistsException(ConversationExistsException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }
    }
    
}


