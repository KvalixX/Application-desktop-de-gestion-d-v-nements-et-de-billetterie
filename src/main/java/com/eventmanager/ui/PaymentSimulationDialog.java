package com.eventmanager.ui;

import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialogue de simulation de paiement (Section 4.8 du Cahier des Charges).
 * Permet de simuler un paiement sécurisé par Carte Bancaire ou PayPal sans transaction réelle.
 */
public class PaymentSimulationDialog extends JDialog {

    private boolean paymentSuccessful = false;
    private String selectedMethod = "CARTE_BANCAIRE";

    public PaymentSimulationDialog(Window parent, String eventTitle, String ticketType, int quantity, double totalAmount) {
        super(parent, "Paiement Sécurisé (Simulation)", ModalityType.APPLICATION_MODAL);
        setSize(480, 520);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(24, 26, 24, 26));

        // En-tête
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Règlement de la réservation");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);

        JLabel amountBadge = UIUtils.createBadge(String.format("%.0f DH", totalAmount), UIUtils.LIGHT_GREEN, UIUtils.GREEN_TEXT);
        header.add(title, BorderLayout.WEST);
        header.add(amountBadge, BorderLayout.EAST);

        // Récapitulatif
        UIUtils.RoundedPanel summaryCard = new UIUtils.RoundedPanel(10, UIUtils.BG_COLOR, UIUtils.BORDER_COLOR);
        summaryCard.setLayout(new GridLayout(3, 1, 4, 4));
        summaryCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        summaryCard.add(new JLabel("Événement : " + eventTitle));
        summaryCard.add(new JLabel("Billet : " + ticketType + " (x" + quantity + ")"));
        summaryCard.add(new JLabel("Total à débiter : " + String.format("%.0f DH (Simulation)", totalAmount)));

        // Choix méthode de paiement
        JPanel methodPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        methodPanel.setOpaque(false);
        JRadioButton cardRadio = new JRadioButton("Carte Bancaire", true);
        JRadioButton paypalRadio = new JRadioButton("PayPal");
        ButtonGroup bg = new ButtonGroup();
        bg.add(cardRadio);
        bg.add(paypalRadio);
        methodPanel.add(cardRadio);
        methodPanel.add(paypalRadio);

        // Champs de carte simulés
        JPanel cardFields = new JPanel(new GridLayout(0, 1, 4, 8));
        cardFields.setOpaque(false);
        JTextField numField = UIUtils.createStyledTextField(16);
        numField.setText("4000 1234 5678 9010");
        JTextField expField = UIUtils.createStyledTextField(5);
        expField.setText("12/28");
        JTextField cvvField = UIUtils.createStyledTextField(4);
        cvvField.setText("123");

        cardFields.add(new JLabel("Numéro de carte :"));
        cardFields.add(numField);
        JPanel expCvv = new JPanel(new GridLayout(1, 2, 10, 0));
        expCvv.setOpaque(false);
        JPanel pExp = new JPanel(new BorderLayout()); pExp.setOpaque(false); pExp.add(new JLabel("Expiration :"), BorderLayout.NORTH); pExp.add(expField, BorderLayout.CENTER);
        JPanel pCvv = new JPanel(new BorderLayout()); pCvv.setOpaque(false); pCvv.add(new JLabel("CVV :"), BorderLayout.NORTH); pCvv.add(cvvField, BorderLayout.CENTER);
        expCvv.add(pExp);
        expCvv.add(pCvv);
        cardFields.add(expCvv);

        cardRadio.addActionListener(e -> {
            selectedMethod = "CARTE_BANCAIRE";
            cardFields.setVisible(true);
        });
        paypalRadio.addActionListener(e -> {
            selectedMethod = "PAYPAL";
            cardFields.setVisible(false);
        });

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(summaryCard);
        center.add(Box.createVerticalStrut(14));
        center.add(new JLabel("Moyen de paiement :"));
        center.add(Box.createVerticalStrut(6));
        center.add(methodPanel);
        center.add(Box.createVerticalStrut(12));
        center.add(cardFields);

        // Boutons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton cancelBtn = UIUtils.createSecondaryButton("Annuler");
        cancelBtn.addActionListener(e -> {
            paymentSuccessful = false;
            dispose();
        });

        JButton payBtn = UIUtils.createPrimaryButton("Payer " + String.format("%.0f DH", totalAmount));
        payBtn.addActionListener(e -> {
            // Simulation : validation automatique
            paymentSuccessful = true;
            JOptionPane.showMessageDialog(this,
                    "Paiement simulé accepté avec succès via " + (selectedMethod.equals("PAYPAL") ? "PayPal" : "Carte Bancaire") + " !\nVos billets avec QR Code sont prêts.",
                    "Paiement Réussi", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        buttons.add(cancelBtn);
        buttons.add(payBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    public String getSelectedMethod() {
        return selectedMethod;
    }
}
