package com.eventmanager.model;

/**
 * Modèle représentant une salle ou un lieu d'événement.
 */
public class Salle {
    private int id;
    private String name;
    private String location;
    private int capacity;
    private int eventCount; // Champ calculé pour l'affichage

    public Salle() {}

    public Salle(int id, String name, String location, int capacity) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getEventCount() { return eventCount; }
    public void setEventCount(int eventCount) { this.eventCount = eventCount; }

    @Override
    public String toString() {
        return name + " (" + capacity + " places)";
    }
}
