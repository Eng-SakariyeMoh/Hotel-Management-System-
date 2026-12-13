package forms;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import database.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookingsForm extends JFrame {
    private JTextField txtId, txtTotal;
    private JComboBox<String> cmbGuest, cmbRoom, cmbStatus;
    private JTextField txtCheckIn, txtCheckOut;
    private JTable table;
    private DefaultTableModel model;

    public BookingsForm() {
        setTitle("Bookings Management");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ===== Form Panel =====
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Booking Details"));
        formPanel.setPreferredSize(new Dimension(1000, 260));

        formPanel.add(new JLabel("Booking ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Guest:"));
        cmbGuest = new JComboBox<>();
        formPanel.add(cmbGuest);

        formPanel.add(new JLabel("Room:"));
        cmbRoom = new JComboBox<>();
        formPanel.add(cmbRoom);

        formPanel.add(new JLabel("Check-In (YYYY-MM-DD):"));
        txtCheckIn = new JTextField();
        formPanel.add(txtCheckIn);

        formPanel.add(new JLabel("Check-Out (YYYY-MM-DD):"));
        txtCheckOut = new JTextField();
        formPanel.add(txtCheckOut);

        formPanel.add(new JLabel("Status:"));
        cmbStatus = new JComboBox<>(new String[]{"Booked", "Checked-In", "Checked-Out", "Cancelled"});
        formPanel.add(cmbStatus);

        formPanel.add(new JLabel("Total Amount:"));
        txtTotal = new JTextField();
        txtTotal.setEditable(false);
        formPanel.add(txtTotal);

        add(formPanel, BorderLayout.NORTH);

        // ===== Buttons =====
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add Booking");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnCheckIn = new JButton("Check-In");
        JButton btnCheckOut = new JButton("Check-Out");
        JButton btnCalculate = new JButton("Calculate Total");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnCheckIn);
        btnPanel.add(btnCheckOut);
        btnPanel.add(btnCalculate);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);
        add(btnPanel, BorderLayout.SOUTH);

        // ===== Table =====
        model = new DefaultTableModel(new String[]{
            "ID", "Guest", "Room", "Check-In", "Check-Out", "Status", "Total"
        }, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== Actions =====
        btnAdd.addActionListener(e -> addBooking());
        btnUpdate.addActionListener(e -> updateBooking());
        btnDelete.addActionListener(e -> deleteBooking());
        btnCheckIn.addActionListener(e -> changeStatus("Checked-In"));
        btnCheckOut.addActionListener(e -> changeStatus("Checked-Out"));
        btnCalculate.addActionListener(e -> calculateTotal());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> {
            loadGuestsAndRooms();
            loadBookings();
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                cmbGuest.setSelectedItem(model.getValueAt(row, 1).toString());
                cmbRoom.setSelectedItem(model.getValueAt(row, 2).toString());
                txtCheckIn.setText(model.getValueAt(row, 3).toString());
                txtCheckOut.setText(model.getValueAt(row, 4).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 5).toString());
                txtTotal.setText(model.getValueAt(row, 6).toString());
            }
        });

        loadGuestsAndRooms();
        loadBookings();
    }

    private void loadGuestsAndRooms() {
        cmbGuest.removeAllItems();
        cmbRoom.removeAllItems();

        try (Connection con = DBConnection.getConnection()) {
            // Guests
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT id, full_name FROM guests");
            while (rs.next()) {
                cmbGuest.addItem(rs.getInt("id") + " - " + rs.getString("full_name"));
            }

            // Available Rooms only
            rs = st.executeQuery("SELECT id, room_number, room_type FROM rooms WHERE status = 'Available'");
            while (rs.next()) {
                cmbRoom.addItem(rs.getInt("id") + " - " + rs.getString("room_number") + " (" + rs.getString("room_type") + ")");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadBookings() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT b.id, g.full_name, r.room_number, b.check_in, b.check_out, b.status, b.total_amount " +
                         "FROM bookings b " +
                         "LEFT JOIN guests g ON b.guest_id = g.id " +
                         "LEFT JOIN rooms r ON b.room_id = r.id";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("full_name"),
                    rs.getString("room_number"),
                    rs.getDate("check_in"),
                    rs.getDate("check_out"),
                    rs.getString("status"),
                    rs.getDouble("total_amount")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void calculateTotal() {
        try {
            String roomItem = cmbRoom.getSelectedItem().toString();
            int roomId = Integer.parseInt(roomItem.split(" - ")[0]);

            LocalDate checkIn = LocalDate.parse(txtCheckIn.getText().trim());
            LocalDate checkOut = LocalDate.parse(txtCheckOut.getText().trim());

            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            if (nights <= 0) {
                JOptionPane.showMessageDialog(this, "Check-Out must be after Check-In");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("SELECT price_per_night FROM rooms WHERE id = ?");
                pst.setInt(1, roomId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    double price = rs.getDouble("price_per_night");
                    double total = price * nights;
                    txtTotal.setText(String.format("%.2f", total));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error calculating total: " + e.getMessage());
        }
    }

    private void addBooking() {
        try {
            String guestItem = cmbGuest.getSelectedItem().toString();
            String roomItem = cmbRoom.getSelectedItem().toString();
            int guestId = Integer.parseInt(guestItem.split(" - ")[0]);
            int roomId = Integer.parseInt(roomItem.split(" - ")[0]);

            if (txtTotal.getText().isEmpty()) {
                calculateTotal();
            }

            try (Connection con = DBConnection.getConnection()) {
                String sql = "INSERT INTO bookings (guest_id, room_id, check_in, check_out, status, total_amount) VALUES (?,?,?,?,?,?)";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, guestId);
                pst.setInt(2, roomId);
                pst.setDate(3, Date.valueOf(txtCheckIn.getText().trim()));
                pst.setDate(4, Date.valueOf(txtCheckOut.getText().trim()));
                pst.setString(5, cmbStatus.getSelectedItem().toString());
                pst.setDouble(6, Double.parseDouble(txtTotal.getText()));
                pst.executeUpdate();

                // Update room status to Occupied if Checked-In
                if (cmbStatus.getSelectedItem().equals("Checked-In")) {
                    PreparedStatement updateRoom = con.prepareStatement("UPDATE rooms SET status='Occupied' WHERE id=?");
                    updateRoom.setInt(1, roomId);
                    updateRoom.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "Booking Added Successfully");
                loadGuestsAndRooms();
                loadBookings();
                clearFields();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateBooking() {
        try {
            String guestItem = cmbGuest.getSelectedItem().toString();
            String roomItem = cmbRoom.getSelectedItem().toString();
            int guestId = Integer.parseInt(guestItem.split(" - ")[0]);
            int roomId = Integer.parseInt(roomItem.split(" - ")[0]);

            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE bookings SET guest_id=?, room_id=?, check_in=?, check_out=?, status=?, total_amount=? WHERE id=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, guestId);
                pst.setInt(2, roomId);
                pst.setDate(3, Date.valueOf(txtCheckIn.getText().trim()));
                pst.setDate(4, Date.valueOf(txtCheckOut.getText().trim()));
                pst.setString(5, cmbStatus.getSelectedItem().toString());
                pst.setDouble(6, Double.parseDouble(txtTotal.getText()));
                pst.setInt(7, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Booking Updated");
                loadBookings();
                clearFields();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteBooking() {
        if (JOptionPane.showConfirmDialog(this, "Delete this booking?") == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM bookings WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Booking Deleted");
                loadBookings();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void changeStatus(String newStatus) {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a booking first");
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement("UPDATE bookings SET status=? WHERE id=?");
            pst.setString(1, newStatus);
            pst.setInt(2, Integer.parseInt(txtId.getText()));
            pst.executeUpdate();

            // Update room status
            String roomItem = cmbRoom.getSelectedItem().toString();
            int roomId = Integer.parseInt(roomItem.split(" - ")[0]);

            String roomStatus = newStatus.equals("Checked-In") ? "Occupied" : "Available";
            PreparedStatement updateRoom = con.prepareStatement("UPDATE rooms SET status=? WHERE id=?");
            updateRoom.setString(1, roomStatus);
            updateRoom.setInt(2, roomId);
            updateRoom.executeUpdate();

            JOptionPane.showMessageDialog(this, "Status changed to " + newStatus);
            loadGuestsAndRooms();
            loadBookings();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtCheckIn.setText("");
        txtCheckOut.setText("");
        txtTotal.setText("");
        cmbStatus.setSelectedIndex(0);
        if (cmbGuest.getItemCount() > 0) cmbGuest.setSelectedIndex(0);
        if (cmbRoom.getItemCount() > 0) cmbRoom.setSelectedIndex(0);
    }
}