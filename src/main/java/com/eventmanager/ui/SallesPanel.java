package com.eventmanager.ui;

import com.eventmanager.dao.SalleDAO;
import com.eventmanager.model.Salle;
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
 * Page de gestion CRUD des salles avec suppression unitaire ou par sélection multiple.
 */
public class SallesPanel extends JPanel {

    private final SalleDAO salleDAO = new SalleDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Salle> currentList;

    public SallesPanel() {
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
        JLabel title = new JLabel("Salles");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel("Gérez les lieux et salles (sélectionnez une ou plusieurs lignes pour supprimer)");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);

        JButton addBtn = UIUtils.createPrimaryButton("+ Add Salle");
        addBtn.addActionListener(e -> openSalleDialog(null));

        header.add(titles, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel createTableCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        String[] cols = {"ID", "Nom", "Lieu", "Capacité", "Nombre d'événements", "Statut"};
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
            Salle s = getFirstSelectedSalle();
            if (s != null) openSalleDialog(s);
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
        currentList = salleDAO.getAllSalles();
        for (Salle s : currentList) {
            tableModel.addRow(new Object[]{
                    s.getId(), s.getName(), s.getLocation(), s.getCapacity(), s.getEventCount(), "Active"
            });
        }
    }

    private Salle getFirstSelectedSalle() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une salle.");
            return null;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        return currentList.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
    }

    private List<Salle> getSelectedSalles() {
        int[] rows = table.getSelectedRows();
        List<Salle> selected = new ArrayList<>();
        if (rows == null || rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une ligne.");
            return selected;
        }
        for (int row : rows) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            currentList.stream().filter(s -> s.getId() == id).findFirst().ifPresent(selected::add);
        }
        return selected;
    }

    private void openSalleDialog(Salle existing) {
        boolean isEdit = existing != null;
        JTextField nameField = UIUtils.createStyledTextField(18);
        JTextField locField = UIUtils.createStyledTextField(18);
        JTextField capField = UIUtils.createStyledTextField(10);

        if (isEdit) {
            nameField.setText(existing.getName());
            locField.setText(existing.getLocation());
            capField.setText(String.valueOf(existing.getCapacity()));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Nom de la salle * :"));
        form.add(nameField);
        form.add(new JLabel("Adresse / Lieu * :"));
        form.add(locField);
        form.add(new JLabel("Capacité * :"));
        form.add(capField);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Modifier la salle" : "Ajouter une salle", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (!ValidationUtils.isNotEmpty(nameField.getText())
                    || !ValidationUtils.isNotEmpty(locField.getText())
                    || !ValidationUtils.isPositiveInt(capField.getText())) {
                JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs avec une capacité > 0.");
                return;
            }
            Salle s = isEdit ? existing : new Salle();
            s.setName(nameField.getText().trim());
            s.setLocation(locField.getText().trim());
            s.setCapacity(Integer.parseInt(capField.getText().trim()));
            try {
                if (isEdit) salleDAO.updateSalle(s);
                else salleDAO.addSalle(s);
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        List<Salle> selected = getSelectedSalles();
        if (selected.isEmpty()) return;

        String msg = (selected.size() == 1)
                ? "Supprimer la salle \"" + selected.get(0).getName() + "\" ?"
                : "Supprimer les " + selected.size() + " salles sélectionnées ?";

        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int deleted = 0;
            for (Salle s : selected) {
                try {
                    salleDAO.deleteSalle(s.getId());
                    deleted++;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Impossible de supprimer " + s.getName() + " (associée à un événement).",
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
            refreshData();
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, deleted + " salle(s) supprimée(s) avec succès.");
            }
        }
    }
}
