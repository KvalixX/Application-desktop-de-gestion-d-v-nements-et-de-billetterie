package com.eventmanager.utils;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Utilitaire d'exportation de données de tableau en format CSV / Excel (Section Idée 2).
 */
public class ExportUtils {

    public static void exportTableToCSV(JTable table, String defaultFileName) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exporter en CSV / Excel");
        fileChooser.setSelectedFile(new File(defaultFileName + ".csv"));

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            try (PrintWriter pw = new PrintWriter(new FileWriter(fileToSave, java.nio.charset.StandardCharsets.UTF_8))) {
                // BOM UTF-8 pour un affichage parfait des accents dans Microsoft Excel
                pw.write('\ufeff');

                TableModel model = table.getModel();
                int colCount = model.getColumnCount();

                // En-têtes
                for (int c = 0; c < colCount; c++) {
                    pw.print(escapeCSV(model.getColumnName(c)));
                    if (c < colCount - 1) pw.print(";");
                }
                pw.println();

                // Lignes
                int rowCount = model.getRowCount();
                for (int r = 0; r < rowCount; r++) {
                    for (int c = 0; c < colCount; c++) {
                        Object val = model.getValueAt(r, c);
                        pw.print(escapeCSV(val != null ? val.toString() : ""));
                        if (c < colCount - 1) pw.print(";");
                    }
                    pw.println();
                }

                JOptionPane.showMessageDialog(null,
                        "Fichier CSV exporté avec succès !\nEmplacement : " + fileToSave.getAbsolutePath(),
                        "Exportation Réussie", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Erreur lors de l'exportation : " + e.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }
}
