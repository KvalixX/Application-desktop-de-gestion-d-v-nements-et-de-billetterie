package com.eventmanager.utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * Classe utilitaire centralisant le design moderne, compact et optimisé pour tout écran.
 */
public class UIUtils {

    // Palette de couleurs inspirée du design SaaS moderne
    public static final Color BG_COLOR = new Color(0xF7, 0xF8, 0xFA);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT_DARK = new Color(0x20, 0x23, 0x2A);
    public static final Color TEXT_SECONDARY = new Color(0x8A, 0x8F, 0x98);
    public static final Color BORDER_COLOR = new Color(0xE8, 0xE9, 0xED);
    public static final Color PRIMARY = new Color(0x22, 0x25, 0x2B);
    public static final Color PRIMARY_HOVER = new Color(0x36, 0x3A, 0x44);

    // Couleurs pastel par catégorie / statut
    public static final Color LIGHT_BLUE = new Color(0xE7, 0xF0, 0xFF);
    public static final Color BLUE_TEXT = new Color(0x1E, 0x40, 0xAF);

    public static final Color LIGHT_GREEN = new Color(0xE8, 0xF6, 0xED);
    public static final Color GREEN_TEXT = new Color(0x16, 0x65, 0x34);

    public static final Color LIGHT_YELLOW = new Color(0xFF, 0xF6, 0xD9);
    public static final Color YELLOW_TEXT = new Color(0x92, 0x40, 0x0E);

    public static final Color LIGHT_PURPLE = new Color(0xF0, 0xEA, 0xFE);
    public static final Color PURPLE_TEXT = new Color(0x5B, 0x21, 0xB6);

    public static final Color LIGHT_RED = new Color(0xFF, 0xE8, 0xE5);
    public static final Color RED_TEXT = new Color(0x99, 0x1B, 0x1B);

    public static final Color LIGHT_CYAN = new Color(0xE6, 0xF7, 0xF8);
    public static final Color CYAN_TEXT = new Color(0x15, 0x5E, 0x75);

    private static final String FONT_FAMILY = resolveFontFamily();

