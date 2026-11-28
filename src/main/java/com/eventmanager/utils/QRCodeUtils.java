package com.eventmanager.utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import java.awt.image.BufferedImage;

/**
 * Utilitaire pour générer des images de QR Code à partir d'un texte ou d'un code unique.
 */
public class QRCodeUtils {

    public static ImageIcon generateQRCodeIcon(String text, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);
            return new ImageIcon(image);
        } catch (Exception e) {
            System.err.println("Erreur génération QR Code: " + e.getMessage());
            return null;
        }
    }
}
