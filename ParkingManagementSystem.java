import java.util.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

// Base Class
class Vehicle 
{
    private String vehicleNumber;
    private String type;

    public Vehicle(String vehicleNumber, String type) 
    {
        this.vehicleNumber = vehicleNumber;
        this.type = type;
    }

    public String getVehicleNumber() 
    {
        return vehicleNumber;
    }

    public String getType()
    {
        return type;
    }

    @Override
    public String toString() 
    {
        return type + " - " + vehicleNumber;
    }
}

// Car subclass
class Car extends Vehicle 
{
    public Car(String vehicleNumber) 
    {
        super(vehicleNumber, "Car");
    }
}

// Bike subclass
class Bike extends Vehicle 
{
    public Bike(String vehicleNumber) 
    {
        super(vehicleNumber, "Bike");
    }
}

// Parking Slot
class ParkingSlot 
{
    int slotNumber;
    boolean isOccupied;
    Vehicle vehicle;
    Long entryTime;

    public ParkingSlot(int slotNumber) 
    {
        this.slotNumber = slotNumber;
        this.isOccupied = false;
        this.vehicle = null;
        this.entryTime = null;
    }
}

// Enhanced Parking System
class ParkingSystem 
{
    private ParkingSlot[] slots;
    private int totalSlots;
    private int availableSlots;

    public ParkingSystem(int totalSlots) 
    {
        this.totalSlots = totalSlots;
        this.slots = new ParkingSlot[totalSlots];
        this.availableSlots = totalSlots;
        
        // Initialize slots
        for (int i = 0; i < totalSlots; i++) 
        {
            slots[i] = new ParkingSlot(i + 1);
        }
    }

    // Park vehicle (finds first available slot)
    public int parkVehicle(Vehicle vehicle) 
    {
        if (availableSlots == 0) 
        {
            System.out.println("Sorry! Parking is FULL.");
            return -1;
        }

        for (ParkingSlot slot : slots) 
        {
            if (!slot.isOccupied) 
            {
                slot.isOccupied = true;
                slot.vehicle = vehicle;
                slot.entryTime = System.currentTimeMillis();
                availableSlots--;
                
                System.out.println(" " + vehicle + " parked at Slot " + slot.slotNumber);
                return slot.slotNumber;
            }
        }
        return -1;
    }

    // Remove vehicle by slot number
    public void removeVehicle(int slotNumber) 
    {
        if (slotNumber < 1 || slotNumber > totalSlots) 
        {
            System.out.println("Invalid slot number!");
            return;
        }

        ParkingSlot slot = slots[slotNumber - 1];
        if (!slot.isOccupied) 
        {
            System.out.println("Slot " + slotNumber + " is already empty!");
            return;
        }

        // Calculate parking duration and fee
        long exitTime = System.currentTimeMillis();
        long durationSeconds = (exitTime - slot.entryTime) / 1000;
        double fee = calculateFee(slot.vehicle.getType(), durationSeconds);

        // Clear slot
        slot.isOccupied = false;
        slot.vehicle = null;
        slot.entryTime = null;
        availableSlots++;

        System.out.println("\nVehicle Exit Summary:");
        System.out.println("   Vehicle: " + slot.vehicle);
        System.out.println("   Slot: " + slotNumber);
        System.out.printf("   Parking Duration: %d seconds (%.1f minutes)\n", 
                         durationSeconds, durationSeconds / 60.0);
        System.out.printf("   Total Fee: Rs %.2f\n", fee);
    }

    // Polymorphic fee calculation
    private double calculateFee(String type, long durationSeconds) 
    {
        double ratePerMinute;
        if (type.equals("Car")) 
        {
            ratePerMinute = 5.0;  // 5 Rupees per minute for Car
        } else 
        {
         
            ratePerMinute = 3.0;  // 3 Rupees per minute for Bike
        }
        return (durationSeconds / 60.0) * ratePerMinute;
    }

