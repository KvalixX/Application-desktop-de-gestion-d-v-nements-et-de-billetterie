package com.eventmanager.ui;

import com.eventmanager.dao.ReservationDAO;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Page de statistiques compacte sans scrolling avec KPI et graphiques légers.
 */
public class ReportsPanel extends JPanel {

    private final ReservationDAO reservationDAO = new ReservationDAO();

    private JLabel revenueLbl;
    private JLabel soldLbl;
    private JLabel totalResLbl;
    private JLabel topEventLbl;
    private JLabel topCatLbl;

    private BarChartPanel categoryChart;
    private BarChartPanel eventChart;

    public ReportsPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel("Statistiques globales de billetterie et revenus");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        titles.add(title);
        titles.add(sub);
        add(titles, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        // Cartes KPI compactes
        JPanel kpiGrid = new JPanel(new GridLayout(1, 5, 8, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 68));

        revenueLbl = new JLabel("0 DH");
        soldLbl = new JLabel("0");
        totalResLbl = new JLabel("0");
        topEventLbl = new JLabel("-");
        topCatLbl = new JLabel("-");

        kpiGrid.add(createKpiCard("Total Revenue", revenueLbl));
        kpiGrid.add(createKpiCard("Tickets Sold", soldLbl));
        kpiGrid.add(createKpiCard("Total Reservations", totalResLbl));
        kpiGrid.add(createKpiCard("Most Popular Event", topEventLbl));
        kpiGrid.add(createKpiCard("Top Category", topCatLbl));

        // Graphiques compacts
        JPanel chartsGrid = new JPanel(new GridLayout(1, 2, 10, 0));
        chartsGrid.setOpaque(false);

        categoryChart = new BarChartPanel("Revenus par catégorie (DH)", UIUtils.BLUE_TEXT);
        eventChart = new BarChartPanel("Billets vendus par événement", UIUtils.GREEN_TEXT);

        chartsGrid.add(wrapChartCard(categoryChart));
        chartsGrid.add(wrapChartCard(eventChart));

        body.add(kpiGrid, BorderLayout.NORTH);
        body.add(chartsGrid, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JLabel valLabel) {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel t = new JLabel(title);
        t.setFont(UIUtils.fontSmallBold());
        t.setForeground(UIUtils.TEXT_SECONDARY);

        valLabel.setFont(new Font(UIUtils.fontSection().getFamily(), Font.BOLD, 13));
        valLabel.setForeground(UIUtils.TEXT_DARK);

        card.add(t);
        card.add(Box.createVerticalStrut(4));
        card.add(valLabel);
        return card;
    }

    private JPanel wrapChartCard(BarChartPanel chart) {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 12, 10, 12));
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        revenueLbl.setText(String.format("%,.0f DH", reservationDAO.getTotalRevenue()));
        soldLbl.setText(String.valueOf(reservationDAO.countTicketsSold()));
        totalResLbl.setText(String.valueOf(reservationDAO.countReservations()));
        topEventLbl.setText("<html>" + reservationDAO.getMostPopularEvent() + "</html>");
        topCatLbl.setText(reservationDAO.getMostPopularCategory());

        categoryChart.setData(reservationDAO.getRevenueByCategory());

        Map<String, Double> eventData = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : reservationDAO.getTicketsSoldByEvent().entrySet()) {
            eventData.put(e.getKey(), e.getValue().doubleValue());
        }
        eventChart.setData(eventData);
    }

    private static class BarChartPanel extends JPanel {
        private final String chartTitle;
        private final Color barColor;
        private Map<String, Double> data = new LinkedHashMap<>();

        BarChartPanel(String chartTitle, Color barColor) {
            this.chartTitle = chartTitle;
            this.barColor = barColor;
            setOpaque(false);
        }

        void setData(Map<String, Double> data) {
            this.data = data != null ? data : new LinkedHashMap<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(UIUtils.fontSmallBold());
            g2.setColor(UIUtils.TEXT_DARK);
            g2.drawString(chartTitle, 4, 16);

            if (data.isEmpty()) {
                g2.setFont(UIUtils.fontSmall());
                g2.setColor(UIUtils.TEXT_SECONDARY);
                g2.drawString("Aucune donnée disponible", 4, 45);
                g2.dispose();
                return;
            }

            double max = 1;
            for (double v : data.values()) {
                if (v > max) max = v;
            }

            int startY = 32;
            int rowHeight = 32;
            int labelWidth = 120;
            int maxBarWidth = Math.max(60, getWidth() - labelWidth - 70);

            int i = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                int y = startY + i * rowHeight;
                if (y + 24 > getHeight()) break;

                String label = entry.getKey();
                if (label.length() > 16) label = label.substring(0, 14) + "...";

                g2.setFont(UIUtils.fontSmall());
                g2.setColor(UIUtils.TEXT_DARK);
                g2.drawString(label, 4, y + 14);

                int barW = (int) ((entry.getValue() / max) * maxBarWidth);
                g2.setColor(UIUtils.BG_COLOR);
                g2.fillRoundRect(labelWidth, y + 2, maxBarWidth, 14, 6, 6);

                g2.setColor(barColor);
                g2.fillRoundRect(labelWidth, y + 2, Math.max(3, barW), 14, 6, 6);

                g2.setColor(UIUtils.TEXT_SECONDARY);
                g2.setFont(UIUtils.fontSmall());
                g2.drawString(String.format("%.0f", entry.getValue()), labelWidth + maxBarWidth + 6, y + 14);

                i++;
            }
            g2.dispose();
        }
    }
}
