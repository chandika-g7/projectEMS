package gui;

import dao.*;
import models.*;
import services.UserService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class RegisterFrame extends JFrame {

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField phoneField;
    private JComboBox<String> roleComboBox;

    private UserDAO userDAO;
    private OrganizerDAO organizerDAO;
    private UserService userService;


    private final Color GRADIENT_START = new Color(78, 84, 200); // Indigo
    private final Color GRADIENT_END = new Color(143, 148, 251);   // Violet
    private final Color TEXT_DARK = new Color(55, 65, 81);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 28);

    public RegisterFrame() {
        userDAO = new UserDAO();
        organizerDAO = new OrganizerDAO();
        userService = new UserService();

        setTitle("EMS - Create Account");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {

        JPanel mainContainer = new JPanel(new GridLayout(1, 2));

        // Left Side (Gradient & Login Link)
        mainContainer.add(createLeftSidePanel());

        // Right Side (Registration Form)
        mainContainer.add(createRightFormPanel());

        add(mainContainer);
    }

    // LEFT SIDE PANEL
    private JPanel createLeftSidePanel() {
        GradientPanel panel = new GradientPanel(GRADIENT_START, GRADIENT_END);
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(10, 20, 10, 20);

        JLabel titleLabel = new JLabel("Welcome Back!");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, gbc);

        gbc.gridy++;
        JLabel subText = new JLabel("To keep connected with us please");
        subText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subText.setForeground(new Color(230, 230, 250));
        panel.add(subText, gbc);

        gbc.gridy++;
        JLabel subText2 = new JLabel("login with your personal info");
        subText2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subText2.setForeground(new Color(230, 230, 250));
        gbc.insets = new Insets(0, 20, 30, 20);
        panel.add(subText2, gbc);

        gbc.gridy++;
        JButton loginButton = new JButton("LOGIN");
        styleGhostButton(loginButton);
        loginButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        panel.add(loginButton, gbc);

        return panel;
    }

    // RIGHT SIDE PANEL
    private JPanel createRightFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 1.0;

        JLabel header = new JLabel("Create Account", SwingConstants.CENTER);
        header.setFont(HEADER_FONT);
        header.setForeground(GRADIENT_START);
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(header, gbc);

        gbc.insets = new Insets(5, 0, 5, 0);

        roleComboBox = new JComboBox<>(new String[]{"User", "Organizer" });
        styleComboBox(roleComboBox);
        gbc.gridy++; panel.add(createLabel("Register as:"), gbc);
        gbc.gridy++; panel.add(roleComboBox, gbc);

        JPanel namePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        namePanel.setBackground(Color.WHITE);

        firstNameField = new JTextField(); styleTextField(firstNameField);
        lastNameField = new JTextField(); styleTextField(lastNameField);

        JPanel fnP = new JPanel(new BorderLayout()); fnP.setBackground(Color.WHITE);
        fnP.add(createLabel("First Name"), BorderLayout.NORTH); fnP.add(firstNameField, BorderLayout.CENTER);

        JPanel lnP = new JPanel(new BorderLayout()); lnP.setBackground(Color.WHITE);
        lnP.add(createLabel("Last Name"), BorderLayout.NORTH); lnP.add(lastNameField, BorderLayout.CENTER);

        namePanel.add(fnP);
        namePanel.add(lnP);

        gbc.gridy++; panel.add(namePanel, gbc);

        emailField = new JTextField(); styleTextField(emailField);
        gbc.gridy++; panel.add(createLabel("Email"), gbc);
        gbc.gridy++; panel.add(emailField, gbc);

        phoneField = new JTextField(); styleTextField(phoneField);
        gbc.gridy++; panel.add(createLabel("Phone Number"), gbc);
        gbc.gridy++; panel.add(phoneField, gbc);

        passwordField = new JPasswordField(); styleTextField(passwordField);
        gbc.gridy++; panel.add(createLabel("Password"), gbc);
        gbc.gridy++; panel.add(passwordField, gbc);

        confirmPasswordField = new JPasswordField(); styleTextField(confirmPasswordField);
        gbc.gridy++; panel.add(createLabel("Confirm Password"), gbc);
        gbc.gridy++; panel.add(confirmPasswordField, gbc);

        JButton registerBtn = new JButton("REGISTER");
        styleSolidButton(registerBtn, GRADIENT_START);
        registerBtn.addActionListener(e -> handleRegistration());

        gbc.gridy++;
        gbc.insets = new Insets(25, 0, 0, 0);
        panel.add(registerBtn, gbc);

        return panel;
    }

    //STYLING HELPERS

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_DARK);
        return l;
    }

    private void styleTextField(JTextField field) {
        field.setFont(MAIN_FONT);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 35));
        field.setBackground(new Color(245, 247, 250));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    private void styleComboBox(JComboBox box) {
        box.setFont(MAIN_FONT);
        box.setPreferredSize(new Dimension(box.getPreferredSize().width, 35));
        box.setBackground(new Color(245, 247, 250));
        ((JComponent)box.getRenderer()).setBorder(new EmptyBorder(5,10,5,10));
    }

    private void styleSolidButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(100, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(color.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(color); }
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

    class GradientPanel extends JPanel {
        private Color startColor, endColor;
        public GradientPanel(Color start, Color end) {
            this.startColor = start; this.endColor = end;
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

    private void handleRegistration() {
        String role = (String) roleComboBox.getSelectedItem();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String phone = phoneField.getText().trim();

        if (firstName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if ("User".equals(role)) {
                User user = userService.registerUser(firstName, lastName, email, phone, password);
                if (user != null) {
                    JOptionPane.showMessageDialog(this, "Registration successful!\nYou can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new LoginFrame().setVisible(true);
                    dispose();
                }
            } else if ("Organizer".equals(role)) {
                Organizer organizer = new Organizer(0, firstName, lastName, email);
                organizer.setPassword(password);
                if (!phone.isEmpty()) organizer.addPhoneNumber(phone);

                if (organizerDAO.registerOrganizer(organizer)) {
                    JOptionPane.showMessageDialog(this, "Organizer Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new LoginFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Registration failed!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if ("Admin".equals(role)) {
                JOptionPane.showMessageDialog(this, "Admin registration is restricted.", "Restricted", JOptionPane.WARNING_MESSAGE);
            }

        } catch (InvalidBookingException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "System Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
            new RegisterFrame().setVisible(true);
        });
    }
}