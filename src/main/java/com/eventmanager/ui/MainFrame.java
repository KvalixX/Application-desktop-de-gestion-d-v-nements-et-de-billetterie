package com.eventmanager.ui;

import com.eventmanager.dao.EventDAO;
import com.eventmanager.model.User;
import com.eventmanager.utils.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fenêtre principale de l'application adaptée pour écrans compacts sans scrolling horizontal.
 */
public class MainFrame extends JFrame {

    private final User currentUser;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private DashboardPanel dashboardPanel;
    private EventsPanel eventsPanel;
    private CalendarPanel calendarPanel;
    private ReservationsPanel reservationsPanel;
    private TicketsPanel ticketsPanel;
    private ClientsPanel clientsPanel;
    private SallesPanel sallesPanel;
    private CategoriesPanel categoriesPanel;
    private ReportsPanel reportsPanel;
    private SettingsPanel settingsPanel;

    private JTextField globalSearchField;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("EventManager — Gestion d'Événements & Billetterie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Taille adaptée pour tout écran (HD / Full HD / Laptop)
        setSize(1180, 720);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIUtils.BG_COLOR);
        setContentPane(root);

        root.add(createTopBar(), BorderLayout.NORTH);
        root.add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(UIUtils.BG_COLOR);
        initPanels();
        root.add(contentPanel, BorderLayout.CENTER);

