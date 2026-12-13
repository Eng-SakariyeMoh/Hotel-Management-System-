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

public class GuestsForm extends JFrame {
    private JTextField txtId, txtName, txtPhone, txtEmail, txtIdNumber, txtAddress;
    private JTable table;
    private DefaultTableModel model;

    public GuestsForm() {
        setTitle("Guests Management");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Guest Information"));
        formPanel.setPreferredSize(new Dimension(950, 220));

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Full Name:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("ID Number:"));
        txtIdNumber = new JTextField();
        formPanel.add(txtIdNumber);

        formPanel.add(new JLabel("Address:"));
        txtAddress = new JTextField();
        formPanel.add(txtAddress);

        add(formPanel, BorderLayout.NORTH);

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

        model = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Email", "ID Number", "Address"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addGuest());
        btnUpdate.addActionListener(e -> updateGuest());
        btnDelete.addActionListener(e -> deleteGuest());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadGuests());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = table.getSelectedRow();
                txtId.setText(model.getValueAt(row, 0).toString());
                txtName.setText(model.getValueAt(row, 1).toString());
                txtPhone.setText(model.getValueAt(row, 2).toString());
                txtEmail.setText(model.getValueAt(row, 3).toString());
                txtIdNumber.setText(model.getValueAt(row, 4).toString());
                txtAddress.setText(model.getValueAt(row, 5).toString());
            }
        });

        loadGuests();
    }

    private void loadGuests() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM guests")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("full_name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("id_number"),
                    rs.getString("address")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addGuest() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO guests (full_name, phone, email, id_number, address) VALUES (?,?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setString(2, txtPhone.getText());
            pst.setString(3, txtEmail.getText());
            pst.setString(4, txtIdNumber.getText());
            pst.setString(5, txtAddress.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Guest Added Successfully");
            loadGuests();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateGuest() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "UPDATE guests SET full_name=?, phone=?, email=?, id_number=?, address=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setString(2, txtPhone.getText());
            pst.setString(3, txtEmail.getText());
            pst.setString(4, txtIdNumber.getText());
            pst.setString(5, txtAddress.getText());
            pst.setInt(6, Integer.parseInt(txtId.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Guest Updated");
            loadGuests();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deleteGuest() {
        if (JOptionPane.showConfirmDialog(this, "Delete this guest?") == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement pst = con.prepareStatement("DELETE FROM guests WHERE id=?");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Guest Deleted");
                loadGuests();
                clearFields();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtIdNumber.setText("");
        txtAddress.setText("");
    }
}