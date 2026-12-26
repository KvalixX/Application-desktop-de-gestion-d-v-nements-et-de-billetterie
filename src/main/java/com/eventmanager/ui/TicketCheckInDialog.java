package com.eventmanager.ui;

import com.eventmanager.dao.IssuedTicketDAO;
import com.eventmanager.model.IssuedTicket;
import com.eventmanager.utils.QRCodeUtils;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * Dialogue de contrôle d'accès à l'entrée par saisie ou scan de QR Code (Section 4.10 du Cahier des Charges).
 */
public class TicketCheckInDialog extends JDialog {

    private final IssuedTicketDAO ticketDAO = new IssuedTicketDAO();
    private final JTextField codeField;
    private final JLabel resultStatusLabel;
    private final JPanel resultCard;
    private final JLabel holderLabel;
    private final JLabel eventLabel;
    private final JLabel qrPreview;

    public TicketCheckInDialog(Window parent) {
        super(parent, "Contrôle d'Accès à l'Entrée (Scanner / Code Billet)", ModalityType.APPLICATION_MODAL);
        setSize(520, 560);
        setLocationRelativeTo(parent);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(UIUtils.BG_COLOR);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // En-tête
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = new JLabel("Contrôle des Billets");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel("Saisissez ou scannez le code unique du billet à l'entrée");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);

        // Barre de saisie
        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);
        codeField = UIUtils.createStyledTextField(18);
        codeField.setToolTipText("Ex: TCK-2026-0001-A");
        codeField.addActionListener(e -> checkIn());

        JButton checkBtn = UIUtils.createPrimaryButton("Vérifier & Valider");
        checkBtn.addActionListener(e -> checkIn());

        inputRow.add(codeField, BorderLayout.CENTER);
        inputRow.add(checkBtn, BorderLayout.EAST);

        // Carte de résultat
        resultCard = new UIUtils.RoundedPanel(14, Color.WHITE, UIUtils.BORDER_COLOR);
        resultCard.setLayout(new BorderLayout(14, 14));
        resultCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        resultCard.setVisible(false);

        qrPreview = new JLabel();
        qrPreview.setPreferredSize(new Dimension(100, 100));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        resultStatusLabel = new JLabel();
        resultStatusLabel.setFont(UIUtils.fontSection());

        holderLabel = new JLabel();
        holderLabel.setFont(UIUtils.fontBodyBold());

        eventLabel = new JLabel();
        eventLabel.setFont(UIUtils.fontSmall());
        eventLabel.setForeground(UIUtils.TEXT_SECONDARY);

        info.add(resultStatusLabel);
        info.add(Box.createVerticalStrut(8));
        info.add(holderLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(eventLabel);

        resultCard.add(qrPreview, BorderLayout.WEST);
        resultCard.add(info, BorderLayout.CENTER);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(inputRow);
        center.add(Box.createVerticalStrut(18));
        center.add(resultCard);

        JButton closeBtn = UIUtils.createSecondaryButton("Fermer");
        closeBtn.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(closeBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void checkIn() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) return;

        try {
            IssuedTicket tk = ticketDAO.getTicketByCode(code);
            resultCard.setVisible(true);

            if (tk == null) {
                resultStatusLabel.setText("BILLET INTROUVABLE");
                resultStatusLabel.setIcon(UIUtils.createIcon("error", UIUtils.RED_TEXT, 16));
                resultStatusLabel.setIconTextGap(6);
                resultStatusLabel.setForeground(UIUtils.RED_TEXT);
                holderLabel.setText("Code inconnu : " + code);
                eventLabel.setText("Vérifiez la saisie.");
                qrPreview.setIcon(null);
                return;
            }

            qrPreview.setIcon(QRCodeUtils.generateQRCodeIcon(tk.getTicketCode(), 100, 100));
            holderLabel.setText("Titulaire : " + tk.getHolderName());
            eventLabel.setText(tk.getEventTitle() + " (" + tk.getEventDate() + " - " + tk.getSalleName() + ")");

            String result = ticketDAO.checkInTicket(code);
            if ("VALIDE".equals(result)) {
                resultStatusLabel.setText("ACCÈS AUTORISÉ (Statut passé à USED)");
                resultStatusLabel.setIcon(UIUtils.createIcon("check", UIUtils.GREEN_TEXT, 16));
                resultStatusLabel.setIconTextGap(6);
                resultStatusLabel.setForeground(UIUtils.GREEN_TEXT);
            } else if ("DEJA_UTILISE".equals(result)) {
                resultStatusLabel.setText("REFUS : BILLET DÉJÀ UTILISÉ");
                resultStatusLabel.setIcon(UIUtils.createIcon("ban", UIUtils.RED_TEXT, 16));
                resultStatusLabel.setIconTextGap(6);
                resultStatusLabel.setForeground(UIUtils.RED_TEXT);
            } else {
                resultStatusLabel.setText("REFUS : BILLET ANNULÉ");
                resultStatusLabel.setIcon(UIUtils.createIcon("error", UIUtils.RED_TEXT, 16));
                resultStatusLabel.setIconTextGap(6);
                resultStatusLabel.setForeground(UIUtils.RED_TEXT);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur base de données : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
