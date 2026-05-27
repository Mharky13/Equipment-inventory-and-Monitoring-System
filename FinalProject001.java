import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.io.File;
import javax.imageio.ImageIO;

public class FinalProject001 extends JFrame {
    private DefaultTableModel availableModel, borrowedModel, reservedModel, overdueMissingModel, damagedModel, inspectionModel, logsModel;
    private JTable availableTable, borrowedTable, reservedTable, overdueMissingTable, damagedTable, inspectionTable, logsTable;
    private JPanel mainCardPanel, dashboardContentPanel;
    private CardLayout cardLayout, dashboardTabLoader;
    private JLabel availableCountLabel, borrowedCountLabel, reservedCountLabel, overdueMissingCountLabel, damagedCountLabel, inspectionCountLabel;
    private JButton navInvBtn, navBorrBtn, navResBtn, navOveMisBtn, navDamBtn, navInspBtn, navPayBtn, navLogsBtn;
    private DefaultTableModel paymentModel;
    private JTable paymentTable;
    private javax.swing.Timer overdueDetectorTimer;
    private JTextField inventorySearchF;
    private JTextField logsSearchF;

    private static final ZoneId MANILA_ZONE = ZoneId.of("Asia/Manila");
    private final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final int HOURS_UNTIL_MISSING = 24;

    private final String IMG_PATH = "C:\\Users\\hp\\Downloads\\350829-widescreen-website-background-1920x1080-windows-xp.jpg";
    private final String ADMIN_PIN = "2025";
    private final String DB_NAME = "school_db";
    private final String DB_USER = "root";
    private final String DB_PASS = "";
    private final String SERVER_URL = "jdbc:mysql://localhost:3306/";

