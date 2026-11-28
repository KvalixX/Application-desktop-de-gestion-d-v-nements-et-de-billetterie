package com.eventmanager.ui;

import com.eventmanager.dao.CategorieDAO;
import com.eventmanager.dao.UserDAO;
import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.Categorie;
import com.eventmanager.model.User;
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
 * Page Paramètres avec suppression de catégories une par une ou par sélection multiple.
 */
public class SettingsPanel extends JPanel {

    private final User currentUser;
    private final CategorieDAO categorieDAO = new CategorieDAO();
    private final UserDAO userDAO = new UserDAO();

    private DefaultTableModel catModel;
    private JTable catTable;
    private List<Categorie> categories;

    public SettingsPanel(User user) {
        this.currentUser = user;

        setLayout(new BorderLayout(0, 18));
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel title = new JLabel("Settings");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel("Paramètres du compte, catégories et connexion MySQL");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(sub);
        add(titles, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);

        body.add(createAccountCard(), BorderLayout.NORTH);
        if (currentUser.isAdmin()) {
            body.add(createCategoriesCard(), BorderLayout.CENTER);
        }
        add(body, BorderLayout.CENTER);
    }

    private JPanel createAccountCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(16, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Compte & Base de données");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);

        JPanel info = new JPanel(new GridLayout(0, 2, 10, 8));
        info.setOpaque(false);
        info.add(new JLabel("Utilisateur connecté :"));
        info.add(new JLabel(currentUser.getName() + " (" + currentUser.getEmail() + ")"));
        info.add(new JLabel("Rôle :"));
        info.add(new JLabel(currentUser.getRole()));
        info.add(new JLabel("Serveur MySQL :"));
        info.add(new JLabel(DatabaseConnection.DB_HOST + ":" + DatabaseConnection.DB_PORT + "/" + DatabaseConnection.DB_NAME));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        JButton testDbBtn = UIUtils.createSecondaryButton("Tester connexion MySQL");
        testDbBtn.addActionListener(e -> {
            boolean ok = DatabaseConnection.testConnection();
            JOptionPane.showMessageDialog(this,
                    ok ? "Connexion MySQL active !" : "Échec de connexion MySQL.",
                    "Test JDBC", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });

        JButton pwdBtn = UIUtils.createPrimaryButton("Changer mot de passe");
        pwdBtn.addActionListener(e -> changePassword());

        btns.add(testDbBtn);
        btns.add(pwdBtn);

        card.add(title, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        card.add(btns, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createCategoriesCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Catégories d'événements (sélection multiple supportée avec Ctrl/Shift)");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);
        JButton addBtn = UIUtils.createPrimaryButton("+ Ajouter catégorie");
        addBtn.addActionListener(e -> openCategoryDialog(null));
        top.add(title, BorderLayout.WEST);
        top.add(addBtn, BorderLayout.EAST);

        String[] cols = {"ID", "Nom", "Description"};
        catModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        catTable = new JTable(catModel);
        catTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        UIUtils.styleTable(catTable);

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

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(catTable), BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        if (!currentUser.isAdmin() || catModel == null) return;
        catModel.setRowCount(0);
        categories = categorieDAO.getAllCategories();
        for (Categorie c : categories) {
            catModel.addRow(new Object[]{c.getId(), c.getName(), c.getDescription()});
        }
    }

    private Categorie getFirstSelectedCategory() {
        int row = catTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une catégorie.");
            return null;
        }
        int id = (Integer) catModel.getValueAt(row, 0);
        return categories.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    private List<Categorie> getSelectedCategories() {
        int[] rows = catTable.getSelectedRows();
        List<Categorie> selected = new ArrayList<>();
        if (rows == null || rows.length == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner au moins une ligne.");
            return selected;
        }
        for (int row : rows) {
            int id = (Integer) catModel.getValueAt(row, 0);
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

    private void changePassword() {
        JPasswordField pf = UIUtils.createStyledPasswordField(16);
        int res = JOptionPane.showConfirmDialog(this, pf, "Nouveau mot de passe :", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String pwd = new String(pf.getPassword());
            if (pwd.length() < 4) {
                JOptionPane.showMessageDialog(this, "Le mot de passe doit contenir au moins 4 caractères.");
                return;
            }
            try {
                userDAO.updatePassword(currentUser.getId(), pwd);
                JOptionPane.showMessageDialog(this, "Mot de passe mis à jour !");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
