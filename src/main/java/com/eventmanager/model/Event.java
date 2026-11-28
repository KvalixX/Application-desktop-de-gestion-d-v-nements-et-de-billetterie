package com.eventmanager.model;

/**
 * Modèle représentant un événement.
 */
public class Event {
    private int id;
    private String title;
    private String description;
    private String date;          // Format YYYY-MM-DD
    private String time;          // Format HH:mm
    private double price;
    private int availableSeats;
    private String image;
    private int categoryId;
    private int salleId;
    private String status;        // Disponible, Complet, Annulé, Terminé

    // Champs de jointure pour affichage simplifié
    private String categoryName;
    private String salleName;

    public Event() {}

    public Event(int id, String title, String description, String date, String time,
                 double price, int availableSeats, String image,
                 int categoryId, int salleId, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.price = price;
        this.availableSeats = availableSeats;
        this.image = image;
        this.categoryId = categoryId;
        this.salleId = salleId;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getSalleId() { return salleId; }
    public void setSalleId(int salleId) { this.salleId = salleId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getSalleName() { return salleName; }
    public void setSalleName(String salleName) { this.salleName = salleName; }

    @Override
    public String toString() {
        return title + " (" + date + ")";
    }
}
