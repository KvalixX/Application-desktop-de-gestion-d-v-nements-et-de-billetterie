package com.eventmanager.ui;

import com.eventmanager.dao.*;
import com.eventmanager.model.*;
import com.eventmanager.model.Event;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Page Calendrier mensuel uniquement avec panneau de détails.
 */
public class CalendarPanel extends JPanel {

    private final User currentUser;
    private final EventDAO eventDAO = new EventDAO();
    private final SalleDAO salleDAO = new SalleDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final TicketDAO ticketDAO = new TicketDAO();

    private LocalDate currentDate = LocalDate.of(2026, 11, 28);
    private Event selectedEvent = null;

    private JLabel dateLabel;
    private JPanel gridContainer;
    private JPanel detailsContent;

    public CalendarPanel(User user) {
        this.currentUser = user;

        setLayout(new BorderLayout(12, 0));
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel leftMain = new JPanel(new BorderLayout(0, 10));
        leftMain.setOpaque(false);
        leftMain.add(createHeader(), BorderLayout.NORTH);

        gridContainer = new JPanel(new BorderLayout());
        gridContainer.setOpaque(false);
        leftMain.add(gridContainer, BorderLayout.CENTER);

        JPanel rightDetails = createDetailsPanel();

        add(leftMain, BorderLayout.CENTER);
        add(rightDetails, BorderLayout.EAST);

        // Afficher directement la vue mensuelle
        refreshGrid();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);