    private static String resolveFontFamily() {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
        ));
        if (available.contains("Segoe UI")) return "Segoe UI";
        if (available.contains("Inter")) return "Inter";
        return Font.SANS_SERIF;
    }

    // Tailles de polices compactes pour un affichage optimisé sans défilement
    public static Font fontTitle() { return new Font(FONT_FAMILY, Font.BOLD, 18); }
    public static Font fontSubtitle() { return new Font(FONT_FAMILY, Font.PLAIN, 12); }
    public static Font fontSection() { return new Font(FONT_FAMILY, Font.BOLD, 14); }
    public static Font fontStat() { return new Font(FONT_FAMILY, Font.BOLD, 17); }
    public static Font fontBody() { return new Font(FONT_FAMILY, Font.PLAIN, 12); }
    public static Font fontBodyBold() { return new Font(FONT_FAMILY, Font.BOLD, 12); }
    public static Font fontSmall() { return new Font(FONT_FAMILY, Font.PLAIN, 11); }
    public static Font fontSmallBold() { return new Font(FONT_FAMILY, Font.BOLD, 11); }

    /**
     * Panneau avec coins arrondis, fond blanc et bordure légère.
     */
    public static class RoundedPanel extends JPanel {
        private int radius = 10;
        private Color borderColor = BORDER_COLOR;

        public RoundedPanel() {
            this(10, CARD_BG, BORDER_COLOR);
        }

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setBackground(bgColor);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(getBackground());
            g2.fill(round);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton createPrimaryButton(String text) {
        return createRoundedButton(text, PRIMARY, Color.WHITE, PRIMARY_HOVER);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = createRoundedButton(text, Color.WHITE, TEXT_DARK, BG_COLOR);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        return createRoundedButton(text, LIGHT_RED, RED_TEXT, new Color(0xFC, 0xD5, 0xD0));
    }

    private static JButton createRoundedButton(String text, Color bg, Color fg, Color hoverBg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(fontBodyBold());
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(5, 12, 5, 12));
        return btn;
    }

    public static JTextField createStyledTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(fontBody());
        tf.setForeground(TEXT_DARK);
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    public static JPasswordField createStyledPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(fontBody());
        pf.setForeground(TEXT_DARK);
        pf.setBackground(Color.WHITE);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return pf;
    }

    public static <T> JComboBox<T> createStyledComboBox() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setFont(fontBody());
        cb.setForeground(TEXT_DARK);
        cb.setBackground(Color.WHITE);
        return cb;
    }

    /**
     * Applique un style moderne, lisible et compact à un JTable.
     */
    public static void styleTable(JTable table) {
        table.setFont(fontBody());
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(28); // Hauteur compacte
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(LIGHT_BLUE);
        table.setSelectionForeground(TEXT_DARK);
        table.setIntercellSpacing(new Dimension(8, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(fontSmallBold());
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(BG_COLOR);
        header.setPreferredSize(new Dimension(header.getWidth(), 30));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setFont(fontSmallBold());
        label.setForeground(fg);
        label.setOpaque(false);
        label.setBorder(new EmptyBorder(2, 6, 2, 6));
        return label;
    }

    public static JLabel createStatusBadge(String status) {
        if (status == null) status = "";
        switch (status) {
            case "Disponible":
            case "Confirmée":
            case "VALID":
                return createBadge(status, LIGHT_GREEN, GREEN_TEXT);
            case "En attente":
            case "USED":
                return createBadge(status, LIGHT_YELLOW, YELLOW_TEXT);
            case "Complet":
            case "Annulé":
            case "Annulée":
            case "CANCELLED":
                return createBadge(status, LIGHT_RED, RED_TEXT);
            default:
                return createBadge(status, BG_COLOR, TEXT_SECONDARY);
        }
    }

    public static Color getCategoryBgColor(String categoryName) {
        if (categoryName == null) return LIGHT_BLUE;
        switch (categoryName.toLowerCase()) {
            case "concert": return LIGHT_BLUE;
            case "sport": return LIGHT_GREEN;
            case "conférence": return LIGHT_PURPLE;
            case "festival": return LIGHT_YELLOW;
            case "théâtre": return LIGHT_RED;
            case "exposition": return LIGHT_CYAN;
            default: return LIGHT_BLUE;
        }
    }

    public static Color getCategoryTextColor(String categoryName) {
        if (categoryName == null) return BLUE_TEXT;
        switch (categoryName.toLowerCase()) {
            case "concert": return BLUE_TEXT;
            case "sport": return GREEN_TEXT;
            case "conférence": return PURPLE_TEXT;
            case "festival": return YELLOW_TEXT;
            case "théâtre": return RED_TEXT;
            case "exposition": return CYAN_TEXT;
            default: return BLUE_TEXT;
        }
    }

    public static Icon createIcon(String name, Color color, int size) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.translate(x, y);

                int p = 1;
                int s = size - 2;
                switch (name) {
                    case "dashboard":
                        g2.drawRoundRect(p, p, s / 2 - 1, s / 2 - 1, 2, 2);
                        g2.drawRoundRect(p + s / 2 + 1, p, s / 2 - 1, s / 2 - 1, 2, 2);
                        g2.drawRoundRect(p, p + s / 2 + 1, s / 2 - 1, s / 2 - 1, 2, 2);
                        g2.drawRoundRect(p + s / 2 + 1, p + s / 2 + 1, s / 2 - 1, s / 2 - 1, 2, 2);
                        break;
                    case "events":
                        g2.drawRoundRect(p, p + 1, s, s - 2, 3, 3);
                        g2.drawLine(p + 2, p + 4, p + s - 2, p + 4);
                        g2.drawLine(p + 2, p + 7, p + s - 4, p + 7);
                        break;
                    case "calendar":
                        g2.drawRoundRect(p, p + 2, s, s - 2, 3, 3);
                        g2.drawLine(p, p + 5, p + s, p + 5);
                        g2.drawLine(p + 3, p, p + 3, p + 2);
                        g2.drawLine(p + s - 3, p, p + s - 3, p + 2);
                        break;
                    case "tickets":
                        g2.drawRoundRect(p, p + 2, s, s - 4, 3, 3);
                        g2.drawLine(p + s / 2, p + 3, p + s / 2, p + s - 3);
                        break;
                    case "reservations":
                        g2.drawRoundRect(p + 1, p, s - 2, s, 2, 2);
                        g2.drawLine(p + 3, p + 4, p + s - 3, p + 4);
                        g2.drawLine(p + 3, p + 7, p + s - 5, p + 7);
                        break;
                    case "clients":
                        g2.drawOval(p + s / 4, p, s / 2, s / 2);
                        g2.drawArc(p, p + s / 2 + 1, s, s / 2, 0, 180);
                        break;
                    case "salles":
                        g2.drawRect(p + 1, p + 2, s - 2, s - 2);
                        g2.drawLine(p, p + 2, p + s / 2, p);
                        g2.drawLine(p + s / 2, p, p + s, p + 2);
                        break;
                    case "categories":
                        g2.drawRoundRect(p, p, s / 2 - 1, s / 2 - 1, 2, 2);
                        g2.drawRoundRect(p + s / 2 + 1, p, s / 2 - 1, s / 2 - 1, 2, 2);
                        g2.drawRoundRect(p, p + s / 2 + 1, s / 2 - 1, s / 2 - 1, 2, 2);
                        g2.drawLine(p + s / 2 + 1, p + s / 2 + 3, p + s, p + s / 2 + 3);
                        g2.drawLine(p + s / 2 + 1, p + s - 2, p + s, p + s - 2);
                        break;
                    case "reports":
                        g2.drawLine(p, p + s, p + s, p + s);
                        g2.drawRect(p + 1, p + s / 2, 2, s / 2);
                        g2.drawRect(p + 5, p + 2, 2, s - 2);
                        g2.drawRect(p + 9, p + 4, 2, s - 4);
                        break;
                    case "settings":
                        g2.drawOval(p + 2, p + 2, s - 4, s - 4);
                        g2.drawOval(p, p, s, s);
                        break;
                    case "search":
                        g2.drawOval(p, p, s - 3, s - 3);
                        g2.drawLine(p + s - 4, p + s - 4, p + s, p + s);
                        break;
                    case "bell":
                        g2.drawArc(p + 1, p + 1, s - 2, s - 2, 0, 180);
                        g2.drawLine(p + 1, p + s / 2, p, p + s - 2);
                        g2.drawLine(p + s - 1, p + s / 2, p + s, p + s - 2);
                        g2.drawLine(p, p + s - 2, p + s, p + s - 2);
                        break;
                    case "help":
                        g2.drawOval(p, p, s, s);
                        g2.drawLine(p + s / 2, p + s - 3, p + s / 2, p + s - 3);
                        break;
                    case "location":
                        g2.drawOval(p + 2, p, s - 4, s - 4);
                        g2.drawLine(p + 3, p + s - 5, p + s / 2, p + s);
                        g2.drawLine(p + s - 3, p + s - 5, p + s / 2, p + s);
                        g2.fillOval(p + s / 2 - 1, p + s / 2 - 3, 3, 3);
                        break;
                    case "sparkle":
                        g2.drawLine(p + s / 2, p, p + s / 2, p + s);
                        g2.drawLine(p, p + s / 2, p + s, p + s / 2);
                        g2.drawLine(p + 2, p + 2, p + s - 2, p + s - 2);
                        g2.drawLine(p + s - 2, p + 2, p + 2, p + s - 2);
                        break;
                    case "export":
                        g2.drawLine(p + s / 2, p, p + s / 2, p + s - 4);
                        g2.drawLine(p + s / 2 - 3, p + 3, p + s / 2, p);
                        g2.drawLine(p + s / 2 + 3, p + 3, p + s / 2, p);
                        g2.drawLine(p + 1, p + s - 3, p + 1, p + s);
                        g2.drawLine(p + 1, p + s, p + s - 1, p + s);
                        g2.drawLine(p + s - 1, p + s - 3, p + s - 1, p + s);
                        break;
                    case "print":
                        g2.drawRect(p + 2, p, s - 4, 4);
                        g2.drawRoundRect(p, p + 4, s, s - 7, 2, 2);
                        g2.drawRect(p + 2, p + s - 4, s - 4, 4);
                        break;
                    case "check":
                        g2.drawOval(p, p, s, s);
                        g2.drawLine(p + 3, p + s / 2, p + s / 2 - 1, p + s - 4);
                        g2.drawLine(p + s / 2 - 1, p + s - 4, p + s - 3, p + 4);
                        break;
                    case "error":
                        g2.drawOval(p, p, s, s);
                        g2.drawLine(p + 4, p + 4, p + s - 4, p + s - 4);
                        g2.drawLine(p + s - 4, p + 4, p + 4, p + s - 4);
                        break;
                    case "ban":
                        g2.drawOval(p, p, s, s);
                        g2.drawLine(p + 3, p + s - 3, p + s - 3, p + 3);
                        break;
                    case "image":
                        g2.drawRoundRect(p, p + 1, s, s - 2, 2, 2);
                        g2.drawOval(p + 2, p + 3, 3, 3);
                        g2.drawLine(p + 1, p + s - 2, p + s / 2 - 1, p + s / 2);
                        g2.drawLine(p + s / 2 - 1, p + s / 2, p + s / 2 + 2, p + s - 3);
                        g2.drawLine(p + s / 2 + 2, p + s - 3, p + s - 1, p + s / 2 + 1);
                        break;
                    default:
                        g2.drawOval(p, p, s, s);
                }
                g2.dispose();
            }
        };
    }

    public static JPanel createEventBanner(String categoryName, String title) {
        Color bg = getCategoryBgColor(categoryName);
        Color accent = getCategoryTextColor(categoryName);

        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, bg,
                        getWidth(), getHeight(), new Color(
                                Math.max(0, bg.getRed() - 14),
                                Math.max(0, bg.getGreen() - 14),
                                Math.max(0, bg.getBlue() - 8)
                        )
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setPreferredSize(new Dimension(180, 50));
        banner.setBorder(new EmptyBorder(6, 8, 6, 8));

        JLabel catBadge = createBadge(categoryName != null ? categoryName : "Événement", Color.WHITE, accent);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(catBadge);
        banner.add(top, BorderLayout.NORTH);

        return banner;
    }

    /**
     * Copie un fichier image choisi par l'utilisateur dans le dossier local "images/events/"
     * et retourne le chemin relatif à enregistrer en base de données.
     */
    public static String saveEventImage(File sourceFile) throws IOException {
        Path destDir = Paths.get("images", "events");
        Files.createDirectories(destDir);
        String originalName = sourceFile.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = System.currentTimeMillis() + "_" + originalName;
        Path destPath = destDir.resolve(fileName);
        Files.copy(sourceFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
        return "images/events/" + fileName;
    }

    /**
     * Charge une image d'événement depuis le disque ou les ressources et la redimensionne
     * en mode "cover" (remplit targetW x targetH sans déformation). Retourne null si introuvable.
     */
    public static BufferedImage loadEventCoverImage(String imagePath, int targetW, int targetH) {
        if (imagePath == null || imagePath.isBlank() || "default_event.png".equalsIgnoreCase(imagePath.trim())) {
            return null;
        }
        try {
            BufferedImage src = null;
            File f = new File(imagePath.trim());
            if (f.exists() && f.isFile()) {
                src = ImageIO.read(f);
            } else {
                var res = UIUtils.class.getResource("/images/" + imagePath.trim());
                if (res != null) {
                    src = ImageIO.read(res);
                }
            }
            if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) {
                return null;
            }

            double scale = Math.max((double) targetW / src.getWidth(), (double) targetH / src.getHeight());
            int scaledW = (int) Math.ceil(src.getWidth() * scale);
            int scaledH = (int) Math.ceil(src.getHeight() * scale);
            int x = (targetW - scaledW) / 2;
            int y = (targetH - scaledH) / 2;

            BufferedImage out = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(src, x, y, scaledW, scaledH, null);
            g2.dispose();
            return out;
        } catch (Exception e) {
            return null;
        }
    }
}
