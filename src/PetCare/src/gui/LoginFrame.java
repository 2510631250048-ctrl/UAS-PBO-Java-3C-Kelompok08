package gui;

import dao.AdminDAO;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;

public class LoginFrame extends JFrame {

    // warna (disamakan dengan PetCareGUI)
    private Color navy = new Color(36, 59, 83);
    private Color hijau = new Color(72, 145, 110);
    private Color abuTerang = new Color(245, 247, 250);

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkTampilkan;
    private JButton btnLogin;

    private AdminDAO adminDAO = new AdminDAO();

    public LoginFrame() {
        setTitle("Login Admin - Pet Care & Pet Hotel");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(abuTerang);

        // header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(navy);
        panelHeader.setBorder(
            BorderFactory.createEmptyBorder(22, 20, 22, 20)
        );

        JLabel judul = new JLabel("PET CARE & PET HOTEL", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        judul.setForeground(Color.WHITE);

        JLabel subJudul = new JLabel("Login Administrator", SwingConstants.CENTER);
        subJudul.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subJudul.setForeground(new Color(220, 230, 240));

        panelHeader.add(judul, BorderLayout.CENTER);
        panelHeader.add(subJudul, BorderLayout.SOUTH);

        add(panelHeader, BorderLayout.NORTH);

        // form login
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        chkTampilkan = new JCheckBox("Tampilkan password");

        txtUsername.setPreferredSize(new Dimension(240, 32));
        txtPassword.setPreferredSize(new Dimension(240, 32));

        chkTampilkan.setBackground(Color.WHITE);
        chkTampilkan.setForeground(navy);
        chkTampilkan.setFocusPainted(false);

        btnLogin = buatTombol("Login", hijau);
        btnLogin.setPreferredSize(new Dimension(240, 38));

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(navy),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
            )
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 0, 4, 0);

        gbc.gridy = 0;
        panelForm.add(buatLabel("Username"), gbc);
        gbc.gridy = 1;
        panelForm.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(12, 0, 4, 0);
        panelForm.add(buatLabel("Password"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 4, 0);
        panelForm.add(txtPassword, gbc);

        gbc.gridy = 4;
        panelForm.add(chkTampilkan, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(16, 0, 0, 0);
        panelForm.add(btnLogin, gbc);

        // pembungkus supaya kartu form ada jarak dari tepi jendela
        JPanel panelTengah = new JPanel(new GridBagLayout());
        panelTengah.setBackground(abuTerang);
        panelTengah.add(panelForm);

        add(panelTengah, BorderLayout.CENTER);

        // tombol Enter otomatis menekan tombol Login
        getRootPane().setDefaultButton(btnLogin);

        pasangListener();
    }

    // listener

    private void pasangListener() {

        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                prosesLogin();
            }
        });

        chkTampilkan.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (chkTampilkan.isSelected()) {
                    // karakter 0 = password tampil apa adanya
                    txtPassword.setEchoChar((char) 0);
                } else {
                    txtPassword.setEchoChar('•');
                }
            }
        });
    }

    private void prosesLogin() {

        String username = txtUsername.getText().trim();

        // getPassword() mengembalikan char[], jadi diubah dulu ke String
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Username dan password wajib diisi.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            if (adminDAO.cekLogin(username, password)) {
                // login berhasil: tutup frame login, buka dashboard
                dispose();

                PetCareGUI gui = new PetCareGUI();
                gui.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Username atau password salah.",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
                );

                txtPassword.setText("");
                txtPassword.requestFocus();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memeriksa data admin: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // label
    private JLabel buatLabel(String teks) {

        JLabel label = new JLabel(teks);

        label.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        label.setForeground(navy);

        return label;
    }

    // buat tombol
    private JButton buatTombol(String teks, Color warna) {

        JButton tombol = new JButton(teks);

        tombol.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        tombol.setBackground(warna);
        tombol.setForeground(Color.WHITE);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(true);

        return tombol;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            }
        });
    }
}
