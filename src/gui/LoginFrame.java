package gui;

import dao.*;
import models.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.*;
import javax.swing.text.JTextComponent;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private UserDAO userDAO;
    private OrganizerDAO organizerDAO;
    private AdminDAO adminDAO;

    private final Color GRADIENT_START = new Color(78, 84, 200);
    private final Color GRADIENT_END = new Color(143, 148, 251);
    private final Color TEXT_DARK = new Color(55, 65, 81);
    private final Color PLACEHOLDER_COLOR = new Color(160, 160, 160);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 28);

    public LoginFrame() {
        userDAO = new UserDAO();
        organizerDAO = new OrganizerDAO();
        adminDAO = new AdminDAO();

        setTitle("EMS - Login");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel mainContainer = new JPanel(new GridLayout(1, 2));
        JPanel leftPanel = createLeftSidePanel();
        JPanel rightPanel = createRightFormPanel();

        mainContainer.add(leftPanel);
        mainContainer.add(rightPanel);

        add(mainContainer);
    }

    private JPanel createLeftSidePanel() {
        GradientPanel panel = new GradientPanel(GRADIENT_START, GRADIENT_END);
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("New Here?");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, gbc);

        gbc.gridy++;
        JLabel subText1 = new JLabel("Register and discover a great amount");
        subText1.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subText1.setForeground(new Color(230, 230, 250));
        panel.add(subText1, gbc);

        gbc.gridy++;
        JLabel subText2 = new JLabel("of new opportunities!");
        subText2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subText2.setForeground(new Color(230, 230, 250));
        gbc.insets = new Insets(0, 20, 30, 20);
        panel.add(subText2, gbc);

        gbc.gridy++;
        JButton registerButton = new JButton("Register");
        styleGhostButton(registerButton);
        registerButton.addActionListener(e -> openRegistration());
        panel.add(registerButton, gbc);

        return panel;
    }

    private JPanel createRightFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;

        JLabel header = new JLabel("Welcome Back!", SwingConstants.CENTER);
        header.setFont(HEADER_FONT);
        header.setForeground(GRADIENT_START);
        panel.add(header, gbc);

        gbc.gridy++;
        JLabel subHeader = new JLabel("Login to continue", SwingConstants.CENTER);
        subHeader.setFont(MAIN_FONT);
        subHeader.setForeground(Color.GRAY);
        gbc.insets = new Insets(0, 0, 30, 0);
        panel.add(subHeader, gbc);


        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridy++;
        roleComboBox = new JComboBox<>(new String[]{"User", "Organizer", "Admin"});
        styleComboBox(roleComboBox);
        panel.add(roleComboBox, gbc);

        gbc.gridy++;
        emailField = new JTextField(20);
        styleTextField(emailField);
        setupPlaceholder( emailField, "Email");
        panel.add(emailField, gbc);

        roleComboBox.addActionListener(e -> {
            String newPlaceholder = "Admin".equals(roleComboBox.getSelectedItem()) ? "Username" : "Email";
            if (emailField.getForeground().equals(PLACEHOLDER_COLOR) || emailField.getText().isEmpty()) {
                emailField.setText(newPlaceholder);
                emailField.setForeground(PLACEHOLDER_COLOR);
            }
            setupPlaceholder(emailField, newPlaceholder);
        });

        gbc.gridy++;
        passwordField = new JPasswordField(20);
        styleTextField(passwordField);
        setupPlaceholder(passwordField, "Password");
        panel.add(passwordField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(30, 0, 0, 0);
        JButton loginButton = new JButton("LOGIN");
        styleSolidButton(loginButton, GRADIENT_START, GRADIENT_END);
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton, gbc);

        getRootPane().setDefaultButton(loginButton);
        return panel;
    }

    private void setupPlaceholder(JTextComponent field, String placeholderText) {
        for (var listener : field.getFocusListeners()) {
            field.removeFocusListener(listener);
        }

        boolean isPassword = field instanceof JPasswordField;
        char defaultEchoChar = isPassword ? ((JPasswordField) field).getEchoChar() : (char) 0;

        if (field.getText().isEmpty()) {
            field.setText(placeholderText);
            field.setForeground(PLACEHOLDER_COLOR);
            if (isPassword) {
                ((JPasswordField) field).setEchoChar((char) 0);
            }
        }

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholderText) && field.getForeground().equals(PLACEHOLDER_COLOR)) {
                    field.setText("");
                    field.setForeground(TEXT_DARK);
                    if (isPassword) {
                        ((JPasswordField) field).setEchoChar(defaultEchoChar);
                    }
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholderText);
                    field.setForeground(PLACEHOLDER_COLOR);
                    if (isPassword) {
                        ((JPasswordField) field).setEchoChar((char) 0);
                    }
                }
            }
        });
    }

    class GradientPanel extends JPanel {
        private Color startColor, endColor;

        public GradientPanel(Color start, Color end) {
            this.startColor = start;
            this.endColor = end;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth(), h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, startColor, w, h, endColor);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    private void styleTextField(JTextField field) {
        field.setFont(MAIN_FONT);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 40));
        field.setBackground(new Color(245, 247, 250));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
    }

    private void styleComboBox(JComboBox box) {
        box.setFont(MAIN_FONT);
        box.setPreferredSize(new Dimension(box.getPreferredSize().width, 40));
        box.setBackground(new Color(245, 247, 250));
        ((JComponent) box.getRenderer()).setBorder(new EmptyBorder(5, 10, 5, 10));
    }

    private void styleSolidButton(JButton btn, Color color1, Color color2) {
        btn.setBackground(color1);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color1.darker());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(color1);
            }
        });
    }

    private void styleGhostButton(JButton btn) {
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                BorderFactory.createEmptyBorder(10, 30, 10, 30)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setContentAreaFilled(true);
                btn.setBackground(Color.WHITE);
                btn.setForeground(GRADIENT_START);
            }

            public void mouseExited(MouseEvent e) {
                btn.setContentAreaFilled(false);
                btn.setForeground(Color.WHITE);
            }
        });
    }

    private void handleLogin() {
        String emailInput = emailField.getText();
        String passwordInput = new String(passwordField.getPassword());

        if (emailField.getForeground().equals(PLACEHOLDER_COLOR)) {
            emailInput = "";
        }
        if (passwordField.getForeground().equals(PLACEHOLDER_COLOR)) {
            passwordInput = "";
        }

        String email = emailInput.trim();
        String password = passwordInput;
        String role = (String) roleComboBox.getSelectedItem();

        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter " + (role.equals("Admin") ? "username" : "email"),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if ("Admin".equals(role)) {
                if (password.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            "Please enter password",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Admin admin = adminDAO.validateLogin(email, password);
                if (admin != null) {
                    openDashboard(admin);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid username or password!",
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            } else if ("User".equals(role)) {
                User user = userDAO.validateLogin(email, password);
                if (user != null) {
                    openDashboard(user);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid email or password!",
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            } else if ("Organizer".equals(role)) {
                Organizer organizer = organizerDAO.validateLogin(email, password);
                if (organizer != null) {
                    openDashboard(organizer);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Invalid email or password!",
                            "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Login error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void openDashboard(Person person) {
        JOptionPane.showMessageDialog(this,
                "Welcome " + person.getFullName() + "!",
                "Login Successful", JOptionPane.INFORMATION_MESSAGE);

        MainFrame mainFrame = new MainFrame(person);
        mainFrame.setVisible(true);
        this.dispose();
    }

    private void openRegistration() {
        String role = (String) roleComboBox.getSelectedItem();

        if ("Admin".equals(role)) {
            JOptionPane.showMessageDialog(this,
                    "Admins cannot register directly.\nPlease contact an existing Admin to create an account.",
                    "Registration Restricted",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        RegisterFrame registerFrame = new RegisterFrame();
        registerFrame.setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}

