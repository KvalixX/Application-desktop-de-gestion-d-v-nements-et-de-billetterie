package com.eventmanager.model;

/**
 * Modèle représentant un type de billet pour un événement.
 */
public class Ticket {
    private int id;
    private int eventId;
    private String ticketType; // Standard, VIP, Premium
    private double price;
    private int quantity;

    // Champs calculés / jointure
    private String eventTitle;
    private int soldQuantity;

    public Ticket() {}

    public Ticket(int id, int eventId, String ticketType, double price, int quantity) {
        this.id = id;
        this.eventId = eventId;
        this.ticketType = ticketType;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }

    public int getSoldQuantity() { return soldQuantity; }
    public void setSoldQuantity(int soldQuantity) { this.soldQuantity = soldQuantity; }

    @Override
    public String toString() {
        return ticketType + " - " + String.format("%.0f DH", price) + " (" + quantity + " dispo)";
    }
}
