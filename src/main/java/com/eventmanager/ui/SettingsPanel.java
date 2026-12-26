package com.eventmanager.ui;

import com.eventmanager.dao.UserDAO;
import com.eventmanager.database.DatabaseConnection;
import com.eventmanager.model.User;
import com.eventmanager.utils.ExportUtils;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Page Paramètres : compte utilisateur, connexion MySQL et journaux d'activité (Logs).
 */
public class SettingsPanel extends JPanel {

    private final User currentUser;
    private final UserDAO userDAO = new UserDAO();

    private DefaultTableModel logsModel;
    private JTable logsTable;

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
        JLabel sub = new JLabel("Paramètres du compte, connexion MySQL et journaux d'activité (Logs)");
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
            body.add(createLogsCard(), BorderLayout.CENTER);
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

    private JPanel createLogsCard() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Journaux d'activité (Logs)");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topBtns.setOpaque(false);
        JButton exportBtn = UIUtils.createSecondaryButton("Exporter CSV");
        exportBtn.setIcon(UIUtils.createIcon("export", UIUtils.TEXT_DARK, 14));
        exportBtn.setIconTextGap(6);
        exportBtn.addActionListener(e -> ExportUtils.exportTableToCSV(logsTable, "Logs_EventManager"));

        JButton refreshBtn = UIUtils.createPrimaryButton("Actualiser");
        refreshBtn.addActionListener(e -> refreshData());

        topBtns.add(exportBtn);
        topBtns.add(refreshBtn);
        top.add(title, BorderLayout.WEST);
        top.add(topBtns, BorderLayout.EAST);

        String[] cols = {"Date / Heure", "Type", "Source / Client", "Détails"};
        logsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        logsTable = new JTable(logsModel);
        UIUtils.styleTable(logsTable);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(logsTable), BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        if (!currentUser.isAdmin() || logsModel == null) return;
        logsModel.setRowCount(0);

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        boolean dbOk = DatabaseConnection.testConnection();
        logsModel.addRow(new Object[]{
                now,
                "SYSTEME",
                currentUser.getName(),
                "Session active (" + currentUser.getRole() + ") — Connexion MySQL : " + (dbOk ? "OK" : "ERREUR")
        });

        String sql = "SELECT ts, log_type, actor, details FROM ("
                + "SELECT r.reservation_date AS ts, 'RESERVATION' AS log_type, c.name AS actor, "
                + "CONCAT(r.quantity, ' billet(s) — ', e.title, ' (', r.status, ')') AS details "
                + "FROM reservations r "
                + "JOIN clients c ON r.client_id = c.id "
                + "JOIN events e ON r.event_id = e.id "
                + "UNION ALL "
                + "SELECT p.payment_date AS ts, 'PAIEMENT' AS log_type, p.payment_method AS actor, "
                + "CONCAT(p.amount, ' DH — Réf: ', p.transaction_ref, ' (', p.status, ')') AS details "
                + "FROM payments p "
                + "UNION ALL "
                + "SELECT it.used_at AS ts, 'CHECK-IN' AS log_type, it.holder_name AS actor, "
                + "CONCAT('Billet scanné : ', it.ticket_code) AS details "
                + "FROM issued_tickets it WHERE it.used_at IS NOT NULL"
                + ") AS logs ORDER BY ts DESC LIMIT 50";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                logsModel.addRow(new Object[]{
                        rs.getString("ts"),
                        rs.getString("log_type"),
                        rs.getString("actor"),
                        rs.getString("details")
                });
            }
        } catch (SQLException ex) {
            logsModel.addRow(new Object[]{
                    now,
                    "ERREUR",
                    "MySQL",
                    "Impossible de charger les logs : " + ex.getMessage()
            });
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
                JOptionPane.showMessageDialog(this, "Mot de passe mis à jour avec succès !");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
