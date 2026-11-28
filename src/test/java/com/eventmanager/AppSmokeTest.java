package com.eventmanager;

import com.eventmanager.dao.*;
import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.User;
import com.eventmanager.ui.MainFrame;

import javax.swing.*;

/**
 * Test rapide de vérification : connexion MySQL, authentification, DAOs et initialisation de l'interface.
 */
public class AppSmokeTest {
    public static void main(String[] args) throws Exception {
        if (!DatabaseConnection.testConnection()) {
            throw new RuntimeException("Échec de connexion MySQL !");
        }
        System.out.println("[OK] Connexion MySQL active.");

        UserDAO userDAO = new UserDAO();
        User admin = userDAO.authenticate("admin@eventmanager.com", "admin123");
        User client = userDAO.authenticate("client@eventmanager.com", "client123");
        if (admin == null || !admin.isAdmin()) throw new RuntimeException("Admin auth failed");
        if (client == null || client.isAdmin()) throw new RuntimeException("Client auth failed");
        System.out.println("[OK] Authentification ADMIN et CLIENT.");

        System.out.println("[OK] Events: " + new EventDAO().getAllEvents().size());
        System.out.println("[OK] Categories: " + new CategorieDAO().getAllCategories().size());
        System.out.println("[OK] Salles: " + new SalleDAO().getAllSalles().size());
        System.out.println("[OK] Clients: " + new ClientDAO().getAllClients().size());
        System.out.println("[OK] Tickets: " + new TicketDAO().getAllTickets().size());
        System.out.println("[OK] Reservations: " + new ReservationDAO().getAllReservations().size());

        SwingUtilities.invokeAndWait(() -> {
            MainFrame adminFrame = new MainFrame(admin);
            adminFrame.dispose();
            MainFrame clientFrame = new MainFrame(client);
            clientFrame.dispose();
        });
        System.out.println("[OK] Initialisation MainFrame ADMIN et CLIENT réussie.");
    }
}
