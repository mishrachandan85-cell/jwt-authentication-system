package com.example.auth.exception;
import com.example.auth.dto.AuthDtos.MessageResponse; import jakarta.validation.ConstraintViolationException; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<MessageResponse> validation(MethodArgumentNotValidException e){String msg=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).findFirst().orElse("Invalid request");return ResponseEntity.badRequest().body(new MessageResponse(msg));}
 @ExceptionHandler({IllegalArgumentException.class,ConstraintViolationException.class}) ResponseEntity<MessageResponse> bad(Exception e){return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));}
 @ExceptionHandler(java.util.NoSuchElementException.class) ResponseEntity<MessageResponse> missing(Exception e){return ResponseEntity.status(404).body(new MessageResponse(e.getMessage()));}
 @ExceptionHandler(Exception.class) ResponseEntity<MessageResponse> other(Exception e){return ResponseEntity.status(500).body(new MessageResponse("Internal server error"));}
}
