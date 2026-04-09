package com.hospital.ui;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.User;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class DashboardFrame extends JFrame {

    private User currentUser;
    private JLabel timeLabel;
    private JLabel totalPatientsLabel;
    private JLabel totalDoctorsLabel;
    private JLabel todayAppointmentsLabel;

    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;

    private Timer clockTimer;
    private JPanel activeNavItem;

    // ── Flutter-style palette ──────────────────────────────────────────────
    private static final Color BG             = new Color(241, 245, 249);
    private static final Color SIDEBAR_TOP    = new Color(30,  41,  59);
    private static final Color SIDEBAR_BOT    = new Color(15,  23,  42);
    private static final Color HEADER_TOP     = new Color(99,  102, 241);
    private static final Color HEADER_BOT     = new Color(59,  130, 246);
    private static final Color BLUE_CARD_TOP  = new Color(59,  130, 246);
    private static final Color BLUE_CARD_BOT  = new Color(37,  99,  235);
    private static final Color GREEN_CARD_TOP = new Color(16,  185, 129);
    private static final Color GREEN_CARD_BOT = new Color(5,   150, 105);
    private static final Color RED_CARD_TOP   = new Color(239, 68,  68);
    private static final Color RED_CARD_BOT   = new Color(220, 38,  38);
    private static final Color NAV_ACTIVE_BG  = new Color(99,  102, 241, 80);
    private static final Color NAV_HOVER_BG   = new Color(255, 255, 255, 30);
    private static final Color TABLE_HEADER   = new Color(248, 250, 252);
    private static final Color TABLE_BORDER   = new Color(226, 232, 240);
    private static final Color TABLE_HOVER    = new Color(248, 250, 252);
    // ──────────────────────────────────────────────────────────────────────

    public DashboardFrame(User user) {
        this.currentUser = user;
        patientDAO   = new PatientDAO();
        doctorDAO    = new DoctorDAO();
        appointmentDAO = new AppointmentDAO();

        setTitle("Hospital Dashboard");
        setSize(1280, 720);
        setMinimumSize(new Dimension(1024, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(createHeader(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        add(createMainPanel(), BorderLayout.CENTER);

        updateStats();
        startClock();
    }

    // ╔═══════════════════════════════╗
    // ║           HEADER              ║
    // ╚═══════════════════════════════╝
    private JPanel createHeader() {
        GradientPanel panel = new GradientPanel(HEADER_TOP, HEADER_BOT, false);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Left — title + welcome
        JLabel title = styledLabel("🏥  Hospital Dashboard", 20, Font.BOLD, Color.WHITE);
        JLabel welcome = styledLabel("Welcome, " + currentUser.getFullName(), 12, Font.PLAIN,
                new Color(255, 255, 255, 180));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(title);
        left.add(welcome);

        // Right — live clock
        timeLabel = styledLabel("", 12, Font.BOLD, new Color(255, 255, 255, 200));
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        panel.add(left, BorderLayout.WEST);
        panel.add(timeLabel, BorderLayout.EAST);
        return panel;
    }

    // ╔═══════════════════════════════╗
    // ║           SIDEBAR             ║
    // ╚═══════════════════════════════╝
    private JPanel createSidebar() {
        GradientPanel panel = new GradientPanel(SIDEBAR_TOP, SIDEBAR_BOT, true);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(210, 0));
        panel.setBorder(new EmptyBorder(16, 8, 16, 8));

        panel.add(navItem("Dashboard",    "■",  null,                               true));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(navItem("Patients",     "👤", e -> openPatientManagement(),       false));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(navItem("Doctors",      "🩺", e -> openDoctorManagement(),        false));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(navItem("Appointments", "📅", e -> openAppointmentManagement(),   false));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(navItem("Reports",      "📊", e -> showMsg("Coming Soon"),        false));
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        panel.add(navItem("Settings",     "⚙️", e -> showMsg("Coming Soon"),        false));

        // Push logout to bottom
        panel.add(Box.createVerticalGlue());

        JPanel logout = navItem("Logout", "🚪", e -> logout(), false);
        // Tint logout label red
        for (Component c : logout.getComponents()) {
            if (c instanceof JLabel) ((JLabel) c).setForeground(new Color(248, 113, 113));
        }
        panel.add(logout);

        return panel;
    }

    private JPanel navItem(String text, String icon, ActionListener action, boolean startActive) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setOpaque(startActive);
        p.setBackground(startActive ? NAV_ACTIVE_BG : new Color(0, 0, 0, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        iconLbl.setForeground(startActive ? new Color(165, 180, 252) : new Color(255, 255, 255, 180));

        JLabel textLbl = new JLabel(text);
        textLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textLbl.setForeground(startActive ? new Color(165, 180, 252) : new Color(255, 255, 255, 180));

        p.add(iconLbl);
        p.add(textLbl);

        if (startActive) activeNavItem = p;

        p.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (p != activeNavItem) {
                    p.setBackground(NAV_HOVER_BG);
                    p.setOpaque(true);
                }
            }
            public void mouseExited(MouseEvent e) {
                if (p != activeNavItem) p.setOpaque(false);
            }
            public void mouseClicked(MouseEvent e) {
                if (activeNavItem != null) {
                    activeNavItem.setBackground(new Color(0, 0, 0, 0));
                    activeNavItem.setOpaque(false);
                    for (Component c : activeNavItem.getComponents()) {
                        if (c instanceof JLabel) c.setForeground(new Color(255, 255, 255, 180));
                    }
                }
                p.setBackground(NAV_ACTIVE_BG);
                p.setOpaque(true);
                for (Component c : p.getComponents()) {
                    if (c instanceof JLabel) c.setForeground(new Color(165, 180, 252));
                }
                activeNavItem = p;
                if (action != null) action.actionPerformed(null);
            }
        });

        return p;
    }

    // ╔═══════════════════════════════╗
    // ║         MAIN PANEL            ║
    // ╚═══════════════════════════════╝
    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top — stat cards row
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 18, 0));
        cardsRow.setOpaque(false);

        totalPatientsLabel      = bigLabel("0");
        totalDoctorsLabel       = bigLabel("0");
        todayAppointmentsLabel  = bigLabel("0");

        cardsRow.add(createStatCard("Total Patients",       totalPatientsLabel,
                BLUE_CARD_TOP,  BLUE_CARD_BOT,  "👤", "+12 this week"));
        cardsRow.add(createStatCard("Total Doctors",        totalDoctorsLabel,
                GREEN_CARD_TOP, GREEN_CARD_BOT, "🩺", "3 on leave"));
        cardsRow.add(createStatCard("Today's Appointments", todayAppointmentsLabel,
                RED_CARD_TOP,   RED_CARD_BOT,   "📅", "5 pending"));

        // Bottom — appointments table
        JPanel tableSection = new JPanel(new BorderLayout(0, 10));
        tableSection.setOpaque(false);

        JLabel sectionTitle = styledLabel("Today's Appointments",
                12, Font.BOLD, new Color(71, 85, 105));
        sectionTitle.setBorder(new EmptyBorder(0, 2, 0, 0));

        tableSection.add(sectionTitle, BorderLayout.NORTH);
        tableSection.add(createAppointmentsTable(), BorderLayout.CENTER);

        panel.add(cardsRow,     BorderLayout.NORTH);
        panel.add(Box.createRigidArea(new Dimension(0, 20)), BorderLayout.CENTER);
        panel.add(tableSection, BorderLayout.SOUTH);

        // Fix CENTER eating SOUTH
        JPanel wrapper = new JPanel(new BorderLayout(0, 20));
        wrapper.setOpaque(false);
        wrapper.add(cardsRow, BorderLayout.NORTH);
        wrapper.add(tableSection, BorderLayout.CENTER);

        panel.removeAll();
        panel.add(wrapper);
        return panel;
    }

    // ─── Stat Card ────────────────────────────────────────────────────────
    private JPanel createStatCard(String title, JLabel valueLabel,
                                  Color c1, Color c2, String icon, String subtitle) {
        GradientPanel card = new GradientPanel(c1, c2, false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLbl = styledLabel(title, 11, Font.BOLD,
                new Color(255, 255, 255, 180));
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLbl = styledLabel(subtitle, 11, Font.PLAIN,
                new Color(255, 255, 255, 150));
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(iconLbl);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(titleLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(subLbl);

        // Hover border highlight
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 2, true),
                        new EmptyBorder(20, 20, 20, 20)));
            }
            public void mouseExited(MouseEvent e) {
                card.setBorder(new EmptyBorder(22, 22, 22, 22));
            }
        });

        return card;
    }

    // ─── Appointments Table ───────────────────────────────────────────────
    private JScrollPane createAppointmentsTable() {
        String[] cols = {"Patient", "Doctor", "Department", "Time", "Status"};
        Object[][] rows = {
            {"Arjun Kumar",  "Dr. Meena",  "Cardiology",    "09:00 AM", "Confirmed"},
            {"Priya Sharma", "Dr. Ravi",   "Neurology",     "10:30 AM", "Pending"},
            {"Rohan Nair",   "Dr. Anita",  "Orthopedics",   "11:15 AM", "Confirmed"},
            {"Sunita Bose",  "Dr. Meena",  "Cardiology",    "02:00 PM", "Cancelled"},
            {"Vikram Menon", "Dr. Ravi",   "Neurology",     "04:30 PM", "Pending"},
        };

        DefaultTableModel model = new DefaultTableModel(rows, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                return c;
            }
        };

        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(new Color(51, 65, 85));
        table.setSelectionBackground(new Color(238, 242, 255));
        table.setSelectionForeground(new Color(51, 65, 85));
        table.setFocusable(false);

        // Header
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(new Color(148, 163, 184));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TABLE_BORDER));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        // Status badge renderer
        table.getColumnModel().getColumn(4).setCellRenderer(new BadgeCellRenderer());

        // Left-pad all cells
        DefaultTableCellRenderer padded = new DefaultTableCellRenderer();
        padded.setBorder(new EmptyBorder(0, 14, 0, 0));
        for (int i = 0; i < cols.length - 1; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(padded);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TABLE_BORDER, 1, true),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        return scroll;
    }

    // ─── Badge renderer ───────────────────────────────────────────────────
    static class BadgeCellRenderer extends JPanel implements TableCellRenderer {
        private JLabel badge = new JLabel();

        BadgeCellRenderer() {
            setOpaque(true);
            setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
            add(badge);
            badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
            badge.setBorder(new EmptyBorder(3, 10, 3, 10));
            badge.setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {

            String status = val == null ? "" : val.toString();
            badge.setText(status);

            switch (status) {
                case "Confirmed":
                    badge.setBackground(new Color(220, 252, 231));
                    badge.setForeground(new Color(21, 128, 61));
                    break;
                case "Pending":
                    badge.setBackground(new Color(254, 249, 195));
                    badge.setForeground(new Color(161, 98, 7));
                    break;
                case "Cancelled":
                    badge.setBackground(new Color(254, 226, 226));
                    badge.setForeground(new Color(185, 28, 28));
                    break;
                default:
                    badge.setBackground(new Color(241, 245, 249));
                    badge.setForeground(new Color(100, 116, 139));
            }

            // Make badge pill-shaped (painted in paintComponent)
            setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
            if (sel) setBackground(new Color(238, 242, 255));
            return this;
        }
    }

    // ╔═══════════════════════════════╗
    // ║         DATA / CLOCK          ║
    // ╚═══════════════════════════════╝
    private void updateStats() {
        SwingUtilities.invokeLater(() -> {
            try {
                totalPatientsLabel.setText(
                        String.valueOf(patientDAO.getAllPatients().size()));
                totalDoctorsLabel.setText(
                        String.valueOf(doctorDAO.getAllDoctors().size()));
                todayAppointmentsLabel.setText(
                        String.valueOf(appointmentDAO.getAppointmentsByDate(LocalDate.now()).size()));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private void startClock() {
        clockTimer = new Timer(1000, e -> {
            timeLabel.setText(LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("MMM dd, yyyy  HH:mm:ss")));
        });
        clockTimer.setInitialDelay(0);
        clockTimer.start();
    }

    // ╔═══════════════════════════════╗
    // ║          NAVIGATION           ║
    // ╚═══════════════════════════════╝
    private void openPatientManagement()    { new PatientManagementFrame(currentUser).setVisible(true); }
    private void openDoctorManagement()     { new DoctorManagementFrame(currentUser).setVisible(true); }
    private void openAppointmentManagement(){ new AppointmentManagementFrame(currentUser).setVisible(true); }
    private void logout()                   { dispose(); new LoginFrame().setVisible(true); }
    private void showMsg(String msg)        { JOptionPane.showMessageDialog(this, msg); }

    @Override
    public void dispose() {
        if (clockTimer != null) clockTimer.stop();
        super.dispose();
    }

    // ╔═══════════════════════════════╗
    // ║          UTILITIES            ║
    // ╚═══════════════════════════════╝
    private JLabel styledLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }

    private JLabel bigLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 38));
        l.setForeground(Color.WHITE);
        return l;
    }

    // ╔═══════════════════════════════╗
    // ║       GRADIENT PANEL          ║
    // ╚═══════════════════════════════╝
    static class GradientPanel extends JPanel {
        private final Color c1, c2;
        private final boolean vertical;

        GradientPanel(Color c1, Color c2, boolean vertical) {
            this.c1 = c1; this.c2 = c2; this.vertical = vertical;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            GradientPaint gp = vertical
                    ? new GradientPaint(0, 0, c1, 0, h, c2)
                    : new GradientPaint(0, 0, c1, w, h, c2);

            // Rounded corners for cards
            if (!vertical) {
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 18, 18);
            } else {
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}