        JLabel title = new JLabel("Calendar");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);

        // Navigation seulement (pas de boutons Day/Week)
        JPanel dateNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        dateNav.setOpaque(false);

        JButton prevBtn = UIUtils.createSecondaryButton("< Précédent");
        JButton todayBtn = UIUtils.createSecondaryButton("Aujourd'hui");
        JButton nextBtn = UIUtils.createSecondaryButton("Suivant >");
        prevBtn.setFont(UIUtils.fontSmallBold());
        todayBtn.setFont(UIUtils.fontSmallBold());
        nextBtn.setFont(UIUtils.fontSmallBold());

        dateLabel = new JLabel();
        dateLabel.setFont(UIUtils.fontBodyBold());
        dateLabel.setForeground(UIUtils.TEXT_DARK);

        prevBtn.addActionListener(e -> { currentDate = currentDate.minusMonths(1); refreshGrid(); });
        todayBtn.addActionListener(e -> { currentDate = LocalDate.now(); refreshGrid(); });
        nextBtn.addActionListener(e -> { currentDate = currentDate.plusMonths(1); refreshGrid(); });

        dateNav.add(prevBtn);
        dateNav.add(dateLabel);
        dateNav.add(nextBtn);
        dateNav.add(todayBtn);

        header.add(title, BorderLayout.NORTH);
        header.add(dateNav, BorderLayout.SOUTH);
        return header;
    }

    public void refreshData() {
        refreshGrid();
    }

    private void refreshGrid() {
        // Mise à jour du label du mois
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);
        dateLabel.setText(currentDate.format(fmt));

        gridContainer.removeAll();
        gridContainer.add(buildMonthGrid(), BorderLayout.CENTER);
        gridContainer.revalidate();
        gridContainer.repaint();
        updateDetailsPanel();
    }

    private JComponent buildMonthGrid() {
        YearMonth ym = YearMonth.from(currentDate);
        LocalDate first = ym.atDay(1);
        List<Event> monthEvents = eventDAO.getEventsBetweenDates(first.toString(), ym.atEndOfMonth().toString());

        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(8, 8, 8, 8));

        // En-têtes des jours de la semaine
        JPanel daysHeader = new JPanel(new GridLayout(1, 7, 4, 0));
        daysHeader.setOpaque(false);
        daysHeader.setBorder(new EmptyBorder(0, 0, 6, 0));
        for (String d : new String[]{"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"}) {
            JLabel lbl = new JLabel(d, SwingConstants.CENTER);
            lbl.setFont(UIUtils.fontSmallBold());
            lbl.setForeground(UIUtils.TEXT_SECONDARY);
            daysHeader.add(lbl);
        }

        // Grille des jours
        JPanel grid = new JPanel(new GridLayout(0, 7, 4, 4));
        grid.setOpaque(false);

        // Cases vides avant le 1er du mois
        int offset = first.getDayOfWeek().getValue() - 1;
        for (int i = 0; i < offset; i++) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            grid.add(empty);
        }

        LocalDate today = LocalDate.now();

        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            LocalDate date = ym.atDay(day);
            JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));

            boolean isToday = date.equals(today);
            boolean isCurrent = date.equals(currentDate);

            if (isToday) {
                cell.setBackground(UIUtils.LIGHT_BLUE);
            } else {
                cell.setBackground(Color.WHITE);
            }

            cell.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(isCurrent ? UIUtils.PRIMARY : UIUtils.BORDER_COLOR, isCurrent ? 2 : 1),
                    new EmptyBorder(3, 4, 3, 4)
            ));

            JLabel num = new JLabel(String.valueOf(day));
            num.setFont(isToday ? UIUtils.fontSmallBold() : UIUtils.fontSmall());
            num.setForeground(isToday ? UIUtils.PRIMARY : UIUtils.TEXT_DARK);
            num.setAlignmentX(Component.LEFT_ALIGNMENT);
            cell.add(num);

            // Pastilles d'événements pour ce jour
            for (Event ev : monthEvents) {
                if (date.toString().equals(ev.getDate())) {
                    JLabel pill = UIUtils.createBadge(
                            ev.getTitle().length() > 14 ? ev.getTitle().substring(0, 13) + "…" : ev.getTitle(),
                            UIUtils.getCategoryBgColor(ev.getCategoryName()),
                            UIUtils.getCategoryTextColor(ev.getCategoryName())
                    );
                    pill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    pill.setAlignmentX(Component.LEFT_ALIGNMENT);
                    final Event evFinal = ev;
                    pill.addMouseListener(new MouseAdapter() {
                        @Override public void mouseClicked(MouseEvent e) {
                            selectedEvent = evFinal;
                            currentDate = date;
                            updateDetailsPanel();
                        }
                    });
                    cell.add(Box.createVerticalStrut(2));
                    cell.add(pill);
                }
            }
            grid.add(cell);
        }

        JScrollPane scrollGrid = new JScrollPane(grid);
        scrollGrid.setBorder(null);
        scrollGrid.getViewport().setBackground(UIUtils.BG_COLOR);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);

        card.add(daysHeader, BorderLayout.NORTH);
        card.add(scrollGrid, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDetailsPanel() {
        UIUtils.RoundedPanel panel = new UIUtils.RoundedPanel();
        panel.setPreferredSize(new Dimension(230, 0));
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Détails");
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);

        detailsContent = new JPanel();
        detailsContent.setLayout(new BoxLayout(detailsContent, BoxLayout.Y_AXIS));
        detailsContent.setOpaque(false);

        JScrollPane scroll = new JScrollPane(detailsContent);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void updateDetailsPanel() {
        detailsContent.removeAll();
        if (selectedEvent == null) {
            JLabel empty = new JLabel("<html><i>Cliquez sur un événement<br>pour voir ses détails.</i></html>");
            empty.setFont(UIUtils.fontSmall());
            empty.setForeground(UIUtils.TEXT_SECONDARY);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            detailsContent.add(empty);
        } else {
            // Titre de l'événement sélectionné
            JLabel evTitle = new JLabel("<html><b>" + selectedEvent.getTitle() + "</b></html>");
            evTitle.setFont(UIUtils.fontBodyBold());
            evTitle.setForeground(UIUtils.TEXT_DARK);
            evTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            detailsContent.add(evTitle);
            detailsContent.add(Box.createVerticalStrut(8));

            // Badge catégorie
            JLabel catBadge = UIUtils.createBadge(
                    selectedEvent.getCategoryName() != null ? selectedEvent.getCategoryName() : "—",
                    UIUtils.getCategoryBgColor(selectedEvent.getCategoryName()),
                    UIUtils.getCategoryTextColor(selectedEvent.getCategoryName())
            );
            catBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
            detailsContent.add(catBadge);
            detailsContent.add(Box.createVerticalStrut(8));

            // Grille d'infos
            JPanel infoGrid = new JPanel(new GridLayout(0, 2, 4, 4));
            infoGrid.setOpaque(false);
            infoGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
            addDetail(infoGrid, "Date", selectedEvent.getDate());
            addDetail(infoGrid, "Heure", selectedEvent.getTime());
            addDetail(infoGrid, "Lieu", selectedEvent.getSalleName());
            addDetail(infoGrid, "Prix", String.format("%.0f DH", selectedEvent.getPrice()));
            addDetail(infoGrid, "Places", String.valueOf(selectedEvent.getAvailableSeats()));
            addDetail(infoGrid, "Statut", selectedEvent.getStatus());
            detailsContent.add(infoGrid);
            detailsContent.add(Box.createVerticalStrut(10));

            // Section réservations
            JLabel partTitle = new JLabel("Réservations");
            partTitle.setFont(UIUtils.fontSmallBold());
            partTitle.setForeground(UIUtils.TEXT_DARK);
            partTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            detailsContent.add(partTitle);
            detailsContent.add(Box.createVerticalStrut(4));

            List<Reservation> resList = reservationDAO.getReservationsByEventId(selectedEvent.getId());
            if (resList.isEmpty()) {
                JLabel none = new JLabel("Aucun participant.");
                none.setFont(UIUtils.fontSmall());
                none.setForeground(UIUtils.TEXT_SECONDARY);
                none.setAlignmentX(Component.LEFT_ALIGNMENT);
                detailsContent.add(none);
            } else {
                for (Reservation r : resList) {
                    UIUtils.RoundedPanel row = new UIUtils.RoundedPanel(6, UIUtils.BG_COLOR, UIUtils.BORDER_COLOR);
                    row.setLayout(new BorderLayout(4, 2));
                    row.setBorder(new EmptyBorder(4, 6, 4, 6));
                    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
                    row.setAlignmentX(Component.LEFT_ALIGNMENT);

                    JLabel cName = new JLabel(r.getClientName());
                    cName.setFont(UIUtils.fontSmallBold());

                    JLabel cSub = new JLabel(r.getTicketType() + " x" + r.getQuantity()
                            + " • " + String.format("%.0f DH", r.getTotalPrice()));
                    cSub.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.PLAIN, 10));
                    cSub.setForeground(UIUtils.TEXT_SECONDARY);

                    JPanel left = new JPanel(new GridLayout(2, 1));
                    left.setOpaque(false);
                    left.add(cName);
                    left.add(cSub);

                    row.add(left, BorderLayout.CENTER);
                    row.add(UIUtils.createStatusBadge(r.getStatus()), BorderLayout.EAST);

                    detailsContent.add(row);
                    detailsContent.add(Box.createVerticalStrut(3));
                }
            }

            detailsContent.add(Box.createVerticalStrut(8));
            if (currentUser.isAdmin()) {
                JButton addPartBtn = UIUtils.createPrimaryButton("+ Participant");
                addPartBtn.setFont(UIUtils.fontSmallBold());
                addPartBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
                addPartBtn.addActionListener(e -> quickAddParticipant(selectedEvent));
                detailsContent.add(addPartBtn);
            }
        }

        detailsContent.revalidate();
        detailsContent.repaint();
    }

    private void addDetail(JPanel grid, String label, String val) {
        JLabel l = new JLabel(label);
        l.setFont(UIUtils.fontSmall());
        l.setForeground(UIUtils.TEXT_SECONDARY);
        JLabel v = new JLabel(val != null ? val : "—");
        v.setFont(UIUtils.fontSmallBold());
        v.setForeground(UIUtils.TEXT_DARK);
        grid.add(l);
        grid.add(v);
    }

    private void quickAddParticipant(Event ev) {
        List<Ticket> tickets = ticketDAO.getTicketsByEventId(ev.getId());
        if (tickets.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun billet disponible.");
            return;
        }
        List<Client> clients = clientDAO.getAllClients();
        if (clients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun client.");
            return;
        }

        JComboBox<Client> clientBox = UIUtils.createStyledComboBox();
        for (Client c : clients) clientBox.addItem(c);
        JComboBox<Ticket> ticketBox = UIUtils.createStyledComboBox();
        for (Ticket t : tickets) ticketBox.addItem(t);
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        if (currentUser.isAdmin()) {
            panel.add(new JLabel("Client :"));
            panel.add(clientBox);
        }
        panel.add(new JLabel("Billet :"));
        panel.add(ticketBox);
        panel.add(new JLabel("Quantité :"));
        panel.add(qtySpinner);

        int res = JOptionPane.showConfirmDialog(this, panel, "Ajouter un participant", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Client c = currentUser.isAdmin()
                        ? (Client) clientBox.getSelectedItem()
                        : clientDAO.getClientByEmail(currentUser.getEmail());
                if (c == null) {
                    clientDAO.addClient(new Client(0, currentUser.getName(), currentUser.getEmail(), "0600-000000"));
                    c = clientDAO.getClientByEmail(currentUser.getEmail());
                }
                Ticket t = (Ticket) ticketBox.getSelectedItem();
                int qty = (Integer) qtySpinner.getValue();
                reservationDAO.addReservation(new Reservation(0, c.getId(), ev.getId(), t.getId(), qty, t.getPrice() * qty, null, "Confirmée"));
                selectedEvent = eventDAO.getEventById(ev.getId());
                updateDetailsPanel();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
