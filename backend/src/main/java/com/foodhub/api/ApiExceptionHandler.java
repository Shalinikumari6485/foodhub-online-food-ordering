package com.foodhub.api;
import org.slf4j.*;import org.springframework.http.*;import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;import java.time.Instant;import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(ApiExceptionHandler.class);
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<Map<String,Object>> status(ResponseStatusException e){int code=e.getStatusCode().value();if(code>=500)log.error("API error status={}",code,e);else log.warn("API request rejected status={} reason={}",code,e.getReason());return ResponseEntity.status(e.getStatusCode()).body(body(e.getReason()==null?"Request failed":e.getReason()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<Map<String,Object>> invalid(MethodArgumentNotValidException e){String msg=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).findFirst().orElse("Invalid request");return ResponseEntity.badRequest().body(body(msg));}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<Map<String,Object>> bad(IllegalArgumentException e){return ResponseEntity.badRequest().body(body(e.getMessage()));}
 @ExceptionHandler(org.springframework.security.authorization.AuthorizationDeniedException.class) ResponseEntity<Map<String,Object>> denied(org.springframework.security.authorization.AuthorizationDeniedException e){return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body("Access denied"));}
 @ExceptionHandler(Exception.class) ResponseEntity<Map<String,Object>> unexpected(Exception e){log.error("Unhandled API exception",e);return ResponseEntity.internalServerError().body(body("Internal server error"));}
 private Map<String,Object> body(String message){return Map.of("timestamp",Instant.now().toString(),"message",message);}
}
