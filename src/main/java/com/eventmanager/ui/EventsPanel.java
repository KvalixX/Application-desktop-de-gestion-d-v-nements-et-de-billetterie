package com.eventmanager.ui;

import com.eventmanager.dao.*;
import com.eventmanager.model.*;
import com.eventmanager.model.Event;
import com.eventmanager.utils.UIUtils;
import com.eventmanager.utils.ValidationUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Page de gestion et consultation des événements avec cartes bien proportionnées et compactes.
 */
public class EventsPanel extends JPanel {

    private final User currentUser;
    private final MainFrame mainFrame;
    private final EventDAO eventDAO = new EventDAO();
    private final CategorieDAO categorieDAO = new CategorieDAO();
    private final SalleDAO salleDAO = new SalleDAO();
    private final TicketDAO ticketDAO = new TicketDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    private JTextField searchField;
    private JComboBox<Object> categoryFilter;
    private JComboBox<String> dateFilter;
    private JComboBox<String> priceFilter;

    private JPanel cardsGrid;
    private JPanel recommendationPanel;

    public EventsPanel(User user, MainFrame mainFrame) {
        this.currentUser = user;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(0, 10));
        setBackground(UIUtils.BG_COLOR);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        add(createHeader(), BorderLayout.NORTH);

        JPanel centerContent = new JPanel();
        centerContent.setLayout(new BoxLayout(centerContent, BoxLayout.Y_AXIS));
        centerContent.setOpaque(false);

        // Section recommandation intelligente (Section 4.13)
        recommendationPanel = new JPanel(new BorderLayout(0, 6));
        recommendationPanel.setOpaque(false);
        recommendationPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerContent.add(recommendationPanel);
        centerContent.add(Box.createVerticalStrut(8));

