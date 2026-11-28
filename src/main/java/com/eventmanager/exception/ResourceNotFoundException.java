package com.eventmanager.exception;

/**
 * Exception levée lorsqu'une entité recherchée n'existe pas en base ou a été supprimée.
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resourceName, Object identifier) {
        super(resourceName + " avec l'identifiant [" + identifier + "] est introuvable.");
    }
}
