package com.eventmanager.ui;

import com.eventmanager.dao.EventDAO;
import com.eventmanager.dao.ReservationDAO;
import com.eventmanager.model.Event;
import com.eventmanager.model.Reservation;
import com.eventmanager.model.User;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tableau de bord administrateur compact et bien proportionné sans espaces vides excessifs.
 */
public class DashboardPanel extends JPanel {

    private final User currentUser;
    private final MainFrame mainFrame;
    private final EventDAO eventDAO = new EventDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    private JLabel totalEventsVal;
    private JLabel ticketsSoldVal;
    private JLabel reservationsVal;
    private JLabel revenueVal;

    private JPanel upcomingCardsPanel;
    private DefaultTableModel recentResModel;

    public DashboardPanel(User user, MainFrame mainFrame) {
        this.currentUser = user;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 10));
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        body.add(createStatsRow());
        body.add(Box.createVerticalStrut(10));
        body.add(createUpcomingSection());
        body.add(Box.createVerticalStrut(10));
        body.add(createRecentReservationsSection());

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIUtils.BG_COLOR);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel title = new JLabel("Good morning, " + currentUser.getName());
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);

        JLabel sub = new JLabel("Manage your events and reservations");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);

        left.add(title);
        left.add(sub);

        JButton addEventBtn = UIUtils.createPrimaryButton("+ Add Event");
        addEventBtn.setFont(UIUtils.fontSmallBold());
        addEventBtn.addActionListener(e -> mainFrame.showPage("Events"));

        header.add(left, BorderLayout.WEST);
        header.add(addEventBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel createStatsRow() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 10, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        totalEventsVal = new JLabel("0");
        ticketsSoldVal = new JLabel("0");
        reservationsVal = new JLabel("0");
        revenueVal = new JLabel("0 DH");

        grid.add(createStatCard("Total Events", totalEventsVal, UIUtils.LIGHT_BLUE, UIUtils.BLUE_TEXT));
        grid.add(createStatCard("Tickets Sold", ticketsSoldVal, UIUtils.LIGHT_GREEN, UIUtils.GREEN_TEXT));
        grid.add(createStatCard("Reservations", reservationsVal, UIUtils.LIGHT_PURPLE, UIUtils.PURPLE_TEXT));
        grid.add(createStatCard("Revenue", revenueVal, UIUtils.LIGHT_YELLOW, UIUtils.YELLOW_TEXT));
        return grid;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color badgeBg, Color badgeFg) {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIUtils.fontSmallBold());
        titleLbl.setForeground(UIUtils.TEXT_SECONDARY);

        valueLabel.setFont(UIUtils.fontStat());
        valueLabel.setForeground(UIUtils.TEXT_DARK);

        JLabel dot = UIUtils.createBadge("●", badgeBg, badgeFg);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titleLbl, BorderLayout.WEST);
        top.add(dot, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createUpcomingSection() {
        JPanel section = new JPanel(new BorderLayout(0, 6));
        section.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Upcoming Events");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);

        JButton viewAll = UIUtils.createSecondaryButton("Voir tout");
        viewAll.setFont(UIUtils.fontSmallBold());
        viewAll.addActionListener(e -> mainFrame.showPage("Events"));
        top.add(title, BorderLayout.WEST);
        top.add(viewAll, BorderLayout.EAST);

        upcomingCardsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        upcomingCardsPanel.setOpaque(false);

        section.add(top, BorderLayout.NORTH);
        section.add(upcomingCardsPanel, BorderLayout.CENTER);
        return section;
    }

    private JPanel createRecentReservationsSection() {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel title = new JLabel("Recent Reservations");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);

        String[] cols = {"ID", "Client", "Événement", "Billet", "Qté", "Total", "Statut"};
        recentResModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(recentResModel);
        UIUtils.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        scroll.setPreferredSize(new Dimension(0, 150));

        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        totalEventsVal.setText(String.valueOf(eventDAO.countEvents()));
        ticketsSoldVal.setText(String.valueOf(reservationDAO.countTicketsSold()));
        reservationsVal.setText(String.valueOf(reservationDAO.countReservations()));
        revenueVal.setText(String.format("%,.0f DH", reservationDAO.getTotalRevenue()));

        upcomingCardsPanel.removeAll();
        List<Event> events = eventDAO.getAllEvents();
        int limit = Math.min(3, events.size());
        for (int i = 0; i < limit; i++) {
            Event ev = events.get(i);
            upcomingCardsPanel.add(createMiniEventCard(ev));
        }
        upcomingCardsPanel.revalidate();
        upcomingCardsPanel.repaint();

        recentResModel.setRowCount(0);
        List<Reservation> resList = reservationDAO.getAllReservations();
        int resLimit = Math.min(5, resList.size());
        for (int i = 0; i < resLimit; i++) {
            Reservation r = resList.get(i);
            recentResModel.addRow(new Object[]{
                    "#" + r.getId(),
                    r.getClientName(),
                    r.getEventTitle(),
                    r.getTicketType(),
                    r.getQuantity(),
                    String.format("%.0f DH", r.getTotalPrice()),
                    r.getStatus()
            });
        }
    }

    private JPanel createMiniEventCard(Event ev) {
        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(6, 8, 6, 8));
        card.setPreferredSize(new Dimension(220, 115));

        JPanel banner = UIUtils.createEventBanner(ev.getCategoryName(), ev.getTitle());
        banner.setPreferredSize(new Dimension(200, 32));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel title = new JLabel(ev.getTitle());
        title.setFont(UIUtils.fontSmallBold());
        title.setForeground(UIUtils.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel meta = new JLabel(ev.getDate() + " • " + ev.getTime() + " | " + ev.getSalleName());
        meta.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.PLAIN, 10));
        meta.setForeground(UIUtils.TEXT_SECONDARY);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JLabel price = new JLabel(String.format("%.0f DH", ev.getPrice()));
        price.setFont(UIUtils.fontSmallBold());
        price.setForeground(UIUtils.TEXT_DARK);

        JLabel seats = new JLabel(ev.getAvailableSeats() + " places");
        seats.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.PLAIN, 10));
        seats.setForeground(UIUtils.TEXT_SECONDARY);

        bottom.add(price, BorderLayout.WEST);
        bottom.add(seats, BorderLayout.EAST);
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(title);
        info.add(Box.createVerticalStrut(2));
        info.add(meta);
        info.add(Box.createVerticalStrut(4));
        info.add(bottom);

        card.add(banner, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }
}
