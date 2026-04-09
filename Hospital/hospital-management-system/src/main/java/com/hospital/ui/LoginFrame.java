package com.hospital.ui;

import com.hospital.dao.UserDAO;
import com.hospital.model.User;
import com.hospital.util.DatabaseConnection;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton exitButton;
    private JButton eyeButton;
    private JLabel messageLabel;
    private UserDAO userDAO;
    private boolean passwordVisible = false;

    // ── Flutter-style palette ──────────────────────────────────────────────
    private static final Color BG_TOP        = new Color(239, 246, 255);
    private static final Color BG_BOT        = new Color(236, 253, 245);
    private static final Color INDIGO        = new Color(99,  102, 241);
    private static final Color BLUE          = new Color(59,  130, 246);
    private static final Color INDIGO_DARK   = new Color(79,  82,  220);
    private static final Color SURFACE       = Color.WHITE;
    private static final Color FIELD_BG      = new Color(248, 250, 252);
    private static final Color FIELD_BORDER  = new Color(226, 232, 240);
    private static final Color FIELD_FOCUS   = new Color(99,  102, 241);
    private static final Color TEXT_DARK     = new Color(30,  41,  59);
    private static final Color TEXT_MUTED    = new Color(100, 116, 139);
    private static final Color TEXT_HINT     = new Color(203, 213, 225);
    private static final Color LABEL_COLOR   = new Color(100, 116, 139);
    private static final Color ERR_COLOR     = new Color(220, 38,  38);
    private static final Color OK_COLOR      = new Color(5,   150, 105);
    private static final Color EXIT_BORDER   = new Color(252, 165, 165);
    private static final Color EXIT_TEXT     = new Color(220, 38,  38);
    private static final Color EXIT_HOVER    = new Color(255, 241, 242);
    // ──────────────────────────────────────────────────────────────────────

    public LoginFrame() {
        userDAO = new UserDAO();

        setTitle("Hospital Login");
        setSize(520, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setUndecorated(false);

        buildUI();
        wireEvents();

        if (!DatabaseConnection.testConnection()) {
            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this,
                    "Could not connect to the database.\nPlease check your settings.",
                    "Connection Error", JOptionPane.ERROR_MESSAGE));
        }
    }

    // ╔═══════════════════════════════╗
    // ║          LAYOUT               ║
    // ╚═══════════════════════════════╝
    private void buildUI() {
        // Full-window gradient background
        GradientBackground bg = new GradientBackground(BG_TOP, BG_BOT);
        bg.setLayout(new GridBagLayout());
        setContentPane(bg);

        // White card
        JPanel card = createCard();
        bg.add(card, new GridBagConstraints());
    }

    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(SURFACE);
        card.setPreferredSize(new Dimension(370, 490));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 32, 32, 32));

        // Rounded corners via shape (Java 7+)
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, new Color(226, 232, 240), SURFACE),
                new EmptyBorder(36, 32, 32, 32)));

        // ── Logo ring ────────────────────────────────────────────────────
        card.add(centred(createLogoRing()));
        card.add(vgap(16));

        // ── Title & subtitle ─────────────────────────────────────────────
        card.add(centred(label("Welcome back", 22, Font.BOLD, TEXT_DARK)));
        card.add(vgap(4));
        card.add(centred(label("Hospital Management System", 12, Font.PLAIN, TEXT_MUTED)));
        card.add(vgap(28));

        // ── Fields ───────────────────────────────────────────────────────
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        eyeButton     = new JButton("\uD83D\uDC41");  // 👁

        card.add(fieldBlock("USERNAME", "\uD83D\uDC64", usernameField, null));
        card.add(vgap(16));
        card.add(fieldBlock("PASSWORD", "\uD83D\uDD12", passwordField, eyeButton));
        card.add(vgap(6));

        // ── Validation message ────────────────────────────────────────────
        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageLabel.setForeground(ERR_COLOR);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(messageLabel);
        card.add(vgap(10));

        // ── Login button ──────────────────────────────────────────────────
        loginButton = createGradientButton("Sign In", INDIGO, BLUE);
        card.add(loginButton);
        card.add(vgap(10));

        // ── Exit button ───────────────────────────────────────────────────
        exitButton = createOutlineButton("Exit", EXIT_BORDER, EXIT_TEXT, EXIT_HOVER);
        card.add(exitButton);
        card.add(vgap(20));

        // ── Footer hint ───────────────────────────────────────────────────
        JLabel hint = label("Default: admin / admin123", 11, Font.ITALIC, TEXT_HINT);
        card.add(centred(hint));

        return card;
    }

    // ╔═══════════════════════════════╗
    // ║       FIELD BUILDER           ║
    // ╚═══════════════════════════════╝
    private JPanel fieldBlock(String labelText, String iconText,
                              JTextField field, JButton toggle) {

        JPanel block = new JPanel();
        block.setOpaque(false);
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setAlignmentX(Component.LEFT_ALIGNMENT);
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        // Section label
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(LABEL_COLOR);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Field row
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(FIELD_BG);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                new EmptyBorder(0, 12, 0, 12)));
        row.setPreferredSize(new Dimension(0, 44));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel icon = new JLabel(iconText);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        icon.setForeground(TEXT_MUTED);

        styleInputField(field);

        row.add(icon, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);

        if (toggle != null) {
            styleEyeButton(toggle);
            row.add(toggle, BorderLayout.EAST);
        }

        // Focus border color change
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(FIELD_FOCUS, 1, true),
                        new EmptyBorder(0, 12, 0, 12)));
                row.setBackground(SURFACE);
            }
            public void focusLost(FocusEvent e) {
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
                        new EmptyBorder(0, 12, 0, 12)));
                row.setBackground(FIELD_BG);
            }
        });

        block.add(lbl);
        block.add(vgap(6));
        block.add(row);
        return block;
    }

    private void styleInputField(JTextField field) {
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setOpaque(false);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setCaretColor(INDIGO);
    }

    private void styleEyeButton(JButton btn) {
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btn.setForeground(TEXT_HINT);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(28, 28));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(INDIGO); }
            public void mouseExited(MouseEvent e)  { btn.setForeground(TEXT_HINT); }
        });
    }

    // ╔═══════════════════════════════╗
    // ║         BUTTONS               ║
    // ╚═══════════════════════════════╝
    private JButton createGradientButton(String text, Color c1, Color c2) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), 0, c2);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(new Color(220, 230, 255)); }
            public void mouseExited(MouseEvent e)  { btn.setForeground(Color.WHITE); }
        });
        return btn;
    }

    private JButton createOutlineButton(String text, Color borderColor,
                                        Color textColor, Color hoverBg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                    public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hoverBg : SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth()-2, getHeight()-2, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(textColor);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    // ╔═══════════════════════════════╗
    // ║         LOGO RING             ║
    // ╚═══════════════════════════════╝
    private JPanel createLogoRing() {
        JPanel ring = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, INDIGO, getWidth(), getHeight(), BLUE);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth()-1, getHeight()-1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        ring.setOpaque(false);
        ring.setPreferredSize(new Dimension(64, 64));
        ring.setMaximumSize(new Dimension(64, 64));
        ring.setLayout(new GridBagLayout());

        JLabel icon = new JLabel("\uD83E\uDE7A");   // 🩺
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        ring.add(icon);
        return ring;
    }

    // ╔═══════════════════════════════╗
    // ║          EVENTS               ║
    // ╚═══════════════════════════════╝
    private void wireEvents() {
        loginButton.addActionListener(e -> performLogin());
        exitButton.addActionListener(e -> System.exit(0));
        passwordField.addActionListener(e -> performLogin());

        eyeButton.addActionListener(e -> {
            passwordVisible = !passwordVisible;
            passwordField.setEchoChar(passwordVisible ? (char) 0 : '\u2022');
            eyeButton.setForeground(passwordVisible ? INDIGO : TEXT_HINT);
        });
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            setMessage("Please enter both username and password.", ERR_COLOR);
            return;
        }

        loginButton.setText("Signing in...");
        loginButton.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        messageLabel.setText(" ");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            protected User doInBackground() throws Exception {
                return userDAO.authenticateUser(username, password);
            }

            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        setMessage("Login successful! Opening dashboard...", OK_COLOR);
                        SwingUtilities.invokeLater(() -> {
                            new DashboardFrame(user).setVisible(true);
                            dispose();
                        });
                    } else {
                        setMessage("Invalid credentials. Please try again.", ERR_COLOR);
                    }
                } catch (Exception ex) {
                    setMessage("Database error: " + ex.getMessage(), ERR_COLOR);
                } finally {
                    loginButton.setText("Sign In");
                    loginButton.setEnabled(true);
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }

    private void setMessage(String msg, Color color) {
        messageLabel.setText(msg);
        messageLabel.setForeground(color);
    }

    // ╔═══════════════════════════════╗
    // ║          UTILITIES            ║
    // ╚═══════════════════════════════╝
    private JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }

    private Component centred(Component c) {
        if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }

    private Component vgap(int h) {
        return Box.createRigidArea(new Dimension(0, h));
    }

    // ── Gradient background panel ──────────────────────────────────────────
    static class GradientBackground extends JPanel {
        private final Color c1, c2;
        GradientBackground(Color c1, Color c2) { this.c1=c1; this.c2=c2; setOpaque(false); }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0,0,c1,getWidth(),getHeight(),c2));
            g2.fillRect(0,0,getWidth(),getHeight());
            g2.dispose();
        }
    }

    // ── Rounded card border ────────────────────────────────────────────────
    static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color borderColor, bgColor;
        RoundedBorder(int radius, Color borderColor, Color bgColor) {
            this.radius=radius; this.borderColor=borderColor; this.bgColor=bgColor;
        }
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Float(x,y,w-1,h-1,radius,radius));
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x,y,w-1,h-1,radius,radius));
            g2.dispose();
        }
        public Insets getBorderInsets(Component c) { return new Insets(radius/2,radius/2,radius/2,radius/2); }
        public Insets getBorderInsets(Component c, Insets i) { i.set(radius/2,radius/2,radius/2,radius/2); return i; }
    }
}