package forms;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {
    private String fullname, role;

    public Dashboard(String fullname, String role) {
        this.fullname = fullname;
        this.role = role;

        setTitle("Hotel Management System - Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(25, 55, 95));
        topPanel.setPreferredSize(new Dimension(900, 70));

        JLabel lblWelcome = new JLabel("  Welcome, " + fullname + " (" + role + ")");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblWelcome.setForeground(Color.WHITE);
        topPanel.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(220, 53, 69));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });
        topPanel.add(btnLogout, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center - Buttons
        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 80, 50, 80));
        centerPanel.setBackground(new Color(245, 247, 250));

        JButton btnRooms = createMenuButton("ROOMS", new Color(0, 123, 255));
        JButton btnGuests = createMenuButton("GUESTS", new Color(40, 167, 69));
        JButton btnBookings = createMenuButton("BOOKINGS", new Color(255, 193, 7));
        JButton btnPayments = createMenuButton("PAYMENTS", new Color(111, 66, 193));

        btnRooms.addActionListener(e -> new RoomsForm().setVisible(true));
        btnGuests.addActionListener(e -> new GuestsForm().setVisible(true));
        btnBookings.addActionListener(e -> new BookingsForm().setVisible(true));
        btnPayments.addActionListener(e -> new PaymentsForm().setVisible(true));

        centerPanel.add(btnRooms);
        centerPanel.add(btnGuests);
        centerPanel.add(btnBookings);
        centerPanel.add(btnPayments);

        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
