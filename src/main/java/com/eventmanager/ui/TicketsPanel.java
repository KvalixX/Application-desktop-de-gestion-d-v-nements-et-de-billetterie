package com.eventmanager.ui;

import com.eventmanager.dao.EventDAO;
import com.eventmanager.dao.TicketDAO;
import com.eventmanager.model.Event;
import com.eventmanager.model.Ticket;
import com.eventmanager.utils.UIUtils;
import com.eventmanager.utils.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Page de gestion des billets avec suppression unitaire ou multiple par sélection.
 */
public class TicketsPanel extends JPanel {

    private final TicketDAO ticketDAO = new TicketDAO();
    private final EventDAO eventDAO = new EventDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Ticket> currentList;

    public TicketsPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(createHeader(), BorderLayout.NORTH);
        add(createTableCard(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel title = new JLabel("Tickets");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel("Gérez les types de billets (sélectionnez une ou plusieurs lignes avec Ctrl/Shift pour supprimer)");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);

        JButton addBtn = UIUtils.createPrimaryButton("+ Add Ticket");
        addBtn.addActionListener(e -> openTicketDialog(null));

        header.add(titles, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel createTableCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        String[] cols = {"ID", "Événement", "Type", "Prix", "Quantité dispo", "Quantité vendue", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        UIUtils.styleTable(table);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton editBtn = UIUtils.createSecondaryButton("Modifier");
        editBtn.addActionListener(e -> {
            Ticket t = getFirstSelectedTicket();
            if (t != null) openTicketDialog(t);
        });
        JButton delBtn = UIUtils.createDangerButton("Supprimer la sélection");
        delBtn.addActionListener(e -> deleteSelected());
        actions.add(editBtn);
        actions.add(delBtn);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        currentList = ticketDAO.getAllTickets();
        for (Ticket t : currentList) {
            String status = t.getQuantity() > 0 ? "Disponible" : "Épuisé";
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getEventTitle(),
                    t.getTicketType(),
                    String.format("%.0f DH", t.getPrice()),
                    t.getQuantity(),
                    t.getSoldQuantity(),
                    status
            });
        }
    }

    private Ticket getFirstSelectedTicket() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins un billet.");
            return null;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        return currentList.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    private List<Ticket> getSelectedTickets() {
        int[] rows = table.getSelectedRows();
        List<Ticket> selected = new ArrayList<>();
        if (rows == null || rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une ligne.");
            return selected;
        }
        for (int row : rows) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            currentList.stream().filter(t -> t.getId() == id).findFirst().ifPresent(selected::add);
        }
        return selected;
    }

    private void openTicketDialog(Ticket existing) {
        boolean isEdit = existing != null;
        List<Event> events = eventDAO.getAllEvents();
        if (events.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Créez d'abord un événement.");
            return;
        }

        JComboBox<Event> eventBox = UIUtils.createStyledComboBox();
        for (Event ev : events) eventBox.addItem(ev);

        JComboBox<String> typeBox = UIUtils.createStyledComboBox();
        for (String tp : new String[]{"Standard", "VIP", "Premium"}) typeBox.addItem(tp);

        JTextField priceField = UIUtils.createStyledTextField(10);
        JTextField qtyField = UIUtils.createStyledTextField(10);

        if (isEdit) {
            for (int i = 0; i < eventBox.getItemCount(); i++) {
                if (eventBox.getItemAt(i).getId() == existing.getEventId()) {
                    eventBox.setSelectedIndex(i);
                    break;
                }
            }
            typeBox.setSelectedItem(existing.getTicketType());
            priceField.setText(String.valueOf(existing.getPrice()));
            qtyField.setText(String.valueOf(existing.getQuantity()));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Événement :"));
        form.add(eventBox);
        form.add(new JLabel("Type de billet :"));
        form.add(typeBox);
        form.add(new JLabel("Prix (DH) :"));
        form.add(priceField);
        form.add(new JLabel("Quantité disponible :"));
        form.add(qtyField);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Modifier le billet" : "Ajouter un billet", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (!ValidationUtils.isPositiveDouble(priceField.getText())
                    || !ValidationUtils.isNonNegativeInt(qtyField.getText())) {
                JOptionPane.showMessageDialog(this, "Veuillez saisir un prix et une quantité valides.");
                return;
            }
            Event ev = (Event) eventBox.getSelectedItem();
            int newQty = Integer.parseInt(qtyField.getText().trim());

            // Exception métier : la quantité de billets ne peut pas dépasser la capacité restante ou totale de l'événement
            if (ev != null && newQty > ev.getAvailableSeats()) {
                JOptionPane.showMessageDialog(this,
                        "Capacité dépassée !\nL'événement \"" + ev.getTitle() + "\" a seulement "
                                + ev.getAvailableSeats() + " places disponibles au total.\nVous ne pouvez pas allouer " + newQty + " billets.",
                        "Erreur de Capacité", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Ticket tk = isEdit ? existing : new Ticket();
            tk.setEventId(ev.getId());
            tk.setTicketType((String) typeBox.getSelectedItem());
            tk.setPrice(Double.parseDouble(priceField.getText().trim()));
            tk.setQuantity(Integer.parseInt(qtyField.getText().trim()));
            try {
                if (isEdit) ticketDAO.updateTicket(tk);
                else ticketDAO.addTicket(tk);
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        List<Ticket> selected = getSelectedTickets();
        if (selected.isEmpty()) return;

        String msg = (selected.size() == 1)
                ? "Supprimer ce billet ?"
                : "Supprimer les " + selected.size() + " billets sélectionnés ?";

        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int deleted = 0;
            for (Ticket t : selected) {
                try {
                    ticketDAO.deleteTicket(t.getId());
                    deleted++;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Erreur lors de la suppression : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
            refreshData();
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, deleted + " billet(s) supprimé(s) avec succès.");
            }
        }
    }
}
