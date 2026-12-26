package com.eventmanager.ui;

import com.eventmanager.dao.CategorieDAO;
import com.eventmanager.model.Categorie;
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
 * Page de gestion CRUD des catégories d'événements avec support de sélection multiple.
 */
public class CategoriesPanel extends JPanel {

    private final CategorieDAO categorieDAO = new CategorieDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Categorie> categories;

    public CategoriesPanel() {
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
        JLabel title = new JLabel("Catégories");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel("Gérez les catégories d'événements (sélectionnez une ou plusieurs lignes pour supprimer)");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);

        JButton addBtn = UIUtils.createPrimaryButton("+ Add Catégorie");
        addBtn.addActionListener(e -> openCategoryDialog(null));

        header.add(titles, BorderLayout.WEST);
        header.add(addBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel createTableCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        String[] cols = {"ID", "Nom", "Description"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        UIUtils.styleTable(table);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton editBtn = UIUtils.createSecondaryButton("Modifier");
        editBtn.addActionListener(e -> {
            Categorie c = getFirstSelectedCategory();
            if (c != null) openCategoryDialog(c);
        });
        JButton delBtn = UIUtils.createDangerButton("Supprimer la sélection");
        delBtn.addActionListener(e -> deleteSelectedCategories());
        actions.add(editBtn);
        actions.add(delBtn);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        categories = categorieDAO.getAllCategories();
        for (Categorie c : categories) {
            tableModel.addRow(new Object[]{c.getId(), c.getName(), c.getDescription()});
        }
    }

    private Categorie getFirstSelectedCategory() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une catégorie.");
            return null;
        }
        int id = (Integer) tableModel.getValueAt(row, 0);
        return categories.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    private List<Categorie> getSelectedCategories() {
        int[] rows = table.getSelectedRows();
        List<Categorie> selected = new ArrayList<>();
        if (rows == null || rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une ligne.");
            return selected;
        }
        for (int row : rows) {
            int id = (Integer) tableModel.getValueAt(row, 0);
            categories.stream().filter(c -> c.getId() == id).findFirst().ifPresent(selected::add);
        }
        return selected;
    }

    private void openCategoryDialog(Categorie existing) {
        boolean isEdit = existing != null;
        JTextField nameField = UIUtils.createStyledTextField(18);
        JTextField descField = UIUtils.createStyledTextField(22);
        if (isEdit) {
            nameField.setText(existing.getName());
            descField.setText(existing.getDescription());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Nom * :"));
        form.add(nameField);
        form.add(new JLabel("Description :"));
        form.add(descField);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Modifier catégorie" : "Nouvelle catégorie", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (!ValidationUtils.isNotEmpty(nameField.getText())) {
                JOptionPane.showMessageDialog(this, "Le nom est obligatoire.");
                return;
            }
            Categorie c = isEdit ? existing : new Categorie();
            c.setName(nameField.getText().trim());
            c.setDescription(descField.getText().trim());
            try {
                if (isEdit) categorieDAO.updateCategorie(c);
                else categorieDAO.addCategorie(c);
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedCategories() {
        List<Categorie> selected = getSelectedCategories();
        if (selected.isEmpty()) return;

        String msg = (selected.size() == 1)
                ? "Supprimer la catégorie \"" + selected.get(0).getName() + "\" ?"
                : "Supprimer les " + selected.size() + " catégories sélectionnées ?";

        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int deleted = 0;
            for (Categorie c : selected) {
                try {
                    categorieDAO.deleteCategorie(c.getId());
                    deleted++;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Impossible de supprimer " + c.getName() + " (associée à un événement).",
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
            refreshData();
            if (deleted > 0) {
                JOptionPane.showMessageDialog(this, deleted + " catégorie(s) supprimée(s).");
            }
        }
    }
}
