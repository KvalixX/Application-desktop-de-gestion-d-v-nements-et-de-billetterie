package com.eventmanager.ui;

import com.eventmanager.dao.UserDAO;
import com.eventmanager.model.User;
import com.eventmanager.utils.UIUtils;
import com.eventmanager.utils.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Fenêtre de connexion et d'inscription moderne avec vérification MySQL et hachage.
 */
public class LoginFrame extends JFrame {

    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("EventManager - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 620);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UIUtils.BG_COLOR);
        setContentPane(root);

        // Carte centrale blanche arrondie
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel(18, Color.WHITE, UIUtils.BORDER_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 36, 32, 36));
        card.setPreferredSize(new Dimension(420, 530));

        // Logo badge
        JPanel logoBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logoBox.setOpaque(false);
        JLabel logoIcon = new JLabel(UIUtils.createIcon("calendar", Color.WHITE, 22));
        logoIcon.setOpaque(true);
        logoIcon.setBackground(UIUtils.PRIMARY);
        logoIcon.setBorder(new EmptyBorder(10, 12, 10, 12));
        logoBox.add(logoIcon);

        JLabel titleLabel = new JLabel("EVENT MANAGER");
        titleLabel.setFont(new Font(UIUtils.fontTitle().getFamily(), Font.BOLD, 22));
        titleLabel.setForeground(UIUtils.TEXT_DARK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Gestion d'événements et billetterie");
        subLabel.setFont(UIUtils.fontSubtitle());
        subLabel.setForeground(UIUtils.TEXT_SECONDARY);
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Champs du formulaire
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(UIUtils.fontBodyBold());
        emailLabel.setForeground(UIUtils.TEXT_DARK);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = UIUtils.createStyledTextField(20);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField.setText("admin@eventmanager.com");

        JLabel passLabel = new JLabel("Mot de passe");
        passLabel.setFont(UIUtils.fontBodyBold());
        passLabel.setForeground(UIUtils.TEXT_DARK);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = UIUtils.createStyledPasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setText("admin123");

        JButton loginBtn = UIUtils.createPrimaryButton("SE CONNECTER");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> handleLogin());

        // Bouton d'inscription pour les nouveaux clients (Section 4.1 du Cahier des Charges)
        JButton registerBtn = UIUtils.createSecondaryButton("Créer un compte client");
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> openRegisterDialog());

        // Raccourci Entrée pour se connecter
        getRootPane().setDefaultButton(loginBtn);

        // Info comptes de test
        JLabel hintLabel = new JLabel("<html><center><font color='#8A8F98'>Admin: admin@eventmanager.com / admin123<br>Client: client@eventmanager.com / client123</font></center></html>");
        hintLabel.setFont(UIUtils.fontSmall());
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(emailLabel);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(14));
        formPanel.add(passLabel);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(passwordField);

        card.add(logoBox);
        card.add(Box.createVerticalStrut(12));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(formPanel);
        card.add(Box.createVerticalStrut(20));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(hintLabel);

        root.add(card);
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!ValidationUtils.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir une adresse email valide.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!ValidationUtils.isNotEmpty(password)) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir votre mot de passe.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.authenticate(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Email ou mot de passe incorrect.",
                        "Échec de connexion", JOptionPane.ERROR_MESSAGE);
                return;
            }
            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de connexion à la base de données MySQL.\nVérifiez que MySQL est démarré et que la base 'event_manager' existe.\n\nDétail : " + ex.getMessage(),
                    "Erreur Base de Données", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegisterDialog() {
        JDialog dialog = new JDialog(this, "Créer un compte client", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(440, 480);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Inscription Client");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);

        JTextField nameField = UIUtils.createStyledTextField(20);
        JTextField regEmailField = UIUtils.createStyledTextField(20);
        JTextField phoneField = UIUtils.createStyledTextField(20);
        phoneField.setText("0600-000000");
        JPasswordField regPwdField = UIUtils.createStyledPasswordField(20);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 8));
        form.setOpaque(false);
        form.add(new JLabel("Nom complet * :"));
        form.add(nameField);
        form.add(new JLabel("Email * :"));
        form.add(regEmailField);
        form.add(new JLabel("Téléphone * :"));
        form.add(phoneField);
        form.add(new JLabel("Mot de passe * :"));
        form.add(regPwdField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton cancelBtn = UIUtils.createSecondaryButton("Annuler");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton confirmBtn = UIUtils.createPrimaryButton("S'inscrire");
        confirmBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = regEmailField.getText().trim();
            String phone = phoneField.getText().trim();
            String pwd = new String(regPwdField.getPassword());

            if (!ValidationUtils.isNotEmpty(name)) {
                JOptionPane.showMessageDialog(dialog, "Le nom est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidEmail(email)) {
                JOptionPane.showMessageDialog(dialog, "Veuillez saisir un email valide.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (pwd.length() < 4) {
                JOptionPane.showMessageDialog(dialog, "Le mot de passe doit contenir au moins 4 caractères.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                if (userDAO.emailExists(email)) {
                    JOptionPane.showMessageDialog(dialog, "Cet email est déjà enregistré.", "Attention", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                boolean ok = userDAO.registerClient(name, email, pwd, phone);
                if (ok) {
                    JOptionPane.showMessageDialog(dialog, "Compte créé avec succès ! Vous pouvez maintenant vous connecter.", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    emailField.setText(email);
                    passwordField.setText(pwd);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Impossible de créer le compte.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur lors de l'inscription : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttons.add(cancelBtn);
        buttons.add(confirmBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }
}
