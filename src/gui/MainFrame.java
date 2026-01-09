package gui;

import models.*;
import models.Event;
import services.EventService;
import services.BookingService;
import dao.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;

public class MainFrame extends JFrame {
    private Person loggedInUser;
    private EventService eventService;
    private VenueDAO venueDAO;
    private TicketDAO ticketDAO;
    private OrderDAO orderDAO;
    private OrganizerDAO organizerDAO;
    private AdminDAO adminDAO;
    private BookingService bookingService;

    private final Color PRIMARY_COLOR = new Color(78, 84, 200); // Indigo
    private final Color ACCENT_COLOR = new Color(143, 148, 251); // Lighter Purple
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250); // Light Gray BG
    private final Color TEXT_DARK = new Color(55, 65, 81);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);

    private JTable eventTable;
    private DefaultTableModel eventTableModel;
    private DefaultTableModel myBookingsTableModel;
    private JTable myBookingsTable;

    public MainFrame(Person user) {
        this.loggedInUser = user;
        eventService = new EventService();
        venueDAO = new VenueDAO();
        ticketDAO = new TicketDAO();
        orderDAO = new OrderDAO();
        adminDAO = new AdminDAO();
        organizerDAO = new OrganizerDAO();
        bookingService = new BookingService();

        setTitle("EMS - Dashboard");
        setSize(1280, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(BACKGROUND_COLOR);

        initializeGUI();
        loadEvents();
    }

    private void initializeGUI() {
        // Create main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        // TOP PANEL - User Info and Logout Button
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        // Add a subtle bottom border and padding
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                new javax.swing.border.EmptyBorder(15, 25, 15, 25)
        ));

        // User info label (left side)
        JLabel userInfoLabel = new JLabel("Welcome, " + loggedInUser.getFullName());
        userInfoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        userInfoLabel.setForeground(PRIMARY_COLOR);

        JLabel roleLabel = new JLabel("  (" + loggedInUser.getRole() + ")");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleLabel.setForeground(Color.GRAY);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        userPanel.setOpaque(false);
        userPanel.add(userInfoLabel);
        userPanel.add(roleLabel);

        // Logout button
        JButton logoutButton = new JButton("Logout");
        styleButton(logoutButton, new Color(220, 53, 69)); // Red color
        logoutButton.setPreferredSize(new Dimension(100, 35));
        logoutButton.addActionListener(e -> handleLogout());

        topPanel.add(userPanel, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);

        // TABBED PANE - Main Content
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(BACKGROUND_COLOR);
        // Add margin to the top of the tabbed pane so it doesn't touch the header
        mainPanel.setBorder(new javax.swing.border.EmptyBorder(10, 0, 0, 0));

        // Common tabs for all users
        tabbedPane.addTab("  Events  ", createEventPanel());

        // Role-specific tabs
        if (loggedInUser instanceof Admin) {
            tabbedPane.addTab("  Venues  ", createVenuePanel());
            tabbedPane.addTab("  Organizers  ", createOrganizersPanel());
            // Uncomment this line only if you have created the createAdminManagementPanel method
            tabbedPane.addTab("  Create Admin  ", createAdminManagementPanel());
        } else if (loggedInUser instanceof Organizer) {
            tabbedPane.addTab("  My Events  ", createMyEventsPanel());
            tabbedPane.addTab("  Create Event  ", createEventCreationPanel());
        } else if (loggedInUser instanceof User) {
            tabbedPane.addTab("  Booking  ", createBookingPanel());
            tabbedPane.addTab("  My Bookings  ", createMyBookingsPanel());
        }

        // Add components to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        add(mainPanel);
    }


    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            this.dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }

    // EVENT PANEL - View all events
    private JPanel createEventPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Upcoming Events");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_DARK);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Title", "City", "Date", "Status", "Max Attendance"};
        eventTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        eventTable = new JTable(eventTableModel);
        styleTable(eventTable);
        eventTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(eventTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton viewBtn = new JButton("View Details");
        styleButton(viewBtn, PRIMARY_COLOR);

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn, new Color(108, 117, 125));

        viewBtn.addActionListener(e -> showEventDetails());
        refreshBtn.addActionListener(e -> loadEvents());

        buttonPanel.add(viewBtn);
        buttonPanel.add(refreshBtn);

        // Only Add Delete Button if user is an Admin
        if (loggedInUser instanceof Admin) {
            JButton deleteBtn = new JButton("Delete Event");
            styleButton(deleteBtn, new Color(220, 53, 69));
            deleteBtn.addActionListener(e -> handleDeleteEvent());
            buttonPanel.add(deleteBtn);
        }

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // BOOKING PANEL - Book tickets
    private JPanel createBookingPanel() {
        // 1. Main Container
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 2. White Card Panel
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        // --- HEADER ---
        JLabel title = new JLabel("Book Tickets");
        title.setFont(HEADER_FONT);
        title.setForeground(PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 25, 0); // Space below title
        cardPanel.add(title, gbc);

        // Reset settings for fields
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridwidth = 1;

        // --- COMPONENTS ---
        JComboBox<String> eventCombo = new JComboBox<>();
        styleComboBox(eventCombo);

        JComboBox<String> ticketCombo = new JComboBox<>();
        styleComboBox(ticketCombo);

        //This ensure only integer value from 1to 20  for the ticket bookings
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        quantitySpinner.setPreferredSize(new Dimension(200, 35));
        JComponent editor = quantitySpinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor)editor).getTextField().setFont(MAIN_FONT);
        }

        JComboBox<String> paymentCombo = new JComboBox<>(new String[]{"cash", "card", "online"});
        styleComboBox(paymentCombo);

        JLabel priceLabel = new JLabel("Total: Rs. 0.00");
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        priceLabel.setForeground(new Color(40, 167, 69)); // Success Green

        // --- DATA LOADING & LISTENERS ---

        // 1. Load Events
        ArrayList<Event> events = eventService.getAllEvents();
        for (Event event : events) {
            if (event.isActive()) {
                eventCombo.addItem(event.getEventId() + " - " + event.getTitle());
            }
        }

        // 2. Event Selection -> Load Tickets
        eventCombo.addActionListener(e -> {
            ticketCombo.removeAllItems();
            String selected = (String) eventCombo.getSelectedItem();
            if (selected != null) {
                int eventId = Integer.parseInt(selected.split(" - ")[0]);
                ArrayList<Ticket> tickets = ticketDAO.getTicketsByEvent(eventId);
                for (Ticket ticket : tickets) {
                    ticketCombo.addItem(ticket.getTicketId() + " - " + ticket.getTicketType() +
                            " (Rs." + ticket.getPrice() + ")");
                }
            }
        });

        // Price Calculation
        Runnable updatePrice = () -> {
            String ticketStr = (String) ticketCombo.getSelectedItem();
            if (ticketStr != null && ticketStr.contains("Rs.")) {
                try {
                    String priceStr = ticketStr.substring(ticketStr.indexOf("Rs.") + 3, ticketStr.indexOf(")"));
                    double price = Double.parseDouble(priceStr);
                    int qty = (int) quantitySpinner.getValue();
                    priceLabel.setText("Total: Rs. " + String.format("%.2f", price * qty));
                } catch (Exception ex) {
                    priceLabel.setText("Total: Rs. 0.00");
                }
            }
        };

        ticketCombo.addActionListener(e -> updatePrice.run());
        quantitySpinner.addChangeListener(e -> updatePrice.run());


        gbc.gridy = 1; gbc.gridx = 0; cardPanel.add(createLabel("Select Event"), gbc);
        gbc.gridy = 2; cardPanel.add(eventCombo, gbc);

        gbc.gridy = 3; cardPanel.add(createLabel("Select Ticket"), gbc);
        gbc.gridy = 4; cardPanel.add(ticketCombo, gbc);

        gbc.gridy = 5; cardPanel.add(createLabel("Quantity"), gbc);
        gbc.gridy = 6; cardPanel.add(quantitySpinner, gbc);

        gbc.gridy = 7; cardPanel.add(createLabel("Payment Method"), gbc);
        gbc.gridy = 8; cardPanel.add(paymentCombo, gbc);

        gbc.gridy = 9; gbc.insets = new Insets(20, 0, 10, 0);
        cardPanel.add(priceLabel, gbc);

        JButton bookBtn = new JButton("Confirm Booking");
        styleButton(bookBtn, PRIMARY_COLOR);

        //  BOOKING LOGIC
        bookBtn.addActionListener(e -> {
            if (!(loggedInUser instanceof User)) {
                JOptionPane.showMessageDialog(this, "Only users can book tickets!", "Permission Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                String ticketStr = (String) ticketCombo.getSelectedItem();
                if (ticketStr == null) {
                    JOptionPane.showMessageDialog(this, "Please select a ticket!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int ticketId = Integer.parseInt(ticketStr.split(" - ")[0]);
                int quantity = (int) quantitySpinner.getValue();
                String paymentMethod = (String) paymentCombo.getSelectedItem();

                Order order = bookingService.bookTickets(loggedInUser.getId(), ticketId, quantity, paymentMethod);

                if (order != null) {
                    JOptionPane.showMessageDialog(this,
                            "Booking Successful!\n\n" +
                                    "Order ID: " + order.getOrderId() + "\n" +
                                    "Total Amount: Rs." + String.format("%.2f", order.getTotalAmount()) + "\n" +
                                    "Payment: " + paymentMethod,
                            "Success", JOptionPane.INFORMATION_MESSAGE);

                    quantitySpinner.setValue(1);
                    priceLabel.setText("Total: Rs. 0.00");

                    loadEvents();
                }

            } catch (InvalidBookingException | InsufficientTicketsException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Failed", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridy = 10;
        cardPanel.add(bookBtn, gbc);


        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BACKGROUND_COLOR);
        centerWrapper.add(cardPanel);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    // VENUE PANEL - Admin only
    private JPanel createVenuePanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Venue Management");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_DARK);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Address", "City", "Type", "Capacity"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        styleTable(table);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(150); // Name
        table.getColumnModel().getColumn(2).setPreferredWidth(200); // Address
        table.getColumnModel().getColumn(5).setPreferredWidth(80);  // Capacity

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);

        Runnable loadVenues = () -> {
            model.setRowCount(0);
            ArrayList<Venue> venues = venueDAO.getAllVenues();
            for (Venue v : venues) {
                model.addRow(new Object[]{
                        v.getVenueId(),
                        v.getName(),
                        v.getAddress(),
                        v.getCity(),
                        v.getType(),
                        v.getCapacity()
                });
            }
        };

        loadVenues.run();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton refreshBtn = new JButton("Refresh List");
        styleButton(refreshBtn, new Color(108, 117, 125)); // Gray Color
        refreshBtn.addActionListener(e -> loadVenues.run());

        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }


    // MY EVENTS PANEL - Organizer only
    private JPanel createMyEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("My Organized Events");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_DARK);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Title", "City", "Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(model);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);

        Runnable loadData = () -> {
            model.setRowCount(0);
            ArrayList<Event> myEvents = eventService.getEventsByOrganizer(loggedInUser.getId());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            for (Event event : myEvents) {
                String status = event.getStatus();
                if (status != null && !status.isEmpty()) {
                    status = status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
                }

                model.addRow(new Object[]{
                        event.getEventId(),
                        event.getTitle(),
                        event.getCity(),
                        sdf.format(event.getEventDate()),
                        status
                });
            }
        };

        loadData.run();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn, Color.GRAY);
        refreshBtn.addActionListener(e -> loadData.run());

        JButton editBtn = new JButton("Edit Event");
        styleButton(editBtn, new Color(255, 193, 7));
        editBtn.setForeground(Color.BLACK);

        editBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an event to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int eventId = (int) model.getValueAt(selectedRow, 0);
            handleEditEvent(eventId);
        });

        buttonPanel.add(refreshBtn);
        buttonPanel.add(editBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // EVENT CREATION PANEL - Organizer only
    private JPanel createEventCreationPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(30, 40, 30, 40)
        ));

        JScrollPane scrollPane = new JScrollPane(cardPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        JLabel titleLabel = new JLabel("Create New Event");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 25, 0);
        cardPanel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 0, 8, 0);

        JTextField titleField = new JTextField(20);
        styleTextField(titleField);
        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Event Title"), gbc);
        gbc.gridx = 1; cardPanel.add(titleField, gbc);

        JTextArea descArea = new JTextArea(3, 20);
        descArea.setFont(MAIN_FONT);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Description"), gbc);
        gbc.gridx = 1; cardPanel.add(descArea, gbc);

        JTextField cityField = new JTextField(20);
        styleTextField(cityField);
        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("City"), gbc);
        gbc.gridx = 1; cardPanel.add(cityField, gbc);

        SpinnerDateModel dateModel = new SpinnerDateModel();
        JSpinner dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateEditor.getTextField().setFont(MAIN_FONT);
        dateSpinner.setPreferredSize(new Dimension(200, 35));

        Calendar minDate = Calendar.getInstance();
        minDate.set(Calendar.HOUR_OF_DAY, 0); minDate.set(Calendar.MINUTE, 0);
        minDate.set(Calendar.SECOND, 0);
        dateModel.setStart(minDate.getTime());

        SpinnerNumberModel hourModel = new SpinnerNumberModel(10, 0, 23, 1);
        SpinnerNumberModel minuteModel = new SpinnerNumberModel(0, 0, 59, 15);
        JSpinner hourSpinner = new JSpinner(hourModel);
        JSpinner minuteSpinner = new JSpinner(minuteModel);

        hourSpinner.setPreferredSize(new Dimension(60, 35));
        minuteSpinner.setPreferredSize(new Dimension(60, 35));
        ((JSpinner.DefaultEditor)hourSpinner.getEditor()).getTextField().setFont(MAIN_FONT);
        ((JSpinner.DefaultEditor)minuteSpinner.getEditor()).getTextField().setFont(MAIN_FONT);

        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        timePanel.setBackground(Color.WHITE);
        timePanel.add(hourSpinner);
        timePanel.add(createLabel(":"));
        timePanel.add(minuteSpinner);
        timePanel.add(createLabel("(HH:MM)"));

        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Event Date"), gbc);
        gbc.gridx = 1; cardPanel.add(dateSpinner, gbc);

        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Event Time"), gbc);
        gbc.gridx = 1; cardPanel.add(timePanel, gbc);

        JTextField maxAttField = new JTextField(20);
        styleTextField(maxAttField);
        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Max Attendance"), gbc);
        gbc.gridx = 1; cardPanel.add(maxAttField, gbc);

        gbc.gridy++; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 10, 0);
        JLabel venueHeader = new JLabel("Venue Details");
        venueHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        venueHeader.setForeground(PRIMARY_COLOR);
        cardPanel.add(venueHeader, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 0, 8, 0);

        JTextField venueNameField = new JTextField(20); styleTextField(venueNameField);
        JTextField venueAddressField = new JTextField(20); styleTextField(venueAddressField);
        JTextField venueTypeField = new JTextField(20); styleTextField(venueTypeField);

        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Venue Name"), gbc);
        gbc.gridx = 1; cardPanel.add(venueNameField, gbc);

        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Venue Address"), gbc);
        gbc.gridx = 1; cardPanel.add(venueAddressField, gbc);

        gbc.gridy++; gbc.gridx = 0; cardPanel.add(createLabel("Venue Type"), gbc);
        gbc.gridx = 1; cardPanel.add(venueTypeField, gbc);

        gbc.gridy++; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 0, 10, 0);
        JLabel ticketHeader = new JLabel("Ticket Configuration");
        ticketHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        ticketHeader.setForeground(PRIMARY_COLOR);
        cardPanel.add(ticketHeader, gbc);

        String[] columns = {"Ticket Type", "Price (Rs)", "Quantity"};
        DefaultTableModel ticketTableModel = new DefaultTableModel(columns, 0);
        JTable ticketTable = new JTable(ticketTableModel);
        styleTable(ticketTable);

        JScrollPane ticketScrollPane = new JScrollPane(ticketTable);
        ticketScrollPane.setPreferredSize(new Dimension(400, 150));
        ticketScrollPane.getViewport().setBackground(Color.WHITE);

        gbc.gridy++; gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(ticketScrollPane, gbc);

        JPanel addTicketPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        addTicketPanel.setBackground(Color.WHITE);

        JTextField ticketTypeField = new JTextField(8); styleTextField(ticketTypeField);
        JTextField ticketPriceField = new JTextField(6); styleTextField(ticketPriceField);
        JTextField ticketQtyField = new JTextField(5); styleTextField(ticketQtyField);

        JButton addTicketBtn = new JButton("Add");
        styleButton(addTicketBtn, PRIMARY_COLOR);

        JButton removeTicketBtn = new JButton("Remove");
        styleButton(removeTicketBtn, new Color(220, 53, 69)); // Red

        JButton useDefaultBtn = new JButton("Auto-Generate");
        styleButton(useDefaultBtn, ACCENT_COLOR);

        addTicketPanel.add(createLabel("Type:")); addTicketPanel.add(ticketTypeField);
        addTicketPanel.add(createLabel("Price:")); addTicketPanel.add(ticketPriceField);
        addTicketPanel.add(createLabel("Qty:")); addTicketPanel.add(ticketQtyField);
        addTicketPanel.add(addTicketBtn);
        addTicketPanel.add(removeTicketBtn);
        addTicketPanel.add(useDefaultBtn);

        gbc.gridy++;
        cardPanel.add(addTicketPanel, gbc);

        JButton createBtn = new JButton("Create Event");
        styleButton(createBtn, new Color(40, 167, 69)); // Green
        createBtn.setPreferredSize(new Dimension(200, 45));

        gbc.gridy++; gbc.insets = new Insets(30, 0, 0, 0);
        cardPanel.add(createBtn, gbc);

        addTicketBtn.addActionListener(e -> {
            try {
                String type = ticketTypeField.getText().trim();
                String priceStr = ticketPriceField.getText().trim();
                String qtyStr = ticketQtyField.getText().trim();

                if (type.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all ticket fields!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double price = Double.parseDouble(priceStr);
                int qty = Integer.parseInt(qtyStr);
                if (price <= 0 || qty <= 0) {
                    JOptionPane.showMessageDialog(this, "Price and quantity must be greater than 0!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ticketTableModel.addRow(new Object[]{type, price, qty});
                ticketTypeField.setText(""); ticketPriceField.setText(""); ticketQtyField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number format!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        removeTicketBtn.addActionListener(e -> {
            int selectedRow = ticketTable.getSelectedRow();
            if (selectedRow != -1) ticketTableModel.removeRow(selectedRow);
            else JOptionPane.showMessageDialog(this, "Please select a ticket to remove!", "No Selection", JOptionPane.WARNING_MESSAGE);
        });

        useDefaultBtn.addActionListener(e -> {
            try {
                String maxAttStr = maxAttField.getText().trim();
                if (maxAttStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Max Attendance first!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int maxAttendance = Integer.parseInt(maxAttStr);
                int regularQty = (int) (maxAttendance * 0.60);
                int vipQty = (int) (maxAttendance * 0.30);
                int premiumQty = (int) (maxAttendance * 0.10);

                ticketTableModel.setRowCount(0);
                ticketTableModel.addRow(new Object[]{"Regular", 500.0, regularQty});
                ticketTableModel.addRow(new Object[]{"VIP", 1500.0, vipQty});
                ticketTableModel.addRow(new Object[]{"Premium", 3000.0, premiumQty});
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid max attendance value!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        createBtn.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                String desc = descArea.getText().trim();
                String city = cityField.getText().trim();
                String maxAttStr = maxAttField.getText().trim();

                if (title.isEmpty() || city.isEmpty() || maxAttStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all required fields!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Date selectedDate = (Date) dateSpinner.getValue();
                int hour = (int) hourSpinner.getValue();
                int minute = (int) minuteSpinner.getValue();

                Calendar eventDateTime = Calendar.getInstance();
                eventDateTime.setTime(selectedDate);
                eventDateTime.set(Calendar.HOUR_OF_DAY, hour);
                eventDateTime.set(Calendar.MINUTE, minute);
                eventDateTime.set(Calendar.SECOND, 0);

                Calendar now = Calendar.getInstance();
                if (eventDateTime.before(now)) {
                    JOptionPane.showMessageDialog(this, "Event date must be in the future!", "Invalid Date", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int maxAtt = Integer.parseInt(maxAttStr);

                String vName = venueNameField.getText().trim();
                String vAddr = venueAddressField.getText().trim();
                String vType = venueTypeField.getText().trim();

                if (vName.isEmpty() || vAddr.isEmpty() || vType.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all Venue details!");
                    return;
                }
                Venue newVenue = new Venue(0, vName, vAddr, city, vType, maxAtt);

                if (!venueDAO.addVenue(newVenue)) {
                    JOptionPane.showMessageDialog(this, "Failed to create Venue. Event creation aborted.");
                    return;
                }

                int venueId = newVenue.getVenueId();


                if (ticketTableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "Please add at least one ticket type!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Event event = new Event(0, title, desc, city, eventDateTime.getTime(), maxAtt);
                event.setVenueId(venueId);
                event.setOrganizerId(loggedInUser.getId());

                if (eventService.createEvent(event)) {
                    boolean allTicketsCreated = true;
                    for (int i = 0; i < ticketTableModel.getRowCount(); i++) {
                        String type = (String) ticketTableModel.getValueAt(i, 0);
                        double price = (double) ticketTableModel.getValueAt(i, 1);
                        int qty = (int) ticketTableModel.getValueAt(i, 2);
                        Ticket ticket = new Ticket(0, event.getEventId(), type, price, qty);
                        if (!ticketDAO.addTicket(ticket)) allTicketsCreated = false;
                    }

                    if (allTicketsCreated) {
                        JOptionPane.showMessageDialog(this, "Event Created Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                        titleField.setText(""); descArea.setText(""); cityField.setText(""); maxAttField.setText("");
                        ticketTableModel.setRowCount(0);
                        dateSpinner.setValue(new Date()); hourSpinner.setValue(10); minuteSpinner.setValue(0);
                        loadEvents();
                    } else {
                        JOptionPane.showMessageDialog(this, "Event created but tickets failed!", "Warning", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create event!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // MY BOOKINGS PANEL - User only
    private JPanel createMyBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("My Booking History");
        titleLabel.setFont(HEADER_FONT);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Order ID", "Event ID", "Event Name", "Date", "Amount", "Status", "Payment"};

        myBookingsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        myBookingsTable = new JTable(myBookingsTableModel);

        styleTable(myBookingsTable);

        myBookingsTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Order ID
        myBookingsTable.getColumnModel().getColumn(1).setPreferredWidth(80);  // Event ID
        myBookingsTable.getColumnModel().getColumn(2).setPreferredWidth(200); // Event Name

        panel.add(new JScrollPane(myBookingsTable), BorderLayout.CENTER);

        loadMyBookings();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton refreshBtn = new JButton("Refresh");
        styleButton(refreshBtn, PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> loadMyBookings());

        JButton cancelBtn = new JButton("Cancel Booking");
        styleButton(cancelBtn, new Color(220, 53, 69)); // Red

        cancelBtn.addActionListener(e -> {
            int selectedRow = myBookingsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select a booking to cancel!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }


            String currentStatus = (String) myBookingsTableModel.getValueAt(selectedRow, 5);

            if ("cancelled".equalsIgnoreCase(currentStatus)) {
                JOptionPane.showMessageDialog(this,
                        "This booking is already cancelled.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            int orderId = (int) myBookingsTableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel Order #" + orderId + "?",
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (bookingService.cancelBooking(orderId)) {
                    JOptionPane.showMessageDialog(this,
                            "Booking cancelled successfully!");
                    loadMyBookings();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Failed to cancel booking.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        buttonPanel.add(refreshBtn);
        buttonPanel.add(cancelBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadMyBookings() {
        if (myBookingsTableModel == null) return;
        myBookingsTableModel.setRowCount(0);

        ArrayList<Order> orders = orderDAO.getOrdersByUser(loggedInUser.getId());
        if (orders == null) return;

        ArrayList<Event> allEvents = eventService.getAllEvents();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Order order : orders) {
            String eventName = "Unknown";
            Object eventIdObj = "N/A";

            int ticketId = orderDAO.getTicketIdForOrder(order.getOrderId());

            if (ticketId > 0) {
                Event matchedEvent = findEventByTicketId(ticketId, allEvents);
                if (matchedEvent != null) {
                    eventName = matchedEvent.getTitle();
                    eventIdObj = matchedEvent.getEventId();
                }
            }

            String status = order.getStatus();
            if (status != null && !status.isEmpty()) {
                status = status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
            }

            myBookingsTableModel.addRow(new Object[]{
                    order.getOrderId(),
                    eventIdObj,
                    eventName,
                    sdf.format(order.getOrderDate()),
                    "Rs. " + String.format("%.2f", order.getTotalAmount()),
                    status,
                    order.getPaymentMethod()
            });
        }
    }
    // ORGANIZERS PANEL - Admin only
    private JPanel createOrganizersPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Registered Organizers");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_DARK);
        panel.add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Email", "Phone"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);

        Runnable loadData = () -> {
            model.setRowCount(0);
            ArrayList<Organizer> organizers = organizerDAO.getAllOrganizers();

            for (Organizer org : organizers) {
                String phones = String.join(", ", org.getPhoneNumbers());
                model.addRow(new Object[]{
                        org.getId(),
                        org.getFullName(),
                        org.getEmail(),
                        phones
                });
            }
        };

        loadData.run();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton refreshBtn = new JButton("Refresh List");
        styleButton(refreshBtn, PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> loadData.run());

        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAdminManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new javax.swing.border.EmptyBorder(20, 20, 20, 20));

        //LEFT SIDE - CREATE ADMIN FORM
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new Color(230, 230, 230), 1),
                new javax.swing.border.EmptyBorder(20, 20, 20, 20)
        ));

        formPanel.setPreferredSize(new Dimension(350, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel titleLabel = new JLabel("Create New Admin");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(titleLabel, gbc);

        gbc.insets = new Insets(5, 0, 5, 0);

        JTextField usernameField = new JTextField();
        styleTextField(usernameField);

        gbc.gridy++; formPanel.add(createLabel("Username"), gbc);
        gbc.gridy++; formPanel.add(usernameField, gbc);

        JPasswordField passField = new JPasswordField();
        styleTextField(passField);

        gbc.gridy++; formPanel.add(createLabel("Password"), gbc);
        gbc.gridy++; formPanel.add(passField, gbc);

        JPasswordField confirmPassField = new JPasswordField();
        styleTextField(confirmPassField);

        gbc.gridy++; formPanel.add(createLabel("Confirm Password"), gbc);
        gbc.gridy++; formPanel.add(confirmPassField, gbc);

        JButton createBtn = new JButton("Create Admin");
        styleButton(createBtn, PRIMARY_COLOR);

        gbc.gridy++;
        gbc.insets = new Insets(25, 0, 0, 0);
        formPanel.add(createBtn, gbc);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(BACKGROUND_COLOR);
        formWrapper.add(formPanel, BorderLayout.NORTH);

        // RIGHT SIDE - EXISTING ADMINS TABLE (Updated)
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setBackground(BACKGROUND_COLOR);

        JLabel listTitle = new JLabel("Existing Admins");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        listTitle.setForeground(new Color(80, 80, 80));
        tablePanel.add(listTitle, BorderLayout.NORTH);

        String[] columns = {"Admin ID", "Name"};
        DefaultTableModel adminModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable adminTable = new JTable(adminModel);
        styleTable(adminTable);

        adminTable.getColumnModel().getColumn(0).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(adminTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        tablePanel.add(scrollPane, BorderLayout.CENTER);
        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        refreshPanel.setBackground(BACKGROUND_COLOR);

        JButton refreshBtn = new JButton("Refresh List");
        styleButton(refreshBtn, new Color(108, 117, 125));
        refreshBtn.setPreferredSize(new Dimension(130, 35));

        refreshPanel.add(refreshBtn);
        tablePanel.add(refreshPanel, BorderLayout.SOUTH);

        Runnable loadAdmins = () -> {
            adminModel.setRowCount(0);
            ArrayList<Admin> admins = adminDAO.getAllAdmins();
            for (Admin a : admins) {
                adminModel.addRow(new Object[]{ a.getId(), a.getFullName() });
            }
        };

        loadAdmins.run();

        refreshBtn.addActionListener(e -> loadAdmins.run());

        createBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Admin newAdmin = new Admin(0, username, password);

            if (adminDAO.createAdmin(newAdmin)) {
                JOptionPane.showMessageDialog(this, "Admin created successfully!");
                usernameField.setText("");
                passField.setText("");
                confirmPassField.setText("");

                loadAdmins.run();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create Admin. Username might exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(formWrapper, BorderLayout.WEST);
        panel.add(tablePanel, BorderLayout.CENTER);

        return panel;
    }

    private void loadEvents() {
        eventTableModel.setRowCount(0);
        ArrayList<Event> events = eventService.getAllEvents();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Event event : events) {
            Object[] row = {
                    event.getEventId(),
                    event.getTitle(),
                    event.getCity(),
                    sdf.format(event.getEventDate()),
                    event.getStatus(),
                    event.getMaxAttendance()
            };
            eventTableModel.addRow(row);
        }
    }

    private void styleTable(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40)); // Height

        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                label.setBackground(PRIMARY_COLOR);
                label.setForeground(Color.WHITE);

                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setHorizontalAlignment(JLabel.CENTER);

                label.setOpaque(true);

                label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(255, 255, 255, 50)));

                return label;
            }
        });

        table.setFont(MAIN_FONT);
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(232, 240, 254));
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230));

        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
    }

    private Event findEventByTicketId(int ticketId, ArrayList<Event> allEvents) {
        for (Event event : allEvents) {

            ArrayList<Ticket> eventTickets = ticketDAO.getTicketsByEvent(event.getEventId());

            if (eventTickets != null) {
                for (Ticket ticket : eventTickets) {
                    if (ticket.getTicketId() == ticketId) {
                        return event;
                    }
                }
            }
        }
        return null;
    }


    private void styleTextField(JTextField field) {
        field.setFont(MAIN_FONT);
        field.setBackground(new Color(250, 250, 250));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 35));
    }

    private void styleComboBox(JComboBox box) {
        box.setFont(MAIN_FONT);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(box.getPreferredSize().width, 35));
    }

    private void styleButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bgColor.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bgColor); }
        });
    }
    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_DARK);
        return l;
    }

    private void handleDeleteEvent() {
        int selectedRow = eventTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an event to delete!",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int eventId = (int) eventTableModel.getValueAt(selectedRow, 0);
        String title = (String) eventTableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the event: '" + title + "'?\n" +
                        "This action cannot be undone.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (eventService.deleteEvent(eventId)) {
                JOptionPane.showMessageDialog(this,
                        "Event deleted successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                loadEvents();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete event. It might have active bookings.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEventDetails() {
        int selectedRow = eventTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select an event!",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int eventId = (int) eventTableModel.getValueAt(selectedRow, 0);
        Event event = eventService.getEventById(eventId);

        if (event != null) {
            Venue venue = venueDAO.getVenueById(event.getVenueId());
            Organizer organizer = organizerDAO.getOrganizerById(event.getOrganizerId());

            String details = String.format(
                    "Event Details\n" +
                            "═══════════════════════════════\n\n" +
                            "ID: %d\n" +
                            "Title: %s\n" +
                            "City: %s\n" +
                            "Date: %s\n" +
                            "Status: %s\n" +
                            "Max Attendance: %d\n\n" +
                            "Venue: %s\n" +
                            "Organizer: %s\n\n" +
                            "Description:\n%s",
                    event.getEventId(),
                    event.getTitle(),
                    event.getCity(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(event.getEventDate()),
                    event.getStatus().toUpperCase(),
                    event.getMaxAttendance(),
                    venue != null ? venue.getName() : "N/A",
                    organizer != null ? organizer.getFullName() : "N/A",
                    event.getDescription() != null ? event.getDescription() : "No description"
            );

            JOptionPane.showMessageDialog(this, details,
                    "Event Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }

      private void handleEditEvent(int eventId) {

          Event event = eventService.getEventById(eventId);
          if (event == null) return;
          Venue currentVenue = venueDAO.getVenueById(event.getVenueId());
          JDialog editDialog = new JDialog(this, "Edit Event: " + event.getTitle(), true);
          editDialog.setSize(450, 650);
          editDialog.setLayout(new BorderLayout());
          editDialog.setLocationRelativeTo(this);

          JPanel formPanel = new JPanel(new GridBagLayout());
          GridBagConstraints gbc = new GridBagConstraints();
          gbc.insets = new Insets(5, 5, 5, 5);
          gbc.fill = GridBagConstraints.HORIZONTAL;

          JTextField titleField = new JTextField(event.getTitle(), 20);
          JTextArea descArea = new JTextArea(event.getDescription(), 3, 20);
          JTextField cityField = new JTextField(event.getCity(), 20);
          JTextField maxAttField = new JTextField(String.valueOf(event.getMaxAttendance()), 20);

          JScrollPane descScroll = new JScrollPane(descArea);

          Calendar currentEventTime = Calendar.getInstance();
          currentEventTime.setTime(event.getEventDate());

          SpinnerDateModel dateModel = new SpinnerDateModel();
          dateModel.setValue(event.getEventDate());
          JSpinner dateSpinner = new JSpinner(dateModel);
          JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
          dateSpinner.setEditor(dateEditor);

          int currentHour = currentEventTime.get(Calendar.HOUR_OF_DAY);
          int currentMinute = currentEventTime.get(Calendar.MINUTE);
          SpinnerNumberModel hourModel = new SpinnerNumberModel(currentHour, 0, 23, 1);
          SpinnerNumberModel minuteModel = new SpinnerNumberModel(currentMinute, 0, 59, 15);
          JSpinner hourSpinner = new JSpinner(hourModel);
          JSpinner minuteSpinner = new JSpinner(minuteModel);

          JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
          timePanel.add(hourSpinner); timePanel.add(new JLabel(":")); timePanel.add(minuteSpinner);

          JComboBox<String> statusCombo = new JComboBox<>(new String[]{"planned", "ongoing", "completed", "cancelled"});
          statusCombo.setSelectedItem(event.getStatus());

          JTextField vNameField = new JTextField(currentVenue != null ? currentVenue.getName() : "", 20);
          JTextField vAddrField = new JTextField(currentVenue != null ? currentVenue.getAddress() : "", 20);
          JTextField vTypeField = new JTextField(currentVenue != null ? currentVenue.getType() : "", 20);

          gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Title:"), gbc);
          gbc.gridx = 1; formPanel.add(titleField, gbc);

          gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Description:"), gbc);
          gbc.gridx = 1; formPanel.add(descScroll, gbc);

          gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("City:"), gbc);
          gbc.gridx = 1; formPanel.add(cityField, gbc);

          gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Date:"), gbc);
          gbc.gridx = 1; formPanel.add(dateSpinner, gbc);

          gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Time:"), gbc);
          gbc.gridx = 1; formPanel.add(timePanel, gbc);

          gbc.gridx = 0; gbc.gridy = 5; formPanel.add(new JLabel("Max Att:"), gbc);
          gbc.gridx = 1; formPanel.add(maxAttField, gbc);

          gbc.gridx = 0; gbc.gridy = 6; formPanel.add(new JLabel("Status:"), gbc);
          gbc.gridx = 1; formPanel.add(statusCombo, gbc);
          gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
          JLabel vHeader = new JLabel("Venue Details");
          vHeader.setForeground(new Color(0, 120, 215));
          vHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
          vHeader.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
          formPanel.add(vHeader, gbc);
          gbc.gridwidth = 1;
          gbc.gridx = 0; gbc.gridy = 8; formPanel.add(new JLabel("Venue Name:"), gbc);
          gbc.gridx = 1; formPanel.add(vNameField, gbc);

          gbc.gridx = 0; gbc.gridy = 9; formPanel.add(new JLabel("Address:"), gbc);
          gbc.gridx = 1; formPanel.add(vAddrField, gbc);

          gbc.gridx = 0; gbc.gridy = 10; formPanel.add(new JLabel("Type:"), gbc);
          gbc.gridx = 1; formPanel.add(vTypeField, gbc);

          JButton saveBtn = new JButton("Update Event");
          saveBtn.setBackground(new Color(0, 120, 215));
          saveBtn.setForeground(Color.WHITE);

          saveBtn.addActionListener(e -> {
              try {
                  // Validation
                  String newTitle = titleField.getText().trim();
                  String vName = vNameField.getText().trim();
                  String vAddr = vAddrField.getText().trim();
                  String vType = vTypeField.getText().trim();
                  String newCity = cityField.getText().trim();
                  int newMaxAtt = Integer.parseInt(maxAttField.getText().trim());

                  if (newTitle.isEmpty() || vName.isEmpty() || newCity.isEmpty()) {
                      JOptionPane.showMessageDialog(editDialog, "Title, City, and Venue Name are required.");
                      return;
                  }

                  Date sDate = (Date) dateSpinner.getValue();
                  Calendar cal = Calendar.getInstance();
                  cal.setTime(sDate);
                  cal.set(Calendar.HOUR_OF_DAY, (int) hourSpinner.getValue());
                  cal.set(Calendar.MINUTE, (int) minuteSpinner.getValue());
                  cal.set(Calendar.SECOND, 0);

                  Venue newVenueObj = new Venue(0, vName, vAddr, newCity, vType, newMaxAtt);

                  if (venueDAO.addVenue(newVenueObj)) {

                      event.setTitle(newTitle);
                      event.setDescription(descArea.getText().trim());
                      event.setCity(newCity);
                      event.setEventDate(cal.getTime());
                      event.setMaxAttendance(newMaxAtt);
                      event.setStatus((String) statusCombo.getSelectedItem());
                      event.setVenueId(newVenueObj.getVenueId());

                      if (eventService.updateEventByOrganizer(event, loggedInUser.getId())) {
                          JOptionPane.showMessageDialog(editDialog, "Event & Venue Updated Successfully!");
                          editDialog.dispose();
                          createMyEventsPanel();
                      } else {
                          JOptionPane.showMessageDialog(editDialog, "Failed to update event record.");
                      }
                  } else {
                      JOptionPane.showMessageDialog(editDialog, "Failed to update venue details.");
                  }

              } catch (NumberFormatException ex) {
                  JOptionPane.showMessageDialog(editDialog, "Invalid Number Format");
              }
          });

          JPanel btnPanel = new JPanel();
          btnPanel.add(saveBtn);
          editDialog.add(formPanel, BorderLayout.CENTER);
          editDialog.add(btnPanel, BorderLayout.SOUTH);
          editDialog.setVisible(true);
      }

}