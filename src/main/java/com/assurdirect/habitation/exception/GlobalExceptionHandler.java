package com.assurdirect.habitation.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Gestionnaire global des erreurs HTTP.
 *
 * Note pour le Serious Game :
 *   La DataIntegrityViolationException est l'exception levée par Spring/JPA
 *   lorsque deux threads tentent d'insérer le même contractId (race condition).
 *   Les logs "[ERREUR] DOUBLON AS400" dans les traces correspondent
 *   exactement aux anomalies à analyser lors de l'Atelier 2.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Doublon détecté côté base (race condition sur contractId).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDoublon(DataIntegrityViolationException ex) {
        log.error("[ERREUR] 🔴 DOUBLON AS400 | DataIntegrityViolationException : {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(erreur("DOUBLON_CONTRAT",
                        "Un contrat avec cet identifiant existe déjà. Race condition possible sur l'AS400.",
                        HttpStatus.CONFLICT.value()));
    }

    /**
     * Erreurs de validation des champs de la requête (JSR-380).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + " : " + fe.getDefaultMessage())
                .collect(Collectors.joining(" | "));
        log.warn("[VALIDATION] Requête invalide : {}", details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(erreur("VALIDATION_ERREUR", details, HttpStatus.BAD_REQUEST.value()));
    }

    /**
     * Ressource introuvable.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(IllegalArgumentException ex) {
        log.warn("[ERREUR] Ressource introuvable : {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(erreur("RESSOURCE_INTROUVABLE", ex.getMessage(), HttpStatus.NOT_FOUND.value()));
    }

    /**
     * Erreur inattendue.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("[ERREUR] Erreur inattendue : {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(erreur("ERREUR_INTERNE", "Une erreur interne s'est produite.", 500));
    }

    private Map<String, Object> erreur(String code, String message, int status) {
        Map<String, Object> body = new HashMap<>();
        body.put("code", code);
        body.put("message", message);
        body.put("status", status);
        body.put("timestamp", LocalDateTime.now().toString());
        return body;
    }
}
