package com.eventmanager.ui;

import com.eventmanager.dao.IssuedTicketDAO;
import com.eventmanager.model.IssuedTicket;
import com.eventmanager.utils.QRCodeUtils;
import com.eventmanager.utils.TicketPrintUtils;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Dialogue d'affichage des billets électroniques nominatifs avec QR Code et bouton d'impression/export PDF.
 */
public class TicketViewerDialog extends JDialog {

    public TicketViewerDialog(Window parent, int reservationId, String eventTitle) {
        super(parent, "Billets Électroniques — " + eventTitle, ModalityType.APPLICATION_MODAL);
        setSize(580, 700);
        setLocationRelativeTo(parent);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UIUtils.BG_COLOR);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Billets avec QR Code & Impression");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        root.add(title, BorderLayout.NORTH);

        JPanel ticketListPanel = new JPanel();
        ticketListPanel.setLayout(new BoxLayout(ticketListPanel, BoxLayout.Y_AXIS));
        ticketListPanel.setOpaque(false);

        IssuedTicketDAO dao = new IssuedTicketDAO();
        List<IssuedTicket> list = dao.getTicketsByReservationId(reservationId);

        if (list.isEmpty()) {
            JLabel empty = new JLabel("Aucun billet généré pour cette réservation.");
            empty.setFont(UIUtils.fontSubtitle());
            ticketListPanel.add(empty);
        } else {
            for (IssuedTicket tk : list) {
                ticketListPanel.add(createSingleTicketCard(tk));
                ticketListPanel.add(Box.createVerticalStrut(14));
            }
        }

        JScrollPane scroll = new JScrollPane(ticketListPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIUtils.BG_COLOR);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        JButton closeBtn = UIUtils.createPrimaryButton("Fermer");
        closeBtn.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(closeBtn);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createSingleTicketCard(IssuedTicket tk) {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel(14, Color.WHITE, UIUtils.BORDER_COLOR);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));

        // QR Code à gauche
        JLabel qrLabel = new JLabel();
        ImageIcon qrIcon = QRCodeUtils.generateQRCodeIcon(tk.getTicketCode(), 120, 120);
        if (qrIcon != null) {
            qrLabel.setIcon(qrIcon);
        } else {
            qrLabel.setText("[QR Code]");
        }
        qrLabel.setPreferredSize(new Dimension(120, 120));
        card.add(qrLabel, BorderLayout.WEST);

        // Détails du billet au centre
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel evTitle = new JLabel(tk.getEventTitle());
        evTitle.setFont(UIUtils.fontBodyBold());
        evTitle.setForeground(UIUtils.TEXT_DARK);

        JLabel holder = new JLabel("Titulaire : " + tk.getHolderName());
        holder.setFont(UIUtils.fontSmall());
        holder.setForeground(UIUtils.TEXT_SECONDARY);

        JLabel meta = new JLabel(tk.getEventDate() + " • " + tk.getEventTime() + " | " + tk.getSalleName());
        meta.setFont(UIUtils.fontSmall());
        meta.setForeground(UIUtils.TEXT_SECONDARY);

        JLabel codeLbl = new JLabel("Code unique : " + tk.getTicketCode());
        codeLbl.setFont(UIUtils.fontSmallBold());
        codeLbl.setForeground(UIUtils.PRIMARY);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        statusRow.setOpaque(false);
        if ("USED".equalsIgnoreCase(tk.getStatus())) {
            statusRow.add(UIUtils.createBadge("UTILISÉ (ENTRÉE VALIDÉE)", UIUtils.LIGHT_YELLOW, UIUtils.YELLOW_TEXT));
        } else if ("VALID".equalsIgnoreCase(tk.getStatus())) {
            statusRow.add(UIUtils.createBadge("VALIDE POUR ENTRÉE", UIUtils.LIGHT_GREEN, UIUtils.GREEN_TEXT));
        } else {
            statusRow.add(UIUtils.createBadge("ANNULÉ", UIUtils.LIGHT_RED, UIUtils.RED_TEXT));
        }

        info.add(evTitle);
        info.add(Box.createVerticalStrut(4));
        info.add(holder);
        info.add(meta);
        info.add(Box.createVerticalStrut(4));
        info.add(codeLbl);
        info.add(statusRow);

        // Bouton d'impression / export PDF direct à droite (Idée 1)
        JPanel rightAction = new JPanel(new GridBagLayout());
        rightAction.setOpaque(false);
        JButton printBtn = UIUtils.createSecondaryButton("Imprimer / PDF");
        printBtn.setIcon(UIUtils.createIcon("print", UIUtils.TEXT_DARK, 14));
        printBtn.setIconTextGap(6);
        printBtn.setFont(UIUtils.fontSmallBold());
        printBtn.addActionListener(e -> TicketPrintUtils.printTicket(tk));
        rightAction.add(printBtn);

        card.add(info, BorderLayout.CENTER);
        card.add(rightAction, BorderLayout.EAST);
        return card;
    }
}
