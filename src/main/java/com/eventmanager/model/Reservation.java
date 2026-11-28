package com.eventmanager.model;

/**
 * Modèle représentant une réservation de billets.
 */
public class Reservation {
    private int id;
    private int clientId;
    private int eventId;
    private int ticketId;
    private int quantity;
    private double totalPrice;
    private String reservationDate;
    private String status; // Confirmée, En attente, Annulée

    // Champs de jointure pour l'affichage
    private String clientName;
    private String eventTitle;
    private String ticketType;

    public Reservation() {}

    public Reservation(int id, int clientId, int eventId, int ticketId,
                       int quantity, double totalPrice, String reservationDate, String status) {
        this.id = id;
        this.clientId = clientId;
        this.eventId = eventId;
        this.ticketId = ticketId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.reservationDate = reservationDate;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getReservationDate() { return reservationDate; }
    public void setReservationDate(String reservationDate) { this.reservationDate = reservationDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }
}