        if (currentUser.isAdmin()) {
            showPage("Dashboard");
        } else {
            showPage("Events");
        }
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(14, 0));
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(0, 48));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIUtils.BORDER_COLOR),
                new EmptyBorder(6, 14, 6, 14)
        ));

        // Logo à gauche
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        brandPanel.setOpaque(false);
        JLabel logoBadge = new JLabel(UIUtils.createIcon("calendar", Color.WHITE, 14));
        logoBadge.setOpaque(true);
        logoBadge.setBackground(UIUtils.PRIMARY);
        logoBadge.setBorder(new EmptyBorder(4, 6, 4, 6));

        JLabel brandName = new JLabel("EventManager");
        brandName.setFont(new Font(UIUtils.fontSection().getFamily(), Font.BOLD, 14));
        brandName.setForeground(UIUtils.TEXT_DARK);
        brandPanel.add(logoBadge);
        brandPanel.add(brandName);
        topBar.add(brandPanel, BorderLayout.WEST);

        // Barre de recherche au centre
        JPanel searchWrapper = new JPanel(new GridBagLayout());
        searchWrapper.setOpaque(false);
        UIUtils.RoundedPanel searchBox = new UIUtils.RoundedPanel(14, UIUtils.BG_COLOR, UIUtils.BORDER_COLOR);
        searchBox.setLayout(new BorderLayout(6, 0));
        searchBox.setPreferredSize(new Dimension(280, 30));
        searchBox.setBorder(new EmptyBorder(2, 10, 2, 10));

        JLabel searchIcon = new JLabel(UIUtils.createIcon("search", UIUtils.TEXT_SECONDARY, 13));
        globalSearchField = new JTextField();
        globalSearchField.setBorder(null);
        globalSearchField.setOpaque(false);
        globalSearchField.setFont(UIUtils.fontBody());
        globalSearchField.setForeground(UIUtils.TEXT_DARK);
        globalSearchField.setToolTipText("Rechercher un événement...");
        globalSearchField.addActionListener(e -> {
            String query = globalSearchField.getText().trim();
            eventsPanel.searchFromTopBar(query);
            showPage("Events");
        });

        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(globalSearchField, BorderLayout.CENTER);
        searchWrapper.add(searchBox);
        topBar.add(searchWrapper, BorderLayout.CENTER);

        // Actions à droite
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        rightPanel.setOpaque(false);

        if (currentUser.isAdmin()) {
            JButton checkInBtn = UIUtils.createPrimaryButton("Scanner Billet");
            checkInBtn.setIcon(UIUtils.createIcon("tickets", Color.WHITE, 14));
            checkInBtn.setIconTextGap(6);
            checkInBtn.setFont(UIUtils.fontSmallBold());
            checkInBtn.setBorder(new EmptyBorder(4, 8, 4, 8));
            checkInBtn.addActionListener(e -> {
                TicketCheckInDialog dlg = new TicketCheckInDialog(this);
                dlg.setVisible(true);
            });
            rightPanel.add(checkInBtn);
        }

        JButton helpBtn = createTopBarAction("Help", "help");
        helpBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "EventManager v1.0\nApplication de gestion d'événements et de billetterie.\n"
                        + "Binôme : Khalil LAKNIFLI & Ibrahim OURHANIM (2026-2027)",
                "Aide", JOptionPane.INFORMATION_MESSAGE));

        JButton notifBtn = createTopBarAction("Notifications", "bell");
        notifBtn.addActionListener(e -> {
            int count = new EventDAO().countEvents();
            JOptionPane.showMessageDialog(this,
                    "Vous avez " + count + " événements enregistrés dans la base de données.",
                    "Notifications", JOptionPane.INFORMATION_MESSAGE);
        });

        JLabel userBadge = UIUtils.createBadge(
                currentUser.getName() + " (" + currentUser.getRole() + ")",
                UIUtils.BG_COLOR, UIUtils.TEXT_DARK
        );

        JButton logoutBtn = UIUtils.createSecondaryButton("Déconnexion");
        logoutBtn.setBorder(new EmptyBorder(4, 8, 4, 8));
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        rightPanel.add(helpBtn);
        rightPanel.add(notifBtn);
        rightPanel.add(userBadge);
        rightPanel.add(logoutBtn);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    private JButton createTopBarAction(String text, String iconName) {
        JButton btn = new JButton(text, UIUtils.createIcon(iconName, UIUtils.TEXT_SECONDARY, 13));
        btn.setFont(UIUtils.fontSmallBold());
        btn.setForeground(UIUtils.TEXT_SECONDARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(175, 0)); // Sidebar compacte
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UIUtils.BORDER_COLOR),
                new EmptyBorder(10, 8, 10, 8)
        ));

        if (currentUser.isAdmin()) {
            addNavItem(sidebar, "Dashboard", "dashboard");
            addNavItem(sidebar, "Events", "events");
            addNavItem(sidebar, "Calendar", "calendar");
            addNavItem(sidebar, "Tickets", "tickets");
            addNavItem(sidebar, "Reservations", "reservations");
            addNavItem(sidebar, "Clients", "clients");
            addNavItem(sidebar, "Salles", "salles");
            addNavItem(sidebar, "Catégories", "categories");
            addNavItem(sidebar, "Reports", "reports");
            sidebar.add(Box.createVerticalGlue());
            addNavItem(sidebar, "Settings", "settings");
        } else {
            addNavItem(sidebar, "Events", "events");
            addNavItem(sidebar, "Calendar", "calendar");
            addNavItem(sidebar, "Reservations", "reservations");
            sidebar.add(Box.createVerticalGlue());
            addNavItem(sidebar, "Settings", "settings");
        }

        return sidebar;
    }

    private void addNavItem(JPanel sidebar, String name, String iconName) {
        JButton btn = new JButton(name, UIUtils.createIcon(iconName, UIUtils.TEXT_SECONDARY, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(8);
        btn.setFont(UIUtils.fontBodyBold());
        btn.setForeground(UIUtils.TEXT_SECONDARY);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.setPreferredSize(new Dimension(155, 32));
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("iconName", iconName);

        btn.addActionListener(e -> showPage(name));
        navButtons.put(name, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(2));
    }

    private void initPanels() {
        eventsPanel = new EventsPanel(currentUser, this);
        calendarPanel = new CalendarPanel(currentUser);
        reservationsPanel = new ReservationsPanel(currentUser);
        settingsPanel = new SettingsPanel(currentUser);

        contentPanel.add(eventsPanel, "Events");
        contentPanel.add(calendarPanel, "Calendar");
        contentPanel.add(reservationsPanel, "Reservations");
        contentPanel.add(settingsPanel, "Settings");

        if (currentUser.isAdmin()) {
            dashboardPanel = new DashboardPanel(currentUser, this);
            ticketsPanel = new TicketsPanel();
            clientsPanel = new ClientsPanel();
            sallesPanel = new SallesPanel();
            categoriesPanel = new CategoriesPanel();
            reportsPanel = new ReportsPanel();

            contentPanel.add(dashboardPanel, "Dashboard");
            contentPanel.add(ticketsPanel, "Tickets");
            contentPanel.add(clientsPanel, "Clients");
            contentPanel.add(sallesPanel, "Salles");
            contentPanel.add(categoriesPanel, "Catégories");
            contentPanel.add(reportsPanel, "Reports");
        }
    }

    public void showPage(String pageName) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            String iconName = (String) btn.getClientProperty("iconName");
            boolean active = entry.getKey().equals(pageName);
            btn.setBackground(active ? UIUtils.BG_COLOR : Color.WHITE);
            btn.setForeground(active ? UIUtils.TEXT_DARK : UIUtils.TEXT_SECONDARY);
            btn.setIcon(UIUtils.createIcon(iconName, active ? UIUtils.TEXT_DARK : UIUtils.TEXT_SECONDARY, 14));
        }

        switch (pageName) {
            case "Dashboard":
                if (dashboardPanel != null) dashboardPanel.refreshData();
                break;
            case "Events":
                eventsPanel.refreshData();
                break;
            case "Calendar":
                calendarPanel.refreshData();
                break;
            case "Reservations":
                reservationsPanel.refreshData();
                break;
            case "Tickets":
                if (ticketsPanel != null) ticketsPanel.refreshData();
                break;
            case "Clients":
                if (clientsPanel != null) clientsPanel.refreshData();
                break;
            case "Salles":
                if (sallesPanel != null) sallesPanel.refreshData();
                break;
            case "Catégories":
                if (categoriesPanel != null) categoriesPanel.refreshData();
                break;
            case "Reports":
                if (reportsPanel != null) reportsPanel.refreshData();
                break;
            case "Settings":
                settingsPanel.refreshData();
                break;
        }
        cardLayout.show(contentPanel, pageName);
    }
}