        // Grille de cartes compactes (FlowLayout à gauche pour éviter les étirements démesurés)
        cardsGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 14));
        cardsGrid.setOpaque(false);
        cardsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerContent.add(cardsGrid);

        JScrollPane scroll = new JScrollPane(centerContent);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UIUtils.BG_COLOR);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        JLabel title = new JLabel("Events");
        title.setFont(UIUtils.fontTitle());
        title.setForeground(UIUtils.TEXT_DARK);
        JLabel sub = new JLabel(currentUser.isAdmin()
                ? "Manage your events, prices and available seats"
                : "Découvrez nos événements disponibles et réservez vos billets");
        sub.setFont(UIUtils.fontSubtitle());
        sub.setForeground(UIUtils.TEXT_SECONDARY);
        titles.add(title);
        titles.add(sub);

        titleRow.add(titles, BorderLayout.WEST);

        if (currentUser.isAdmin()) {
            JButton addBtn = UIUtils.createPrimaryButton("+ Add Event");
            addBtn.setFont(UIUtils.fontSmallBold());
            addBtn.addActionListener(e -> openEventFormDialog(null));
            titleRow.add(addBtn, BorderLayout.EAST);
        }

        // Barre de filtres
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);

        searchField = UIUtils.createStyledTextField(16);
        searchField.setToolTipText("Rechercher par titre, lieu...");
        searchField.addActionListener(e -> loadEvents());

        categoryFilter = UIUtils.createStyledComboBox();
        categoryFilter.setPreferredSize(new Dimension(150, 30));
        categoryFilter.addActionListener(e -> loadEvents());

        priceFilter = UIUtils.createStyledComboBox();
        priceFilter.setPreferredSize(new Dimension(140, 30));
        priceFilter.addItem("Tous les prix");
        priceFilter.addItem("Moins de 150 DH");
        priceFilter.addItem("150 DH à 250 DH");
        priceFilter.addItem("Plus de 250 DH");
        priceFilter.addActionListener(e -> loadEvents());

        dateFilter = UIUtils.createStyledComboBox();
        dateFilter.setPreferredSize(new Dimension(140, 30));
        dateFilter.addItem("Toutes les dates");
        dateFilter.addItem("Aujourd'hui (28 Nov)");
        dateFilter.addItem("Cette semaine");
        dateFilter.addItem("En Décembre 2026");
        dateFilter.addActionListener(e -> loadEvents());

        JButton searchBtn = UIUtils.createSecondaryButton("Filtrer");
        searchBtn.setFont(UIUtils.fontSmallBold());
        searchBtn.addActionListener(e -> loadEvents());

        filterRow.add(searchField);
        filterRow.add(categoryFilter);
        filterRow.add(priceFilter);
        filterRow.add(dateFilter);
        filterRow.add(searchBtn);

        header.add(titleRow, BorderLayout.NORTH);
        header.add(filterRow, BorderLayout.SOUTH);
        return header;
    }

    public void searchFromTopBar(String query) {
        if (searchField != null) {
            searchField.setText(query);
        }
        loadEvents();
    }

    public void refreshData() {
        Object selected = categoryFilter.getSelectedItem();
        categoryFilter.removeAllItems();
        categoryFilter.addItem("Toutes les catégories");
        for (Categorie cat : categorieDAO.getAllCategories()) {
            categoryFilter.addItem(cat);
        }
        if (selected instanceof Categorie) {
            for (int i = 0; i < categoryFilter.getItemCount(); i++) {
                if (categoryFilter.getItemAt(i).toString().equals(selected.toString())) {
                    categoryFilter.setSelectedIndex(i);
                    break;
                }
            }
        }
        loadRecommendations();
        loadEvents();
    }

    private void loadRecommendations() {
        recommendationPanel.removeAll();
        if (currentUser.isAdmin()) {
            recommendationPanel.setVisible(false);
            return;
        }

        Client client = clientDAO.getClientByEmail(currentUser.getEmail());
        if (client == null) {
            recommendationPanel.setVisible(false);
            return;
        }

        int favCatId = reservationDAO.getFavoriteCategoryId(client.getId());
        if (favCatId <= 0) {
            recommendationPanel.setVisible(false);
            return;
        }

        List<Event> recEvents = eventDAO.searchEvents("", favCatId);
        if (recEvents.isEmpty()) {
            recommendationPanel.setVisible(false);
            return;
        }

        recommendationPanel.setVisible(true);

        UIUtils.RoundedPanel recCard = new UIUtils.RoundedPanel(10, UIUtils.LIGHT_PURPLE, UIUtils.PURPLE_TEXT);
        recCard.setLayout(new BorderLayout(8, 6));
        recCard.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel title = new JLabel("Recommandé pour vous (selon vos préférences)");
        title.setIcon(UIUtils.createIcon("sparkle", UIUtils.PURPLE_TEXT, 14));
        title.setIconTextGap(6);
        title.setFont(UIUtils.fontSmallBold());
        title.setForeground(UIUtils.PURPLE_TEXT);

        Event topRec = recEvents.get(0);
        JLabel sub = new JLabel(topRec.getTitle() + " — " + topRec.getDate() + " à " + topRec.getTime() + " (" + topRec.getSalleName() + ")");
        sub.setFont(UIUtils.fontSmall());
        sub.setForeground(UIUtils.TEXT_DARK);

        JButton bookNow = UIUtils.createPrimaryButton("Voir & Réserver");
        bookNow.setFont(UIUtils.fontSmallBold());
        bookNow.addActionListener(e -> openBookDialog(topRec));

        recCard.add(title, BorderLayout.NORTH);
        recCard.add(sub, BorderLayout.CENTER);
        recCard.add(bookNow, BorderLayout.EAST);

        recommendationPanel.add(recCard, BorderLayout.CENTER);
        recommendationPanel.revalidate();
        recommendationPanel.repaint();
    }

    private void loadEvents() {
        cardsGrid.removeAll();
        String keyword = searchField.getText().trim();
        int catId = 0;
        Object sel = categoryFilter.getSelectedItem();
        if (sel instanceof Categorie) {
            catId = ((Categorie) sel).getId();
        }

        List<Event> events = eventDAO.searchEvents(keyword, catId);

        String pFilter = (String) priceFilter.getSelectedItem();
        String dFilter = (String) dateFilter.getSelectedItem();

        events = events.stream().filter(ev -> {
            if ("Moins de 150 DH".equals(pFilter) && ev.getPrice() >= 150) return false;
            if ("150 DH à 250 DH".equals(pFilter) && (ev.getPrice() < 150 || ev.getPrice() > 250)) return false;
            if ("Plus de 250 DH".equals(pFilter) && ev.getPrice() <= 250) return false;

            if ("Aujourd'hui (28 Nov)".equals(dFilter) && !"2026-11-28".equals(ev.getDate())) return false;
            if ("Cette semaine".equals(dFilter)) {
                try {
                    LocalDate d = LocalDate.parse(ev.getDate());
                    if (d.isBefore(LocalDate.of(2026, 11, 23)) || d.isAfter(LocalDate.of(2026, 11, 30))) return false;
                } catch (Exception ignored) {}
            }
            if ("En Décembre 2026".equals(dFilter) && !ev.getDate().startsWith("2026-12")) return false;

            return true;
        }).toList();

        if (events.isEmpty()) {
            JLabel empty = new JLabel("Aucun événement ne correspond à vos critères.", SwingConstants.CENTER);
            empty.setFont(UIUtils.fontSubtitle());
            empty.setForeground(UIUtils.TEXT_SECONDARY);
            empty.setBorder(new EmptyBorder(30, 0, 30, 0));
            cardsGrid.add(empty);
        } else {
            for (Event ev : events) {
                cardsGrid.add(createEventCard(ev));
            }
        }
        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    /**
     * Carte d'événement compacte : bannière colorée fine avec badge catégorie + statut,
     * titre + date/salle + prix/places + actions — tout tient dans 220×185px.
     */
    private JPanel createEventCard(Event ev) {
        BufferedImage coverImg = UIUtils.loadEventCoverImage(ev.getImage(), 220, 92);
        boolean hasImage = coverImg != null;

        UIUtils.RoundedPanel card = new UIUtils.RoundedPanel(10, Color.WHITE, UIUtils.BORDER_COLOR);
        card.setLayout(new BorderLayout(0, 0));
        card.setPreferredSize(new Dimension(220, hasImage ? 244 : 180));

        // ── Bannière : image de l'événement si disponible, sinon bannière colorée fine ──
        Color bannerBg = UIUtils.getCategoryBgColor(ev.getCategoryName());
        Color bannerFg = UIUtils.getCategoryTextColor(ev.getCategoryName());
        JPanel banner = new JPanel(new BorderLayout(4, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (coverImg != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight() + 10, 10, 10));
                    g2.drawImage(coverImg, 0, 0, getWidth(), getHeight(), null);
                    GradientPaint shade = new GradientPaint(
                            0, 0, new Color(0, 0, 0, 120),
                            0, 42, new Color(0, 0, 0, 0)
                    );
                    g2.setPaint(shade);
                    g2.fillRect(0, 0, getWidth(), 42);
                    g2.dispose();
                }
            }
        };
        if (hasImage) {
            banner.setOpaque(false);
            banner.setBorder(new EmptyBorder(6, 8, 6, 8));
            banner.setPreferredSize(new Dimension(220, 92));
        } else {
            banner.setBackground(bannerBg);
            banner.setBorder(new EmptyBorder(4, 8, 4, 8));
            banner.setPreferredSize(new Dimension(220, 28));
        }

        JLabel catLbl = new JLabel(ev.getCategoryName() != null ? ev.getCategoryName() : "");
        catLbl.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.BOLD, 10));
        catLbl.setForeground(hasImage ? Color.WHITE : bannerFg);
        catLbl.setVerticalAlignment(SwingConstants.TOP);

        JLabel statusLbl = UIUtils.createStatusBadge(ev.getStatus());

        JPanel topRow = new JPanel(new BorderLayout(4, 0));
        topRow.setOpaque(false);
        topRow.add(catLbl, BorderLayout.WEST);
        topRow.add(statusLbl, BorderLayout.EAST);
        banner.add(topRow, BorderLayout.NORTH);

        // ── Corps central ──
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(7, 9, 4, 9));

        // Titre (tronqué si trop long)
        String titleText = ev.getTitle().length() > 26 ? ev.getTitle().substring(0, 25) + "…" : ev.getTitle();
        JLabel titleLbl = new JLabel(titleText);
        titleLbl.setFont(UIUtils.fontBodyBold());
        titleLbl.setForeground(UIUtils.TEXT_DARK);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Date + heure
        JLabel dateLbl = new JLabel(ev.getDate() + "  " + ev.getTime());
        dateLbl.setIcon(UIUtils.createIcon("calendar", UIUtils.TEXT_SECONDARY, 12));
        dateLbl.setIconTextGap(5);
        dateLbl.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.PLAIN, 10));
        dateLbl.setForeground(UIUtils.TEXT_SECONDARY);
        dateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Lieu
        String salleTxt = ev.getSalleName() != null ? ev.getSalleName() : "";
        JLabel salleLbl = new JLabel(salleTxt);
        salleLbl.setIcon(UIUtils.createIcon("location", UIUtils.TEXT_SECONDARY, 12));
        salleLbl.setIconTextGap(5);
        salleLbl.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.PLAIN, 10));
        salleLbl.setForeground(UIUtils.TEXT_SECONDARY);
        salleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Prix | Places
        JPanel priceRow = new JPanel(new BorderLayout());
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JLabel priceLbl = new JLabel(String.format("%.0f DH", ev.getPrice()));
        priceLbl.setFont(UIUtils.fontSmallBold());
        priceLbl.setForeground(UIUtils.TEXT_DARK);

        JLabel seatsLbl = new JLabel(ev.getAvailableSeats() + " places");
        seatsLbl.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.BOLD, 10));
        seatsLbl.setForeground(ev.getAvailableSeats() > 0 ? UIUtils.GREEN_TEXT : UIUtils.RED_TEXT);

        priceRow.add(priceLbl, BorderLayout.WEST);
        priceRow.add(seatsLbl, BorderLayout.EAST);

        body.add(titleLbl);
        body.add(Box.createVerticalStrut(3));
        body.add(dateLbl);
        body.add(salleLbl);
        body.add(Box.createVerticalStrut(5));
        body.add(priceRow);

        // ── Actions ──
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        actions.setOpaque(false);

        JButton viewBtn = UIUtils.createSecondaryButton("Détails");
        viewBtn.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.BOLD, 10));
        viewBtn.setBorder(new EmptyBorder(3, 7, 3, 7));
        viewBtn.addActionListener(e -> openDetailsDialog(ev));
        actions.add(viewBtn);

        if (currentUser.isAdmin()) {
            JButton editBtn = UIUtils.createSecondaryButton("Modifier");
            editBtn.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.BOLD, 10));
            editBtn.setBorder(new EmptyBorder(3, 6, 3, 6));
            editBtn.addActionListener(e -> openEventFormDialog(ev));

            JButton delBtn = UIUtils.createDangerButton("Supprimer");
            delBtn.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.BOLD, 10));
            delBtn.setBorder(new EmptyBorder(3, 6, 3, 6));
            delBtn.addActionListener(e -> deleteEvent(ev));

            actions.add(editBtn);
            actions.add(delBtn);
        } else {
            JButton bookBtn = UIUtils.createPrimaryButton("Réserver");
            bookBtn.setFont(new Font(UIUtils.fontSmall().getFamily(), Font.BOLD, 10));
            bookBtn.setBorder(new EmptyBorder(3, 10, 3, 10));
            bookBtn.setEnabled(ev.getAvailableSeats() > 0 && "Disponible".equalsIgnoreCase(ev.getStatus()));
            bookBtn.addActionListener(e -> openBookDialog(ev));
            actions.add(bookBtn);
        }

        card.add(banner, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void openDetailsDialog(Event ev) {
        BufferedImage detailImg = UIUtils.loadEventCoverImage(ev.getImage(), 400, 150);
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Détails de l'événement", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(440, detailImg != null ? 530 : 380);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel topBlock = new JPanel();
        topBlock.setLayout(new BoxLayout(topBlock, BoxLayout.Y_AXIS));
        topBlock.setOpaque(false);

        if (detailImg != null) {
            JLabel imgLbl = new JLabel(new ImageIcon(detailImg));
            imgLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            imgLbl.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
            topBlock.add(imgLbl);
            topBlock.add(Box.createVerticalStrut(10));
        }

        JLabel title = new JLabel(ev.getTitle());
        title.setFont(UIUtils.fontSection());
        title.setForeground(UIUtils.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        topBlock.add(title);

        JPanel details = new JPanel(new GridLayout(0, 2, 8, 6));
        details.setOpaque(false);
        addDetailRow(details, "Catégorie :", ev.getCategoryName());
        addDetailRow(details, "Salle :", ev.getSalleName());
        addDetailRow(details, "Date :", ev.getDate());
        addDetailRow(details, "Heure :", ev.getTime());
        addDetailRow(details, "Prix de base :", String.format("%.0f DH", ev.getPrice()));
        addDetailRow(details, "Places restantes :", String.valueOf(ev.getAvailableSeats()));
        addDetailRow(details, "Statut :", ev.getStatus());

        JTextArea descArea = new JTextArea(ev.getDescription() != null ? ev.getDescription() : "");
        descArea.setFont(UIUtils.fontBody());
        descArea.setForeground(UIUtils.TEXT_SECONDARY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBorder(new EmptyBorder(6, 0, 6, 0));

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(details, BorderLayout.NORTH);
        center.add(new JScrollPane(descArea), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.setOpaque(false);
        JButton closeBtn = UIUtils.createSecondaryButton("Fermer");
        closeBtn.addActionListener(e -> dialog.dispose());
        bottom.add(closeBtn);

        if (ev.getAvailableSeats() > 0 && "Disponible".equalsIgnoreCase(ev.getStatus())) {
            JButton bookBtn = UIUtils.createPrimaryButton("Réserver des billets");
            bookBtn.addActionListener(e -> {
                dialog.dispose();
                openBookDialog(ev);
            });
            bottom.add(bookBtn);
        }

        panel.add(topBlock, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel grid, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(UIUtils.fontSmallBold());
        l.setForeground(UIUtils.TEXT_SECONDARY);
        JLabel v = new JLabel(value != null ? value : "-");
        v.setFont(UIUtils.fontSmall());
        v.setForeground(UIUtils.TEXT_DARK);
        grid.add(l);
        grid.add(v);
    }

    private void openEventFormDialog(Event existing) {
        boolean isEdit = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                isEdit ? "Modifier l'événement" : "Ajouter un événement",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(480, 560);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel header = new JLabel(isEdit ? "Modifier l'événement" : "Nouvel événement");
        header.setFont(UIUtils.fontSection());
        header.setForeground(UIUtils.TEXT_DARK);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField titleField = UIUtils.createStyledTextField(18);
        JTextArea descField = new JTextArea(2, 18);
        descField.setFont(UIUtils.fontBody());
        descField.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        descField.setLineWrap(true);
        descField.setWrapStyleWord(true);

        JTextField dateField = UIUtils.createStyledTextField(10);
        dateField.setText("2026-12-01");
        JTextField timeField = UIUtils.createStyledTextField(8);
        timeField.setText("18:00");
        JTextField priceField = UIUtils.createStyledTextField(8);
        JTextField seatsField = UIUtils.createStyledTextField(8);

        JComboBox<Categorie> catBox = UIUtils.createStyledComboBox();
        for (Categorie c : categorieDAO.getAllCategories()) catBox.addItem(c);

        JComboBox<Salle> salleBox = UIUtils.createStyledComboBox();
        for (Salle s : salleDAO.getAllSalles()) salleBox.addItem(s);

        JComboBox<String> statusBox = UIUtils.createStyledComboBox();
        for (String st : new String[]{"Disponible", "Complet", "Annulé", "Terminé"}) statusBox.addItem(st);

        final File[] chosenImageFile = {null};
        final String[] currentImagePath = {isEdit && existing.getImage() != null && !existing.getImage().isBlank()
                ? existing.getImage() : "default_event.png"};

        JLabel imagePreview = new JLabel();
        imagePreview.setPreferredSize(new Dimension(72, 48));
        imagePreview.setHorizontalAlignment(SwingConstants.CENTER);
        imagePreview.setBorder(BorderFactory.createLineBorder(UIUtils.BORDER_COLOR));
        imagePreview.setOpaque(true);
        imagePreview.setBackground(UIUtils.BG_COLOR);

        JLabel imageNameLbl = new JLabel();
        imageNameLbl.setFont(UIUtils.fontSmall());
        imageNameLbl.setForeground(UIUtils.TEXT_SECONDARY);

        Runnable refreshPreview = () -> {
            BufferedImage thumb = chosenImageFile[0] != null
                    ? UIUtils.loadEventCoverImage(chosenImageFile[0].getAbsolutePath(), 72, 48)
                    : UIUtils.loadEventCoverImage(currentImagePath[0], 72, 48);
            if (thumb != null) {
                imagePreview.setIcon(new ImageIcon(thumb));
            } else {
                imagePreview.setIcon(UIUtils.createIcon("image", UIUtils.TEXT_SECONDARY, 20));
            }
            if (chosenImageFile[0] != null) {
                imageNameLbl.setText(chosenImageFile[0].getName());
            } else if ("default_event.png".equalsIgnoreCase(currentImagePath[0])) {
                imageNameLbl.setText("Aucune image choisie");
            } else {
                imageNameLbl.setText(new File(currentImagePath[0]).getName());
            }
        };

        JButton chooseImgBtn = UIUtils.createSecondaryButton("Choisir une image...");
        chooseImgBtn.setIcon(UIUtils.createIcon("image", UIUtils.TEXT_DARK, 14));
        chooseImgBtn.setIconTextGap(6);
        chooseImgBtn.setFont(UIUtils.fontSmallBold());
        chooseImgBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Choisir une image pour l'événement");
            chooser.setAcceptAllFileFilterUsed(false);
            chooser.setFileFilter(new FileNameExtensionFilter("Images (PNG, JPG, GIF, BMP, WEBP)", "png", "jpg", "jpeg", "gif", "bmp", "webp"));
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                chosenImageFile[0] = chooser.getSelectedFile();
                refreshPreview.run();
            }
        });

        JButton clearImgBtn = UIUtils.createSecondaryButton("Effacer");
        clearImgBtn.setFont(UIUtils.fontSmall());
        clearImgBtn.addActionListener(e -> {
            chosenImageFile[0] = null;
            currentImagePath[0] = "default_event.png";
            refreshPreview.run();
        });

        JPanel imagePickerPanel = new JPanel(new BorderLayout(8, 4));
        imagePickerPanel.setOpaque(false);
        JPanel imageBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        imageBtns.setOpaque(false);
        imageBtns.add(chooseImgBtn);
        imageBtns.add(clearImgBtn);
        JPanel imageRight = new JPanel(new BorderLayout(0, 4));
        imageRight.setOpaque(false);
        imageRight.add(imageBtns, BorderLayout.NORTH);
        imageRight.add(imageNameLbl, BorderLayout.SOUTH);
        imagePickerPanel.add(imagePreview, BorderLayout.WEST);
        imagePickerPanel.add(imageRight, BorderLayout.CENTER);

        if (isEdit) {
            titleField.setText(existing.getTitle());
            descField.setText(existing.getDescription());
            dateField.setText(existing.getDate());
            timeField.setText(existing.getTime());
            priceField.setText(String.valueOf(existing.getPrice()));
            seatsField.setText(String.valueOf(existing.getAvailableSeats()));
            statusBox.setSelectedItem(existing.getStatus());
            for (int i = 0; i < catBox.getItemCount(); i++) {
                if (catBox.getItemAt(i).getId() == existing.getCategoryId()) {
                    catBox.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < salleBox.getItemCount(); i++) {
                if (salleBox.getItemAt(i).getId() == existing.getSalleId()) {
                    salleBox.setSelectedIndex(i);
                    break;
                }
            }
        }
        refreshPreview.run();

        int row = 0;
        addFormRow(form, gbc, row++, "Titre *", titleField);
        addFormRow(form, gbc, row++, "Description", new JScrollPane(descField));
        addFormRow(form, gbc, row++, "Date (YYYY-MM-DD) *", dateField);
        addFormRow(form, gbc, row++, "Heure (HH:mm) *", timeField);
        addFormRow(form, gbc, row++, "Catégorie *", catBox);
        addFormRow(form, gbc, row++, "Salle *", salleBox);
        addFormRow(form, gbc, row++, "Prix (DH) *", priceField);
        addFormRow(form, gbc, row++, "Places disponibles *", seatsField);
        addFormRow(form, gbc, row++, "Statut", statusBox);
        addFormRow(form, gbc, row++, "Image", imagePickerPanel);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton cancelBtn = UIUtils.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = UIUtils.createPrimaryButton("Save Event");
        saveBtn.addActionListener(e -> {
            if (!ValidationUtils.isNotEmpty(titleField.getText())) {
                JOptionPane.showMessageDialog(dialog, "Le titre est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidDate(dateField.getText())) {
                JOptionPane.showMessageDialog(dialog, "Date invalide (format attendu : YYYY-MM-DD).", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isValidTime(timeField.getText())) {
                JOptionPane.showMessageDialog(dialog, "Heure invalide (format attendu : HH:mm).", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isPositiveDouble(priceField.getText())) {
                JOptionPane.showMessageDialog(dialog, "Le prix doit être supérieur à 0.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!ValidationUtils.isNonNegativeInt(seatsField.getText())) {
                JOptionPane.showMessageDialog(dialog, "Le nombre de places doit être un entier positif ou nul.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Categorie cat = (Categorie) catBox.getSelectedItem();
            Salle salle = (Salle) salleBox.getSelectedItem();
            if (cat == null || salle == null) {
                JOptionPane.showMessageDialog(dialog, "Veuillez sélectionner une catégorie et une salle.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int requestedSeats = Integer.parseInt(seatsField.getText().trim());
            if (requestedSeats > salle.getCapacity()) {
                JOptionPane.showMessageDialog(dialog,
                        "Capacité dépassée !\nLa salle \"" + salle.getName() + "\" a une capacité maximale de "
                                + salle.getCapacity() + " places.\nVous ne pouvez pas allouer " + requestedSeats + " places pour cet événement.",
                        "Erreur de Capacité", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Event ev = isEdit ? existing : new Event();
            ev.setTitle(titleField.getText().trim());
            ev.setDescription(descField.getText().trim());
            ev.setDate(dateField.getText().trim());
            ev.setTime(timeField.getText().trim());
            ev.setPrice(Double.parseDouble(priceField.getText().trim()));
            ev.setAvailableSeats(requestedSeats);
            ev.setCategoryId(cat.getId());
            ev.setSalleId(salle.getId());
            ev.setStatus((String) statusBox.getSelectedItem());
            if (chosenImageFile[0] != null) {
                try {
                    ev.setImage(UIUtils.saveEventImage(chosenImageFile[0]));
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(dialog, "Impossible de copier l'image : " + ex.getMessage(),
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                ev.setImage(currentImagePath[0]);
            }

            try {
                if (isEdit) {
                    eventDAO.updateEvent(ev);
                } else {
                    int newId = eventDAO.addEvent(ev);
                    if (newId > 0) {
                        ticketDAO.addTicket(new Ticket(0, newId, "Standard", ev.getPrice(), ev.getAvailableSeats()));
                    }
                }
                dialog.dispose();
                loadEvents();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Impossible d'enregistrer l'événement : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        panel.add(header, BorderLayout.NORTH);
        panel.add(new JScrollPane(form), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIUtils.fontSmallBold());
        lbl.setForeground(UIUtils.TEXT_DARK);
        form.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        form.add(comp, gbc);
    }

    private void deleteEvent(Event ev) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer l'événement \"" + ev.getTitle() + "\" ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                eventDAO.deleteEvent(ev.getId());
                loadEvents();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openBookDialog(Event ev) {
        List<Ticket> tickets = ticketDAO.getTicketsByEventId(ev.getId());
        if (tickets.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucun billet configuré pour cet événement.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Réserver des billets", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Réserver : " + ev.getTitle());
        title.setFont(UIUtils.fontSection());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setOpaque(false);

        JComboBox<Ticket> ticketBox = UIUtils.createStyledComboBox();
        for (Ticket t : tickets) ticketBox.addItem(t);

        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, ev.getAvailableSeats()), 1));
        JLabel totalLbl = new JLabel();
        totalLbl.setFont(UIUtils.fontBodyBold());

        Runnable updateTotal = () -> {
            Ticket sel = (Ticket) ticketBox.getSelectedItem();
            int qty = (Integer) qtySpinner.getValue();
            if (sel != null) {
                totalLbl.setText(String.format("%.0f DH", sel.getPrice() * qty));
            }
        };
        ticketBox.addActionListener(e -> updateTotal.run());
        qtySpinner.addChangeListener(e -> updateTotal.run());
        updateTotal.run();

        JComboBox<Client> clientBox = UIUtils.createStyledComboBox();
        if (currentUser.isAdmin()) {
            for (Client c : clientDAO.getAllClients()) clientBox.addItem(c);
            form.add(new JLabel("Client :"));
            form.add(clientBox);
        }

        form.add(new JLabel("Type de billet :"));
        form.add(ticketBox);
        form.add(new JLabel("Quantité :"));
        form.add(qtySpinner);
        form.add(new JLabel("Total à payer :"));
        form.add(totalLbl);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton cancel = UIUtils.createSecondaryButton("Annuler");
        cancel.addActionListener(e -> dialog.dispose());

        JButton confirm = UIUtils.createPrimaryButton("Procéder au Paiement");
        confirm.addActionListener(e -> {
            try {
                Ticket selTicket = (Ticket) ticketBox.getSelectedItem();
                int qty = (Integer) qtySpinner.getValue();
                if (selTicket == null || qty > selTicket.getQuantity()) {
                    JOptionPane.showMessageDialog(dialog, "Quantité demandée indisponible pour ce type de billet.",
                            "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Client targetClient;
                if (currentUser.isAdmin()) {
                    targetClient = (Client) clientBox.getSelectedItem();
                } else {
                    targetClient = clientDAO.getClientByEmail(currentUser.getEmail());
                    if (targetClient == null) {
                        clientDAO.addClient(new Client(0, currentUser.getName(), currentUser.getEmail(), "0600-000000"));
                        targetClient = clientDAO.getClientByEmail(currentUser.getEmail());
                    }
                }

                if (targetClient == null) {
                    JOptionPane.showMessageDialog(dialog, "Client introuvable.", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double totalAmount = selTicket.getPrice() * qty;

                PaymentSimulationDialog payDlg = new PaymentSimulationDialog(dialog, ev.getTitle(), selTicket.getTicketType(), qty, totalAmount);
                payDlg.setVisible(true);

                if (payDlg.isPaymentSuccessful()) {
                    Reservation res = new Reservation(
                            0, targetClient.getId(), ev.getId(), selTicket.getId(),
                            qty, totalAmount, null, "Confirmée"
                    );
                    int resId = reservationDAO.createReservationWithPayment(res, payDlg.getSelectedMethod(), targetClient.getName());
                    dialog.dispose();
                    loadEvents();

                    if (resId > 0) {
                        TicketViewerDialog viewer = new TicketViewerDialog(SwingUtilities.getWindowAncestor(this), resId, ev.getTitle());
                        viewer.setVisible(true);
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur lors de la réservation : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        btns.add(cancel);
        btns.add(confirm);

        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(btns, BorderLayout.SOUTH);
        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }
}
