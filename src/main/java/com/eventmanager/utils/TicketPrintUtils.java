package com.eventmanager.utils;

import com.eventmanager.model.IssuedTicket;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

/**
 * Utilitaire d'impression / export PDF natif Java (Section Idée 1).
 * Utilise l'API standard java.awt.print pour imprimer ou enregistrer en "Microsoft Print to PDF".
 */
public class TicketPrintUtils {

    public static void printTicket(IssuedTicket ticket) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Billet_" + ticket.getTicketCode());

        job.setPrintable(new Printable() {
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
                if (pageIndex > 0) {
                    return NO_SUCH_PAGE;
                }

                Graphics2D g2 = (Graphics2D) graphics;
                g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Cadre du billet
                int cardW = 460;
                int cardH = 240;
                g2.setColor(new Color(0xF7, 0xF8, 0xFA));
                g2.fillRoundRect(20, 20, cardW, cardH, 16, 16);
                g2.setColor(new Color(0x22, 0x25, 0x2B));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(20, 20, cardW, cardH, 16, 16);

                // En-tête
                g2.setColor(new Color(0x22, 0x25, 0x2B));
                g2.fillRect(20, 20, cardW, 45);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2.drawString("EVENT MANAGER — BILLET OFFICIEL", 40, 48);

                // QR Code
                ImageIcon qr = QRCodeUtils.generateQRCodeIcon(ticket.getTicketCode(), 120, 120);
                if (qr != null) {
                    g2.drawImage(qr.getImage(), 340, 85, null);
                }

                // Informations textuelles
                g2.setColor(new Color(0x20, 0x23, 0x2A));
                g2.setFont(new Font("SansSerif", Font.BOLD, 15));
                g2.drawString(ticket.getEventTitle(), 40, 95);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.setColor(new Color(0x55, 0x55, 0x55));
                g2.drawString("Titulaire : " + ticket.getHolderName(), 40, 125);
                g2.drawString("Date & Heure : " + ticket.getEventDate() + " à " + ticket.getEventTime(), 40, 145);
                g2.drawString("Lieu : " + ticket.getSalleName(), 40, 165);
                g2.drawString("Catégorie de billet : " + ticket.getTicketType() + " (" + String.format("%.0f DH", ticket.getPrice()) + ")", 40, 185);

                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.setColor(new Color(0x1E, 0x40, 0xAF));
                g2.drawString("Code Billet : " + ticket.getTicketCode(), 40, 220);
                g2.drawString("Statut : " + ticket.getStatus(), 240, 220);

                return PAGE_EXISTS;
            }
        });

        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(null, "Billet envoyé à l'impression / PDF avec succès !");
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(null, "Erreur lors de l'impression : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
