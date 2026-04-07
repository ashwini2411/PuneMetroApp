import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class PuneMetroApp extends JFrame {
    private static final String[] STATIONS = {
            "Vanaz", "Anand Nagar", "Nal Stop", "Garware College",
            "Deccan Gymkhana", "PMC", "Mangalwar Peth",
            "Pune Station", "Ruby Hall Clinic", "Bund Garden",
            "Yerwada", "Kalyani Nagar", "Ramwadi"
    };
    // Brand colours
    private static final Color C_NAVY = new Color(26, 35, 126);
    private static final Color C_INDIGO = new Color(57, 73, 171);
    private static final Color C_RED = new Color(229, 57, 53);
    private static final Color C_WHITE = Color.WHITE;
    private static final Color C_BG = new Color(245, 246, 250);
    private static final Color C_TILE_BG = Color.WHITE;
    private static final Color C_BORDER = new Color(232, 234, 246);
    private static final Color C_TEXT_DK = new Color(38, 50, 56);
    private static final Color C_TEXT_MID = new Color(84, 110, 122);
    private static final Color C_TEXT_HNT = new Color(144, 164, 174);
    private static final Color C_FARE_BG = new Color(232, 234, 246);

    // Fonts
    private static final Font F_SECTION = new Font("SansSerif", Font.BOLD, 10);
    private static final Font F_TILE = new Font("SansSerif", Font.BOLD, 11);
    private static final Font F_BODY = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font F_FARE = new Font("SansSerif", Font.BOLD, 24);
    private static final Font F_BTN = new Font("SansSerif", Font.BOLD, 14);
    private static final Font F_SMALL = new Font("SansSerif", Font.PLAIN, 10);

    // Database Credentials
    private static final String DB_URL = "jdbc:mysql://mysql-31c27c69-sonmaliashwini24-d0ce.a.aivencloud.com:14091/defaultdb?sslMode=REQUIRED";
    private static final String DB_USER = "avnadmin";
    private static final String DB_PASS = "AVNS_TDCuRqerKQmBGaXgbQq";

    private static final String CLAIMS_FILE = "medical_claims.txt";

    private final Map<String, Integer> prices = new HashMap<>();
    private String bookedSource, bookedDestination;
    private int bookedPrice;
    private String bookedTicketId;
    private JComboBox<String> sourceComboBox, destinationComboBox;
    private JLabel fareAmountLabel;
    private boolean loggedIn = false;
    private boolean isAdmin = false;

    public PuneMetroApp() {
        setTitle("Pune Metro App");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initializePrices();
        showLoginDialog();
        if (loggedIn) {
            if (isAdmin) {
                createAdminUI();
            } else {
                createUI();
            }
        }
        setVisible(true);
    }

    private void createUI() {
        getContentPane().setBackground(C_BG);
        add(buildHeader(), BorderLayout.NORTH);

        JPanel centre = new JPanel();
        centre.setLayout(new BoxLayout(centre, BoxLayout.Y_AXIS));
        centre.setBackground(C_BG);
        centre.setBorder(new EmptyBorder(16, 24, 16, 24));

        centre.add(sectionLabel("Ticketing"));
        centre.add(Box.createVerticalStrut(8));
        centre.add(buildTileRow(new String[][] {
                { "Book Ticket", "🎫", "#FFEBEE" },
                { "View Ticket", "🗂", "#E3F2FD" },
                { "Fare Enquiry", "💰", "#E8F5E9" }
        }));

        centre.add(Box.createVerticalStrut(16));
        centre.add(sectionLabel("Services"));
        centre.add(Box.createVerticalStrut(8));
        centre.add(buildTileRow(new String[][] {
                { "Feeder Services", "🚌", "#FFF3E0" },
                { "One-Pune Card", "💳", "#E8EAF6" },
                { "Explore Pune", "🏛", "#E0F2F1" }
        }));

        centre.add(Box.createVerticalStrut(16));
        centre.add(sectionLabel("Info"));
        centre.add(Box.createVerticalStrut(8));
        centre.add(buildTileRow(new String[][] {
                { "Metro Map", "🗺", "#F3E5F5" },
                { "Time Table", "🕐", "#FFF8E1" },
                { "Help", "❓", "#E0F7FA" },
                { "Customer Care", "📞", "#FCE4EC" }
        }));

        centre.add(Box.createVerticalStrut(16));
        centre.add(sectionLabel("Medical"));
        centre.add(Box.createVerticalStrut(8));
        centre.add(buildTileRow(new String[][] {
                { "Medical Claim", "🏥", "#E8F5E9" },
                { "Check Claim Status", "📋", "#FFF3E0" }
        }));

        JScrollPane scroll = new JScrollPane(centre);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBackground(C_BG);
        add(scroll, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private void createAdminUI() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(C_RED);
        JLabel titleLabel = new JLabel("Insurance Admin Dashboard - Pune Metro", JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(C_WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JPanel gridPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 50));

        JButton reviewButton = new JButton("Review Pending Medical Claims");
        reviewButton.setPreferredSize(new Dimension(250, 80));
        reviewButton.addActionListener(e -> showAdminClaimsReview());

        JButton logoutButton = new JButton("Logout");
        logoutButton.setPreferredSize(new Dimension(150, 80));
        logoutButton.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(PuneMetroApp::new);
        });

        gridPanel.add(reviewButton);
        gridPanel.add(logoutButton);

        add(headerPanel, BorderLayout.NORTH);
        add(gridPanel, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, C_NAVY, getWidth(), 0, C_INDIGO);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillOval(getWidth() - 120, -40, 160, 160);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 80));
        header.setBorder(new EmptyBorder(0, 24, 0, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(18, 0, 0, 0));

        JPanel logoBox = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_RED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(C_WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                String t = "PM";
                g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        logoBox.setOpaque(false);
        logoBox.setPreferredSize(new Dimension(34, 34));

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        JLabel t1 = new JLabel("Pune Metro");
        t1.setFont(new Font("SansSerif", Font.BOLD, 18));
        t1.setForeground(C_WHITE);
        JLabel t2 = new JLabel("Aqua Line · Purple Line");
        t2.setFont(F_SMALL);
        t2.setForeground(new Color(197, 202, 233));
        titleStack.add(t1);
        titleStack.add(t2);

        left.add(logoBox);
        left.add(titleStack);

        JLabel badge = new JLabel("  ● Live  ");
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(C_WHITE);
        badge.setOpaque(true);
        badge.setBackground(new Color(229, 57, 53, 200));
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(22, 0, 0, 0));
        right.add(badge);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text.toUpperCase());
        lbl.setFont(F_SECTION);
        lbl.setForeground(C_TEXT_HNT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JPanel buildTileRow(String[][] tiles) {
        JPanel row = new JPanel(new GridLayout(1, tiles.length, 12, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        for (String[] t : tiles) {
            row.add(buildTile(t[0], t[1], Color.decode(t[2])));
        }
        return row;
    }

    private JPanel buildTile(String label, String emoji, Color iconBg) {
        JPanel tile = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_TILE_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setOpaque(false);
        tile.setBorder(new CompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(14, 10, 12, 10)));
        tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel iconWrap = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        iconWrap.setOpaque(false);
        iconWrap.setPreferredSize(new Dimension(46, 46));
        iconWrap.setMaximumSize(new Dimension(46, 46));
        iconWrap.setAlignmentX(CENTER_ALIGNMENT);
        JLabel emojiLbl = new JLabel(emoji);
        emojiLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        iconWrap.add(emojiLbl);

        JLabel nameLbl = new JLabel(label, SwingConstants.CENTER);
        nameLbl.setFont(F_TILE);
        nameLbl.setForeground(C_TEXT_DK);
        nameLbl.setAlignmentX(CENTER_ALIGNMENT);

        tile.add(iconWrap);
        tile.add(Box.createVerticalStrut(8));
        tile.add(nameLbl);

        tile.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tile.setBorder(new CompoundBorder(
                        new LineBorder(C_INDIGO, 1, true),
                        new EmptyBorder(14, 10, 12, 10)));
                tile.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tile.setBorder(new CompoundBorder(
                        new LineBorder(C_BORDER, 1, true),
                        new EmptyBorder(14, 10, 12, 10)));
                tile.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                handleTileClick(label);
            }
        });
        return tile;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_NAVY);
        bar.setBorder(new EmptyBorder(6, 20, 6, 20));
        bar.setPreferredSize(new Dimension(0, 30));
        JLabel left = new JLabel("  ●  All systems operational");
        left.setFont(F_SMALL);
        left.setForeground(new Color(144, 202, 249));
        JLabel right = new JLabel("v2.0");
        right.setFont(F_SMALL);
        right.setForeground(new Color(144, 202, 249));
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ══════════════════════════════════════════════════════════════
    // TILE CLICK ROUTER
    // ══════════════════════════════════════════════════════════════
    private void handleTileClick(String label) {
        switch (label) {
            case "Book Ticket":
                showBookingDialog();
                break;
            case "View Ticket":
                showTicketDetails();
                break;
            case "Fare Enquiry":
                showFareEnquiryDialog();
                break;
            case "Feeder Services":
                showFeederServices();
                break;
            case "One-Pune Card":
                showOnePuneCardInfo();
                break;
            case "Explore Pune":
                showExplorePune();
                break;
            case "Metro Map":
                showMetroMap();
                break;
            case "Help":
                showHelp();
                break;
            case "Customer Care":
                showCustomerCare();
                break;
            case "Time Table":
                showTimeTable();
                break;
            case "Medical Claim":
                showMedicalClaimDialog();
                break;
            case "Check Claim Status":
                showCheckClaimDialog();
                break;
        }
    }

    // ══════════════════════════════════════════════════════════════
    // BOOK TICKET DIALOG
    // ══════════════════════════════════════════════════════════════
    private void showBookingDialog() {
        JDialog dialog = new JDialog(this, "Book Ticket", true);
        dialog.setSize(400, 420);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(C_WHITE);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JPanel dHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        dHeader.setOpaque(false);
        JPanel dIcon = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(232, 234, 246));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        dIcon.setOpaque(false);
        dIcon.setPreferredSize(new Dimension(42, 42));
        JLabel dEmoji = new JLabel("🎫");
        dEmoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        dIcon.add(dEmoji);

        JPanel dTitles = new JPanel();
        dTitles.setOpaque(false);
        dTitles.setLayout(new BoxLayout(dTitles, BoxLayout.Y_AXIS));
        JLabel dTitle = new JLabel("Book Your Ticket");
        dTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        dTitle.setForeground(C_NAVY);
        JLabel dSub = new JLabel("Select source & destination station");
        dSub.setFont(F_SMALL);
        dSub.setForeground(new Color(121, 134, 203));
        dTitles.add(dTitle);
        dTitles.add(dSub);
        dHeader.add(dIcon);
        dHeader.add(dTitles);

        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        // Route preview
        JPanel routeBar = new JPanel(new BorderLayout(8, 0));
        routeBar.setBackground(new Color(248, 249, 255));
        routeBar.setBorder(new CompoundBorder(
                new LineBorder(C_BORDER, 1, true), new EmptyBorder(10, 16, 10, 16)));
        routeBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JPanel srcPanel = new JPanel();
        srcPanel.setOpaque(false);
        srcPanel.setLayout(new BoxLayout(srcPanel, BoxLayout.Y_AXIS));
        JLabel srcLbl = new JLabel("Vanaz");
        srcLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        srcLbl.setForeground(C_NAVY);
        srcLbl.setAlignmentX(CENTER_ALIGNMENT);
        JLabel srcLine = new JLabel("Aqua Line");
        srcLine.setFont(F_SMALL);
        srcLine.setForeground(C_TEXT_HNT);
        srcLine.setAlignmentX(CENTER_ALIGNMENT);
        srcPanel.add(srcLbl);
        srcPanel.add(srcLine);

        JPanel dstPanel = new JPanel();
        dstPanel.setOpaque(false);
        dstPanel.setLayout(new BoxLayout(dstPanel, BoxLayout.Y_AXIS));
        JLabel dstLbl = new JLabel("Vanaz");
        dstLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        dstLbl.setForeground(C_NAVY);
        dstLbl.setAlignmentX(CENTER_ALIGNMENT);
        JLabel dstLine = new JLabel("Aqua Line");
        dstLine.setFont(F_SMALL);
        dstLine.setForeground(C_TEXT_HNT);
        dstLine.setAlignmentX(CENTER_ALIGNMENT);
        dstPanel.add(dstLbl);
        dstPanel.add(dstLine);

        JLabel arrow = new JLabel("→", SwingConstants.CENTER);
        arrow.setFont(new Font("SansSerif", Font.BOLD, 16));
        arrow.setForeground(C_RED);
        routeBar.add(srcPanel, BorderLayout.WEST);
        routeBar.add(arrow, BorderLayout.CENTER);
        routeBar.add(dstPanel, BorderLayout.EAST);

        // Combos
        sourceComboBox = styledCombo();
        destinationComboBox = styledCombo();
        ActionListener updateListener = e -> {
            String src = (String) sourceComboBox.getSelectedItem();
            String dst = (String) destinationComboBox.getSelectedItem();
            srcLbl.setText(src != null ? src : "");
            dstLbl.setText(dst != null ? dst : "");
            updateFare();
        };
        sourceComboBox.addActionListener(updateListener);
        destinationComboBox.addActionListener(updateListener);

        // Fare box
        JPanel fareBox = new JPanel(new BorderLayout());
        fareBox.setBackground(C_FARE_BG);
        fareBox.setBorder(new CompoundBorder(
                new LineBorder(C_BORDER, 1, true), new EmptyBorder(12, 16, 12, 16)));
        fareBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        JPanel fareLeft = new JPanel();
        fareLeft.setOpaque(false);
        fareLeft.setLayout(new BoxLayout(fareLeft, BoxLayout.Y_AXIS));
        JLabel fareLbl = new JLabel("TOTAL FARE");
        fareLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        fareLbl.setForeground(new Color(92, 107, 192));
        JLabel fareNote = new JLabel("1 passenger · Token");
        fareNote.setFont(F_SMALL);
        fareNote.setForeground(C_TEXT_HNT);
        fareLeft.add(fareLbl);
        fareLeft.add(fareNote);
        fareAmountLabel = new JLabel("₹ 0");
        fareAmountLabel.setFont(F_FARE);
        fareAmountLabel.setForeground(C_NAVY);
        fareBox.add(fareLeft, BorderLayout.WEST);
        fareBox.add(fareAmountLabel, BorderLayout.EAST);

        // Pay button
        JButton payBtn = new JButton("💳   Proceed to Pay") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, C_RED, getWidth(), 0, new Color(239, 83, 80));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(C_WHITE);
                g2.setFont(F_BTN);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        payBtn.setContentAreaFilled(false);
        payBtn.setBorderPainted(false);
        payBtn.setFocusPainted(false);
        payBtn.setFont(F_BTN);
        payBtn.setForeground(C_WHITE);
        payBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        payBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        payBtn.addActionListener(e -> {
            String src = (String) sourceComboBox.getSelectedItem();
            String dst = (String) destinationComboBox.getSelectedItem();
            if (src != null && src.equals(dst)) {
                showStyledMessage(dialog, "⚠ Same Station",
                        "Source and destination cannot be the same.", "warning");
                return;
            }
            int fare = parseFare(fareAmountLabel.getText());
            if (fare <= 0) {
                showStyledMessage(dialog, "⚠ Fare Unavailable",
                        "Fare not available for selected route.", "warning");
                return;
            }
            // Show UPI QR Payment dialog
            try {
                String upiString = "upi://pay?pa=punemetro@upi&pn=PuneMetro&am=" + fare;
                String urlString = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data="
                        + java.net.URLEncoder.encode(upiString, "UTF-8");
                java.net.URL qrUrl = java.net.URI.create(urlString).toURL();
                java.awt.Image image = javax.imageio.ImageIO.read(qrUrl);
                ImageIcon qrIcon = new ImageIcon(image);

                JDialog paymentDialog = new JDialog(dialog, "Scan to Pay", true);
                paymentDialog.setLayout(new BorderLayout(10, 10));
                paymentDialog.setSize(300, 360);

                JLabel instructionLabel = new JLabel("Scan QR below to pay ₹" + fare, SwingConstants.CENTER);
                instructionLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
                paymentDialog.add(instructionLabel, BorderLayout.NORTH);

                JLabel qrLabel = new JLabel(qrIcon);
                qrLabel.setHorizontalAlignment(SwingConstants.CENTER);
                paymentDialog.add(qrLabel, BorderLayout.CENTER);

                JButton confirmBtn = new JButton("Confirm Payment (Simulate)");
                confirmBtn.setFont(F_BTN);
                confirmBtn.setBackground(new Color(76, 175, 80));
                confirmBtn.setForeground(Color.WHITE);
                confirmBtn.setFocusPainted(false);
                confirmBtn.addActionListener(e2 -> {
                    paymentDialog.dispose();
                    bookedSource = src;
                    bookedDestination = dst;
                    bookedPrice = fare;
                    bookedTicketId = "TKT-" + (int) (10000 + Math.random() * 90000);
                    showStyledMessage(dialog, "✅ Booking Confirmed",
                            "Payment Successful!\nTicket ID: " + bookedTicketId +
                                    "\n" + src + " → " + dst +
                                    "\nFare: ₹" + fare,
                            "success");
                    dialog.dispose();
                });
                paymentDialog.add(confirmBtn, BorderLayout.SOUTH);
                paymentDialog.setLocationRelativeTo(dialog);
                paymentDialog.setVisible(true);
            } catch (Exception ex) {
                // Fallback: book without QR if network unavailable
                bookedSource = src;
                bookedDestination = dst;
                bookedPrice = fare;
                bookedTicketId = "TKT-" + (int) (10000 + Math.random() * 90000);
                showStyledMessage(dialog, "✅ Booking Confirmed",
                        "Ticket ID: " + bookedTicketId + "\n" + src + " → " + dst +
                                "\nFare: ₹" + fare + "\n(QR unavailable - no internet)",
                        "success");
                dialog.dispose();
            }
        });

        root.add(dHeader);
        root.add(Box.createVerticalStrut(14));
        root.add(sep);
        root.add(Box.createVerticalStrut(12));
        root.add(routeBar);
        root.add(Box.createVerticalStrut(14));
        root.add(formRow("Source Station", sourceComboBox));
        root.add(Box.createVerticalStrut(10));
        root.add(formRow("Destination Station", destinationComboBox));
        root.add(Box.createVerticalStrut(14));
        root.add(fareBox);
        root.add(Box.createVerticalStrut(14));
        root.add(payBtn);

        dialog.setContentPane(root);
        updateFare();
        dialog.setVisible(true);
    }

    private JPanel formRow(String labelText, JComponent field) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(labelText.toUpperCase());
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(C_TEXT_MID);
        lbl.setBorder(new EmptyBorder(0, 0, 4, 0));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.add(lbl);
        row.add(field);
        return row;
    }

    private JComboBox<String> styledCombo() {
        JComboBox<String> cb = new JComboBox<>(STATIONS);
        cb.setFont(F_BODY);
        cb.setBackground(new Color(250, 250, 252));
        cb.setBorder(new CompoundBorder(
                new LineBorder(new Color(224, 224, 224), 1, true),
                new EmptyBorder(0, 8, 0, 8)));
        return cb;
    }

    private void updateFare() {
        if (sourceComboBox == null || destinationComboBox == null)
            return;
        String key = sourceComboBox.getSelectedItem() + "-" + destinationComboBox.getSelectedItem();
        Integer price = prices.get(key);
        fareAmountLabel.setText("₹ " + (price == null ? 0 : price));
    }

    private int parseFare(String text) {
        try {
            return Integer.parseInt(text.replace("₹ ", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ══════════════════════════════════════════════════════════════
    // LOGIN DIALOG — original design, unchanged
    // ══════════════════════════════════════════════════════════════
    private void showLoginDialog() {
        JDialog loginDialog = new JDialog(this, "Login", true);
        loginDialog.setSize(380, 330);
        loginDialog.setLayout(new GridBagLayout());
        loginDialog.getContentPane().setBackground(new Color(240, 255, 255));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 12, 10, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font titleFont = new Font("Times New Roman", Font.BOLD, 19);
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font btnFont = new Font("Times New Roman", Font.BOLD, 18);

        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/images/logo.png"));
        Image logoImg = logoIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(logoImg));
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titleLabel = new JLabel("Pune Metro Login", SwingConstants.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(new Color(30, 136, 229));

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(labelFont);
        JTextField userField = new JTextField(15);
        userField.setFont(fieldFont);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(labelFont);
        JPasswordField passField = new JPasswordField(15);
        passField.setFont(fieldFont);

        JButton loginButton = new JButton("Login");
        loginButton.setFont(btnFont);
        loginButton.setBackground(new Color(33, 150, 243));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        JLabel hintLabel = new JLabel("Hint: user/pass  |  admin/admin123", SwingConstants.CENTER);
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setForeground(Color.GRAY);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        loginDialog.add(logoLabel, gbc);

        gbc.gridy = 1;
        loginDialog.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        loginDialog.add(userLabel, gbc);
        gbc.gridx = 1;
        loginDialog.add(userField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        loginDialog.add(passLabel, gbc);
        gbc.gridx = 1;
        loginDialog.add(passField, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        loginDialog.add(loginButton, gbc);

        gbc.gridy = 5;
        loginDialog.add(hintLabel, gbc);

        loginDialog.getRootPane().setDefaultButton(loginButton);

        loginButton.addActionListener(e -> {
            if (authenticate(userField.getText(), new String(passField.getPassword()))) {
                loggedIn = true;
                loginDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(loginDialog, "Invalid credentials");
            }
        });

        loginDialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });

        loginDialog.setLocationRelativeTo(this);
        loginDialog.setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════
    // STYLED MESSAGE DIALOG
    // ══════════════════════════════════════════════════════════════
    private void showStyledMessage(Component parent, String title,
            String message, String type) {
        Color bg;
        switch (type) {
            case "success":
                bg = new Color(232, 245, 233);
                break;
            case "warning":
                bg = new Color(255, 243, 224);
                break;
            case "error":
                bg = new Color(255, 235, 238);
                break;
            default:
                bg = new Color(232, 234, 246);
        }
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog msg = (owner instanceof JDialog)
                ? new JDialog((JDialog) owner, title, true)
                : new JDialog((JFrame) owner, title, true);
        msg.setSize(320, 180);
        msg.setResizable(false);
        msg.setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(bg);
        panel.setBorder(new EmptyBorder(20, 24, 16, 24));

        JLabel lbl = new JLabel(
                "<html><center>" + message.replace("\n", "<br>") + "</center></html>",
                SwingConstants.CENTER);
        lbl.setFont(F_BODY);
        lbl.setForeground(C_TEXT_DK);

        JButton ok = new JButton("OK");
        ok.setFont(F_BTN);
        ok.setBackground(C_NAVY);
        ok.setForeground(C_WHITE);
        ok.setFocusPainted(false);
        ok.setBorder(new EmptyBorder(8, 28, 8, 28));
        ok.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ok.addActionListener(e -> msg.dispose());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRow.setOpaque(false);
        btnRow.add(ok);

        panel.add(lbl, BorderLayout.CENTER);
        panel.add(btnRow, BorderLayout.SOUTH);
        msg.setContentPane(panel);
        msg.setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════
    // FEATURE METHODS
    // ══════════════════════════════════════════════════════════════
    private void showTicketDetails() {
        if (bookedSource == null) {
            showStyledMessage(this, "ℹ No Ticket", "No ticket has been booked yet.", "info");
            return;
        }
        String tktId = (bookedTicketId != null) ? bookedTicketId : "N/A";
        String ticketInfo = String.format("ID: %s | %s to %s", tktId, bookedSource, bookedDestination);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(C_WHITE);

        JPanel textPanel = new JPanel(new GridLayout(4, 1, 4, 4));
        textPanel.setOpaque(false);
        textPanel.add(new JLabel("Ticket ID: " + tktId));
        textPanel.add(new JLabel("From: " + bookedSource));
        textPanel.add(new JLabel("To: " + bookedDestination));
        textPanel.add(new JLabel("Fare: ₹ " + bookedPrice));
        panel.add(textPanel, BorderLayout.NORTH);

        try {
            String urlString = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data="
                    + java.net.URLEncoder.encode(ticketInfo, "UTF-8");
            java.net.URL qrUrl = java.net.URI.create(urlString).toURL();
            java.awt.Image image = javax.imageio.ImageIO.read(qrUrl);
            JLabel qrLabel = new JLabel(new ImageIcon(image));
            qrLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(qrLabel, BorderLayout.CENTER);
            panel.add(new JLabel("Scan this QR at the entrance gate", SwingConstants.CENTER), BorderLayout.SOUTH);
        } catch (Exception e) {
            panel.add(new JLabel("(QR Code unavailable - check internet)", SwingConstants.CENTER), BorderLayout.CENTER);
        }

        JOptionPane.showMessageDialog(this, panel, "🎫 Your E-Ticket", JOptionPane.PLAIN_MESSAGE);
    }

    private void showFareEnquiryDialog() {
        showStyledMessage(this, "💰 Fare Enquiry",
                "Use 'Book Ticket' to check fares\nbetween any two stations.", "info");
    }

    private void showFeederServices() {
        showStyledMessage(this, "🚌 Feeder Services",
                "Feeder bus services are available\nnear all major metro stations.", "info");
    }

    private void showOnePuneCardInfo() {
        try {
            File htmlFile = new File("public/onePuneCard.html");
            if (htmlFile.exists()) {
                Desktop.getDesktop().browse(htmlFile.toURI());
            } else {
                showStyledMessage(this, "💳 One-Pune Card",
                        "Page file not found.\nPlease ensure 'public/onePuneCard.html' exists\nand the server is running.",
                        "error");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            showStyledMessage(this, "💳 One-Pune Card",
                    "Could not open the One Pune Card page.\nPlease ensure the server is running.",
                    "error");
        }
    }

    private void showExplorePune() {
        showStyledMessage(this, "🏛 Explore Pune",
                "Discover Pune's heritage, culture\nand attractions via metro!", "info");
    }

    private void showMetroMap() {
        JDialog mapDialog = new JDialog(this, "Pune Metro Map", true);
        mapDialog.setSize(500, 700);
        mapDialog.setLayout(new BorderLayout());
        java.net.URL imgURL = getClass().getClassLoader().getResource("images/map.png");
        if (imgURL == null) {
            showStyledMessage(this, "🗺 Map Not Found",
                    "Map image not found.\nCheck src/images folder.", "warning");
            return;
        }
        JLabel imageLabel = new JLabel(new ImageIcon(imgURL));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        mapDialog.add(new JScrollPane(imageLabel), BorderLayout.CENTER);
        mapDialog.setLocationRelativeTo(this);
        mapDialog.setVisible(true);
    }

    private void showHelp() {
        showStyledMessage(this, "❓ Help",
                "Tap any tile on the home screen\nto access metro services.", "info");
    }

    private void showCustomerCare() {
        showStyledMessage(this, "📞 Customer Care",
                "Helpline: +91-1234567890\nAvailable 6 AM – 10 PM daily.", "info");
    }

    private void showTimeTable() {
        showStyledMessage(this, "🕐 Time Table",
                "Metro operates daily\nfrom 6:00 AM to 10:00 PM.", "info");
    }

    // ══════════════════════════════════════════════════════════════
    // INIT & DATABASE
    // ══════════════════════════════════════════════════════════════
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private boolean authenticate(String u, String p) {
        String query = "SELECT role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, u);
            stmt.setString(2, p);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                isAdmin = "admin".equalsIgnoreCase(role);
                return true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private void initializePrices() {
        // Fare starts at ₹15 for 1 stop and increases by ₹7 per additional stop.
        // Both directions (A→B and B→A) are added for every pair.
        for (int i = 0; i < STATIONS.length; i++) {
            for (int j = i + 1; j < STATIONS.length; j++) {
                int stops = j - i; // number of stops between stations
                int fare = 15 + (stops - 1) * 7; // ₹15 base + ₹7 per extra stop
                String forward = STATIONS[i] + "-" + STATIONS[j];
                String reverse = STATIONS[j] + "-" + STATIONS[i];
                prices.put(forward, fare);
                prices.put(reverse, fare);
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // MEDICAL CLAIM METHODS
    // ══════════════════════════════════════════════════════════════
    private void showMedicalClaimDialog() {
        JDialog claimDialog = new JDialog(this, "Emergency Medical/Insurance Claim", true);
        claimDialog.setSize(500, 520);
        claimDialog.setResizable(false);
        claimDialog.setLocationRelativeTo(this);
        claimDialog.setLayout(new BorderLayout());

        // ── Title bar ───────────────────────────────────────────
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        titlePanel.setBackground(C_NAVY);
        JLabel titleLbl = new JLabel("🏥  Medical Insurance Claim");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        titleLbl.setForeground(C_WHITE);
        titlePanel.add(titleLbl);
        claimDialog.add(titlePanel, BorderLayout.NORTH);

        // ── Form ────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_WHITE);
        form.setBorder(new EmptyBorder(18, 22, 10, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        // Helper to add a label+field row
        java.util.function.BiFunction<String, JComponent, JComponent> addRow = (lbl, comp) -> {
            g.gridx = 0;
            g.weightx = 0.28;
            JLabel l = new JLabel(lbl);
            l.setFont(F_BODY);
            l.setForeground(C_TEXT_MID);
            form.add(l, g);
            g.gridx = 1;
            g.weightx = 0.72;
            form.add(comp, g);
            g.gridy++;
            return comp;
        };

        g.gridy = 0;

        JTextField nameField = new JTextField(20);
        JTextField ticketField = new JTextField(20);
        JTextField dateField = new JTextField(20);
        JTextField hospitalField = new JTextField(20);
        JTextField doctorField = new JTextField(20);
        JTextField amountField = new JTextField(20);
        JTextArea detailsArea = new JTextArea(3, 20);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        JScrollPane detailsScroll = new JScrollPane(detailsArea);

        if (bookedSource != null && bookedDestination != null)
            ticketField.setText(bookedSource + " → " + bookedDestination);

        addRow.apply("Passenger Name *", nameField);
        addRow.apply("Ticket Details", ticketField);
        addRow.apply("Date of Incident *", dateField);
        addRow.apply("Hospital Name *", hospitalField);
        addRow.apply("Doctor Name *", doctorField);
        addRow.apply("Claim Amount (₹) *", amountField);

        // Injury details spans full width
        g.gridx = 0;
        g.weightx = 1.0;
        g.gridwidth = 2;
        JLabel detLbl = new JLabel("Injury / Treatment Details *");
        detLbl.setFont(F_BODY);
        detLbl.setForeground(C_TEXT_MID);
        form.add(detLbl, g);
        g.gridy++;
        form.add(detailsScroll, g);
        g.gridy++;
        g.gridwidth = 1;

        // ── Document upload row ──────────────────────────────────
        g.gridx = 0;
        g.weightx = 0.28;
        JLabel docLbl = new JLabel("Upload Document *");
        docLbl.setFont(F_BODY);
        docLbl.setForeground(C_TEXT_MID);
        form.add(docLbl, g);

        g.gridx = 1;
        g.weightx = 0.72;
        JPanel docRow = new JPanel(new BorderLayout(6, 0));
        docRow.setOpaque(false);
        JLabel docNameLbl = new JLabel("No file chosen");
        docNameLbl.setFont(F_SMALL);
        docNameLbl.setForeground(C_TEXT_HNT);
        JButton browseBtn = new JButton("Browse…");
        browseBtn.setFont(F_SMALL);
        browseBtn.setBackground(C_INDIGO);
        browseBtn.setForeground(C_WHITE);
        browseBtn.setFocusPainted(false);
        final File[] chosenFile = { null };
        browseBtn.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Select Medical Document");
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Documents & Images (PDF, JPG, PNG)", "pdf", "jpg", "jpeg", "png"));
            if (fc.showOpenDialog(claimDialog) == JFileChooser.APPROVE_OPTION) {
                chosenFile[0] = fc.getSelectedFile();
                String name = chosenFile[0].getName();
                docNameLbl.setText(name.length() > 32 ? name.substring(0, 29) + "…" : name);
                docNameLbl.setForeground(new Color(27, 94, 32));
            }
        });
        docRow.add(browseBtn, BorderLayout.WEST);
        docRow.add(docNameLbl, BorderLayout.CENTER);
        form.add(docRow, g);
        g.gridy++;

        // ── Validity hint ────────────────────────────────────────
        g.gridx = 0;
        g.gridwidth = 2;
        g.weightx = 1.0;
        JLabel hint = new JLabel(
                "* All fields required. Claim amount: ₹500 – ₹2,00,000. Accepted docs: PDF, JPG, PNG.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 10));
        hint.setForeground(C_TEXT_HNT);
        form.add(hint, g);

        claimDialog.add(new JScrollPane(form), BorderLayout.CENTER);

        // ── Buttons ──────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btnPanel.setBackground(new Color(245, 246, 250));
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(ev -> claimDialog.dispose());

        JButton submitButton = new JButton("  Submit Claim  ");
        submitButton.setFont(F_BTN);
        submitButton.setBackground(C_NAVY);
        submitButton.setForeground(C_WHITE);
        submitButton.setFocusPainted(false);

        submitButton.addActionListener(ev -> {
            // ── Mandatory field checks ───────────────────────────
            String name = nameField.getText().trim();
            String date = dateField.getText().trim();
            String hospital = hospitalField.getText().trim();
            String doctor = doctorField.getText().trim();
            String amtStr = amountField.getText().trim();
            String details = detailsArea.getText().trim();

            if (name.isEmpty() || date.isEmpty() || hospital.isEmpty()
                    || doctor.isEmpty() || amtStr.isEmpty() || details.isEmpty()) {
                JOptionPane.showMessageDialog(claimDialog,
                        "Please fill in all mandatory fields (marked with *).",
                        "Incomplete Form", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ── Date format check (DD/MM/YYYY) ───────────────────
            if (!date.matches("\\d{2}/\\d{2}/\\d{4}")) {
                JOptionPane.showMessageDialog(claimDialog,
                        "Date of Incident must be in DD/MM/YYYY format.\nExample: 25/03/2025",
                        "Invalid Date", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ── Amount range check ────────────────────────────────
            int amount;
            try {
                amount = Integer.parseInt(amtStr.replaceAll("[^\\d]", ""));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(claimDialog,
                        "Claim amount must be a number (e.g. 5000).",
                        "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (amount < 500 || amount > 200000) {
                JOptionPane.showMessageDialog(claimDialog,
                        "Claim amount must be between ₹500 and ₹2,00,000.\n"
                                + "Entered: ₹" + amount,
                        "Amount Out of Range", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ── Document check ────────────────────────────────────
            if (chosenFile[0] == null) {
                JOptionPane.showMessageDialog(claimDialog,
                        "Please upload a supporting medical document\n(prescription, bill, or discharge summary).",
                        "Document Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ── Copy document to claims folder ────────────────────
            String docStatus = "NOT SAVED";
            try {
                File claimsDir = new File("claim_documents");
                claimsDir.mkdirs();
                String id = "CLM-" + (int) (1000 + Math.random() * 9000);
                String ext = chosenFile[0].getName().contains(".")
                        ? chosenFile[0].getName().substring(chosenFile[0].getName().lastIndexOf('.'))
                        : "";
                File dest = new File(claimsDir, id + ext);
                java.nio.file.Files.copy(chosenFile[0].toPath(), dest.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                docStatus = dest.getName();

                // Save claim record
                String ticket = ticketField.getText().trim();
                String data = String.format(
                        "%s | %s | %s | %s | %s | %s | ₹%d | %s | UNDER REVIEW",
                        id, name, ticket.isEmpty() ? "N/A" : ticket,
                        date, hospital, doctor, amount, docStatus);
                saveClaim(id, name, ticket.isEmpty() ? "N/A" : ticket, date, hospital, doctor, amount, docStatus);

                JOptionPane.showMessageDialog(claimDialog,
                        "✅  Claim submitted successfully!\n\n"
                                + "Claim ID   : " + id + "\n"
                                + "Amount     : ₹" + amount + "\n"
                                + "Document   : " + docStatus + "\n"
                                + "Status     : UNDER REVIEW\n\n"
                                + "Save your Claim ID to track status.",
                        "Claim Submitted", JOptionPane.INFORMATION_MESSAGE);
                claimDialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(claimDialog,
                        "Could not save document: " + ex.getMessage(),
                        "File Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(cancelButton);
        btnPanel.add(submitButton);
        claimDialog.add(btnPanel, BorderLayout.SOUTH);

        claimDialog.setVisible(true);
    }

    private void showCheckClaimDialog() {
        String claimId = JOptionPane.showInputDialog(this, "Enter your Claim ID (e.g., CLM-1234):");
        if (claimId == null || claimId.trim().isEmpty())
            return;
        claimId = claimId.trim().toUpperCase();

        List<String> allClaims = loadAllClaims();
        boolean found = false;
        for (String claim : allClaims) {
            if (claim.contains(claimId)) {
                // Expected format (9 parts):
                // ID | Name | Ticket | Date | Hospital | Doctor | Amount | Document | STATUS
                String[] p = claim.split("\\|", -1);
                String status = p.length >= 9 ? p[8].trim() : (p.length >= 6 ? p[p.length - 1].trim() : "UNKNOWN");
                String name = p.length >= 2 ? p[1].trim() : "N/A";
                String ticket = p.length >= 3 ? p[2].trim() : "N/A";
                String date = p.length >= 4 ? p[3].trim() : "N/A";
                String hospital = p.length >= 5 ? p[4].trim() : "N/A";
                String doctor = p.length >= 6 ? p[5].trim() : "N/A";
                String amount = p.length >= 7 ? p[6].trim() : "N/A";
                String document = p.length >= 8 ? p[7].trim() : "N/A";

                // Status badge colour
                Color statusColor;
                String statusIcon;
                switch (status) {
                    case "APPROVED":
                        statusColor = new Color(27, 94, 32);
                        statusIcon = "✅";
                        break;
                    case "REJECTED":
                        statusColor = new Color(183, 28, 28);
                        statusIcon = "❌";
                        break;
                    case "UNDER REVIEW":
                        statusColor = new Color(230, 81, 0);
                        statusIcon = "🔄";
                        break;
                    default:
                        statusColor = new Color(38, 50, 56);
                        statusIcon = "🕐";
                }

                JPanel panel = new JPanel();
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.setBackground(C_WHITE);
                panel.setBorder(new EmptyBorder(16, 20, 16, 20));

                // Status banner
                JPanel banner = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
                banner.setBackground(statusColor);
                banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                JLabel statusLbl = new JLabel(statusIcon + "  " + status);
                statusLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
                statusLbl.setForeground(C_WHITE);
                banner.add(statusLbl);
                panel.add(banner);
                panel.add(Box.createVerticalStrut(12));

                // Details grid
                String[][] rows = {
                        { "Claim ID", claimId },
                        { "Passenger", name },
                        { "Ticket", ticket },
                        { "Incident Date", date },
                        { "Hospital", hospital },
                        { "Doctor", doctor },
                        { "Claim Amount", amount },
                        { "Document", document }
                };
                JPanel grid = new JPanel(new GridLayout(rows.length, 2, 8, 6));
                grid.setOpaque(false);
                for (String[] row : rows) {
                    JLabel k = new JLabel(row[0] + ":");
                    k.setFont(new Font("SansSerif", Font.BOLD, 12));
                    k.setForeground(C_TEXT_MID);
                    JLabel v = new JLabel(row[1]);
                    v.setFont(new Font("SansSerif", Font.PLAIN, 12));
                    v.setForeground(C_TEXT_DK);
                    grid.add(k);
                    grid.add(v);
                }
                panel.add(grid);
                panel.add(Box.createVerticalStrut(10));

                // Status-specific advice
                JLabel advice;
                switch (status) {
                    case "APPROVED":
                        advice = new JLabel(
                                "<html><i>Your claim is approved. Amount will be credited within 5–7 working days.</i></html>");
                        advice.setForeground(new Color(27, 94, 32));
                        break;
                    case "REJECTED":
                        advice = new JLabel(
                                "<html><i>Claim was rejected. Contact Customer Care for details.</i></html>");
                        advice.setForeground(new Color(183, 28, 28));
                        break;
                    default:
                        advice = new JLabel(
                                "<html><i>Your claim is under review. Please allow 3–5 working days.</i></html>");
                        advice.setForeground(new Color(230, 81, 0));
                }
                advice.setFont(new Font("SansSerif", Font.ITALIC, 11));
                panel.add(advice);

                JOptionPane.showMessageDialog(this, panel,
                        "📋 Claim Status — " + claimId, JOptionPane.PLAIN_MESSAGE);
                found = true;
                break;
            }
        }
        if (!found) {
            JOptionPane.showMessageDialog(this,
                    "Claim ID not found.\nPlease check the ID and try again.",
                    "Not Found", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAdminClaimsReview() {
        JDialog adminDialog = new JDialog(this, "Review Pending Claims", true);
        adminDialog.setSize(820, 460);
        adminDialog.setLayout(new BorderLayout(10, 10));
        adminDialog.setLocationRelativeTo(this);

        // Column headers
        JLabel headerLbl = new JLabel(
                "  ID          | Name           | Ticket             | Date       | Hospital          | Doctor         | Amount  | Document          | STATUS",
                SwingConstants.LEFT);
        headerLbl.setFont(new Font("Monospaced", Font.BOLD, 11));
        headerLbl.setOpaque(true);
        headerLbl.setBackground(C_NAVY);
        headerLbl.setForeground(C_WHITE);
        headerLbl.setBorder(new EmptyBorder(6, 8, 6, 8));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> claimList = new JList<>(listModel);
        claimList.setFont(new Font("Monospaced", Font.PLAIN, 11));
        for (String c : loadAllClaims())
            listModel.addElement(c);

        JScrollPane scrollPane = new JScrollPane(claimList);

        // Detail panel shown on selection
        JTextArea detailArea = new JTextArea(5, 40);
        detailArea.setEditable(false);
        detailArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        detailArea.setBackground(new Color(245, 246, 250));
        detailArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        claimList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && claimList.getSelectedIndex() != -1) {
                String[] p = claimList.getSelectedValue().split("\\|", -1);
                StringBuilder sb = new StringBuilder();
                String[] labels = { "Claim ID", "Passenger", "Ticket", "Date", "Hospital", "Doctor", "Amount",
                        "Document", "Status" };
                for (int i = 0; i < labels.length && i < p.length; i++)
                    sb.append(String.format("%-14s: %s%n", labels[i], p[i].trim()));
                detailArea.setText(sb.toString());
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 8));
        buttonPanel.setBackground(new Color(245, 246, 250));
        JButton approveBtn = new JButton("✅  Approve");
        JButton rejectBtn = new JButton("❌  Reject");
        approveBtn.setBackground(new Color(27, 94, 32));
        approveBtn.setForeground(C_WHITE);
        approveBtn.setFocusPainted(false);
        rejectBtn.setBackground(new Color(183, 28, 28));
        rejectBtn.setForeground(C_WHITE);
        rejectBtn.setFocusPainted(false);

        ActionListener actionListener = ev -> {
            int idx = claimList.getSelectedIndex();
            if (idx != -1) {
                String selected = listModel.get(idx);
                String newStatus = (ev.getSource() == approveBtn) ? "APPROVED" : "REJECTED";
                String updated = updateClaimStatus(selected, newStatus);
                if (updated != null) {
                    listModel.set(idx, updated);
                    detailArea.setText("");
                    JOptionPane.showMessageDialog(adminDialog,
                            "Claim marked as " + newStatus + ".\nPassenger will see updated status on next check.",
                            newStatus, JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(adminDialog, "Please select a claim first.");
            }
        };
        approveBtn.addActionListener(actionListener);
        rejectBtn.addActionListener(actionListener);
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);

        JPanel south = new JPanel(new BorderLayout());
        south.add(new JScrollPane(detailArea), BorderLayout.CENTER);
        south.add(buttonPanel, BorderLayout.SOUTH);

        adminDialog.add(headerLbl, BorderLayout.NORTH);
        adminDialog.add(scrollPane, BorderLayout.CENTER);
        adminDialog.add(south, BorderLayout.SOUTH);
        adminDialog.setVisible(true);
    }

    // ── Database Operations ────────────────────────────────────────
    private void saveClaim(String id, String name, String ticket, String date, String hospital, String doctor,
            int amount, String document) {
        String query = "INSERT INTO medical_claims (id, passenger_name, ticket_details, incident_date, hospital_name, doctor_name, claim_amount, document_name, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'UNDER REVIEW')";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, id);
            stmt.setString(2, name);
            stmt.setString(3, ticket);
            stmt.setString(4, date);
            stmt.setString(5, hospital);
            stmt.setString(6, doctor);
            stmt.setInt(7, amount);
            stmt.setString(8, document);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<String> loadAllClaims() {
        List<String> claims = new ArrayList<>();
        String query = "SELECT * FROM medical_claims";
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String claim = String.format("%s | %s | %s | %s | %s | %s | ₹%d | %s | %s",
                        rs.getString("id"),
                        rs.getString("passenger_name"),
                        rs.getString("ticket_details"),
                        rs.getString("incident_date"),
                        rs.getString("hospital_name"),
                        rs.getString("doctor_name"),
                        rs.getInt("claim_amount"),
                        rs.getString("document_name"),
                        rs.getString("status"));
                claims.add(claim);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return claims;
    }

    private String updateClaimStatus(String oldClaimData, String newStatus) {
        String[] parts = oldClaimData.split("\\|", -1);
        if (parts.length < 1)
            return null;
        String claimId = parts[0].trim();

        String query = "UPDATE medical_claims SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, newStatus);
            stmt.setString(2, claimId);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                parts[parts.length - 1] = " " + newStatus;
                return String.join("|", parts);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PuneMetroApp::new);
    }
}