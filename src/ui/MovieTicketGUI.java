package ui;

import exceptions.InvalidInputException;
import exceptions.SeatAlreadyBookedException;
import models.Movie;
import models.Ticket;
import services.BookingService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class MovieTicketGUI extends JFrame {
    // Modern Bright Light Palette
    private static final Color BG_LIGHT = new Color(244, 247, 251);      // #F4F7FB
    private static final Color CARD_BG = Color.WHITE;                    // #FFFFFF
    private static final Color SURFACE_SOFT = new Color(248, 250, 252);  // #F8FAFC
    private static final Color PRICE_BG = new Color(238, 242, 255);      // #EEF2FF
    private static final Color BORDER_COLOR = new Color(226, 232, 240);  // #E2E8F0
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // #0F172A
    private static final Color TEXT_MUTED = new Color(100, 116, 139);    // #64748B
    private static final Color ACCENT_INDIGO = new Color(79, 70, 229);   // #4F46E5
    private static final Color ACCENT_INDIGO_HOVER = new Color(67, 56, 202);
    private static final Color SEAT_FREE = new Color(16, 185, 129);      // #10B981
    private static final Color SEAT_VIP = new Color(245, 158, 11);       // #F59E0B
    private static final Color SEAT_BOOKED = new Color(244, 63, 94);     // #F43F5E
    private static final Color SEAT_SELECTED = new Color(79, 70, 229);   // #4F46E5
    private static final Color BTN_SECONDARY_BG = new Color(241, 245, 249);
    private static final Color BTN_SECONDARY_HOVER = new Color(226, 232, 240);

    private static final String[] SEAT_CODES = {
            "A1", "A2", "A3", "A4",
            "B1", "B2", "B3", "B4", "B5", "B6",
            "C1", "C2", "C3", "C4", "C5", "C6", "C7", "C8",
            "D1", "D2", "D3", "D4", "D5", "D6", "D7", "D8", "D9", "D10",
            "E1", "E2", "E3", "E4", "E5", "E6", "E7", "E8", "E9", "E10", "E11", "E12"
    };

    private final BookingService service;
    private final List<Ticket> uiBookedTickets = new ArrayList<>();

    private JComboBox<String> movieComboBox;
    private JComboBox<String> ticketTypeComboBox;
    private JTextField nameField;
    private final JButton[] seatButtons = new JButton[40];
    private JTextArea outputArea;
    private JLabel soldBadgeLabel;
    private JLabel selectedSeatLabel;
    private JLabel priceSummaryLabel;
    private int selectedSeat = -1;

    public MovieTicketGUI() {
        service = new BookingService();

        setTitle("Movie Ticket Management System");
        setSize(1160, 790);
        setMinimumSize(new Dimension(1040, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(BG_LIGHT);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        setContentPane(root);

        root.add(createHeaderPanel(), BorderLayout.NORTH);
        root.add(createCenterPanel(), BorderLayout.CENTER);
        root.add(createBottomPanel(), BorderLayout.SOUTH);

        updatePriceSummary();
        refreshSeats();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(CARD_BG);
        header.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel iconBadge = new JLabel("MT", SwingConstants.CENTER);
        iconBadge.setPreferredSize(new Dimension(40, 40));
        iconBadge.setOpaque(true);
        iconBadge.setBackground(ACCENT_INDIGO);
        iconBadge.setForeground(Color.WHITE);
        iconBadge.setFont(new Font("SansSerif", Font.BOLD, 15));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Movie Ticket Management System");
        title.setForeground(TEXT_PRIMARY);
        title.setFont(new Font("SansSerif", Font.BOLD, 19));

        JLabel subtitle = new JLabel("Theater Seat Map — pick a movie, choose your auditorium seat, and book");
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        titleBox.add(title);
        titleBox.add(subtitle);
        left.add(iconBadge);
        left.add(titleBox);

        soldBadgeLabel = new JLabel("Tickets Sold: 0");
        soldBadgeLabel.setOpaque(true);
        soldBadgeLabel.setBackground(PRICE_BG);
        soldBadgeLabel.setForeground(ACCENT_INDIGO);
        soldBadgeLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        soldBadgeLabel.setBorder(new CompoundBorder(
                new LineBorder(new Color(199, 210, 254), 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));

        JPanel badgeWrapper = new JPanel(new GridBagLayout());
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(soldBadgeLabel);

        header.add(left, BorderLayout.WEST);
        header.add(badgeWrapper, BorderLayout.EAST);
        return header;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.40;
        gbc.insets = new Insets(0, 0, 0, 10);
        center.add(createFormCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.60;
        gbc.insets = new Insets(0, 4, 0, 0);
        center.add(createSeatCard(), gbc);

        return center;
    }

    private JPanel createFormCard() {
        JPanel card = createStyledCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel sectionTitle = new JLabel("Booking Details");
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createVerticalStrut(12));

        card.add(createFieldLabel("Customer Name"));
        card.add(Box.createVerticalStrut(5));
        nameField = new JTextField();
        styleTextField(nameField);
        card.add(nameField);
        card.add(Box.createVerticalStrut(12));

        card.add(createFieldLabel("Select Movie"));
        card.add(Box.createVerticalStrut(5));
        String[] movieNames = {
                "1. Dhurandhar 2: The Revenge (03:00 PM)",
                "2. Ramayana: Part 1 (06:30 PM)",
                "3. Drishyam 3: The Conclusion (09:15 PM)"
        };
        movieComboBox = new JComboBox<>(movieNames);
        styleComboBox(movieComboBox);
        movieComboBox.addActionListener(e -> {
            selectedSeat = -1;
            refreshSeats();
        });
        card.add(movieComboBox);
        card.add(Box.createVerticalStrut(12));

        card.add(createFieldLabel("Ticket Type"));
        card.add(Box.createVerticalStrut(5));
        String[] ticketTypes = {
                "Regular (350 BDT)",
                "VIP (800 BDT)"
        };
        ticketTypeComboBox = new JComboBox<>(ticketTypes);
        styleComboBox(ticketTypeComboBox);
        ticketTypeComboBox.addActionListener(e -> {
            selectedSeat = -1;
            updatePriceSummary();
            refreshSeats();
        });
        card.add(ticketTypeComboBox);
        card.add(Box.createVerticalStrut(14));

        JPanel priceBox = new JPanel(new BorderLayout());
        priceBox.setBackground(PRICE_BG);
        priceBox.setBorder(new CompoundBorder(
                new LineBorder(new Color(199, 210, 254), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        priceBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        priceSummaryLabel = new JLabel();
        priceSummaryLabel.setForeground(TEXT_PRIMARY);
        priceSummaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        priceBox.add(priceSummaryLabel, BorderLayout.CENTER);
        card.add(priceBox);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JPanel createSeatCard() {
        JPanel card = createStyledCard();
        card.setLayout(new BorderLayout(0, 12));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel title = new JLabel("Auditorium Seat Map");
        title.setForeground(TEXT_PRIMARY);
        title.setFont(new Font("SansSerif", Font.BOLD, 15));

        selectedSeatLabel = new JLabel("No seat selected");
        selectedSeatLabel.setForeground(ACCENT_INDIGO);
        selectedSeatLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        topRow.add(title, BorderLayout.WEST);
        topRow.add(selectedSeatLabel, BorderLayout.EAST);

        // Curved Theater Screen Bar
        JPanel screenPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                g2.setColor(new Color(99, 102, 241, 45));
                g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(30, 8, w - 60, 26, 15, 150);
                g2.setColor(ACCENT_INDIGO);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(30, 8, w - 60, 26, 15, 150);
                g2.dispose();
            }
        };
        screenPanel.setOpaque(false);
        screenPanel.setPreferredSize(new Dimension(0, 34));
        screenPanel.setLayout(new BorderLayout());
        JLabel screenText = new JLabel("S C R E E N", SwingConstants.CENTER);
        screenText.setForeground(TEXT_MUTED);
        screenText.setFont(new Font("SansSerif", Font.BOLD, 10));
        screenText.setBorder(new EmptyBorder(14, 0, 0, 0));
        screenPanel.add(screenText, BorderLayout.CENTER);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        legend.setOpaque(false);
        legend.add(createLegendItem("Regular", SEAT_FREE));
        legend.add(createLegendItem("VIP (Row C)", SEAT_VIP));
        legend.add(createLegendItem("Selected", SEAT_SELECTED));
        legend.add(createLegendItem("Booked", SEAT_BOOKED));

        JPanel northWrap = new JPanel(new BorderLayout(0, 8));
        northWrap.setOpaque(false);
        northWrap.add(topRow, BorderLayout.NORTH);
        northWrap.add(screenPanel, BorderLayout.CENTER);
        northWrap.add(legend, BorderLayout.SOUTH);
        card.add(northWrap, BorderLayout.NORTH);

        // Create 40 seat buttons
        for (int i = 0; i < 40; i++) {
            final int seatNum = i + 1;
            JButton btn = new JButton(SEAT_CODES[i]);
            btn.setFont(new Font("SansSerif", Font.BOLD, 10));
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setPreferredSize(new Dimension(44, 36));
            btn.setToolTipText("Seat " + seatNum + " (" + SEAT_CODES[i] + ")");
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                selectedSeat = seatNum;
                refreshSeats();
            });
            seatButtons[i] = btn;
        }

        // Real Theater Auditorium Rows (40 seats: 4 -> 6 -> 8 (VIP) -> 10 -> 12 with straight center aisle)
        JPanel auditorium = new JPanel();
        auditorium.setOpaque(false);
        auditorium.setLayout(new BoxLayout(auditorium, BoxLayout.Y_AXIS));
        auditorium.setBorder(new EmptyBorder(6, 4, 6, 4));

        auditorium.add(createTheaterRow("ROW A", new int[]{0, 1}, new int[]{2, 3}));
        auditorium.add(Box.createVerticalStrut(8));
        auditorium.add(createTheaterRow("ROW B", new int[]{4, 5, 6}, new int[]{7, 8, 9}));
        auditorium.add(Box.createVerticalStrut(8));
        auditorium.add(createTheaterRow("VIP · C", new int[]{10, 11, 12, 13}, new int[]{14, 15, 16, 17}));
        auditorium.add(Box.createVerticalStrut(8));
        auditorium.add(createTheaterRow("ROW D", new int[]{18, 19, 20, 21, 22}, new int[]{23, 24, 25, 26, 27}));
        auditorium.add(Box.createVerticalStrut(8));
        auditorium.add(createTheaterRow("ROW E", new int[]{28, 29, 30, 31, 32, 33}, new int[]{34, 35, 36, 37, 38, 39}));

        card.add(auditorium, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);

        JButton bookBtn = createActionButton("Book Ticket", ACCENT_INDIGO, ACCENT_INDIGO_HOVER, Color.WHITE);
        bookBtn.addActionListener(e -> handleBooking());

        JButton viewAllBtn = createActionButton("View All Bookings", BTN_SECONDARY_BG, BTN_SECONDARY_HOVER, TEXT_PRIMARY);
        viewAllBtn.addActionListener(e -> showAllBookings());

        actions.add(bookBtn);
        actions.add(viewAllBtn);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createTheaterRow(String rowName, int[] leftIndices, int[] rightIndices) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        row.setOpaque(false);

        JLabel rowLabel = new JLabel(rowName);
        rowLabel.setForeground(TEXT_MUTED);
        rowLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        rowLabel.setPreferredSize(new Dimension(48, 20));
        row.add(rowLabel);

        for (int idx : leftIndices) {
            row.add(seatButtons[idx]);
        }

        // Center Aisle
        JLabel aisle = new JLabel("AISLE", SwingConstants.CENTER);
        aisle.setForeground(new Color(148, 163, 184));
        aisle.setFont(new Font("SansSerif", Font.PLAIN, 9));
        aisle.setPreferredSize(new Dimension(34, 20));
        row.add(aisle);

        for (int idx : rightIndices) {
            row.add(seatButtons[idx]);
        }

        return row;
    }

    private JPanel createFullTheaterRow(String rowName, int[] indices) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        row.setOpaque(false);

        JLabel rowLabel = new JLabel(rowName);
        rowLabel.setForeground(TEXT_MUTED);
        rowLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        rowLabel.setPreferredSize(new Dimension(48, 20));
        row.add(rowLabel);

        for (int idx : indices) {
            row.add(seatButtons[idx]);
        }

        return row;
    }

    private JPanel createBottomPanel() {
        JPanel card = createStyledCard();
        card.setLayout(new BorderLayout(0, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel logTitle = new JLabel("Ticket Receipt / Booking Log");
        logTitle.setForeground(TEXT_PRIMARY);
        logTitle.setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton clearBtn = new JButton("Clear");
        clearBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        clearBtn.setForeground(TEXT_MUTED);
        clearBtn.setBackground(CARD_BG);
        clearBtn.setBorderPainted(false);
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> outputArea.setText(""));

        top.add(logTitle, BorderLayout.WEST);
        top.add(clearBtn, BorderLayout.EAST);

        outputArea = new JTextArea(8, 50);
        outputArea.setEditable(false);
        outputArea.setBackground(SURFACE_SOFT);
        outputArea.setForeground(TEXT_PRIMARY);
        outputArea.setCaretColor(TEXT_PRIMARY);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        outputArea.setText("Select a movie, choose an auditorium seat (A1-E12), enter customer name, and click \"Book Ticket\".");

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));

        card.add(top, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStyledCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));
        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_MUTED);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(SURFACE_SOFT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setBackground(SURFACE_SOFT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private JPanel createLegendItem(String label, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(11, 11));
        JLabel text = new JLabel(label);
        text.setForeground(TEXT_MUTED);
        text.setFont(new Font("SansSerif", Font.PLAIN, 11));
        item.add(dot);
        item.add(text);
        return item;
    }

    private JButton createActionButton(String text, Color normal, Color hover, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(normal);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(normal);
            }
        });
        return btn;
    }

    private void updatePriceSummary() {
        boolean isVip = ticketTypeComboBox.getSelectedIndex() == 1;
        if (!isVip) {
            priceSummaryLabel.setText("<html><b>Regular Ticket</b><br/>Base: 350.00 BDT + 15% VAT = <b><font color='#059669'>402.50 BDT</font></b></html>");
        } else {
            priceSummaryLabel.setText("<html><b>VIP Ticket (Lounge &amp; Popcorn)</b><br/>Base: 600 + 200 Lounge + 15% VAT = <b><font color='#059669'>920.00 BDT</font></b></html>");
        }
    }

    private void refreshSeats() {
        int movieIndex = movieComboBox.getSelectedIndex() + 1;
        boolean vipSelected = ticketTypeComboBox.getSelectedIndex() == 1;
        try {
            Movie movie = service.getMovieByIndex(movieIndex);
            for (int i = 0; i < 40; i++) {
                int seatNum = i + 1;
                String code = SEAT_CODES[i];
                boolean isVipSeat = (i >= 10 && i <= 17);
                boolean allowedByType = (vipSelected == isVipSeat);

                if (movie.isSeatBooked(seatNum)) {
                    seatButtons[i].setBackground(SEAT_BOOKED);
                    seatButtons[i].setForeground(Color.WHITE);
                    seatButtons[i].setEnabled(false);
                    seatButtons[i].setText(code + " (X)");
                    if (selectedSeat == seatNum) selectedSeat = -1;
                } else if (!allowedByType) {
                    seatButtons[i].setBackground(new Color(226, 232, 240));
                    seatButtons[i].setForeground(TEXT_MUTED);
                    seatButtons[i].setEnabled(false);
                    seatButtons[i].setText(code);
                    if (selectedSeat == seatNum) selectedSeat = -1;
                } else if (seatNum == selectedSeat) {
                    seatButtons[i].setBackground(SEAT_SELECTED);
                    seatButtons[i].setForeground(Color.WHITE);
                    seatButtons[i].setEnabled(true);
                    seatButtons[i].setText(code);
                } else {
                    seatButtons[i].setBackground(isVipSeat ? SEAT_VIP : SEAT_FREE);
                    seatButtons[i].setForeground(Color.WHITE);
                    seatButtons[i].setEnabled(true);
                    seatButtons[i].setText(code);
                }
            }
            selectedSeatLabel.setText(selectedSeat == -1
                    ? "No seat selected"
                    : "Selected: " + SEAT_CODES[selectedSeat - 1] + " (Seat #" + selectedSeat + ")");
        } catch (InvalidInputException e) {
            outputArea.setText("Error: " + e.getMessage());
        }
    }

    private String formatTicket(Ticket ticket) {
        String typeLabel = (ticket.calculatePrice() > 500)
                ? "VIP (Includes Lounge & Popcorn)"
                : "Regular";
        String seatCode = SEAT_CODES[ticket.getSeatNumber() - 1];
        return "========================================\n"
                + "       TICKET BOOKED SUCCESSFULLY       \n"
                + "========================================\n"
                + "Ticket ID    : " + ticket.getTicketId() + "\n"
                + "Customer     : " + ticket.getCustomerName() + "\n"
                + "Movie        : " + ticket.getMovie().getTitle() + "\n"
                + "Show Time    : " + ticket.getMovie().getShowTime() + "\n"
                + "Seat         : " + seatCode + " (Seat #" + ticket.getSeatNumber() + ")\n"
                + "Ticket Type  : " + typeLabel + "\n"
                + String.format("Total Price  : %.2f BDT (incl. 15%% VAT)%n", ticket.calculatePrice())
                + "========================================\n";
    }

    private void handleBooking() {
        String name = nameField.getText().trim();
        int movieIndex = movieComboBox.getSelectedIndex() + 1;
        int ticketType = ticketTypeComboBox.getSelectedIndex() + 1;

        if (selectedSeat == -1) {
            JOptionPane.showMessageDialog(this, "Please select a seat first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Ticket ticket = service.bookTicket(name, movieIndex, selectedSeat, ticketType);
            uiBookedTickets.add(ticket);
            soldBadgeLabel.setText("Tickets Sold: " + Ticket.getTotalTicketsSold());
            outputArea.setText(formatTicket(ticket));

            nameField.setText("");
            selectedSeat = -1;
            refreshSeats();
        } catch (InvalidInputException | SeatAlreadyBookedException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAllBookings() {
        service.showAllBookings();
        if (uiBookedTickets.isEmpty()) {
            outputArea.setText("--- ALL BOOKED TICKETS (Total: 0) ---\nNo tickets booked yet.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("--- ALL BOOKED TICKETS (Total: ").append(Ticket.getTotalTicketsSold()).append(") ---\n\n");
        for (Ticket t : uiBookedTickets) {
            sb.append(formatTicket(t)).append("\n");
        }
        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieTicketGUI().setVisible(true));
    }
}
