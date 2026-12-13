package forms;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JFrame {
    private JProgressBar progressBar;
    private JLabel lblLoading;

    public SplashScreen() {
        setUndecorated(true);
        setSize(500, 300);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(25, 55, 95));

        JLabel title = new JLabel("HOTEL MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBounds(50, 80, 400, 40);
        add(title);

        JLabel subtitle = new JLabel("Loading, please wait...", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setBounds(50, 130, 400, 30);
        add(subtitle);

        progressBar = new JProgressBar(0, 100);
        progressBar.setBounds(80, 180, 340, 25);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(0, 150, 136));
        add(progressBar);

        setVisible(true);
        startLoading();
    }

    private void startLoading() {
        new Thread(() -> {
            try {
                for (int i = 0; i <= 100; i++) {
                    Thread.sleep(30);
                    progressBar.setValue(i);
                }
                dispose();
                new LoginForm().setVisible(true);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SplashScreen::new);
    }
}