    private final Color HEADER_DARK = new Color(24, 28, 36);
    private final Color SLATE_BLUE = new Color(58, 76, 99);
    private final Color GLASS_WHITE = new Color(255, 255, 255, 235);
    private final Color PURE_WHITE = new Color(255, 255, 255);
    private final Color ACCENT_GOLD = new Color(241, 196, 15);
    private final Color COLOR_OVERDUE_MISSING = new Color(231, 76, 60);
    private final Color COLOR_DAMAGED = new Color(155, 89, 182);
    private final Color COLOR_INSPECTION = new Color(230, 126, 34); // Orange for inspection
    private final Color TEXT_DARK = new Color(44, 62, 80);
    private final Color GROUP_HEADER_BG = new Color(230, 240, 250);

    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font HEAD_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 14);

    // Track expanded groups and selected items for multi-select
    private Map<String, Boolean> expandedGroups = new HashMap<>();
    private Set<String> selectedItemIds = new HashSet<>();

    class GlassPanel extends JPanel {
        private int radius;
        public GlassPanel(int radius, LayoutManager layout) {
            super(layout);
            this.radius = radius;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(GLASS_WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(210, 215, 223));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
        }
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;
        public BackgroundPanel(LayoutManager layout) {
            super(layout);
            try {
                File imgFile = new File(IMG_PATH);
                if (imgFile.exists()) {
                    backgroundImage = ImageIO.read(imgFile);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    class RoundTextField extends JTextField {
        public RoundTextField(int columns) {
            super(columns);
            setOpaque(false);
            setFont(MAIN_FONT);
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(new Color(200, 200, 200));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    class RoundPasswordField extends JPasswordField {
        public RoundPasswordField(int col) {
            super(col);
            setOpaque(false);
            setFont(MAIN_FONT);
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(new Color(200, 200, 200));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    class RoundButton extends JButton {
        private Color baseColor;
        public RoundButton(String text, Color bg) {
            super(text);
            this.baseColor = bg;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(PURE_WHITE);
            setFont(new Font("Segoe UI Bold", Font.PLAIN, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(baseColor.brighter());
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(baseColor);
                }
            });
            setBackground(baseColor);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public FinalProject001() {
        autoCreateDatabase();
        initDatabase();
        setupMainFrame();
        initLoginScreen();
        initDashboard();
        cardLayout.show(mainCardPanel, "Login");
        startOverdueDetectionScheduler();
    }

    private Connection connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(SERVER_URL + DB_NAME, DB_USER, DB_PASS);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void autoCreateDatabase() {
        try (Connection c = DriverManager.getConnection(SERVER_URL, DB_USER, DB_PASS)) {
            c.createStatement().executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initDatabase() {
        try (Connection c = connect()) {
            if (c == null) return;
            Statement s = c.createStatement();
            s.execute("CREATE TABLE IF NOT EXISTS staff (username VARCHAR(255) PRIMARY KEY, password VARCHAR(255))");
            s.execute("INSERT IGNORE INTO staff VALUES('admin', '1234')");
            
            s.execute("CREATE TABLE IF NOT EXISTS inventory (" +
                      "id VARCHAR(255) PRIMARY KEY, " +
                      "name VARCHAR(255), " +
                      "group_name VARCHAR(255), " +
                      "status VARCHAR(255), " +
                      "borrower VARCHAR(255), " +
                      "type VARCHAR(255), " +
                      "phone VARCHAR(255), " +
                      "email VARCHAR(255), " +
                      "date_logged VARCHAR(255), " +
                      "deadline VARCHAR(255))");

            s.execute("CREATE TABLE IF NOT EXISTS transaction_logs (" +
                      "log_id INT AUTO_INCREMENT PRIMARY KEY, " +
                      "item_id VARCHAR(255), " +
                      "item_name VARCHAR(255), " +
                      "borrower VARCHAR(255), " +
                      "phone VARCHAR(255), " +
                      "email VARCHAR(255), " +
                      "action_type VARCHAR(255), " +
                      "quantity INT DEFAULT 1, " +
                      "timestamp VARCHAR(255))");

            s.execute("CREATE TABLE IF NOT EXISTS borrower_reputation (" +
                      "borrower VARCHAR(255) PRIMARY KEY, " +
                      "strike_count INT DEFAULT 0)");

            // Migration from old version: add group_name column if missing
            try {
                s.execute("ALTER TABLE inventory ADD COLUMN group_name VARCHAR(255)");
            } catch (Exception ex) {
                // Column already exists or other error
            }

            // Keep quantity column for backward compatibility with old data
            try {
                s.execute("ALTER TABLE inventory ADD COLUMN quantity INT DEFAULT 1");
            } catch (Exception ex) {
                // Column already exists or other error
            }

            // Payment tracking tables
            s.execute("CREATE TABLE IF NOT EXISTS payments (" +
                      "payment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                      "borrower VARCHAR(255), " +
                      "item_id VARCHAR(255), " +
                      "item_name VARCHAR(255), " +
                      "total_amount DECIMAL(10,2), " +
                      "amount_paid DECIMAL(10,2) DEFAULT 0, " +
                      "monthly_payment DECIMAL(10,2) DEFAULT 0, " +
                      "payment_plan VARCHAR(50) DEFAULT 'Full', " +
                      "status VARCHAR(50) DEFAULT 'Pending', " +
                      "created_date VARCHAR(255), " +
                      "last_payment_date VARCHAR(255), " +
                      "next_due_date VARCHAR(255))");

            s.execute("CREATE TABLE IF NOT EXISTS payment_history (" +
                      "history_id INT AUTO_INCREMENT PRIMARY KEY, " +
                      "payment_id INT, " +
                      "amount DECIMAL(10,2), " +
                      "payment_date VARCHAR(255), " +
                      "notes VARCHAR(255))");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupMainFrame() {
        setTitle("EQUIPMENT MONITORING SYSTEM");
        setSize(1350, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        mainCardPanel = new JPanel(cardLayout = new CardLayout());
        add(mainCardPanel);
    }

    private void initLoginScreen() {
        BackgroundPanel p = new BackgroundPanel(new GridBagLayout());
        GlassPanel loginBox = new GlassPanel(40, new GridBagLayout());
        loginBox.setPreferredSize(new Dimension(360, 420));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 24, 10, 24);
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("System Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 26));
        title.setForeground(TEXT_DARK);
        g.gridwidth = 2; g.gridy = 0; g.insets = new Insets(20, 20, 25, 20);
        loginBox.add(title, g);

        g.insets = new Insets(5, 20, 5, 20);
        g.gridwidth = 1; g.gridy = 1;
        JLabel userLbl = new JLabel("Username:");
        userLbl.setFont(MAIN_FONT);
        loginBox.add(userLbl, g);

        RoundTextField uF = new RoundTextField(12);
        g.gridx = 1;
        loginBox.add(uF, g);

        g.gridx = 0; g.gridy = 2;
        JLabel passLbl = new JLabel("Password:");
        passLbl.setFont(MAIN_FONT);
        loginBox.add(passLbl, g);

        RoundPasswordField pF = new RoundPasswordField(12);
        g.gridx = 1;
        loginBox.add(pF, g);

        JButton lB = new RoundButton("LOG IN", SLATE_BLUE);
        lB.setPreferredSize(new Dimension(100, 38));
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.insets = new Insets(25, 20, 10, 20);
        loginBox.add(lB, g);

        JButton rB = new JButton("Register Staff Account");
        rB.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        rB.setForeground(SLATE_BLUE);
        rB.setContentAreaFilled(false);
        rB.setBorderPainted(false);
        g.gridy = 4; g.insets = new Insets(0, 20, 10, 20);
        loginBox.add(rB, g);

        lB.addActionListener(e -> {
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT * FROM staff WHERE username=? AND password=?")) {
                ps.setString(1, uF.getText());
                ps.setString(2, new String(pF.getPassword()));
                if (ps.executeQuery().next()) {
                    cardLayout.show(mainCardPanel, "Dashboard");
                    loadData("", "");
                } else {
                    JOptionPane.showMessageDialog(this, "Login Failed", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        rB.addActionListener(e -> handleRegisterStaff());
        p.add(loginBox);
        mainCardPanel.add(p, "Login");
    }

    private void handleRegisterStaff() {
        String pin = JOptionPane.showInputDialog("Enter Administrative PIN:");
        if (ADMIN_PIN.equals(pin)) {
            JTextField nu = new JTextField();
            JPasswordField np = new JPasswordField();
            Object[] m = { "New Username:", nu, "New Password:", np };
            if (JOptionPane.showConfirmDialog(this, m, "Staff Registration", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION && !nu.getText().isEmpty()) {
                try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("INSERT INTO staff VALUES(?,?)")) {
                    ps.setString(1, nu.getText());
                    ps.setString(2, new String(np.getPassword()));
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Staff Registered Successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Username already exists.");
                }
            }
        } else if (pin != null) {
            JOptionPane.showMessageDialog(this, "Unauthorized PIN entered.");
        }
    }

    private void initDashboard() {
        BackgroundPanel d = new BackgroundPanel(new BorderLayout());
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(HEADER_DARK);
        h.setPreferredSize(new Dimension(1200, 75));
        h.setBorder(new EmptyBorder(0, 30, 0, 30));

        JLabel tl = new JLabel("EQUIPMENT MONITORING PORTAL");
        tl.setForeground(PURE_WHITE);
        tl.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 25));
        stats.setOpaque(false);
        availableCountLabel = createStatLabel("AVAILABLE: 0", PURE_WHITE);
        borrowedCountLabel = createStatLabel("BORROWED: 0", Color.LIGHT_GRAY);
        reservedCountLabel = createStatLabel("RESERVED: 0", ACCENT_GOLD);
        overdueMissingCountLabel = createStatLabel("OVERDUE / MISSING: 0", COLOR_OVERDUE_MISSING);
        damagedCountLabel = createStatLabel("DAMAGED: 0", COLOR_DAMAGED);
        inspectionCountLabel = createStatLabel("INSPECTION: 0", COLOR_INSPECTION);

        stats.add(availableCountLabel);
        stats.add(borrowedCountLabel);
        stats.add(reservedCountLabel);
        stats.add(overdueMissingCountLabel);
        stats.add(damagedCountLabel);
        stats.add(inspectionCountLabel);

        JPanel loWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 18));
        loWrap.setOpaque(false);
        JButton lo = new RoundButton("LOGOUT", new Color(192, 57, 43));
        lo.addActionListener(e -> cardLayout.show(mainCardPanel, "Login"));
        loWrap.add(lo);

        h.add(tl, BorderLayout.WEST);
        h.add(stats, BorderLayout.CENTER);
        h.add(loWrap, BorderLayout.EAST);

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        navBar.setBackground(SLATE_BLUE);
        navBar.setPreferredSize(new Dimension(1200, 48));
        navInvBtn = createTabButton("INVENTORY", true);
        navBorrBtn = createTabButton("BORROWED", false);
        navResBtn = createTabButton("RESERVED", false);
        navOveMisBtn = createTabButton("OVERDUE / MISSING", false);
        navDamBtn = createTabButton("DAMAGED ITEMS", false);
        navInspBtn = createTabButton("UNDER INSPECTION", false);
        navPayBtn = createTabButton("PAYMENTS", false);
        navLogsBtn = createTabButton("LOG BOOK / REPUTATION", false);

        navInvBtn.addActionListener(e -> switchTab("Inv", navInvBtn));
        navBorrBtn.addActionListener(e -> switchTab("Borr", navBorrBtn));
        navResBtn.addActionListener(e -> switchTab("Res", navResBtn));
        navOveMisBtn.addActionListener(e -> switchTab("OveMis", navOveMisBtn));
        navDamBtn.addActionListener(e -> switchTab("Dam", navDamBtn));
        navInspBtn.addActionListener(e -> switchTab("Insp", navInspBtn));
        navPayBtn.addActionListener(e -> switchTab("Pay", navPayBtn));
        navLogsBtn.addActionListener(e -> switchTab("Logs", navLogsBtn));

        navBar.add(navInvBtn);
        navBar.add(navBorrBtn);
        navBar.add(navResBtn);
        navBar.add(navOveMisBtn);
        navBar.add(navDamBtn);
        navBar.add(navInspBtn);
        navBar.add(navPayBtn);
        navBar.add(navLogsBtn);

        // FIXED: Correct column counts for all tables
        // Available: ID, Item Name, Qty, Status, Action, Delete (6 cols)
        availableModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Qty", "Status", "Action", "Delete"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // Borrowed: ID, Item Name, User, Contact, Email, Logged, Deadline, Action (8 cols)
        borrowedModel = new DefaultTableModel(new String[]{"ID", "Item Name", "User", "Contact", "Email", "Logged", "Deadline", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // Reserved: ID, Item Name, User, Contact, Email, Logged, Deadline, Action (8 cols)
        reservedModel = new DefaultTableModel(new String[]{"ID", "Item Name", "User", "Contact", "Email", "Logged", "Deadline", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // Overdue/Missing: ID, Item Name, Status, User, Contact, Email, Deadline, Action (8 cols)
        overdueMissingModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Status", "User", "Contact", "Email", "Deadline", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // Damaged: ID, Item Name, Status, User, Contact, Email, Action (7 cols)
        damagedModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Status", "User", "Contact", "Email", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // Inspection: ID, Item Name, Status, User, Contact, Email, Action (7 cols)
        inspectionModel = new DefaultTableModel(new String[]{"ID", "Item Name", "Status", "User", "Contact", "Email", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // Logs: Timestamp, Borrower, Reputation, Contact, Email, Item, Qty, Action Done (8 cols)
        logsModel = new DefaultTableModel(new String[]{"Timestamp", "Borrower", "Reputation", "Contact", "Email", "Item", "Qty", "Action Done"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        // Payment tracking model
        paymentModel = new DefaultTableModel(new String[]{"ID", "Borrower", "Item", "Amount Due", "Amount Paid", "Balance", "Status", "Payment Plan", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        availableTable = createStyledTable(availableModel);
        borrowedTable = createStyledTable(borrowedModel);
        reservedTable = createStyledTable(reservedModel);
        overdueMissingTable = createStyledTable(overdueMissingModel);
        damagedTable = createStyledTable(damagedModel);
        inspectionTable = createStyledTable(inspectionModel);
        logsTable = createStyledTable(logsModel);
        paymentTable = createStyledTable(paymentModel);

        // FIXED: Corrected mouse listeners with proper column indices
        availableTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = availableTable.rowAtPoint(e.getPoint());
                int col = availableTable.columnAtPoint(e.getPoint());
                if (row >= 0) {
                    String id = availableModel.getValueAt(row, 0).toString().trim();

                    // Group header row (starts with ▶)
                    if (id.startsWith("▶")) {
                        String groupName = id.substring(2).trim();
                        if (col == 0) {
                            // Click arrow → show popup table with all items in group
                            showGroupItemsPopup(groupName);
                        } else if (col == 4) {
                            // MULTI-SELECT column → open multi-select for this group
                            showMultiSelectForGroup(groupName);
                        } else if (col == 5) {
                            // DELETE column → delete entire group
                            handleDeleteGroup(groupName);
                        }
                    } else {
                        // Single/individual item row
                        if (col == 4) {
                            handleTransaction(id);
                        } else if (col == 5) {
                            handleDeleteItem(id);
                        }
                    }
                }
            }
        });

        borrowedTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = borrowedTable.rowAtPoint(e.getPoint());
                if (row >= 0 && borrowedTable.columnAtPoint(e.getPoint()) == 7) {
                    handleBorrowedAction(borrowedModel.getValueAt(row, 0).toString());
                }
            }
        });
        reservedTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = reservedTable.rowAtPoint(e.getPoint());
                if (row >= 0 && reservedTable.columnAtPoint(e.getPoint()) == 7) {
                    handleReservedAction(reservedModel.getValueAt(row, 0).toString());
                }
            }
        });
        overdueMissingTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = overdueMissingTable.rowAtPoint(e.getPoint());
                if (row >= 0 && overdueMissingTable.columnAtPoint(e.getPoint()) == 7) {
                    handleOverdueMissingAction(overdueMissingModel.getValueAt(row, 0).toString());
                }
            }
        });
        damagedTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = damagedTable.rowAtPoint(e.getPoint());
                if (row >= 0 && damagedTable.columnAtPoint(e.getPoint()) == 6) {
                    handleDamagedAction(damagedModel.getValueAt(row, 0).toString());
                }
            }
        });
        inspectionTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = inspectionTable.rowAtPoint(e.getPoint());
                if (row >= 0 && inspectionTable.columnAtPoint(e.getPoint()) == 6) {
                    handleInspectionAction(inspectionModel.getValueAt(row, 0).toString());
                }
            }
        });

        JPanel logsTabPanel = new GlassPanel(15, new BorderLayout());
        logsTabPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel logsControlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        logsControlHeader.setOpaque(false);
        logsSearchF = new RoundTextField(20);
        JButton searchLogsB = new RoundButton("SEARCH LOGS", SLATE_BLUE);
        JButton clearLogsB = new RoundButton("CLEAR LOGS", new Color(192, 57, 43));

        searchLogsB.addActionListener(e -> loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim()));
        clearLogsB.addActionListener(e -> handleClearLogHistory());

        JLabel searchLogLbl = new JLabel("SEARCH BORROWER:");
        searchLogLbl.setFont(HEAD_FONT);
        searchLogLbl.setForeground(TEXT_DARK);
        logsControlHeader.add(searchLogLbl);
        logsControlHeader.add(logsSearchF);
        logsControlHeader.add(searchLogsB);
        logsControlHeader.add(clearLogsB);

        logsTabPanel.add(logsControlHeader, BorderLayout.NORTH);
        logsTabPanel.add(new JScrollPane(logsTable), BorderLayout.CENTER);

        dashboardContentPanel = new JPanel(dashboardTabLoader = new CardLayout());
        dashboardContentPanel.setOpaque(false);
        dashboardContentPanel.add(createTableWrap(availableTable), "Inv");
        dashboardContentPanel.add(createTableWrap(borrowedTable), "Borr");
        dashboardContentPanel.add(createTableWrap(reservedTable), "Res");
        dashboardContentPanel.add(createTableWrap(overdueMissingTable), "OveMis");
        dashboardContentPanel.add(createTableWrap(damagedTable), "Dam");
        dashboardContentPanel.add(createTableWrap(inspectionTable), "Insp");
        dashboardContentPanel.add(createPaymentPanel(), "Pay");
        dashboardContentPanel.add(logsTabPanel, "Logs");

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        footer.setBackground(HEADER_DARK);
        inventorySearchF = new RoundTextField(15);
        JButton searchB = new RoundButton("SEARCH INVENTORY", SLATE_BLUE);
        JButton addB = new RoundButton("+ ADD ITEM", new Color(46, 204, 113));
        // NEW: Multi-borrow button
        JButton multiSelectB = new RoundButton("🔲 MULTI-SELECT", new Color(155, 89, 182));

        searchB.addActionListener(e -> loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim()));
        addB.addActionListener(e -> showAddItemDialog());
        multiSelectB.addActionListener(e -> showMultiItemTransactionDialog());

        JLabel findAssetLbl = new JLabel("FIND ASSET:");
        findAssetLbl.setFont(HEAD_FONT);
        findAssetLbl.setForeground(PURE_WHITE);
        footer.add(findAssetLbl);
        footer.add(inventorySearchF);
        footer.add(searchB);
        footer.add(addB);
        footer.add(multiSelectB);

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.add(h, BorderLayout.NORTH);
        topGroup.add(navBar, BorderLayout.SOUTH);
        d.add(topGroup, BorderLayout.NORTH);
        d.add(dashboardContentPanel, BorderLayout.CENTER);
        d.add(footer, BorderLayout.SOUTH);
        mainCardPanel.add(d, "Dashboard");
    }

    private void showAddItemDialog() {
        JTextField nameF = new RoundTextField(15);
        JSpinner qtyS = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        Object[] fields = { "Item Name:", nameF, "Quantity:", qtyS };

        if (JOptionPane.showConfirmDialog(this, fields, "Add New Asset", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            String name = nameF.getText().trim();
            int qty = (int) qtyS.getValue();
            if (!name.isEmpty()) {
                addItemGroup(name, qty);
            }
        }
    }

    private void addItemGroup(String itemName, int quantity) {
        String groupName = itemName.toUpperCase();
        String baseId = "EQ-" + ((int)(Math.random() * 900) + 100);
        
        try (Connection c = connect()) {
            if (c == null) return;
            
            // Check if group already exists
            try (PreparedStatement checkPs = c.prepareStatement(
                    "SELECT group_name FROM inventory WHERE group_name=? LIMIT 1")) {
                checkPs.setString(1, groupName);
                ResultSet rs = checkPs.executeQuery();
                if (rs.next()) {
                    groupName = rs.getString("group_name");
                }
            }
            
            // Insert each item with unique ID but same group_name
            for (int i = 0; i < quantity; i++) {
                String uniqueId = baseId + "-" + (i + 1) + "-" + (System.currentTimeMillis() % 10000);
                
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO inventory (id, name, group_name, status, borrower, type, phone, email, date_logged, deadline) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?)")) {
                    ps.setString(1, uniqueId);
                    ps.setString(2, itemName);
                    ps.setString(3, groupName);
                    ps.setString(4, "Available");
                    ps.setString(5, "");
                    ps.setString(6, "");
                    ps.setString(7, "");
                    ps.setString(8, "");
                    ps.setString(9, "");
                    ps.setString(10, "");
                    ps.executeUpdate();
                }
            }
            
            expandedGroups.put(groupName, false);
            loadData("", "");
            JOptionPane.showMessageDialog(this, quantity + " x " + itemName + " added successfully!\nEach with unique ID.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding items: " + ex.getMessage());
        }
    }

    private void toggleGroupExpansion(String groupName) {
        // Replaced by popup dialog — no more inline expansion
        showGroupItemsPopup(groupName);
    }

    private void showGroupItemsPopup(String groupName) {
        // Fetch all items in this group
        List<ItemRecord> groupItems = new ArrayList<>();
        try (Connection c = connect()) {
            if (c == null) return;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, name, group_name, status, borrower, type, phone, email, date_logged, deadline FROM inventory WHERE group_name=? OR (group_name IS NULL AND UPPER(name)=?) ORDER BY id")) {
                ps.setString(1, groupName);
                ps.setString(2, groupName);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    groupItems.add(new ItemRecord(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("group_name"),
                        rs.getString("borrower"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("date_logged"),
                        rs.getString("deadline")
                    ));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading group items: " + ex.getMessage());
            return;
        }

        if (groupItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items found in group: " + groupName);
            return;
        }

        // Create styled dialog
        JDialog dialog = new JDialog(this, "📦 " + groupName + " (" + groupItems.size() + " items)", true);
        dialog.setSize(950, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.getContentPane().setBackground(PURE_WHITE);

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SLATE_BLUE);
        headerPanel.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel titleLabel = new JLabel("📦  " + groupName);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 20));
        titleLabel.setForeground(PURE_WHITE);

        JLabel countLabel = new JLabel(groupItems.size() + " items in group");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        countLabel.setForeground(new Color(200, 210, 220));

        JPanel titleWrap = new JPanel(new GridLayout(2, 1, 0, 2));
        titleWrap.setOpaque(false);
        titleWrap.add(titleLabel);
        titleWrap.add(countLabel);
        headerPanel.add(titleWrap, BorderLayout.WEST);

        JButton closeBtn = new JButton("✕ CLOSE");
        closeBtn.setFont(new Font("Segoe UI Bold", Font.PLAIN, 12));
        closeBtn.setBackground(new Color(192, 57, 43));
        closeBtn.setForeground(PURE_WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dialog.dispose());
        headerPanel.add(closeBtn, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "Item Name", "Status", "Borrower", "Contact", "Email", "Action"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (ItemRecord item : groupItems) {
            boolean isCheckedOut = item.borrower != null && !item.borrower.isEmpty();
            model.addRow(new Object[]{
                item.id,
                item.name,
                isCheckedOut ? "Checked Out" : "Available",
                item.borrower != null && !item.borrower.isEmpty() ? item.borrower : "—",
                item.phone != null && !item.phone.isEmpty() ? item.phone : "—",
                item.email != null && !item.email.isEmpty() ? item.email : "—",
                isCheckedOut ? "VIEW" : "PROCESS"
            });
        }

        JTable table = createStyledTable(model);
        table.setRowHeight(38);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 6) {
                    String itemId = model.getValueAt(row, 0).toString();
                    String status = model.getValueAt(row, 2).toString();
                    dialog.dispose();
                    if ("Available".equals(status)) {
                        handleTransaction(itemId);
                    }
                }
            }
        });

        // Bottom action bar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 225, 230)));

        JButton multiSelectBtn = new RoundButton("🔲 MULTI-SELECT ITEMS", new Color(155, 89, 182));
        multiSelectBtn.setPreferredSize(new Dimension(180, 38));
        multiSelectBtn.addActionListener(e -> {
            dialog.dispose();
            showMultiSelectForGroup(groupName);
        });

        JButton deleteGroupBtn = new RoundButton("🗑 DELETE ENTIRE GROUP", new Color(192, 57, 43));
        deleteGroupBtn.setPreferredSize(new Dimension(200, 38));
        deleteGroupBtn.addActionListener(e -> {
            dialog.dispose();
            handleDeleteGroup(groupName);
        });

        bottomPanel.add(multiSelectBtn);
        bottomPanel.add(deleteGroupBtn);

        JButton autoSelectBtn = new RoundButton("⚡ AUTO-SELECT QTY", new Color(52, 152, 219));
        autoSelectBtn.setPreferredSize(new Dimension(180, 38));
        autoSelectBtn.addActionListener(e -> {
            dialog.dispose();
            showAutoSelectQuantityDialog(groupName);
        });

        bottomPanel.add(autoSelectBtn);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleGroupTransaction(String groupName) {
        // Redirect to Multi-Select for the group
        showMultiSelectForGroup(groupName);
    }

    private void showAutoSelectQuantityDialog(String groupName) {
        List<String> availableItemIds = new ArrayList<>();
        List<String> availableItemNames = new ArrayList<>();
        try (Connection c = connect()) {
            if (c == null) return;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, name FROM inventory WHERE (group_name=? OR (group_name IS NULL AND UPPER(name)=?)) AND status='Available' ORDER BY id")) {
                ps.setString(1, groupName);
                ps.setString(2, groupName);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    availableItemIds.add(rs.getString("id"));
                    availableItemNames.add(rs.getString("name"));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading group items: " + ex.getMessage());
            return;
        }
        if (availableItemIds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available items in group: " + groupName);
            return;
        }
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, availableItemIds.size(), 1));
        JLabel infoLabel = new JLabel("Available: " + availableItemIds.size() + " items in " + groupName);
        infoLabel.setFont(MAIN_FONT);
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(infoLabel);
        panel.add(new JLabel("How many items to borrow?"));
        panel.add(qtySpinner);
        int result = JOptionPane.showConfirmDialog(this, panel, 
            "Auto-Select from " + groupName, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            int qty = (int) qtySpinner.getValue();
            List<String> selectedIds = availableItemIds.subList(0, Math.min(qty, availableItemIds.size()));
            List<String> selectedNames = availableItemNames.subList(0, Math.min(qty, availableItemNames.size()));
            showAutoTransactionDialog(selectedIds, selectedNames, groupName);
        }
    }

    private void showAutoTransactionDialog(List<String> selectedIds, List<String> selectedNames, String groupName) {
        JDialog dialog = new JDialog(this, "Process " + selectedIds.size() + " x " + groupName, true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.getContentPane().setBackground(PURE_WHITE);
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SLATE_BLUE);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel headerTitle = new JLabel("Process " + selectedIds.size() + " x " + groupName);
        headerTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
        headerTitle.setForeground(PURE_WHITE);
        headerPanel.add(headerTitle, BorderLayout.WEST);
        dialog.add(headerPanel, BorderLayout.NORTH);
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(PURE_WHITE);
        formPanel.setBorder(new EmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        JComboBox<String> actionCombo = new JComboBox<>(new String[]{"Borrow", "Reserve"});
        actionCombo.setFont(MAIN_FONT);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Student", "Teacher", "Staff", "Administration", "Outside Institution", "Corporation", "Individual (3rd Party)"});
        typeCombo.setFont(MAIN_FONT);
        JTextField nameF = new RoundTextField(15);
        JTextField phoneF = new RoundTextField(15);
        JTextField emailF = new RoundTextField(15);
        JTextField deadlineDisplayField = new RoundTextField(18);
        deadlineDisplayField.setEditable(false);
        ZonedDateTime defaultManilaTime = ZonedDateTime.now(MANILA_ZONE).plusDays(7);
        deadlineDisplayField.setText(defaultManilaTime.format(DATE_TIME_FORMATTER));
        JButton setDeadlineB = new RoundButton("Select Date & Time", SLATE_BLUE);
        setDeadlineB.addActionListener(evt -> {
            UnifiedDateTimePicker picker = new UnifiedDateTimePicker(this, deadlineDisplayField.getText());
            picker.setVisible(true);
            if (picker.getSelectedDateTime() != null) {
                deadlineDisplayField.setText(picker.getSelectedDateTime());
            }
        });
        JPanel dateContainerPanel = new JPanel(new BorderLayout(5, 0));
        dateContainerPanel.setOpaque(false);
        dateContainerPanel.add(deadlineDisplayField, BorderLayout.CENTER);
        dateContainerPanel.add(setDeadlineB, BorderLayout.EAST);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("Items with unique IDs: " + selectedIds.size());
        infoLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        infoLabel.setForeground(SLATE_BLUE);
        formPanel.add(infoLabel, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Action:"), gbc);
        gbc.gridx = 1; formPanel.add(actionCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("User Type:"), gbc);
        gbc.gridx = 1; formPanel.add(typeCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Full Name: *"), gbc);
        gbc.gridx = 1; formPanel.add(nameF, gbc);
        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Contact: *"), gbc);
        gbc.gridx = 1; formPanel.add(phoneF, gbc);
        gbc.gridx = 0; gbc.gridy = 5; formPanel.add(new JLabel("Email: *"), gbc);
        gbc.gridx = 1; formPanel.add(emailF, gbc);
        gbc.gridx = 0; gbc.gridy = 6; formPanel.add(new JLabel("Return Deadline:"), gbc);
        gbc.gridx = 1; formPanel.add(dateContainerPanel, gbc);
        dialog.add(formPanel, BorderLayout.CENTER);
        JButton submitBtn = new RoundButton("CONFIRM TRANSACTION", new Color(46, 204, 113));
        submitBtn.setPreferredSize(new Dimension(220, 42));
        submitBtn.setFont(new Font("Segoe UI Bold", Font.PLAIN, 14));
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 225, 230)));
        bottomPanel.add(submitBtn);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        submitBtn.addActionListener(e -> {
            String nameValue = nameF.getText().trim();
            String phoneValue = phoneF.getText().trim();
            String emailValue = emailF.getText().trim();
            if (nameValue.isEmpty() || phoneValue.isEmpty() || emailValue.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!showTermsAndAgreements()) {
                return;
            }
            dialog.dispose();
            processMultiTransaction(selectedIds, selectedNames, nameF, phoneF, emailF, actionCombo, typeCombo, deadlineDisplayField);
        });
        dialog.setVisible(true);
    }

    private void handleDeleteGroup(String groupName) {
        String pin = JOptionPane.showInputDialog(this, "Enter Administrative PIN to delete group:", "Admin Authorization", JOptionPane.WARNING_MESSAGE);
        if (pin == null) return;
        if (!ADMIN_PIN.equals(pin)) {
            JOptionPane.showMessageDialog(this, "Invalid PIN. Access Denied.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Permanently delete ALL items in group [" + groupName + "]?\nThis cannot be undone.",
            "Confirm Group Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection c = connect(); 
                 PreparedStatement ps = c.prepareStatement("DELETE FROM inventory WHERE group_name=?")) {
                ps.setString(1, groupName);
                int deleted = ps.executeUpdate();
                expandedGroups.remove(groupName);
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                JOptionPane.showMessageDialog(this, deleted + " items deleted from group " + groupName);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Delete error: " + ex.getMessage());
            }
        }
    }

    // FEATURE: Multi-Select dialog — supports both Borrow and Reserve
    private void showMultiItemTransactionDialog() {
        showMultiSelectDialog(null);
    }

    private void showMultiSelectForGroup(String groupName) {
        showMultiSelectDialog(groupName);
    }

    private void showMultiSelectDialog(String filterGroup) {
        List<ItemInfo> availableItems = new ArrayList<>();
        try (Connection c = connect()) {
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }
            String sql = filterGroup != null 
                ? "SELECT id, name, group_name FROM inventory WHERE status='Available' AND (group_name=? OR UPPER(name)=?) ORDER BY name, id"
                : "SELECT id, name, group_name FROM inventory WHERE status='Available' ORDER BY group_name, name, id";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                if (filterGroup != null) {
                    ps.setString(1, filterGroup);
                    ps.setString(2, filterGroup);
                }
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    availableItems.add(new ItemInfo(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("group_name")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading items: " + e.getMessage());
            return;
        }

        if (availableItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available items to process.");
            return;
        }

        // LANDSCAPE dialog - wider layout
        JDialog dialog = new JDialog(this, filterGroup != null ? "Multi-Select: " + filterGroup : "Multi-Select Transaction", true);
        dialog.setSize(1100, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.getContentPane().setBackground(PURE_WHITE);

        // === HEADER ===
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SLATE_BLUE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel headerTitle = new JLabel("🔲  Multi-Select Transaction");
        headerTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 22));
        headerTitle.setForeground(PURE_WHITE);

        JLabel headerSub = new JLabel("Select multiple items and choose Borrow or Reserve");
        headerSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSub.setForeground(new Color(180, 190, 200));

        JPanel headerText = new JPanel(new GridLayout(2, 1, 5, 0));
        headerText.setOpaque(false);
        headerText.add(headerTitle);
        headerText.add(headerSub);
        headerPanel.add(headerText, BorderLayout.WEST);

        JButton closeBtn = new JButton("✕ CLOSE");
        closeBtn.setFont(new Font("Segoe UI Bold", Font.PLAIN, 12));
        closeBtn.setBackground(new Color(192, 57, 43));
        closeBtn.setForeground(PURE_WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        closeBtn.addActionListener(e -> dialog.dispose());
        headerPanel.add(closeBtn, BorderLayout.EAST);

        // === LEFT PANEL: Search + Item Table ===
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(PURE_WHITE);
        leftPanel.setBorder(new EmptyBorder(15, 20, 15, 10));
        leftPanel.setPreferredSize(new Dimension(650, 0));

        // Search bar
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(PURE_WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JLabel searchLabel = new JLabel("🔍 Search:");
        searchLabel.setFont(HEAD_FONT);
        searchLabel.setForeground(TEXT_DARK);
        JTextField searchField = new RoundTextField(20);
        searchField.setFont(MAIN_FONT);
        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        // Table model for items
        String[] itemCols = {"Select", "ID", "Item Name", "Group"};
        DefaultTableModel itemModel = new DefaultTableModel(itemCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 0; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        };

        // Store all items for filtering
        final List<ItemInfo> allItems = new ArrayList<>(availableItems);

        for (ItemInfo item : availableItems) {
            String itemGroup = item.groupName != null && !item.groupName.isEmpty() ? item.groupName : item.name.toUpperCase();
            itemModel.addRow(new Object[]{false, item.id, item.name, itemGroup});
        }

        JTable itemTable = new JTable(itemModel);
        itemTable.setRowHeight(36);
        itemTable.setFont(MAIN_FONT);
        itemTable.setBackground(Color.WHITE);
        itemTable.setGridColor(new Color(230, 235, 240));
        itemTable.setSelectionBackground(new Color(230, 240, 250));
        itemTable.setSelectionForeground(TEXT_DARK);

        // Style header
        itemTable.getTableHeader().setBackground(SLATE_BLUE);
        itemTable.getTableHeader().setForeground(PURE_WHITE);
        itemTable.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        itemTable.getTableHeader().setPreferredSize(new Dimension(100, 35));
        itemTable.getTableHeader().setReorderingAllowed(false);

        // Center align
        DefaultTableCellRenderer centerR = new DefaultTableCellRenderer();
        centerR.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 1; i < itemTable.getColumnCount(); i++) {
            itemTable.getColumnModel().getColumn(i).setCellRenderer(centerR);
        }

        // Checkbox column width
        itemTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        itemTable.getColumnModel().getColumn(0).setMaxWidth(60);
        itemTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        itemTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        itemTable.getColumnModel().getColumn(3).setPreferredWidth(150);

        JScrollPane tableScroll = new JScrollPane(itemTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220)));
        leftPanel.add(tableScroll, BorderLayout.CENTER);

        // Select All / Deselect All buttons
        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        selectPanel.setBackground(PURE_WHITE);
        JButton selectAllBtn = new JButton("☑ Select All");
        JButton deselectAllBtn = new JButton("☐ Deselect All");
        selectAllBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        deselectAllBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        selectAllBtn.addActionListener(e -> {
            for (int i = 0; i < itemModel.getRowCount(); i++) {
                itemModel.setValueAt(true, i, 0);
            }
        });
        deselectAllBtn.addActionListener(e -> {
            for (int i = 0; i < itemModel.getRowCount(); i++) {
                itemModel.setValueAt(false, i, 0);
            }
        });

        selectPanel.add(selectAllBtn);
        selectPanel.add(deselectAllBtn);
        selectPanel.add(new JLabel("  |  " + availableItems.size() + " items"));
        leftPanel.add(selectPanel, BorderLayout.SOUTH);

        // Search functionality
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String filter = searchField.getText().trim().toLowerCase();
                itemModel.setRowCount(0);
                for (ItemInfo item : allItems) {
                    String itemGroup = item.groupName != null && !item.groupName.isEmpty() ? item.groupName : item.name.toUpperCase();
                    if (filter.isEmpty() || item.id.toLowerCase().contains(filter) || 
                        item.name.toLowerCase().contains(filter) || 
                        itemGroup.toLowerCase().contains(filter)) {
                        itemModel.addRow(new Object[]{false, item.id, item.name, itemGroup});
                    }
                }
            }
        });

        // === RIGHT PANEL: Borrower Info ===
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(PURE_WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(220, 225, 230)),
            new EmptyBorder(20, 25, 20, 25)
        ));
        rightPanel.setPreferredSize(new Dimension(400, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel formTitle = new JLabel("Borrower Details");
        formTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
        formTitle.setForeground(SLATE_BLUE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        rightPanel.add(formTitle, gbc);
        gbc.gridwidth = 1;

        JComboBox<String> actionCombo = new JComboBox<>(new String[]{"Borrow", "Reserve"});
        actionCombo.setFont(MAIN_FONT);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Student", "Teacher", "Staff", "Administration", "Outside Institution", "Corporation", "Individual (3rd Party)"});
        typeCombo.setFont(MAIN_FONT);
        JTextField nameF = new RoundTextField(15);
        JTextField phoneF = new RoundTextField(15);
        JTextField emailF = new RoundTextField(15);

        JTextField deadlineDisplayField = new RoundTextField(18);
        deadlineDisplayField.setEditable(false);
        ZonedDateTime defaultManilaTime = ZonedDateTime.now(MANILA_ZONE).plusDays(7);
        deadlineDisplayField.setText(defaultManilaTime.format(DATE_TIME_FORMATTER));

        JButton setDeadlineB = new RoundButton("📅 Select Date & Time", SLATE_BLUE);
        setDeadlineB.setPreferredSize(new Dimension(160, 32));
        setDeadlineB.addActionListener(evt -> {
            UnifiedDateTimePicker picker = new UnifiedDateTimePicker(this, deadlineDisplayField.getText());
            picker.setVisible(true);
            if (picker.getSelectedDateTime() != null) {
                deadlineDisplayField.setText(picker.getSelectedDateTime());
            }
        });

        JPanel dateContainerPanel = new JPanel(new BorderLayout(8, 0));
        dateContainerPanel.setOpaque(false);
        dateContainerPanel.add(deadlineDisplayField, BorderLayout.CENTER);
        dateContainerPanel.add(setDeadlineB, BorderLayout.EAST);

        gbc.gridx = 0; gbc.gridy = 1; rightPanel.add(new JLabel("Action:"), gbc);
        gbc.gridx = 1; rightPanel.add(actionCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 2; rightPanel.add(new JLabel("User Type:"), gbc);
        gbc.gridx = 1; rightPanel.add(typeCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 3; rightPanel.add(new JLabel("Full Name: *"), gbc);
        gbc.gridx = 1; rightPanel.add(nameF, gbc);
        gbc.gridx = 0; gbc.gridy = 4; rightPanel.add(new JLabel("Contact: *"), gbc);
        gbc.gridx = 1; rightPanel.add(phoneF, gbc);
        gbc.gridx = 0; gbc.gridy = 5; rightPanel.add(new JLabel("Email: *"), gbc);
        gbc.gridx = 1; rightPanel.add(emailF, gbc);
        gbc.gridx = 0; gbc.gridy = 6; rightPanel.add(new JLabel("Return Deadline:"), gbc);
        gbc.gridx = 1; rightPanel.add(dateContainerPanel, gbc);

        // Spacer
        gbc.gridx = 0; gbc.gridy = 7; gbc.weighty = 1.0;
        rightPanel.add(Box.createVerticalGlue(), gbc);
        gbc.weighty = 0;

        // Submit button
        JButton submitBtn = new RoundButton("✓ CONFIRM TRANSACTION", new Color(46, 204, 113));
        submitBtn.setPreferredSize(new Dimension(250, 42));
        submitBtn.setFont(new Font("Segoe UI Bold", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        rightPanel.add(submitBtn, gbc);

        // === ASSEMBLE ===
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(PURE_WHITE);
        centerPanel.add(leftPanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(centerPanel, BorderLayout.CENTER);

        // Submit action
        submitBtn.addActionListener(e -> {
            List<String> selectedIds = new ArrayList<>();
            List<String> selectedNames = new ArrayList<>();

            for (int i = 0; i < itemModel.getRowCount(); i++) {
                Boolean checked = (Boolean) itemModel.getValueAt(i, 0);
                if (checked != null && checked) {
                    selectedIds.add(itemModel.getValueAt(i, 1).toString());
                    selectedNames.add(itemModel.getValueAt(i, 2).toString());
                }
            }

            if (selectedIds.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "No items selected.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            dialog.dispose();
            processMultiTransaction(selectedIds, selectedNames, nameF, phoneF, emailF, actionCombo, typeCombo, deadlineDisplayField);
        });

        dialog.setVisible(true);
    }
private void processMultiTransaction(List<String> selectedIds, List<String> selectedNames,
                                         JTextField nameF, JTextField phoneF, JTextField emailF,
                                         JComboBox<String> actionCombo, JComboBox<String> typeCombo,
                                         JTextField deadlineDisplayField) {
        String nameValue = nameF.getText().trim();
        String phoneValue = phoneF.getText().trim();
        String emailValue = emailF.getText().trim();

        if (nameValue.isEmpty() || phoneValue.isEmpty() || emailValue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields (Name, Contact, Email).", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!showTermsAndAgreements()) {
            return;
        }

        String actionType = actionCombo.getSelectedItem().toString();
        String finalStatus = "Borrow".equals(actionType) ? "Borrowed" : "Reserved";
        String userType = (String) typeCombo.getSelectedItem();
        String deadline = deadlineDisplayField.getText();
        ZonedDateTime nowInManila = ZonedDateTime.now(MANILA_ZONE);

        int successCount = 0;
        try (Connection c = connect()) {
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            for (int i = 0; i < selectedIds.size(); i++) {
                String itemId = selectedIds.get(i);
                String itemName = selectedNames.get(i);

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE inventory SET status=?, borrower=?, type=?, phone=?, email=?, date_logged=?, deadline=? WHERE id=?")) {
                    ps.setString(1, finalStatus);
                    ps.setString(2, nameValue);
                    ps.setString(3, userType);
                    ps.setString(4, phoneValue);
                    ps.setString(5, emailValue);
                    ps.setString(6, nowInManila.format(DATE_TIME_FORMATTER));
                    ps.setString(7, deadline);
                    ps.setString(8, itemId);
                    ps.executeUpdate();
                    successCount++;
                }

                recordLog(itemId, itemName, nameValue, phoneValue, emailValue, 
                         finalStatus.toUpperCase(), 1);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error processing items: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
        JOptionPane.showMessageDialog(this, 
            "Successfully " + finalStatus.toLowerCase() + " " + successCount + " item(s)!\n\n" +
            "Borrower: " + nameValue + "\n" +
            "Deadline: " + deadline,
            "Transaction Complete", JOptionPane.INFORMATION_MESSAGE);
    }

private static class ItemInfo {
        String id, name, groupName;
        ItemInfo(String id, String name, String groupName) {
            this.id = id; this.name = name; this.groupName = groupName;
        }
    }

    private void handleClearLogHistory() {
        String pin = JOptionPane.showInputDialog(this, "Enter Administrative PIN to clear Log Book History:", "Admin Authorization", JOptionPane.WARNING_MESSAGE);
        if (ADMIN_PIN.equals(pin)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently clear the log history?\n" +
                "NOTE: Active borrower strike counts and reputation data will NOT be deleted.",
                "Clear History Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection c = connect(); Statement s = c.createStatement()) {
                    s.executeUpdate("TRUNCATE TABLE transaction_logs");
                    loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                    JOptionPane.showMessageDialog(this, "Transaction logs cleared! (Reputation profiles preserved)");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error wiping log history: " + ex.getMessage());
                }
            }
        } else if (pin != null) {
            JOptionPane.showMessageDialog(this, "Invalid PIN. Access Denied", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    // ==================== PAYMENT SYSTEM ====================
    private JPanel createPaymentPanel() {
        JPanel panel = new GlassPanel(15, new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PURE_WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("💰 PAYMENT MANAGEMENT");
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
        titleLabel.setForeground(SLATE_BLUE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setOpaque(false);
        JTextField paySearchF = new RoundTextField(15);
        JButton searchPayBtn = new RoundButton("SEARCH", SLATE_BLUE);
        JButton addPayBtn = new RoundButton("+ ADD PAYMENT", new Color(46, 204, 113));

        searchPayBtn.addActionListener(e -> loadPaymentData(paySearchF.getText().trim()));
        addPayBtn.addActionListener(e -> showAddPaymentDialog());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(paySearchF);
        searchPanel.add(searchPayBtn);
        searchPanel.add(addPayBtn);
        headerPanel.add(searchPanel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        paymentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = paymentTable.rowAtPoint(e.getPoint());
                int col = paymentTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 8) {
                    String paymentId = paymentModel.getValueAt(row, 0).toString();
                    showPaymentActionDialog(paymentId);
                }
            }
        });

        return panel;
    }

    private void loadPaymentData(String filter) {
        paymentModel.setRowCount(0);
        try (Connection c = connect()) {
            if (c == null) return;
            String sql = "SELECT * FROM payments WHERE borrower LIKE ? OR item_name LIKE ? ORDER BY payment_id DESC";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, "%" + filter + "%");
                ps.setString(2, "%" + filter + "%");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    double total = rs.getDouble("total_amount");
                    double paid = rs.getDouble("amount_paid");
                    double balance = total - paid;
                    String status = rs.getString("status");
                    String plan = rs.getString("payment_plan");

                    paymentModel.addRow(new Object[]{
                        rs.getInt("payment_id"),
                        rs.getString("borrower"),
                        rs.getString("item_name"),
                        String.format("₱%,.2f", total),
                        String.format("₱%,.2f", paid),
                        String.format("₱%,.2f", balance),
                        status,
                        plan,
                        "MANAGE"
                    });
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showAddPaymentDialog() {
        List<String[]> eligibleItems = new ArrayList<>();
        try (Connection c = connect()) {
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT id, name, borrower, status FROM inventory WHERE status IN ('Overdue', 'Missing', 'Damaged')")) {
                while (rs.next()) {
                    eligibleItems.add(new String[]{rs.getString("id"), rs.getString("name"), rs.getString("borrower"), rs.getString("status")});
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (eligibleItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No overdue, missing, or damaged items requiring payment.");
            return;
        }

        JComboBox<String> itemCombo = new JComboBox<>();
        for (String[] item : eligibleItems) {
            String displayBorrower = (item[2] != null && !item[2].isEmpty()) ? item[2] : "[No Borrower]";
            itemCombo.addItem(item[0] + " - " + item[1] + " (" + displayBorrower + ") [" + item[3] + "]");
        }

        JTextField amountF = new RoundTextField(15);
        JTextField borrowerF = new RoundTextField(15);
        JComboBox<String> planCombo = new JComboBox<>(new String[]{"Full Payment", "Monthly (3 months)", "Monthly (6 months)", "Monthly (12 months)"});
        JTextArea notesArea = new JTextArea(3, 20);
        notesArea.setLineWrap(true);
        notesArea.setFont(MAIN_FONT);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        form.setBorder(new EmptyBorder(15, 15, 15, 15));
        form.add(new JLabel("Item:")); form.add(itemCombo);
        form.add(new JLabel("Total Amount (₱): *")); form.add(amountF);
        form.add(new JLabel("Borrower Name: *")); form.add(borrowerF);
        form.add(new JLabel("Payment Plan:")); form.add(planCombo);
        form.add(new JLabel("Notes:")); form.add(new JScrollPane(notesArea));

        int result = JOptionPane.showConfirmDialog(this, form, "Add Payment Record", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String amountStr = amountF.getText().trim();
            String borrowerInput = borrowerF.getText().trim();
            if (amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Amount is required.");
                return;
            }
            if (borrowerInput.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Borrower name is required.");
                return;
            }

            try {
                double totalAmount = Double.parseDouble(amountStr);
                String selected = itemCombo.getSelectedItem().toString();
                String itemId = selected.substring(0, selected.indexOf(" - "));
                String itemName = selected.substring(selected.indexOf(" - ") + 3, selected.indexOf(" ("));
                String borrower = borrowerInput;
                String plan = planCombo.getSelectedItem().toString();

                double monthlyPayment = 0;
                if (plan.contains("3")) monthlyPayment = totalAmount / 3;
                else if (plan.contains("6")) monthlyPayment = totalAmount / 6;
                else if (plan.contains("12")) monthlyPayment = totalAmount / 12;

                ZonedDateTime now = ZonedDateTime.now(MANILA_ZONE);
                String nowStr = now.format(DATE_TIME_FORMATTER);
                String nextDue = now.plusMonths(1).format(DATE_TIME_FORMATTER);

                try (Connection c = connect();
                     PreparedStatement ps = c.prepareStatement(
                         "INSERT INTO payments (borrower, item_id, item_name, total_amount, amount_paid, monthly_payment, payment_plan, status, created_date, next_due_date) VALUES (?,?,?,?,?,?,?,?,?,?)")) {
                    ps.setString(1, borrower);
                    ps.setString(2, itemId);
                    ps.setString(3, itemName);
                    ps.setDouble(4, totalAmount);
                    ps.setDouble(5, 0);
                    ps.setDouble(6, monthlyPayment);
                    ps.setString(7, plan);
                    ps.setString(8, "Pending");
                    ps.setString(9, nowStr);
                    ps.setString(10, nextDue);
                    ps.executeUpdate();

                    loadPaymentData("");
                    JOptionPane.showMessageDialog(this, "Payment record created successfully!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount entered.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void showPaymentActionDialog(String paymentId) {
        Object[] options = {"💵 Make Payment", "📋 View History", "✏ Edit Plan", "🗑 Delete", "Close"};
        int choice = JOptionPane.showOptionDialog(this, 
            "Manage Payment ID: " + paymentId, 
            "Payment Management", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        if (choice == 0) makePayment(paymentId);
        else if (choice == 1) viewPaymentHistory(paymentId);
        else if (choice == 2) editPaymentPlan(paymentId);
        else if (choice == 3) deletePayment(paymentId);
    }

    private void makePayment(String paymentId) {
        JTextField amountF = new RoundTextField(15);
        JTextArea notesArea = new JTextArea(2, 20);
        notesArea.setLineWrap(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(15, 15, 15, 15));
        form.add(new JLabel("Payment Amount (₱): *")); form.add(amountF);
        form.add(new JLabel("Notes:")); form.add(new JScrollPane(notesArea));

        int result = JOptionPane.showConfirmDialog(this, form, "Make Payment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountF.getText().trim());
                ZonedDateTime now = ZonedDateTime.now(MANILA_ZONE);
                String nowStr = now.format(DATE_TIME_FORMATTER);
                String nextDue = now.plusMonths(1).format(DATE_TIME_FORMATTER);

                try (Connection c = connect()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE payments SET amount_paid = amount_paid + ?, last_payment_date = ?, next_due_date = ?, status = CASE WHEN (amount_paid + ?) >= total_amount THEN 'Paid' ELSE 'Pending' END WHERE payment_id = ?")) {
                        ps.setDouble(1, amount);
                        ps.setString(2, nowStr);
                        ps.setString(3, nextDue);
                        ps.setDouble(4, amount);
                        ps.setInt(5, Integer.parseInt(paymentId));
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO payment_history (payment_id, amount, payment_date, notes) VALUES (?,?,?,?)")) {
                        ps.setInt(1, Integer.parseInt(paymentId));
                        ps.setDouble(2, amount);
                        ps.setString(3, nowStr);
                        ps.setString(4, notesArea.getText());
                        ps.executeUpdate();
                    }

                    loadPaymentData("");
                    JOptionPane.showMessageDialog(this, "Payment of ₱" + String.format("%,.2f", amount) + " recorded successfully!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void viewPaymentHistory(String paymentId) {
        DefaultTableModel historyModel = new DefaultTableModel(new String[]{"Date", "Amount", "Notes"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM payment_history WHERE payment_id = ? ORDER BY history_id DESC")) {
            ps.setInt(1, Integer.parseInt(paymentId));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                historyModel.addRow(new Object[]{
                    rs.getString("payment_date"),
                    "₱" + String.format("%,.2f", rs.getDouble("amount")),
                    rs.getString("notes") != null ? rs.getString("notes") : ""
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JTable historyTable = createStyledTable(historyModel);
        JDialog dialog = new JDialog(this, "Payment History - ID " + paymentId, true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.add(new JScrollPane(historyTable));
        dialog.setVisible(true);
    }

    private void editPaymentPlan(String paymentId) {
        JComboBox<String> planCombo = new JComboBox<>(new String[]{"Full Payment", "Monthly (3 months)", "Monthly (6 months)", "Monthly (12 months)"});

        int result = JOptionPane.showConfirmDialog(this, planCombo, "Change Payment Plan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try (Connection c = connect();
                 PreparedStatement ps = c.prepareStatement("UPDATE payments SET payment_plan = ? WHERE payment_id = ?")) {
                ps.setString(1, planCombo.getSelectedItem().toString());
                ps.setInt(2, Integer.parseInt(paymentId));
                ps.executeUpdate();
                loadPaymentData("");
                JOptionPane.showMessageDialog(this, "Payment plan updated!");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void deletePayment(String paymentId) {
        String pin = JOptionPane.showInputDialog(this, "Enter Administrative PIN:", "Admin Authorization", JOptionPane.WARNING_MESSAGE);
        if (ADMIN_PIN.equals(pin)) {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete payment record " + paymentId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection c = connect();
                     PreparedStatement ps = c.prepareStatement("DELETE FROM payments WHERE payment_id = ?")) {
                    ps.setInt(1, Integer.parseInt(paymentId));
                    ps.executeUpdate();
                    loadPaymentData("");
                    JOptionPane.showMessageDialog(this, "Payment record deleted.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private void handleDeleteItem(String id) {
        // Strip virtual ID suffix for old-format quantity items
        String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;

        String pin = JOptionPane.showInputDialog(this, "Enter Administrative PIN to delete item:", "Admin Authorization", JOptionPane.WARNING_MESSAGE);
        if (pin == null) return;
        if (!ADMIN_PIN.equals(pin)) {
            JOptionPane.showMessageDialog(this, "Invalid PIN. Access Denied.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Permanently delete item [" + realId + "] from inventory?\nThis cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM inventory WHERE id=?")) {
                ps.setString(1, realId);
                ps.executeUpdate();
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                JOptionPane.showMessageDialog(this, "Item " + id + " deleted.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Delete error: " + ex.getMessage());
            }
        }
    }

    private void recordLog(String itemId, String itemName, String borrower, String phone, String email, String action, int qty) {
        try (Connection c = connect()) {
            if (c == null) return;

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO transaction_logs (item_id, item_name, borrower, phone, email, action_type, quantity, timestamp) VALUES (?,?,?,?,?,?,?,?)")) {
                ps.setString(1, itemId);
                ps.setString(2, itemName);
                ps.setString(3, borrower);
                ps.setString(4, phone);
                ps.setString(5, email);
                ps.setString(6, action);
                ps.setInt(7, qty);
                ps.setString(8, ZonedDateTime.now(MANILA_ZONE).format(DATE_TIME_FORMATTER));
                ps.executeUpdate();
            }

            if (action.contains("OVERDUE") || action.contains("MISSING")) {
                String cleanName = borrower.trim().toLowerCase();
                if (!cleanName.isEmpty()) {
                    try (PreparedStatement testPs = c.prepareStatement("SELECT strike_count FROM borrower_reputation WHERE LOWER(borrower)=?")) {
                        testPs.setString(1, cleanName);
                        ResultSet trs = testPs.executeQuery();
                        if (trs.next()) {
                            try (PreparedStatement updPs = c.prepareStatement("UPDATE borrower_reputation SET strike_count=strike_count+1 WHERE LOWER(borrower)=?")) {
                                updPs.setString(1, cleanName);
                                updPs.executeUpdate();
                            }
                        } else {
                            try (PreparedStatement insPs = c.prepareStatement("INSERT INTO borrower_reputation (borrower, strike_count) VALUES (?, 1)")) {
                                insPs.setString(1, borrower.trim());
                                insPs.executeUpdate();
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void startOverdueDetectionScheduler() {
        overdueDetectorTimer = new javax.swing.Timer(5000, e -> {
            boolean recordsUpdated = false;
            ZonedDateTime nowManila = ZonedDateTime.now(MANILA_ZONE);
            LocalDateTime currentLocalTime = nowManila.toLocalDateTime();

            try (Connection c = connect()) {
                if (c == null) return;

                Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT id, name, borrower, phone, email, status, deadline FROM inventory WHERE status IN ('Borrowed', 'Overdue')");

                while (rs.next()) {
                    String id = rs.getString("id");
                    String name = rs.getString("name");
                    String bUser = rs.getString("borrower");
                    String phone = rs.getString("phone");
                    String email = rs.getString("email");
                    String status = rs.getString("status");
                    String deadlineStr = rs.getString("deadline");

                    if (deadlineStr == null || deadlineStr.trim().isEmpty()) {
                        continue;
                    }

                    try {
                        LocalDateTime deadline = LocalDateTime.parse(deadlineStr.trim(), DATE_TIME_FORMATTER);

                        if (currentLocalTime.isAfter(deadline)) {
                            long hoursOverdue = ChronoUnit.HOURS.between(deadline, currentLocalTime);

                            if (hoursOverdue >= HOURS_UNTIL_MISSING) {
                                if (!"Missing".equals(status)) {
                                    try (PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status='Missing' WHERE id=?")) {
                                        ps.setString(1, id);
                                        ps.executeUpdate();
                                        recordLog(id, name, bUser, phone, email, "AUTO-MISSING EXPIRED", 1);
                                        recordsUpdated = true;
                                    }
                                }
                            } else if ("Borrowed".equals(status)) {
                                try (PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status='Overdue' WHERE id=?")) {
                                    ps.setString(1, id);
                                    ps.executeUpdate();
                                    recordLog(id, name, bUser, phone, email, "AUTO-OVERDUE EXPIRED", 1);
                                    recordsUpdated = true;
                                }
                            }
                        }
                    } catch (java.time.format.DateTimeParseException ex) {
                        System.out.println("Skipping item ID " + id + " due to bad date format: '" + deadlineStr + "'");
                    }
                }

                if (recordsUpdated) {
                    loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        overdueDetectorTimer.start();
    }

    private void handleTransaction(String id) {
        
        String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;

        JComboBox<String> sB = new JComboBox<>(new String[]{"Borrow", "Reserve", "Missing", "Under Inspection"});
        JComboBox<String> tB = new JComboBox<>(new String[]{"Student", "Teacher", "Staff", "Administration", "Outside Institution", "Corporation", "Individual (3rd Party)"});
        JTextField nF = new RoundTextField(15);
        JTextField pF = new RoundTextField(15);
        JTextField eF = new RoundTextField(15);

        String itemName = "";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT name FROM inventory WHERE id=?")) {
            ps.setString(1, realId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                itemName = rs.getString("name");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JTextField deadlineDisplayField = new RoundTextField(18);
        deadlineDisplayField.setEditable(false);
        ZonedDateTime defaultManilaTime = ZonedDateTime.now(MANILA_ZONE).plusDays(7);
        deadlineDisplayField.setText(defaultManilaTime.format(DATE_TIME_FORMATTER));

        JButton setDeadlineB = new RoundButton("Select Date & Time", SLATE_BLUE);
        setDeadlineB.addActionListener(evt -> {
            UnifiedDateTimePicker picker = new UnifiedDateTimePicker(this, deadlineDisplayField.getText());
            picker.setVisible(true);
            if (picker.getSelectedDateTime() != null) {
                deadlineDisplayField.setText(picker.getSelectedDateTime());
            }
        });

        JPanel dateContainerPanel = new JPanel(new BorderLayout(5, 0));
        dateContainerPanel.setOpaque(false);
        dateContainerPanel.add(deadlineDisplayField, BorderLayout.CENTER);
        dateContainerPanel.add(setDeadlineB, BorderLayout.EAST);

        JPanel p = new JPanel(new GridLayout(0, 1, 2, 6));
        p.add(new JLabel("ACTION STATUS:")); p.add(sB);
        p.add(new JLabel("USER CATEGORY:")); p.add(tB);
        p.add(new JLabel("FULL NAME / ENTITY: *")); p.add(nF);
        p.add(new JLabel("CONTACT NUMBER: *")); p.add(pF);
        p.add(new JLabel("EMAIL ADDRESS: *")); p.add(eF);
        p.add(new JLabel("CHOOSE RETURN DEADLINE (DATE & TIME):")); p.add(dateContainerPanel);

        while (true) {
            int option = JOptionPane.showConfirmDialog(this, p, "NEW TRANSACTION - " + realId, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (option == JOptionPane.OK_OPTION) {
                String nameValue = nF.getText().trim();
                String phoneValue = pF.getText().trim();
                String emailValue = eF.getText().trim();

                if (nameValue.isEmpty() || phoneValue.isEmpty() || emailValue.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Validation Error:\nPlease fill out all required fields.", "Missing Information", JOptionPane.WARNING_MESSAGE);
                    continue;
                }

                if (showTermsAndAgreements()) {
                    try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status=?, borrower=?, type=?, phone=?, email=?, date_logged=?, deadline=? WHERE id=?")) {

                        String statusSelection = sB.getSelectedItem().toString();
                        String finalStatus = "Borrow".equals(statusSelection) ? "Borrowed" : statusSelection;

                        ps.setString(1, finalStatus);
                        ps.setString(2, nameValue);
                        ps.setString(3, (String) tB.getSelectedItem());
                        ps.setString(4, phoneValue);
                        ps.setString(5, emailValue);

                        ZonedDateTime nowInManila = ZonedDateTime.now(MANILA_ZONE);
                        ps.setString(6, nowInManila.format(DATE_TIME_FORMATTER));
                        ps.setString(7, deadlineDisplayField.getText());
                        ps.setString(8, realId);

                        ps.executeUpdate();

                        recordLog(realId, itemName, nameValue, phoneValue, emailValue, finalStatus.toUpperCase(), 1);
                        loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                        break;
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        break;
                    }
                } else {
                    break;
                }
            } else {
                break;
            }
        }
    }

    private boolean showTermsAndAgreements() {
        JDialog termsDialog = new JDialog(this, "📋 TERMS & CONDITIONS", true);
        termsDialog.setSize(650, 650);
        termsDialog.setLocationRelativeTo(this);
        termsDialog.setLayout(new BorderLayout(0, 0));
        termsDialog.getContentPane().setBackground(PURE_WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(SLATE_BLUE);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel headerTitle = new JLabel("📋  TERMS & CONDITIONS");
        headerTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 22));
        headerTitle.setForeground(PURE_WHITE);

        JLabel headerSub = new JLabel("Please read carefully before proceeding with the transaction");
        headerSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        headerSub.setForeground(new Color(180, 190, 200));

        JPanel headerText = new JPanel(new GridLayout(2, 1, 5, 0));
        headerText.setOpaque(false);
        headerText.add(headerTitle);
        headerText.add(headerSub);
        headerPanel.add(headerText, BorderLayout.WEST);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(PURE_WHITE);
        contentPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        contentPanel.add(createTermsSection("I. FINANCIAL RESPONSIBILITY", 
            "The borrower assumes full financial liability for any loss, theft, or damage to the equipment during the borrowing period. Replacement costs will be assessed at full market value."));
        contentPanel.add(Box.createVerticalStrut(20));

        contentPanel.add(createTermsSection("II. RETURN POLICY", 
            "All equipment must be returned by the specified deadline. Late returns will incur penalty fees and may result in account restrictions. Extensions must be requested at least 24 hours before the deadline."));
        contentPanel.add(Box.createVerticalStrut(20));

        contentPanel.add(createTermsSection("III. AUTHORIZED USAGE", 
            "Equipment is for authorized institutional use only. Transferring equipment to third parties is strictly prohibited. The borrower is responsible for proper handling and safe operation."));
        contentPanel.add(Box.createVerticalStrut(20));

        contentPanel.add(createTermsSection("IV. REPUTATION SYSTEM", 
            "Overdue returns and missing equipment will result in strikes on your borrower profile. Accumulating strikes may lead to borrowing privileges being suspended or revoked."));
        contentPanel.add(Box.createVerticalStrut(20));

        contentPanel.add(createTermsSection("V. AGREEMENT", 
            "By clicking 'I AGREE' below, you acknowledge that you have read, understood, and agree to be bound by all terms and conditions stated above."));

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(PURE_WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 225, 230)));

        final boolean[] accepted = {false};

        JButton agreeBtn = new JButton("✓  I AGREE — PROCEED");
        agreeBtn.setFont(new Font("Segoe UI Bold", Font.PLAIN, 14));
        agreeBtn.setBackground(new Color(46, 204, 113));
        agreeBtn.setForeground(PURE_WHITE);
        agreeBtn.setFocusPainted(false);
        agreeBtn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        agreeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        agreeBtn.addActionListener(e -> {
            accepted[0] = true;
            termsDialog.dispose();
        });

        JButton declineBtn = new JButton("✕  I DECLINE — CANCEL");
        declineBtn.setFont(new Font("Segoe UI Bold", Font.PLAIN, 14));
        declineBtn.setBackground(new Color(192, 57, 43));
        declineBtn.setForeground(PURE_WHITE);
        declineBtn.setFocusPainted(false);
        declineBtn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        declineBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        declineBtn.addActionListener(e -> {
            accepted[0] = false;
            termsDialog.dispose();
        });

        bottomPanel.add(declineBtn);
        bottomPanel.add(agreeBtn);

        termsDialog.add(headerPanel, BorderLayout.NORTH);
        termsDialog.add(scrollPane, BorderLayout.CENTER);
        termsDialog.add(bottomPanel, BorderLayout.SOUTH);
        termsDialog.setVisible(true);

        return accepted[0];
    }

    private JPanel createTermsSection(String title, String body) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(PURE_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, SLATE_BLUE),
            BorderFactory.createEmptyBorder(10, 15, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Bold", Font.PLAIN, 14));
        titleLabel.setForeground(SLATE_BLUE);

        JTextArea bodyArea = new JTextArea(body);
        bodyArea.setEditable(false);
        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bodyArea.setForeground(TEXT_DARK);
        bodyArea.setBackground(PURE_WHITE);
        bodyArea.setBorder(null);
        bodyArea.setRows(3);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(bodyArea, BorderLayout.CENTER);
        return panel;
    }

    private void handleTimeExtension(String id) {
        String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;
        String currentDeadline = "";
        String itemName = "";
        String bUser = "";
        String phone = "";
        String email = "";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT name, deadline, borrower, phone, email FROM inventory WHERE id=?")) {
            ps.setString(1, realId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                itemName = rs.getString("name");
                currentDeadline = rs.getString("deadline");
                bUser = rs.getString("borrower");
                phone = rs.getString("phone");
                email = rs.getString("email");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        JTextField deadlineDisplayField = new RoundTextField(18);
        deadlineDisplayField.setEditable(false);
        deadlineDisplayField.setText(currentDeadline);

        JButton setDeadlineB = new RoundButton("Choose New Return Date/Time", SLATE_BLUE);
        setDeadlineB.addActionListener(evt -> {
            UnifiedDateTimePicker picker = new UnifiedDateTimePicker(this, deadlineDisplayField.getText());
            picker.setVisible(true);
            if (picker.getSelectedDateTime() != null) {
                deadlineDisplayField.setText(picker.getSelectedDateTime());
            }
        });

        JPanel dateContainerPanel = new JPanel(new BorderLayout(5, 0));
        dateContainerPanel.setOpaque(false);
        dateContainerPanel.add(deadlineDisplayField, BorderLayout.CENTER);
        dateContainerPanel.add(setDeadlineB, BorderLayout.EAST);

        JPanel extensionForm = new JPanel(new GridLayout(0, 1, 2, 8));
        extensionForm.add(new JLabel("CURRENT DEADLINE: " + currentDeadline));
        extensionForm.add(new JLabel("CHOOSE EXTENDED RETURN DEADLINE:"));
        extensionForm.add(dateContainerPanel);

        int result = JOptionPane.showConfirmDialog(this, extensionForm, "EXTEND BORROW TIME - " + realId, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String newDeadline = deadlineDisplayField.getText();

            ZonedDateTime nowManila = ZonedDateTime.now(MANILA_ZONE);
            LocalDateTime currentLocalTime = nowManila.toLocalDateTime();
            String determinedStatus = "Borrowed";

            try {
                LocalDateTime targetDeadline = LocalDateTime.parse(newDeadline, DATE_TIME_FORMATTER);
                if (currentLocalTime.isAfter(targetDeadline)) {
                    long hoursOverdue = ChronoUnit.HOURS.between(targetDeadline, currentLocalTime);
                    determinedStatus = (hoursOverdue >= HOURS_UNTIL_MISSING) ? "Missing" : "Overdue";
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("UPDATE inventory SET deadline=?, status=? WHERE id=?")) {
                ps.setString(1, newDeadline);
                ps.setString(2, determinedStatus);
                ps.setString(3, realId);
                ps.executeUpdate();

                recordLog(realId, itemName, bUser, phone, email, "EXTENDED RETURN TIME", 1);
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                JOptionPane.showMessageDialog(this, "Success: Return deadline extended to " + newDeadline);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to extend borrow time: " + ex.getMessage());
            }
        }
    }

    private void handleBorrowedAction(String id) {
        Object[] opts = {"Return Asset", "Extend Borrow Time", "Mark Overdue Manually", "Mark Missing", "Mark as Damaged Item", "Send to Inspection", "Close"};
        int ch = JOptionPane.showOptionDialog(this, "MANAGE BORROWED ASSET: " + id, "BORROWED MANAGEMENT", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (ch == 0) updateStatusWithLog(id, "Available", "RETURNED ASSET");
        else if (ch == 1) handleTimeExtension(id);
        else if (ch == 2) updateStatusWithLog(id, "Overdue", "MARKED OVERDUE MANUAL");
        else if (ch == 3) updateStatusWithLog(id, "Missing", "MARKED MISSING MANUAL");
        else if (ch == 4) markAsDamaged(id);
        else if (ch == 5) sendToInspection(id);
    }

    private void markAsDamaged(String id) {
        String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;
        String itemName = "", bUser = "", phone = "", email = "";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT name, borrower, phone, email FROM inventory WHERE id=?")) {
            ps.setString(1, realId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                itemName = rs.getString("name");
                bUser = rs.getString("borrower");
                phone = rs.getString("phone");
                email = rs.getString("email");
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        JTextArea damageDesc = new JTextArea(3, 25);
        damageDesc.setLineWrap(true);
        damageDesc.setWrapStyleWord(true);
        damageDesc.setFont(MAIN_FONT);
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Describe the damage:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(damageDesc), BorderLayout.CENTER);
        int result = JOptionPane.showConfirmDialog(this, panel, "Mark as Damaged - " + realId, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String description = damageDesc.getText().trim();
            String damageNote = description.isEmpty() ? "DAMAGED" : "DAMAGED: " + description;
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status='Damaged' WHERE id=?")) {
                ps.setString(1, realId);
                ps.executeUpdate();
                recordLog(realId, itemName, bUser, phone, email, damageNote, 1);
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                JOptionPane.showMessageDialog(this, "Item " + realId + " marked as damaged.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void sendToInspection(String id) {
        String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;
        String itemName = "", bUser = "", phone = "", email = "";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT name, borrower, phone, email FROM inventory WHERE id=?")) {
            ps.setString(1, realId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                itemName = rs.getString("name");
                bUser = rs.getString("borrower");
                phone = rs.getString("phone");
                email = rs.getString("email");
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        
        JTextArea inspectionNotes = new JTextArea(3, 25);
        inspectionNotes.setLineWrap(true);
        inspectionNotes.setWrapStyleWord(true);
        inspectionNotes.setFont(MAIN_FONT);
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Inspection notes (optional):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(inspectionNotes), BorderLayout.CENTER);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Send to Inspection - " + realId, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String notes = inspectionNotes.getText().trim();
            String logAction = notes.isEmpty() ? "SENT TO INSPECTION" : "SENT TO INSPECTION: " + notes;
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status='Under Inspection' WHERE id=?")) {
                ps.setString(1, realId);
                ps.executeUpdate();
                recordLog(realId, itemName, bUser, phone, email, logAction, 1);
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                JOptionPane.showMessageDialog(this, "Item " + realId + " sent to inspection.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void handleDamagedAction(String id) {
        Object[] opts = {"Repair & Return to Available", "Send to Inspection", "Delete Item", "Close"};
        int ch = JOptionPane.showOptionDialog(this, "MANAGE DAMAGED ASSET: " + id, "DAMAGED MANAGEMENT", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (ch == 0) {
            String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;
            String itemName = "", bUser = "", phone = "", email = "";
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT name, borrower, phone, email FROM inventory WHERE id=?")) {
                ps.setString(1, realId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    itemName = rs.getString("name");
                    bUser = rs.getString("borrower");
                    phone = rs.getString("phone");
                    email = rs.getString("email");
                }
            } catch (Exception ex) { ex.printStackTrace(); }
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status='Available', borrower='', type='', phone='', email='', date_logged='', deadline='' WHERE id=?")) {
                ps.setString(1, realId);
                ps.executeUpdate();
                recordLog(realId, itemName, bUser, phone, email, "REPAIRED & RETURNED TO AVAILABLE", 1);
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                JOptionPane.showMessageDialog(this, "Item " + realId + " repaired and returned to available.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else if (ch == 1) {
            sendToInspection(id);
        } else if (ch == 2) {
            handleDeleteItem(id);
        }
    }

    private void handleInspectionAction(String id) {
        Object[] opts = {"Pass Inspection - Return to Available", "Fail Inspection - Mark Damaged", "Return to Borrowed", "Delete Item", "Close"};
        int ch = JOptionPane.showOptionDialog(this, "MANAGE INSPECTION ASSET: " + id, "INSPECTION MANAGEMENT", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (ch == 0) {
            String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;
            String itemName = "", bUser = "", phone = "", email = "";
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("SELECT name, borrower, phone, email FROM inventory WHERE id=?")) {
                ps.setString(1, realId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    itemName = rs.getString("name");
                    bUser = rs.getString("borrower");
                    phone = rs.getString("phone");
                    email = rs.getString("email");
                }
            } catch (Exception ex) { ex.printStackTrace(); }
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status='Available', borrower='', type='', phone='', email='', date_logged='', deadline='' WHERE id=?")) {
                ps.setString(1, realId);
                ps.executeUpdate();
                recordLog(realId, itemName, bUser, phone, email, "PASSED INSPECTION - RETURNED TO AVAILABLE", 1);
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
                JOptionPane.showMessageDialog(this, "Item " + realId + " passed inspection and returned to available.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else if (ch == 1) {
            markAsDamaged(id);
        } else if (ch == 2) {
            updateStatusWithLog(id, "Borrowed", "RETURNED TO BORROWED FROM INSPECTION");
        } else if (ch == 3) {
            handleDeleteItem(id);
        }
    }

    private void handleReservedAction(String id) {
        Object[] opts = {"Issue Item (Picked Up)", "Cancel Reservation", "Close"};
        int ch = JOptionPane.showOptionDialog(this, "MANAGE RESERVATION: " + id, "RESERVATION MANAGEMENT", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (ch == 0 && showTermsAndAgreements()) {
            try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status='Borrowed' WHERE id=?")) {
                ps.setString(1, id);
                ps.executeUpdate();

                try (PreparedStatement detailPs = c.prepareStatement("SELECT name, borrower, phone, email FROM inventory WHERE id=?")) {
                    detailPs.setString(1, id);
                    ResultSet rs = detailPs.executeQuery();
                    if (rs.next()) {
                        recordLog(id, rs.getString("name"), rs.getString("borrower"), rs.getString("phone"), rs.getString("email"), "RESERVATION PICKED UP", 1);
                    }
                }
                loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (ch == 1) {
            updateStatusWithLog(id, "Available", "CANCELLED RESERVATION");
        }
    }

    private void handleOverdueMissingAction(String id) {
        Object[] opts = {"Return Asset", "Extend Borrow Time", "Declare Missing", "Reset to Borrowed", "Send to Inspection", "Close"};
        int ch = JOptionPane.showOptionDialog(this, "MANAGE EXPIRING/MISSING ASSET: " + id, "OVERDUE / MISSING MANAGEMENT", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (ch == 0) updateStatusWithLog(id, "Available", "RETURNED ASSET");
        else if (ch == 1) handleTimeExtension(id);
        else if (ch == 2) updateStatusWithLog(id, "Missing", "MARKED MISSING MANUAL");
        else if (ch == 3) updateStatusWithLog(id, "Borrowed", "RESET TO BORROWED STATUS");
        else if (ch == 4) sendToInspection(id);
    }

    private void updateStatusWithLog(String id, String stat, String logActionMessage) {
        String realId = id.contains("#") ? id.substring(0, id.indexOf("#")) : id;
        try (Connection c = connect()) {
            String name = "", bUser = "", phone = "", email = "";

            try (PreparedStatement getDetails = c.prepareStatement("SELECT name, borrower, phone, email FROM inventory WHERE id=?")) {
                getDetails.setString(1, realId);
                ResultSet rs = getDetails.executeQuery();
                if (rs.next()) {
                    name = rs.getString("name");
                    bUser = rs.getString("borrower");
                    phone = rs.getString("phone");
                    email = rs.getString("email");
                }
            }

            if ("Available".equals(stat)) {
                try (PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status=?, borrower='', type='', phone='', email='', date_logged='', deadline='' WHERE id=?")) {
                    ps.setString(1, stat);
                    ps.setString(2, realId);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement("UPDATE inventory SET status=? WHERE id=?")) {
                    ps.setString(1, stat);
                    ps.setString(2, realId);
                    ps.executeUpdate();
                }
            }

            if (!bUser.isEmpty()) {
                recordLog(realId, name, bUser, phone, email, logActionMessage, 1);
            }
            loadData(inventorySearchF.getText().trim(), logsSearchF.getText().trim());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void switchTab(String n, JButton b) {
        dashboardTabLoader.show(dashboardContentPanel, n);
        navInvBtn.setBorder(null);
        navBorrBtn.setBorder(null);
        navResBtn.setBorder(null);
        navOveMisBtn.setBorder(null);
        navDamBtn.setBorder(null);
        navInspBtn.setBorder(null);
        navPayBtn.setBorder(null);
        navLogsBtn.setBorder(null);
        b.setBorder(BorderFactory.createMatteBorder(0, 0, 4, 0, PURE_WHITE));

       
        if ("Pay".equals(n)) {
            loadPaymentData("");
        }
    }

    private JPanel createTableWrap(JTable t) {
        JPanel p = new GlassPanel(15, new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(t));
        return p;
    }

    private JTable createStyledTable(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(40);
        t.setFont(MAIN_FONT);
        t.setBackground(Color.WHITE);
        t.setGridColor(new Color(230, 235, 240));

        DefaultTableCellRenderer cr = new DefaultTableCellRenderer();
        cr.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(cr);
        }

        t.getTableHeader().setBackground(SLATE_BLUE);
        t.getTableHeader().setForeground(PURE_WHITE);
        t.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        t.getTableHeader().setPreferredSize(new Dimension(100, 35));
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    private JButton createTabButton(String t, boolean a) {
        JButton b = new JButton(t);
        b.setForeground(PURE_WHITE);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI Bold", Font.PLAIN, 12));
        b.setPreferredSize(new Dimension(175, 45));
        if (a) {
            b.setBorder(BorderFactory.createMatteBorder(0, 0, 4, 0, PURE_WHITE));
        }
        return b;
    }

    private JLabel createStatLabel(String t, Color c) {
        JLabel l = new JLabel(t);
        l.setForeground(c);
        l.setFont(new Font("Segoe UI Bold", Font.PLAIN, 12));
        return l;
    }

    private void loadData(String inventoryFilter, String logsFilter) {
        availableModel.setRowCount(0);
        borrowedModel.setRowCount(0);
        reservedModel.setRowCount(0);
        overdueMissingModel.setRowCount(0);
        damagedModel.setRowCount(0);
        inspectionModel.setRowCount(0);
        logsModel.setRowCount(0);
        int a = 0, b = 0, r = 0, om = 0, d = 0, ins = 0;

        try (Connection c = connect()) {
            if (c == null) {
                System.err.println("Database connection is null!");
                return;
            }

            Map<String, Integer> infractions = new HashMap<>();
            try (Statement s = c.createStatement();
                 ResultSet rs = s.executeQuery("SELECT borrower, strike_count FROM borrower_reputation")) {
                while (rs.next()) {
                    infractions.put(rs.getString("borrower").toLowerCase().trim(), rs.getInt("strike_count"));
                }
            }


            Map<String, List<ItemRecord>> availableGroups = new LinkedHashMap<>();
            
            String sql = "SELECT * FROM inventory WHERE (name LIKE ? OR group_name LIKE ? OR id LIKE ?) ORDER BY group_name, name, id";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, "%" + inventoryFilter + "%");
            ps.setString(2, "%" + inventoryFilter + "%");
            ps.setString(3, "%" + inventoryFilter + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                String groupName = null;
                try {
                    groupName = rs.getString("group_name");
                } catch (Exception colEx) {
                    groupName = null; 
                }
                String stat = rs.getString("status");
                String user = rs.getString("borrower");
                String log = rs.getString("date_logged");
                String deadline = rs.getString("deadline");
                String phone = rs.getString("phone");
                String email = rs.getString("email");
                int qty = 1;
                try {
                    qty = rs.getInt("quantity");
                    if (rs.wasNull()) qty = 1;
                } catch (Exception qtyEx) {
                    qty = 1;
                }

                if ("Available".equalsIgnoreCase(stat)) {
                    String gName = (groupName != null && !groupName.isEmpty()) ? groupName : name.toUpperCase();

               
                    int itemCount = Math.max(1, qty);
                    for (int qi = 0; qi < itemCount; qi++) {
                        String virtualId = (itemCount > 1) ? id + "#" + (qi + 1) : id;
                        availableGroups.computeIfAbsent(gName, k -> new ArrayList<>())
                                      .add(new ItemRecord(virtualId, name, gName, user, phone, email, log, deadline));
                    }
                    a += itemCount;
                } else if ("Borrowed".equalsIgnoreCase(stat)) {
                    borrowedModel.addRow(new Object[]{id, name, user, phone, email, log, deadline, "MANAGE"});
                    b++;
                } else if ("Reserved".equalsIgnoreCase(stat)) {
                    reservedModel.addRow(new Object[]{id, name, user, phone, email, log, deadline, "MANAGE"});
                    r++;
                } else if ("Overdue".equalsIgnoreCase(stat) || "Missing".equalsIgnoreCase(stat)) {
                    overdueMissingModel.addRow(new Object[]{id, name, stat.toUpperCase(), user, phone, email, deadline, "MANAGE"});
                    om++;
                } else if ("Damaged".equalsIgnoreCase(stat)) {
                    damagedModel.addRow(new Object[]{id, name, "DAMAGED", user, phone, email, "MANAGE"});
                    d++;
                } else if ("Under Inspection".equalsIgnoreCase(stat)) {
                    inspectionModel.addRow(new Object[]{id, name, "UNDER INSPECTION", user, phone, email, "MANAGE"});
                    ins++;
                }
            }

          
            for (Map.Entry<String, List<ItemRecord>> entry : availableGroups.entrySet()) {
                String groupName = entry.getKey();
                List<ItemRecord> items = entry.getValue();

                String displayName = items.get(0).name + " (x" + items.size() + ")";

                availableModel.addRow(new Object[]{
                    "▶ " + groupName, 
                    displayName, 
                    items.size(), 
                    "Available", 
                    "PROCESS", 
                    "DELETE"
                });
            }

            PreparedStatement logPs = c.prepareStatement(
                "SELECT * FROM transaction_logs WHERE borrower LIKE ? OR item_name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY log_id DESC");
            logPs.setString(1, "%" + logsFilter + "%");
            logPs.setString(2, "%" + logsFilter + "%");
            logPs.setString(3, "%" + logsFilter + "%");
            logPs.setString(4, "%" + logsFilter + "%");
            ResultSet logRs = logPs.executeQuery();
            while (logRs.next()) {
                String name = logRs.getString("borrower");
                int strikeCount = infractions.getOrDefault(name.toLowerCase().trim(), 0);

                String reputation;
                if (strikeCount == 0) {
                    reputation = "GOOD BORROWER";
                } else if (strikeCount == 1) {
                    reputation = "WARNING (1 Strike)";
                } else {
                    reputation = "BAD BORROWER (" + strikeCount + " Strikes)";
                }

                logsModel.addRow(new Object[]{
                    logRs.getString("timestamp"),
                    name,
                    reputation,
                    logRs.getString("phone"),
                    logRs.getString("email"),
                    logRs.getString("item_name"),
                    logRs.getInt("quantity"),
                    logRs.getString("action_type")
                });
            }

            availableCountLabel.setText("AVAILABLE: " + a);
            borrowedCountLabel.setText("BORROWED: " + b);
            reservedCountLabel.setText("RESERVED: " + r);
            overdueMissingCountLabel.setText("OVERDUE / MISSING: " + om);
            damagedCountLabel.setText("DAMAGED: " + d);
            inspectionCountLabel.setText("INSPECTION: " + ins);
           
            availableTable.revalidate();
            availableTable.repaint();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class ItemRecord {
        String id, name, groupName, borrower, phone, email, dateLogged, deadline;
        
        ItemRecord(String id, String name, String groupName, String borrower, 
                   String phone, String email, String dateLogged, String deadline) {
            this.id = id;
            this.name = name;
            this.groupName = groupName;
            this.borrower = borrower;
            this.phone = phone;
            this.email = email;
            this.dateLogged = dateLogged;
            this.deadline = deadline;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FinalProject001().setVisible(true));
    }
}

class UnifiedDateTimePicker extends JDialog {
    private int currentYear, currentMonth, selectedDay = -1;
    private final JButton[] dateCells = new JButton[42];
    private final JLabel monthLabel = new JLabel("", JLabel.CENTER);
    private JSpinner hourSpinner, minSpinner;
    private String outputString = null;

    private final String[] monthNames = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    public UnifiedDateTimePicker(JFrame parent, String initialDateTimeStr) {
        super(parent, "Select Return Date & Time", true);
        setSize(360, 430);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(5, 5));

        ZonedDateTime manilaNow = ZonedDateTime.now(ZoneId.of("Asia/Manila"));
        currentYear = manilaNow.getYear();
        currentMonth = manilaNow.getMonthValue() - 1;
        selectedDay = manilaNow.getDayOfMonth();
        int initialHour = 12;
        int initialMin = 0;

        if (initialDateTimeStr != null && initialDateTimeStr.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
            try {
                String[] dateTimeParts = initialDateTimeStr.split(" ");
                String[] dateParts = dateTimeParts[0].split("-");
                String[] timeParts = dateTimeParts[1].split(":");

                currentYear = Integer.parseInt(dateParts[0]);
                currentMonth = Integer.parseInt(dateParts[1]) - 1;
                selectedDay = Integer.parseInt(dateParts[2]);
                initialHour = Integer.parseInt(timeParts[0]);
                initialMin = Integer.parseInt(timeParts[1]);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        JPanel monthHeaderPanel = new JPanel(new BorderLayout());
        JButton prevBtn = new JButton("<");
        JButton nextBtn = new JButton(">");

        prevBtn.addActionListener(e -> changeMonth(-1));
        nextBtn.addActionListener(e -> changeMonth(1));

        monthLabel.setFont(new Font("Segoe UI Bold", Font.PLAIN, 14));
        monthHeaderPanel.add(prevBtn, BorderLayout.WEST);
        monthHeaderPanel.add(monthLabel, BorderLayout.CENTER);
        monthHeaderPanel.add(nextBtn, BorderLayout.EAST);

        JPanel weekdayHeaderPanel = new JPanel(new GridLayout(1, 7));
        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : daysOfWeek) {
            JLabel lbl = new JLabel(day, JLabel.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            weekdayHeaderPanel.add(lbl);
        }

        JPanel topGroupPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        topGroupPanel.add(monthHeaderPanel);
        topGroupPanel.add(weekdayHeaderPanel);
        add(topGroupPanel, BorderLayout.NORTH);

        JPanel dateGridPanel = new JPanel(new GridLayout(6, 7, 2, 2));
        for (int i = 0; i < 42; i++) {
            final int index = i;
            dateCells[i] = new JButton("");
            dateCells[i].setFocusPainted(false);
            dateCells[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            dateCells[i].addActionListener(e -> {
                String text = dateCells[index].getText();
                if (!text.isEmpty()) {
                    selectedDay = Integer.parseInt(text);
                    drawCalendarView();
                }
            });
            dateGridPanel.add(dateCells[i]);
        }
        add(dateGridPanel, BorderLayout.CENTER);

        JPanel timePickerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        timePickerPanel.setBorder(BorderFactory.createTitledBorder("Set Time"));

        hourSpinner = new JSpinner(new SpinnerNumberModel(initialHour, 0, 23, 1));
        hourSpinner.setEditor(new JSpinner.NumberEditor(hourSpinner, "00"));
        minSpinner = new JSpinner(new SpinnerNumberModel(initialMin, 0, 59, 1));
        minSpinner.setEditor(new JSpinner.NumberEditor(minSpinner, "00"));

        timePickerPanel.add(new JLabel("Hour:"));
        timePickerPanel.add(hourSpinner);
        timePickerPanel.add(new JLabel("Minute:"));
        timePickerPanel.add(minSpinner);

        JButton saveButton = new JButton("CONFIRM DATE & TIME");
        saveButton.setBackground(new Color(58, 76, 99));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Segoe UI Bold", Font.PLAIN, 12));
        saveButton.setFocusPainted(false);
        saveButton.addActionListener(e -> {
            if (selectedDay != -1) {
                int hr = (int) hourSpinner.getValue();
                int min = (int) minSpinner.getValue();
                outputString = String.format("%04d-%02d-%02d %02d:%02d", currentYear, currentMonth + 1, selectedDay, hr, min);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Please select a day first.");
            }
        });

        JPanel bottomGroup = new JPanel(new BorderLayout(5, 5));
        bottomGroup.add(timePickerPanel, BorderLayout.CENTER);
        bottomGroup.add(saveButton, BorderLayout.SOUTH);
        add(bottomGroup, BorderLayout.SOUTH);

        drawCalendarView();
    }

    private void changeMonth(int step) {
        currentMonth += step;
        if (currentMonth < 0) {
            currentMonth = 11;
            currentYear--;
        } else if (currentMonth > 11) {
            currentMonth = 0;
            currentYear++;
        }
        drawCalendarView();
    }

    private void drawCalendarView() {
        monthLabel.setText(monthNames[currentMonth] + " " + currentYear);

        Calendar cal = Calendar.getInstance();
        cal.set(currentYear, currentMonth, 1);

        int startOffset = cal.get(Calendar.DAY_OF_WEEK) - 1;
        int totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < 42; i++) {
            if (i >= startOffset && i < startOffset + totalDays) {
                int dayNum = i - startOffset + 1;
                dateCells[i].setText(String.valueOf(dayNum));
                dateCells[i].setEnabled(true);

                if (dayNum == selectedDay) {
                    dateCells[i].setBackground(new Color(58, 76, 99));
                    dateCells[i].setForeground(Color.WHITE);
                } else {
                    dateCells[i].setBackground(Color.WHITE);
                    dateCells[i].setForeground(Color.BLACK);
                }
            } else {
                dateCells[i].setText("");
                dateCells[i].setEnabled(false);
                dateCells[i].setBackground(new Color(245, 245, 245));
            }
        }
        this.revalidate();
        this.repaint();
    }

    public String getSelectedDateTime() {
        return outputString;
    }
}