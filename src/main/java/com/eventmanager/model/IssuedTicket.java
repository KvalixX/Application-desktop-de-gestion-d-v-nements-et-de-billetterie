package com.eventmanager.model;

/**
 * Modèle représentant un billet émis et nominatif avec code unique (Section 4.9 & 4.10 du Cahier des Charges).
 */
public class IssuedTicket {
    private int id;
    private int reservationId;
    private String ticketCode;   // Ex: TCK-2026-0001-A
    private String holderName;
    private String status;       // VALID, USED, CANCELLED
    private String usedAt;

    // Jointures pour l'affichage
    private String eventTitle;
    private String eventDate;
    private String eventTime;
    private String salleName;
    private String ticketType;
    private double price;

    public IssuedTicket() {}

    public IssuedTicket(int id, int reservationId, String ticketCode, String holderName, String status, String usedAt) {
        this.id = id;
        this.reservationId = reservationId;
        this.ticketCode = ticketCode;
        this.holderName = holderName;
        this.status = status;
        this.usedAt = usedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }

    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUsedAt() { return usedAt; }
    public void setUsedAt(String usedAt) { this.usedAt = usedAt; }

    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }

    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }

    public String getEventTime() { return eventTime; }
    public void setEventTime(String eventTime) { this.eventTime = eventTime; }

    public String getSalleName() { return salleName; }
    public void setSalleName(String salleName) { this.salleName = salleName; }

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