    // Display all slots status
    public void displaySlots() 
    {
        System.out.println("\n=== PARKING SLOTS STATUS ===");
        System.out.printf("%-8s %-12s %-15s %s\n", "Slot", "Status", "Vehicle", "Entry Time");
        System.out.println("-----------------------------------------------------");
        
        for (ParkingSlot slot : slots) 
        {
            String status = slot.isOccupied ? "OCCUPIED" : "AVAILABLE";
            String vehicleInfo = slot.isOccupied ? slot.vehicle.toString() : "-";
            String entryTime = slot.isOccupied ? 
                formatTime(slot.entryTime) : "-";
            
            System.out.printf("%-8d %-12s %-15s %s\n", 
                            slot.slotNumber, status, vehicleInfo, entryTime);
        }
        System.out.printf("\nAvailable Slots: %d/%d\n", availableSlots, totalSlots);
    }

    // Find available slots count for specific vehicle type
    public void findAvailableSlots(String vehicleType) 
    {
        int count = 0;
        for (ParkingSlot slot : slots) 
        {
            if (!slot.isOccupied) 
            {
                count++;
            }
        }
        System.out.println("Available slots for " + vehicleType + ": " + count);
    }

    private String formatTime(Long timestamp) 
    {
        if (timestamp == null) return "-";
        return new Date(timestamp).toString().substring(11, 19);
    }
}

// Main Menu Class - GUI Version
public class ParkingManagementSystem 
{
    public static void main(String[] args) 
    {
        SwingUtilities.invokeLater(() -> {
            ParkingSystem parkingSystem = new ParkingSystem(10);
            new ParkingGUI(parkingSystem);
        });
    }
}

// GUI Class
class ParkingGUI extends JFrame 
{
    private ParkingSystem parkingSystem;
    private JComboBox<String> vehicleTypeCombo;
    private JTextField vehicleNumberField;
    private JTextField slotNumberField;
    private JTable slotsTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private Color darkBlue = new Color(25, 55, 109);
    private Color lightGray = new Color(240, 240, 240);
    private Color green = new Color(34, 139, 34);
    private Color white = Color.WHITE;

    public ParkingGUI(ParkingSystem parkingSystem) 
    {
        this.parkingSystem = parkingSystem;
        initializeGUI();
    }

    private void initializeGUI() 
    {
        setTitle("Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(lightGray);

        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Main Content Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(lightGray);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left Panel - Input Controls
        JPanel leftPanel = createInputPanel();
        mainPanel.add(leftPanel, BorderLayout.WEST);

        // Right Panel - Slots Table
        JPanel rightPanel = createTablePanel();
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);

        setVisible(true);
        updateSlotsTable();
    }

