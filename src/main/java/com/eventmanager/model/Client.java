package com.eventmanager.model;

/**
 * Modèle représentant un client.
 */
public class Client {
    private int id;
    private String name;
    private String email;
    private String phone;
    private int reservationCount; // Nombre de réservations (champ calculé)

    public Client() {}

    public Client(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getReservationCount() { return reservationCount; }
    public void setReservationCount(int reservationCount) { this.reservationCount = reservationCount; }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
