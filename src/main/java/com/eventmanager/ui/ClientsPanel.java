package com.eventmanager.ui;

import com.eventmanager.dao.ClientDAO;
import com.eventmanager.model.Client;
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
 * Page de gestion CRUD des clients avec support de suppression unique et par sélection multiple.
 */
public class ClientsPanel extends JPanel {

    private final ClientDAO clientDAO = new ClientDAO();
    private JTextField searchField;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Client> currentList;

    public ClientsPanel() {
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
        JLabel title = new JLabel("Clients");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel("Gérez les clients (sélectionnez une ou plusieurs lignes avec Ctrl / Shift pour supprimer)");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        searchField = UIUtils.createStyledTextField(18);
        searchField.addActionListener(e -> refreshData());
        JButton searchBtn = UIUtils.createSecondaryButton("Rechercher");
        searchBtn.addActionListener(e -> refreshData());
        JButton addBtn = UIUtils.createPrimaryButton("+ Add Client");
        addBtn.addActionListener(e -> openClientDialog(null));

        right.add(searchField);
        right.add(searchBtn);
        right.add(addBtn);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createTableCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        String[] cols = {"ID", "Nom", "Email", "Téléphone", "Réservations"};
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
            Client c = getFirstSelectedClient();
            if (c != null) openClientDialog(c);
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
        currentList = clientDAO.searchClients(searchField.getText());
        for (Client c : currentList) {
            tableModel.addRow(new Object[]{
                    c.getId(), c.getName(), c.getEmail(), c.getPhone(), c.getReservationCount()
            });
        }
    }

    private Client getFirstSelectedClient() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins un client.");
            return null;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        return currentList.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    private List<Client> getSelectedClients() {
        int[] rows = table.getSelectedRows();
        List<Client> selected = new ArrayList<>();
        if (rows == null || rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une ligne dans le tableau.");
            return selected;
        }
        for (int row : rows) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            currentList.stream().filter(c -> c.getId() == id).findFirst().ifPresent(selected::add);
        }
        return selected;
    }

    private void openClientDialog(Client existing) {
        boolean isEdit = existing != null;
        JTextField nameField = UIUtils.createStyledTextField(18);
        JTextField emailField = UIUtils.createStyledTextField(18);
        JTextField phoneField = UIUtils.createStyledTextField(15);

        if (isEdit) {
            nameField.setText(existing.getName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Nom complet * :"));
        form.add(nameField);
        form.add(new JLabel("Email * :"));
        form.add(emailField);
        form.add(new JLabel("Téléphone * :"));
        form.add(phoneField);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Modifier client" : "Ajouter client", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (!ValidationUtils.isNotEmpty(nameField.getText())) {
                JOptionPane.showMessageDialog(this, "Le nom est obligatoire.");
                return;
            }
            if (!ValidationUtils.isValidEmail(emailField.getText())) {
                JOptionPane.showMessageDialog(this, "Email invalide.");
                return;
            }
            if (!ValidationUtils.isNotEmpty(phoneField.getText())) {
                JOptionPane.showMessageDialog(this, "Le téléphone est obligatoire.");
                return;
            }

            Client c = isEdit ? existing : new Client();
            c.setName(nameField.getText().trim());
            c.setEmail(emailField.getText().trim());
            c.setPhone(phoneField.getText().trim());

            try {
                if (isEdit) clientDAO.updateClient(c);
                else clientDAO.addClient(c);
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        List<Client> selected = getSelectedClients();
        if (selected.isEmpty()) return;

        String msg = (selected.size() == 1)
                ? "Supprimer le client \"" + selected.get(0).getName() + "\" ?"
                : "Supprimer les " + selected.size() + " clients sélectionnés ?";

        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int deleted = 0;
            for (Client c : selected) {
                try {
                    clientDAO.deleteClient(c.getId());
                    deleted++;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Impossible de supprimer " + c.getName() + " : " + ex.getMessage(),
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
            refreshData();
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, deleted + " client(s) supprimé(s) avec succès.");
            }
        }
    }
}