    private JPanel createHeaderPanel() 
    {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(darkBlue);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("🅿️  PARKING MANAGEMENT SYSTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(white);

        headerPanel.add(titleLabel);
        return headerPanel;
    }

    private JPanel createInputPanel() 
    {
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(10, 1, 5, 10));
        inputPanel.setBackground(white);
        inputPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
            "Operations", 
            javax.swing.border.TitledBorder.LEFT, 
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            darkBlue
        ));

        // Park Vehicle Section
        JLabel parkLabel = new JLabel("PARK VEHICLE");
        parkLabel.setFont(new Font("Arial", Font.BOLD, 12));
        parkLabel.setForeground(darkBlue);
        inputPanel.add(parkLabel);

        JLabel typeLabel = new JLabel("Vehicle Type:");
        typeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        inputPanel.add(typeLabel);

        vehicleTypeCombo = new JComboBox<>(new String[]{"Car", "Bike"});
        vehicleTypeCombo.setBackground(white);
        vehicleTypeCombo.setFont(new Font("Arial", Font.PLAIN, 11));
        inputPanel.add(vehicleTypeCombo);

        JLabel numberLabel = new JLabel("Vehicle Number:");
        numberLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        inputPanel.add(numberLabel);

        vehicleNumberField = new JTextField();
        vehicleNumberField.setFont(new Font("Arial", Font.PLAIN, 11));
        inputPanel.add(vehicleNumberField);

        JButton parkButton = createButton("Park Vehicle", green);
        parkButton.addActionListener(e -> parkVehicle());
        inputPanel.add(parkButton);

        // Remove Vehicle Section
        JLabel removeLabel = new JLabel("REMOVE VEHICLE");
        removeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        removeLabel.setForeground(darkBlue);
        inputPanel.add(removeLabel);

        JLabel slotLabel = new JLabel("Slot Number:");
        slotLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        inputPanel.add(slotLabel);

        slotNumberField = new JTextField();
        slotNumberField.setFont(new Font("Arial", Font.PLAIN, 11));
        inputPanel.add(slotNumberField);

        JButton removeButton = createButton("Remove Vehicle", green);
        removeButton.addActionListener(e -> removeVehicle());
        inputPanel.add(removeButton);

        return inputPanel;
    }

    private JPanel createTablePanel() 
    {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(white);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
            "Parking Slots Status", 
            javax.swing.border.TitledBorder.LEFT, 
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            darkBlue
        ));

        // Table Setup
        String[] columns = {"Slot #", "Status", "Vehicle", "Entry Time"};
        tableModel = new DefaultTableModel(columns, 0) 
        {
            @Override
            public boolean isCellEditable(int row, int column) 
            {
                return false;
            }
        };

        slotsTable = new JTable(tableModel);
        slotsTable.setFont(new Font("Arial", Font.PLAIN, 11));
        slotsTable.setRowHeight(25);
        slotsTable.setSelectionBackground(new Color(200, 220, 255));
        slotsTable.getTableHeader().setBackground(darkBlue);
        slotsTable.getTableHeader().setForeground(white);
        slotsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(slotsTable);
        scrollPane.getViewport().setBackground(white);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Button Panel below table
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(white);

        JButton refreshButton = createButton("Refresh", green);
        refreshButton.addActionListener(e -> updateSlotsTable());

        JButton exitButton = createButton("Exit", new Color(178, 34, 34));
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(refreshButton);
        buttonPanel.add(exitButton);

        tablePanel.add(buttonPanel, BorderLayout.SOUTH);

        return tablePanel;
    }

    private JPanel createFooterPanel() 
    {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(darkBlue);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        statusLabel = new JLabel("Status: Ready");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(white);

        footerPanel.add(statusLabel, BorderLayout.WEST);

        return footerPanel;
    }

    private JButton createButton(String text, Color color) 
    {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(white);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 35));

        // Hover effect
        button.addMouseListener(new MouseAdapter() 
        {
            @Override
            public void mouseEntered(MouseEvent e) 
            {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) 
            {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void parkVehicle() 
    {
        try 
        {
            String type = (String) vehicleTypeCombo.getSelectedItem();
            String number = vehicleNumberField.getText().trim();

            if (number.isEmpty()) 
            {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a vehicle number!", 
                    "Input Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            Vehicle vehicle = type.equals("Car") ? 
                            new Car(number) : new Bike(number);

            int slotNumber = parkingSystem.parkVehicle(vehicle);

            if (slotNumber != -1) 
            {
                JOptionPane.showMessageDialog(this, 
                    vehicle + " parked successfully at Slot " + slotNumber + "!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                statusLabel.setText("Status: " + vehicle + " parked at Slot " + slotNumber);
                vehicleNumberField.setText("");
                updateSlotsTable();
            } else 
            {
                JOptionPane.showMessageDialog(this, 
                    "Parking is FULL!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                statusLabel.setText("Status: Parking is FULL");
            }
        } 
        catch (Exception e) 
        {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeVehicle() 
    {
        try 
        {
            String slotStr = slotNumberField.getText().trim();

            if (slotStr.isEmpty()) 
            {
                JOptionPane.showMessageDialog(this, 
                    "Please enter a slot number!", 
                    "Input Error", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            int slotNumber = Integer.parseInt(slotStr);

            // Get the slot before clearing it
            java.lang.reflect.Field slotsField = parkingSystem.getClass().getDeclaredField("slots");
            slotsField.setAccessible(true);
            ParkingSlot[] slots = (ParkingSlot[]) slotsField.get(parkingSystem);

            if (slotNumber < 1 || slotNumber > slots.length) 
            {
                JOptionPane.showMessageDialog(this, 
                    "Invalid slot number!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            ParkingSlot slot = slots[slotNumber - 1];
            if (!slot.isOccupied) 
            {
                JOptionPane.showMessageDialog(this, 
                    "Slot " + slotNumber + " is already empty!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Calculate fee
            long exitTime = System.currentTimeMillis();
            long durationSeconds = (exitTime - slot.entryTime) / 1000;
            double fee = calculateFee(slot.vehicle.getType(), durationSeconds);

            parkingSystem.removeVehicle(slotNumber);

            String message = String.format(
                "Vehicle: %s\nSlot: %d\nDuration: %d seconds (%.1f minutes)\nFee: Rs %.2f",
                slot.vehicle,
                slotNumber,
                durationSeconds,
                durationSeconds / 60.0,
                fee
            );

            JOptionPane.showMessageDialog(this, 
                message, 
                "Vehicle Removed", 
                JOptionPane.INFORMATION_MESSAGE);

            statusLabel.setText("Status: Vehicle removed from Slot " + slotNumber + " - Fee: Rs " + String.format("%.2f", fee));
            slotNumberField.setText("");
            updateSlotsTable();
        } 
        catch (NumberFormatException e) 
        {
            JOptionPane.showMessageDialog(this, 
                "Please enter a valid slot number!", 
                "Input Error", 
                JOptionPane.ERROR_MESSAGE);
        } 
        catch (Exception e) 
        {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private double calculateFee(String type, long durationSeconds) 
    {
        double ratePerMinute = type.equals("Car") ? 5.0 : 3.0;
        return (durationSeconds / 60.0) * ratePerMinute;
    }

    private void updateSlotsTable() 
    {
        try 
        {
            tableModel.setRowCount(0);

            java.lang.reflect.Field slotsField = parkingSystem.getClass().getDeclaredField("slots");
            java.lang.reflect.Field totalSlotsField = parkingSystem.getClass().getDeclaredField("totalSlots");
            java.lang.reflect.Field availableSlotsField = parkingSystem.getClass().getDeclaredField("availableSlots");

            slotsField.setAccessible(true);
            totalSlotsField.setAccessible(true);
            availableSlotsField.setAccessible(true);

            ParkingSlot[] slots = (ParkingSlot[]) slotsField.get(parkingSystem);
            int availableSlots = availableSlotsField.getInt(parkingSystem);
            int totalSlots = totalSlotsField.getInt(parkingSystem);

            for (ParkingSlot slot : slots) 
            {
                String status = slot.isOccupied ? "OCCUPIED" : "AVAILABLE";
                String vehicleInfo = slot.isOccupied ? slot.vehicle.toString() : "-";
                String entryTime = slot.isOccupied ? formatTime(slot.entryTime) : "-";

                tableModel.addRow(new Object[]{
                    slot.slotNumber,
                    status,
                    vehicleInfo,
                    entryTime
                });
            }

            statusLabel.setText("Status: Available Slots: " + availableSlots + "/" + totalSlots);
        } 
        catch (Exception e) 
        {
            System.err.println("Error updating table: " + e.getMessage());
        }
    }

    private String formatTime(Long timestamp) 
    {
        if (timestamp == null) return "-";
        return new Date(timestamp).toString().substring(11, 19);
    }
}