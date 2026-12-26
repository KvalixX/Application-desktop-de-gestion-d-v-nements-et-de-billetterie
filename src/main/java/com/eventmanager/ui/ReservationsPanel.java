package com.eventmanager.ui;

import com.eventmanager.dao.*;
import com.eventmanager.model.*;
import com.eventmanager.model.Event;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Page de gestion et consultation des réservations avec suppression unitaire ou multiple.
 */
public class ReservationsPanel extends JPanel {

    private final User currentUser;
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final EventDAO eventDAO = new EventDAO();
    private final TicketDAO ticketDAO = new TicketDAO();

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private List<Reservation> currentList;

    public ReservationsPanel(User user) {
        this.currentUser = user;

        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);
        add(createTableCard(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel title = new JLabel(currentUser.isAdmin() ? "Reservations" : "Mes Réservations");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);

        JLabel sub = new JLabel("Consultez, annulez ou supprimez vos réservations (sélection multiple supportée avec Ctrl/Shift)");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);

        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        statusFilter = UIUtils.createStyledComboBox();
        statusFilter.addItem("Tous les statuts");
        statusFilter.addItem("Confirmée");
        statusFilter.addItem("En attente");
        statusFilter.addItem("Annulée");
        statusFilter.addActionListener(e -> loadReservations());

        JButton addBtn = UIUtils.createPrimaryButton("+ Nouvelle Réservation");
        addBtn.addActionListener(e -> openNewReservationDialog());

        right.add(statusFilter);
        right.add(addBtn);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createTableCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        String[] cols = {"ID", "Client", "Événement", "Type billet", "Quantité", "Prix total", "Date", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        UIUtils.styleTable(table);

        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsBar.setOpaque(false);

        JButton qrBtn = UIUtils.createPrimaryButton("Afficher Billets / QR Code");
        qrBtn.setIcon(UIUtils.createIcon("tickets", Color.WHITE, 14));
        qrBtn.setIconTextGap(6);
        qrBtn.addActionListener(e -> viewQRTickets());

        JButton exportBtn = UIUtils.createSecondaryButton("Exporter CSV / Excel");
        exportBtn.setIcon(UIUtils.createIcon("export", UIUtils.TEXT_DARK, 14));
        exportBtn.setIconTextGap(6);
        exportBtn.addActionListener(e -> com.eventmanager.utils.ExportUtils.exportTableToCSV(table, "Reservations_EventManager"));

        JButton viewBtn = UIUtils.createSecondaryButton("Détails");
        viewBtn.addActionListener(e -> viewSelected());

        JButton cancelBtn = UIUtils.createSecondaryButton("Annuler réservation");
        cancelBtn.addActionListener(e -> cancelSelected());

        JButton deleteBtn = UIUtils.createDangerButton("Supprimer la sélection");
        deleteBtn.addActionListener(e -> deleteSelected());

        actionsBar.add(qrBtn);
        actionsBar.add(viewBtn);
        if (currentUser.isAdmin()) {
            JButton editStatusBtn = UIUtils.createSecondaryButton("Modifier statut");
            editStatusBtn.addActionListener(e -> editSelectedStatus());
            actionsBar.add(editStatusBtn);
        }
        actionsBar.add(cancelBtn);
        actionsBar.add(deleteBtn);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(actionsBar, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        loadReservations();
    }

    private void loadReservations() {
        tableModel.setRowCount(0);
        if (currentUser.isAdmin()) {
            currentList = reservationDAO.getAllReservations();
        } else {
            Client c = clientDAO.getClientByEmail(currentUser.getEmail());
            currentList = (c != null) ? reservationDAO.getReservationsByClientId(c.getId()) : List.of();
        }

        String filter = (String) statusFilter.getSelectedItem();
        for (Reservation r : currentList) {
            if (filter != null && !"Tous les statuts".equals(filter) && !filter.equals(r.getStatus())) {
                continue;
            }
            tableModel.addRow(new Object[]{
                    r.getId(),
                    r.getClientName(),
                    r.getEventTitle(),
                    r.getTicketType(),
                    r.getQuantity(),
                    String.format("%.0f DH", r.getTotalPrice()),
                    r.getReservationDate(),
                    r.getStatus()
            });
        }
    }

    private Reservation getFirstSelectedReservation() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une réservation dans le tableau.");
            return null;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        return currentList.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
    }

