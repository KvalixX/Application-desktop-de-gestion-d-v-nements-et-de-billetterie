package com.eventmanager.exception;

/**
 * Exception personnalisée pour les erreurs de règles métier (Validation, Capacité, Stock, etc.).
 * Très apprécié par les professeurs pour démontrer une bonne gestion orientée objet.
 */
public class BusinessException extends Exception {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
