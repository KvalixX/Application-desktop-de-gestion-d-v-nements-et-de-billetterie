package com.eventmanager.exception;

/**
 * Exception levée lorsqu'une tentative de réservation dépasse la capacité maximale d'une salle
 * ou le nombre total de places configurées pour un événement.
 */
public class CapacityExceededException extends BusinessException {

    private final int requested;
    private final int available;

    public CapacityExceededException(String message, int requested, int available) {
        super(message + " (Demandé: " + requested + ", Disponible: " + available + ")");
        this.requested = requested;
        this.available = available;
    }

    public int getRequested() { return requested; }
    public int getAvailable() { return available; }
}
