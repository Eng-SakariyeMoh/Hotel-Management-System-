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

public class PaymentsForm extends JFrame {
    private JTextField txtId, txtAmount;
    private JComboBox<String> cmbBooking, cmbMethod;
    private JTable table;
    private DefaultTableModel model;

    public PaymentsForm() {
        setTitle("Payments Management");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Payment Details"));
        formPanel.setPreferredSize(new Dimension(950, 160));

        formPanel.add(new JLabel("Payment ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Booking:"));
        cmbBooking = new JComboBox<>();
        formPanel.add(cmbBooking);

        formPanel.add(new JLabel("Amount:"));
        txtAmount = new JTextField();
        formPanel.add(txtAmount);

        formPanel.add(new JLabel("Payment Method:"));
        cmbMethod = new JComboBox<>(new String[]{"Cash", "Card", "Mobile Money", "Bank Transfer"});
        formPanel.add(cmbMethod);

        add(formPanel, BorderLayout.NORTH);

        // Buttons
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add Payment");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);
        add(btnPanel, BorderLayout.SOUTH);

        // Table
        model = new DefaultTableModel(new String[]{
            "ID", "Booking ID", "Guest", "Room", "Amount", "Method", "Payment Date"
        }, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> addPayment());
        btnUpdate.addActionListener(e -> updatePayment());
        btnDelete.addActionListener(e -> deletePayment());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> {
            loadBookings();
            loadPayments();
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                // Find matching booking in combo
                String bookingId = model.getValueAt(row, 1).toString();
                for (int i = 0; i < cmbBooking.getItemCount(); i++) {
                    if (cmbBooking.getItemAt(i).startsWith(bookingId + " -")) {
                        cmbBooking.setSelectedIndex(i);
                        break;
                    }
                }
                txtAmount.setText(model.getValueAt(row, 4).toString());
                cmbMethod.setSelectedItem(model.getValueAt(row, 5).toString());
            }
        });

        loadBookings();
        loadPayments();
    }

    private void loadBookings() {
        cmbBooking.removeAllItems();
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT b.id, g.full_name, r.room_number, b.total_amount " +
                         "FROM bookings b " +
                         "LEFT JOIN guests g ON b.guest_id = g.id " +
                         "LEFT JOIN rooms r ON b.room_id = r.id " +
                         "WHERE b.status IN ('Booked', 'Checked-In', 'Checked-Out')";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                cmbBooking.addItem(rs.getInt("id") + " - " + rs.getString("full_name") + 
                                   " | Room " + rs.getString("room_number") + 
                                   " | $" + rs.getDouble("total_amount"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadPayments() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT p.id, p.booking_id, g.full_name, r.room_number, p.amount, p.payment_method, p.payment_date " +
                         "FROM payments p " +
                         "LEFT JOIN bookings b ON p.booking_id = b.id " +
                         "LEFT JOIN guests g ON b.guest_id = g.id " +
                         "LEFT JOIN rooms r ON b.room_id = r.id";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("booking_id"),
                    rs.getString("full_name"),
                    rs.getString("room_number"),
                    rs.getDouble("amount"),
                    rs.getString("payment_method"),
                    rs.getTimestamp("payment_date")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addPayment() {
        try {
            String bookingItem = cmbBooking.getSelectedItem().toString();
            int bookingId = Integer.parseInt(bookingItem.split(" - ")[0]);

            try (Connection con = DBConnection.getConnection()) {
                String sql = "INSERT INTO payments (booking_id, amount, payment_method) VALUES (?,?,?)";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, bookingId);
                pst.setDouble(2, Double.parseDouble(txtAmount.getText()));
                pst.setString(3, cmbMethod.getSelectedItem().toString());
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Payment Added Successfully");
                loadPayments();
                clearFields();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updatePayment() {
        try {
            String bookingItem = cmbBooking.getSelectedItem().toString();
            int bookingId = Integer.parseInt(bookingItem.split(" - ")[0]);

            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE payments SET booking_id=?, amount=?, payment_method=? WHERE id=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setInt(1, bookingId);
                pst.setDouble(2, Double.parseDouble(txtAmount.getText()));
                pst.setString(3, cmbMethod.getSelectedItem().toString());
                pst.setInt(4, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Payment Updated");
                loadPayments();
                clearFields();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deletePayment() {
        if (JOptionPane.showConfirmDialog(this, "Delete this payment?") == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM payments WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Payment Deleted");
                loadPayments();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtAmount.setText("");
        cmbMethod.setSelectedIndex(0);
        if (cmbBooking.getItemCount() > 0) cmbBooking.setSelectedIndex(0);
    }
}