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

public class RoomsForm extends JFrame {
    private JTextField txtId, txtRoomNo, txtPrice;
    private JComboBox<String> cmbType, cmbStatus;
    private JTable table;
    private DefaultTableModel model;

    public RoomsForm() {
        setTitle("Rooms Management");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Room Details"));
        formPanel.setPreferredSize(new Dimension(900, 180));

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Room Number:"));
        txtRoomNo = new JTextField();
        formPanel.add(txtRoomNo);

        formPanel.add(new JLabel("Room Type:"));
        cmbType = new JComboBox<>(new String[]{"Single", "Double", "Suite", "Deluxe"});
        formPanel.add(cmbType);

        formPanel.add(new JLabel("Price per Night:"));
        txtPrice = new JTextField();
        formPanel.add(txtPrice);

        formPanel.add(new JLabel("Status:"));
        cmbStatus = new JComboBox<>(new String[]{"Available", "Occupied", "Maintenance"});
        formPanel.add(cmbStatus);

        add(formPanel, BorderLayout.NORTH);

        // Buttons
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add");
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
        model = new DefaultTableModel(new String[]{"ID", "Room No", "Type", "Price", "Status"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Actions
        btnAdd.addActionListener(e -> addRoom());
        btnUpdate.addActionListener(e -> updateRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadRooms());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtRoomNo.setText(model.getValueAt(row, 1).toString());
                cmbType.setSelectedItem(model.getValueAt(row, 2).toString());
                txtPrice.setText(model.getValueAt(row, 3).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 4).toString());
            }
        });

        loadRooms();
    }

    private void loadRooms() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM rooms")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("room_number"),
                    rs.getString("room_type"),
                    rs.getDouble("price_per_night"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addRoom() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO rooms (room_number, room_type, price_per_night, status) VALUES (?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtRoomNo.getText());
            pst.setString(2, cmbType.getSelectedItem().toString());
            pst.setDouble(3, Double.parseDouble(txtPrice.getText()));
            pst.setString(4, cmbStatus.getSelectedItem().toString());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Room Added Successfully");
            loadRooms();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateRoom() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE rooms SET room_number=?, room_type=?, price_per_night=?, status=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtRoomNo.getText());
            pst.setString(2, cmbType.getSelectedItem().toString());
            pst.setDouble(3, Double.parseDouble(txtPrice.getText()));
            pst.setString(4, cmbStatus.getSelectedItem().toString());
            pst.setInt(5, Integer.parseInt(txtId.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Room Updated");
            loadRooms();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteRoom() {
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this room?");
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM rooms WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Room Deleted");
                loadRooms();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtRoomNo.setText("");
        txtPrice.setText("");
        cmbType.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }
}

