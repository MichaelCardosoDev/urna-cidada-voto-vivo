package br.edu.urnacidada.api;

import java.util.Map;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> api(ApiException e) { return erro(e.getStatus(), e.getMessage()); }
    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String, Object>> invalid(Exception e) { return erro(HttpStatus.BAD_REQUEST, "Dados de votação inválidos."); }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> unexpected(Exception e) {
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível concluir a operação.");
    }
    private ResponseEntity<Map<String, Object>> erro(HttpStatus status, String message) {
        return ResponseEntity.status(status).header("Cache-Control", "no-store").body(Map.of("ok", false, "erro", message));
    }
}