    private List<Reservation> getSelectedReservations() {
        int[] rows = table.getSelectedRows();
        List<Reservation> selected = new ArrayList<>();
        if (rows == null || rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une ligne dans le tableau.");
            return selected;
        }
        for (int row : rows) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            currentList.stream().filter(r -> r.getId() == id).findFirst().ifPresent(selected::add);
        }
        return selected;
    }

    private void viewQRTickets() {
        Reservation r = getFirstSelectedReservation();
        if (r == null) return;
        TicketViewerDialog dlg = new TicketViewerDialog(SwingUtilities.getWindowAncestor(this), r.getId(), r.getEventTitle());
        dlg.setVisible(true);
    }

    private void viewSelected() {
        Reservation r = getFirstSelectedReservation();
        if (r == null) return;
        JOptionPane.showMessageDialog(this,
                "Réservation #" + r.getId() + "\n"
                        + "Client : " + r.getClientName() + "\n"
                        + "Événement : " + r.getEventTitle() + "\n"
                        + "Billet : " + r.getTicketType() + " (x" + r.getQuantity() + ")\n"
                        + "Total : " + String.format("%.0f DH", r.getTotalPrice()) + "\n"
                        + "Date : " + r.getReservationDate() + "\n"
                        + "Statut : " + r.getStatus(),
                "Détails de la réservation", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editSelectedStatus() {
        Reservation r = getFirstSelectedReservation();
        if (r == null) return;
        String[] statuses = {"Confirmée", "En attente", "Annulée"};
        String choice = (String) JOptionPane.showInputDialog(this,
                "Nouveau statut pour la réservation #" + r.getId() + " :",
                "Modifier le statut", JOptionPane.QUESTION_MESSAGE, null, statuses, r.getStatus());
        if (choice != null) {
            try {
                reservationDAO.updateReservationStatus(r.getId(), choice);
                loadReservations();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelSelected() {
        List<Reservation> selected = getSelectedReservations();
        if (selected.isEmpty()) return;

        String msg = (selected.size() == 1)
                ? "Annuler la réservation #" + selected.get(0).getId() + " ?"
                : "Annuler les " + selected.size() + " réservations sélectionnées ?";

        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            for (Reservation r : selected) {
                try {
                    reservationDAO.updateReservationStatus(r.getId(), "Annulée");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
            loadReservations();
            JOptionPane.showMessageDialog(this, selected.size() + " réservation(s) marquée(s) comme annulée(s).");
        }
    }

    private void deleteSelected() {
        List<Reservation> selected = getSelectedReservations();
        if (selected.isEmpty()) return;

        String msg = (selected.size() == 1)
                ? "Supprimer définitivement la réservation #" + selected.get(0).getId() + " de la base ?"
                : "Supprimer définitivement les " + selected.size() + " réservations sélectionnées ?";

        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirmation de suppression", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int deleted = 0;
            for (Reservation r : selected) {
                try {
                    reservationDAO.deleteReservation(r.getId());
                    deleted++;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression de #" + r.getId() + " : " + ex.getMessage(),
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
            loadReservations();
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, deleted + " réservation(s) supprimée(s) définitivement.");
            }
        }
    }

    private void openNewReservationDialog() {
        List<Event> events = eventDAO.getAllEvents();
        if (events.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun événement disponible.");
            return;
        }

        JComboBox<Event> eventBox = UIUtils.createStyledComboBox();
        for (Event ev : events) eventBox.addItem(ev);

        JComboBox<Ticket> ticketBox = UIUtils.createStyledComboBox();
        Runnable loadTickets = () -> {
            ticketBox.removeAllItems();
            Event sel = (Event) eventBox.getSelectedItem();
            if (sel != null) {
                for (Ticket t : ticketDAO.getTicketsByEventId(sel.getId())) ticketBox.addItem(t);
            }
        };
        eventBox.addActionListener(e -> loadTickets.run());
        loadTickets.run();

        JComboBox<Client> clientBox = UIUtils.createStyledComboBox();
        if (currentUser.isAdmin()) {
            for (Client c : clientDAO.getAllClients()) clientBox.addItem(c);
        }

        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        if (currentUser.isAdmin()) {
            panel.add(new JLabel("Client :"));
            panel.add(clientBox);
        }
        panel.add(new JLabel("Événement :"));
        panel.add(eventBox);
        panel.add(new JLabel("Type de billet :"));
        panel.add(ticketBox);
        panel.add(new JLabel("Quantité :"));
        panel.add(qtySpinner);

        int result = JOptionPane.showConfirmDialog(this, panel, "Nouvelle Réservation", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                Event ev = (Event) eventBox.getSelectedItem();
                Ticket tk = (Ticket) ticketBox.getSelectedItem();
                if (ev == null || tk == null) {
                    JOptionPane.showMessageDialog(this, "Veuillez sélectionner un événement et un billet.");
                    return;
                }
                int qty = (Integer) qtySpinner.getValue();
                if (qty > tk.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Stock de billets insuffisant (" + tk.getQuantity() + " disponibles).");
                    return;
                }
                Client client = currentUser.isAdmin()
                        ? (Client) clientBox.getSelectedItem()
                        : clientDAO.getClientByEmail(currentUser.getEmail());
                if (client == null) {
                    clientDAO.addClient(new Client(0, currentUser.getName(), currentUser.getEmail(), "0600-000000"));
                    client = clientDAO.getClientByEmail(currentUser.getEmail());
                }

                double total = tk.getPrice() * qty;

                // Simulation de paiement
                PaymentSimulationDialog payDlg = new PaymentSimulationDialog(
                        SwingUtilities.getWindowAncestor(this), ev.getTitle(), tk.getTicketType(), qty, total
                );
                payDlg.setVisible(true);

                if (payDlg.isPaymentSuccessful()) {
                    Reservation r = new Reservation(0, client.getId(), ev.getId(), tk.getId(), qty, total, null, "Confirmée");
                    int resId = reservationDAO.createReservationWithPayment(r, payDlg.getSelectedMethod(), client.getName());
                    loadReservations();

                    if (resId > 0) {
                        TicketViewerDialog viewer = new TicketViewerDialog(SwingUtilities.getWindowAncestor(this), resId, ev.getTitle());
                        viewer.setVisible(true);
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
