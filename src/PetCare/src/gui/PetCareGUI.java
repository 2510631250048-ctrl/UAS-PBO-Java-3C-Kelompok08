package gui;

import dao.PenitipanDAO;

import model.Anjing;
import model.BoardingService;
import model.GroomingService;
import model.Hewan;
import model.Kucing;
import model.Layanan;
import model.Penitipan;
import model.Reptil;

import java.util.ArrayList;
import java.awt.event.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

public class PetCareGUI extends JFrame {

    // warna
    private Color navy = new Color(36, 59, 83);
    private Color hijau = new Color(72, 145, 110);
    private Color biru = new Color(65, 130, 190);
    private Color oranye = new Color(220, 145, 75);
    private Color merah = new Color(200, 85, 85);
    private Color abuTerang = new Color(245, 247, 250);

    private JTextField txtId, txtNama, txtPemilik, txtHari;
    private JComboBox<String> cbJenis, cbLayanan, cbStatus;
    private JComboBox<String> cbFilterStatus;
    private JButton btnDaftar, btnUbahData, btnUbahStatus, btnHitung, btnHapus, btnReset;

    // pencarian berdasarkan ID
    private JTextField txtCari;
    private JButton btnCari, btnResetCari;
    private String kataCari = "";   // kata kunci yang sedang dipakai (sesudah tombol Cari ditekan)

    // sinkronisasi dengan database
    private static final int INTERVAL_SINKRON = 3000;   // cek database tiap 3 detik (ms)
    private javax.swing.Timer timerSinkron;
    private boolean sedangMemuat = false;   // mencegah dua pengecekan berjalan bersamaan
    private String tandaData = "";          // "sidik jari" isi data terakhir yang ditampilkan
    private JLabel lblSinkron;
    private JLabel lblTotal;

    // panel statistik per jenis hewan (kartu Kucing, Anjing, Reptil)
    private String[] namaJenis = {"Kucing", "Anjing", "Reptil"};

    // baris = jenis hewan, kolom = 0 total, 1 check-in, 2 perawatan, 3 check-out
    private JLabel[][] lblStatistik = new JLabel[3][4];

    private JTable tabel;
    private DefaultTableModel model;

    // simpan seluruh data penitipan
    private ArrayList<Penitipan> daftar = new ArrayList<Penitipan>();

    // simpan data (utk filter)
    private ArrayList<Penitipan> daftarTampil = new ArrayList<Penitipan>();

    private PenitipanDAO penitipanDAO = new PenitipanDAO();

    public PetCareGUI() {
        setTitle("Pet Care & Pet Hotel");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(abuTerang);

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(navy);
        panelHeader.setBorder(
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        );

        JLabel judul = new JLabel("PET CARE & PET HOTEL");
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        judul.setForeground(Color.WHITE);

        JLabel subJudul = new JLabel(
            "Sistem Informasi Pengelolaan Hewan Peliharaan"
        );
        subJudul.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subJudul.setForeground(new Color(220, 230, 240));

        panelHeader.add(judul, BorderLayout.CENTER);
        panelHeader.add(subJudul, BorderLayout.SOUTH);

        // indikator status sinkronisasi dengan database (pojok kanan header)
        lblSinkron = new JLabel("Menghubungkan ke database...");
        lblSinkron.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSinkron.setForeground(new Color(220, 230, 240));
        panelHeader.add(lblSinkron, BorderLayout.EAST);

        // kartu statistik per jenis hewan (angkanya dihitung di updateRingkasan)
        Color[] warnaJenis = {oranye, biru, hijau};

        JPanel panelKartu = new JPanel(new GridLayout(1, 3, 12, 0));
        panelKartu.setBackground(abuTerang);
        panelKartu.setBorder(
            BorderFactory.createEmptyBorder(12, 10, 0, 10)
        );

        for (int i = 0; i < namaJenis.length; i++) {
            panelKartu.add(buatKartuJenis(i, warnaJenis[i]));
        }

        // header + kartu ditumpuk di bagian atas jendela
        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.setBackground(abuTerang);
        panelAtas.add(panelHeader, BorderLayout.NORTH);
        panelAtas.add(panelKartu, BorderLayout.CENTER);

        add(panelAtas, BorderLayout.NORTH);

        // form

        txtId = new JTextField(12);
        txtNama = new JTextField(12);
        txtPemilik = new JTextField(12);
        txtHari = new JTextField(12);

        cbJenis = new JComboBox<String>(
            new String[]{"Kucing", "Anjing", "Reptil"}
        );

        cbLayanan = new JComboBox<String>(
            new String[]{"Boarding", "Grooming"}
        );

        cbJenis.setBackground(Color.WHITE);
        cbLayanan.setBackground(Color.WHITE);

        JPanel panelForm = new JPanel(
            new GridLayout(6, 2, 8, 12)
        );

        panelForm.setBackground(Color.WHITE);

        panelForm.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createLineBorder(navy),
                    "Form Pendaftaran"
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            )
        );

        panelForm.add(buatLabel("ID Hewan"));
        panelForm.add(txtId);

        panelForm.add(buatLabel("Nama Hewan"));
        panelForm.add(txtNama);

        panelForm.add(buatLabel("Pemilik"));
        panelForm.add(txtPemilik);

        panelForm.add(buatLabel("Jenis Hewan"));
        panelForm.add(cbJenis);

        panelForm.add(buatLabel("Layanan"));
        panelForm.add(cbLayanan);

        panelForm.add(buatLabel("Lama (hari)"));
        panelForm.add(txtHari);

        JPanel panelKiri = new JPanel(new BorderLayout());
        panelKiri.setBackground(abuTerang);
        panelKiri.add(panelForm, BorderLayout.NORTH);

        add(panelKiri, BorderLayout.WEST);

        // filter status (check in, prwtn, check out)

        cbFilterStatus = new JComboBox<String>(
            new String[]{
                "Semua Status",
                "Check-in",
                "Perawatan",
                "Check-out"
            }
        );

        cbFilterStatus.setBackground(Color.WHITE);

        JPanel panelFilter = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        panelFilter.setBackground(abuTerang);
        panelFilter.add(buatLabel("Filter Status:"));
        panelFilter.add(cbFilterStatus);

        // pencarian berdasarkan ID
        txtCari = new JTextField(8);
        btnCari = buatTombol("Cari", biru);
        btnResetCari = buatTombol("Reset Cari", Color.GRAY);

        panelFilter.add(Box.createHorizontalStrut(10));
        panelFilter.add(buatLabel("Cari ID:"));
        panelFilter.add(txtCari);
        panelFilter.add(btnCari);
        panelFilter.add(btnResetCari);

        // tabel

        String[] kolom = {
            "ID",
            "Nama",
            "Pemilik",
            "Jenis",
            "Layanan",
            "Hari",
            "Status",
            "Tagihan"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);

        tabel.setRowHeight(28);
        tabel.setFillsViewportHeight(true);
        tabel.setGridColor(new Color(230, 230, 230));
        tabel.setSelectionBackground(new Color(220, 235, 245));
        tabel.setSelectionForeground(Color.BLACK);

        tabel.getTableHeader().setBackground(navy);
        tabel.getTableHeader().setForeground(Color.WHITE);
        tabel.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(abuTerang);

        panelTabel.add(panelFilter, BorderLayout.NORTH);
        panelTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(panelTabel, BorderLayout.CENTER);

        // tombol bawah dan tagihan

        cbStatus = new JComboBox<String>(
            new String[]{"Check-in", "Perawatan", "Check-out"}
        );

        cbStatus.setBackground(Color.WHITE);

        btnDaftar = buatTombol("Daftar", hijau);
        btnUbahData = buatTombol("Ubah Data", navy);
        btnHitung = buatTombol("Hitung Tagihan", biru);
        btnUbahStatus = buatTombol("Ubah Status", oranye);
        btnHapus = buatTombol("Hapus", merah);
        btnReset = buatTombol("Reset", Color.GRAY);

        lblTotal = new JLabel("Total: Rp 0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotal.setForeground(navy);

        JPanel panelBawah = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        panelBawah.setBackground(abuTerang);

        panelBawah.add(btnDaftar);
        panelBawah.add(btnUbahData);
        panelBawah.add(btnHitung);
        panelBawah.add(btnHapus);
        panelBawah.add(btnReset);
        panelBawah.add(buatLabel("Status:"));
        panelBawah.add(cbStatus);
        panelBawah.add(btnUbahStatus);
        panelBawah.add(lblTotal);

        add(panelBawah, BorderLayout.SOUTH);

        muatDataDariDatabase();
        pasangListener();

        // database dicek berkala supaya perubahan dari luar aplikasi ikut tampil
        timerSinkron = new javax.swing.Timer(INTERVAL_SINKRON, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sinkronOtomatis();
            }
        });
        timerSinkron.start();
    }

    // ===== SINKRONISASI GUI <-> DATABASE =====
    //
    // Database adalah sumber data yang asli. ArrayList "daftar" hanyalah
    // salinan untuk ditampilkan di tabel.
    //  - GUI -> database : tombol Daftar / Ubah Data / Ubah Status / Hapus
    //                      menjalankan INSERT / UPDATE / DELETE, lalu data
    //                      dimuat ulang dari database.
    //  - database -> GUI : timer mengecek database tiap beberapa detik;
    //                      kalau isinya berbeda, tabel diperbarui otomatis.

    // Memuat ulang SEMUA data dari database (dipakai saat aplikasi dibuka
    // dan sesudah setiap perubahan lewat GUI).
    private void muatDataDariDatabase() {

        try {
            daftar.clear();
            daftar.addAll(
                penitipanDAO.ambilSemuaPenitipan()
            );
            tandaData = buatTanda(daftar);
            refreshTabel();
            tampilkanStatusSinkron(true);
        } catch (SQLException e) {
            tampilkanStatusSinkron(false);

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data dari database: "
                    + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Dipanggil timer. Query dijalankan di thread terpisah (SwingWorker)
    // supaya tampilan tidak membeku saat menunggu database.
    private void sinkronOtomatis() {

        if (sedangMemuat) {
            return;
        }
        sedangMemuat = true;

        new SwingWorker<ArrayList<Penitipan>, Void>() {

            @Override
            protected ArrayList<Penitipan> doInBackground() throws Exception {
                return penitipanDAO.ambilSemuaPenitipan();
            }

            @Override
            protected void done() {
                sedangMemuat = false;

                try {
                    ArrayList<Penitipan> dariDb = get();
                    tampilkanStatusSinkron(true);

                    // tabel hanya diperbarui kalau isi database memang berubah
                    if (!buatTanda(dariDb).equals(tandaData)) {
                        terapkanDataBaru(dariDb);
                    }
                } catch (Exception e) {
                    // database tidak terjangkau: data lama tetap ditampilkan,
                    // tanpa dialog (supaya tidak muncul terus tiap beberapa detik)
                    tampilkanStatusSinkron(false);
                }
            }
        }.execute();
    }

    // Mengganti isi tabel dengan data baru dari database, tetapi baris yang
    // sedang dipilih user tetap dipilih (dicari ulang lewat ID-nya).
    private void terapkanDataBaru(ArrayList<Penitipan> dariDb) {

        String idDipilih = null;
        int baris = tabel.getSelectedRow();

        if (baris >= 0 && baris < daftarTampil.size()) {
            idDipilih = daftarTampil.get(baris).getHewan().getId();
        }

        daftar.clear();
        daftar.addAll(dariDb);
        tandaData = buatTanda(daftar);
        refreshTabel();

        if (idDipilih != null) {
            for (int i = 0; i < daftarTampil.size(); i++) {
                if (daftarTampil.get(i).getHewan().getId().equals(idDipilih)) {
                    tabel.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    // Membuat "sidik jari" berupa teks dari seluruh isi data. Dua kumpulan data
    // yang isinya sama pasti menghasilkan teks yang sama.
    private String buatTanda(ArrayList<Penitipan> data) {

        StringBuilder sb = new StringBuilder();

        for (Penitipan p : data) {
            sb.append(p.getHewan().getId()).append('|')
              .append(p.getHewan().getNama()).append('|')
              .append(p.getHewan().getPemilik()).append('|')
              .append(p.getHewan().getJenis()).append('|')
              .append(p.getLayanan().getNama()).append('|')
              .append(p.getHari()).append('|')
              .append(p.getStatus()).append('\n');
        }

        return sb.toString();
    }

    private void tampilkanStatusSinkron(boolean berhasil) {

        if (berhasil) {
            String jam = new java.text.SimpleDateFormat("HH:mm:ss")
                .format(new java.util.Date());

            lblSinkron.setText("\u25CF Tersinkron dengan database (" + jam + ")");
            lblSinkron.setForeground(new Color(150, 225, 175));
        } else {
            lblSinkron.setText("\u25CF Database tidak terjangkau");
            lblSinkron.setForeground(new Color(245, 150, 150));
        }
    }

    private void refreshTabel() {
        model.setRowCount(0);
        daftarTampil.clear();
        String filter = (String) cbFilterStatus.getSelectedItem();

        for (Penitipan p : daftar) {
            // data tampil kalau cocok dengan filter status DAN kata kunci ID
            // (ID dicocokkan sebagian, huruf besar/kecil dianggap sama)
            boolean cocokStatus = filter.equals("Semua Status")
                || p.getStatus().equals(filter);

            boolean cocokId = kataCari.isEmpty()
                || p.getHewan().getId().toLowerCase()
                    .contains(kataCari.toLowerCase());

            if (cocokStatus && cocokId) {
                daftarTampil.add(p);

                model.addRow(new Object[]{
                    p.getHewan().getId(),
                    p.getHewan().getNama(),
                    p.getHewan().getPemilik(),
                    p.getHewan().getJenis(),
                    p.getLayanan().getNama(),
                    p.getHari(),
                    p.getStatus(),
                    "Rp " + (int) p.hitungTagihan()
                });
            }
        }

        updateRingkasan();
    }

    // statistik per jenis hewan

    // Menghitung jumlah hewan per jenis dan per status dari SEMUA data
    // (bukan hanya yang sedang tampil di tabel), lalu memperbarui kartu.
    private void updateRingkasan() {

        // baris = jenis hewan, kolom = 0 total, 1 check-in, 2 perawatan, 3 check-out
        int[][] hitung = new int[namaJenis.length][4];

        for (Penitipan p : daftar) {
            for (int i = 0; i < namaJenis.length; i++) {

                if (p.getHewan().getJenis().equalsIgnoreCase(namaJenis[i])) {
                    hitung[i][0]++;

                    String status = p.getStatus();

                    if (status.equals("Check-in")) {
                        hitung[i][1]++;
                    } else if (status.equals("Perawatan")) {
                        hitung[i][2]++;
                    } else if (status.equals("Check-out")) {
                        hitung[i][3]++;
                    }
                }
            }
        }

        for (int i = 0; i < namaJenis.length; i++) {
            for (int k = 0; k < 4; k++) {
                lblStatistik[i][k].setText(String.valueOf(hitung[i][k]));
            }
        }
    }

    // Membuat satu kartu untuk satu jenis hewan.
    // Isi kartu: judul, angka total besar, lalu rincian 3 status.
    private JPanel buatKartuJenis(int i, Color warna) {

        for (int k = 0; k < 4; k++) {
            lblStatistik[i][k] = new JLabel("0", SwingConstants.CENTER);
        }

        JLabel lblJudul = new JLabel("Total " + namaJenis[i]);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblJudul.setForeground(navy);

        // angka total (besar, rata kiri)
        lblStatistik[i][0].setHorizontalAlignment(SwingConstants.LEFT);
        lblStatistik[i][0].setFont(new Font("SansSerif", Font.BOLD, 30));
        lblStatistik[i][0].setForeground(warna);

        // rincian status
        JPanel panelRincian = new JPanel(new GridLayout(1, 3, 6, 0));
        panelRincian.setBackground(Color.WHITE);
        panelRincian.setBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(225, 228, 232))
        );

        panelRincian.add(buatRincian("Check-in", lblStatistik[i][1]));
        panelRincian.add(buatRincian("Perawatan", lblStatistik[i][2]));
        panelRincian.add(buatRincian("Check-out", lblStatistik[i][3]));

        JPanel kartu = new JPanel(new BorderLayout(0, 4));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, warna),
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(225, 228, 232)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
                )
            )
        );

        kartu.add(lblJudul, BorderLayout.NORTH);
        kartu.add(lblStatistik[i][0], BorderLayout.CENTER);
        kartu.add(panelRincian, BorderLayout.SOUTH);

        return kartu;
    }

    // Satu kolom kecil di rincian kartu: angka di atas, nama status di bawah.
    private JPanel buatRincian(String namaStatus, JLabel lblAngka) {

        lblAngka.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblAngka.setForeground(navy);

        JLabel lblNama = new JLabel(namaStatus, SwingConstants.CENTER);
        lblNama.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblNama.setForeground(Color.GRAY);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        panel.add(lblAngka, BorderLayout.CENTER);
        panel.add(lblNama, BorderLayout.SOUTH);

        return panel;
    }

    // listener

    private void pasangListener() {

        btnDaftar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                daftarPenitipan();
            }
        });

        btnUbahData.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ubahData();
            }
        });

        btnUbahStatus.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ubahStatus();
            }
        });

        btnHitung.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                hitungTagihan();
            }
        });

        btnHapus.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                hapusData();
            }
        });

        btnReset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetForm();
            }
        });

        cbFilterStatus.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshTabel();
            }
        });

        btnCari.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cariData();
            }
        });

        // menekan Enter di kolom cari sama dengan menekan tombol Cari
        txtCari.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cariData();
            }
        });

        btnResetCari.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetPencarian();
            }
        });

        cbLayanan.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                aturFieldHari();
            }
        });

        tabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                pilihBaris();
            }
        });

        txtHari.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {

                char c = e.getKeyChar();

                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                    e.consume();
                }
            }
        });
    }

    // pencarian berdasarkan ID

    private void cariData() {
        kataCari = txtCari.getText().trim();

        refreshTabel();

        if (kataCari.isEmpty()) {
            return;
        }

        if (daftarTampil.isEmpty()) {
            String filter = (String) cbFilterStatus.getSelectedItem();

            String keterangan = ".";
            if (!filter.equals("Semua Status")) {
                keterangan = " dengan status " + filter + ".";
            }

            JOptionPane.showMessageDialog(
                this,
                "Data dengan ID \"" + kataCari + "\" tidak ditemukan"
                    + keterangan,
                "Hasil Pencarian",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else if (daftarTampil.size() == 1) {
            // hanya 1 hasil: langsung disorot supaya bisa diubah/dihapus
            tabel.setRowSelectionInterval(0, 0);
        }
    }

    private void resetPencarian() {
        kataCari = "";
        txtCari.setText("");
        refreshTabel();
    }

    private void daftarPenitipan() {

        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String pemilik = txtPemilik.getText().trim();
        String jenis = (String) cbJenis.getSelectedItem();
        String namaLayanan = (String) cbLayanan.getSelectedItem();

        if (id.isEmpty() || nama.isEmpty() || pemilik.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "ID, nama, dan pemilik wajib diisi."
            );

            return;
        }

        for (Penitipan p : daftar) {
            if (p.getHewan().getId().equals(id)) {
                JOptionPane.showMessageDialog(
                    this,
                    "ID " + id + " sudah dipakai."
                );

                return;
            }
        }

        int hari = bacaHari();

        if (hari < 0) {
            return;
        }

        // hewan
        Hewan hewan;

        if (jenis.equals("Kucing")) {
            hewan = new Kucing(id, nama, pemilik);
        } else if (jenis.equals("Anjing")) {
            hewan = new Anjing(id, nama, pemilik);
        } else {
            hewan = new Reptil(id, nama, pemilik);
        }

        // layanan
        Layanan layanan;

        if (namaLayanan.equals("Boarding")) {
            layanan = new BoardingService();
        } else {
            layanan = new GroomingService();
        }

        // penitipan
        Penitipan penitipan = new Penitipan(hewan, layanan, hari);

        try {
            penitipanDAO.simpanPenitipan(penitipan);

            // pencarian dikosongkan supaya data baru pasti terlihat di tabel
            kataCari = "";
            txtCari.setText("");

            cbFilterStatus.setSelectedItem("Semua Status");

            muatDataDariDatabase();
            resetForm();

            JOptionPane.showMessageDialog(
                this,
                "Data " + nama + " berhasil didaftarkan."
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Ubah data lengkap lewat form: klik baris di tabel (form terisi),
    // edit isian form, lalu tekan tombol Ubah Data.
    private void ubahData() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(
                this,
                "Klik dulu salah satu baris di tabel."
            );
            return;
        }

        // data lama yang sedang dipilih
        Penitipan lama = daftarTampil.get(baris);
        String idLama = lama.getHewan().getId();

        String id = txtId.getText().trim();
        String nama = txtNama.getText().trim();
        String pemilik = txtPemilik.getText().trim();
        String jenis = (String) cbJenis.getSelectedItem();
        String namaLayanan = (String) cbLayanan.getSelectedItem();

        // ID adalah kunci data di database, jadi tidak boleh diubah
        if (!id.equals(idLama)) {
            JOptionPane.showMessageDialog(
                this,
                "ID hewan tidak boleh diubah (ID lama: " + idLama + ").\n"
                    + "Kembalikan ID seperti semula, atau gunakan tombol "
                    + "Daftar untuk membuat data baru."
            );
            return;
        }

        if (nama.isEmpty() || pemilik.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama dan pemilik wajib diisi."
            );
            return;
        }

        int hari = bacaHari();

        if (hari < 0) {
            return;
        }

        // objek baru dari isian form (jenis bisa saja berubah)
        Hewan hewan;

        if (jenis.equals("Kucing")) {
            hewan = new Kucing(idLama, nama, pemilik);
        } else if (jenis.equals("Anjing")) {
            hewan = new Anjing(idLama, nama, pemilik);
        } else {
            hewan = new Reptil(idLama, nama, pemilik);
        }

        Layanan layanan;

        if (namaLayanan.equals("Boarding")) {
            layanan = new BoardingService();
        } else {
            layanan = new GroomingService();
        }

        Penitipan baru = new Penitipan(hewan, layanan, hari);
        baru.setStatus(lama.getStatus());   // status tetap seperti sebelumnya

        try {
            // database dulu; kalau gagal, data di tabel GUI tidak berubah
            // (sesudah berhasil, data dimuat ulang dari database)
            penitipanDAO.ubahDataPenitipan(baru);

            muatDataDariDatabase();
            resetForm();

            JOptionPane.showMessageDialog(
                this,
                "Data " + nama + " berhasil diperbarui."
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memperbarui data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void ubahStatus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(
                this,
                "Klik dulu salah satu baris di tabel."
            );
            return;
        }

        // data yg sedang ditampilkan
        Penitipan p = daftarTampil.get(baris);

        String statusBaru = (String) cbStatus.getSelectedItem();

        try {
            penitipanDAO.ubahStatus(
                p.getHewan().getId(),
                statusBaru
            );

            muatDataDariDatabase();

            JOptionPane.showMessageDialog(
                this,
                "Status berhasil diperbarui."
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mengubah status: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =kalkulasi tagihan

    private void hitungTagihan() {
        int hari = bacaHari();
        if (hari < 0) {
            return;
        }

        String jenis = (String) cbJenis.getSelectedItem();

        Hewan hewan;

        if (jenis.equals("Kucing")) {
            hewan = new Kucing("-", "-", "-");
        } else if (jenis.equals("Anjing")) {
            hewan = new Anjing("-", "-", "-");
        } else {
            hewan = new Reptil("-", "-", "-");
        }

        Layanan layanan;

        if (cbLayanan.getSelectedItem().equals("Boarding")) {
            layanan = new BoardingService();
        } else {
            layanan = new GroomingService();
        }

        lblTotal.setText(
            "Total: Rp " + (int) layanan.hitungBiaya(hewan, hari)
        );
    }

    // hapus

    private void hapusData() {
        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            JOptionPane.showMessageDialog(
                this,
                "Klik dulu salah satu baris di tabel."
            );
            return;
        }

        // data yang mau dihapus diambil SEBELUM dialog muncul, karena selama
        // dialog terbuka tabel bisa saja diperbarui otomatis oleh timer
        Penitipan p = daftarTampil.get(baris);

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus data " + p.getHewan().getNama()
                + " (" + p.getHewan().getId() + ")?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {

            try {
                penitipanDAO.hapusPenitipan(
                    p.getHewan().getId()
                );

                muatDataDariDatabase();
                resetForm();

                JOptionPane.showMessageDialog(
                    this,
                    "Data berhasil dihapus."
                );

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghapus data: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // reset

    private void resetForm() {

        txtId.setText("");
        txtNama.setText("");
        txtPemilik.setText("");

        cbJenis.setSelectedIndex(0);
        cbLayanan.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);

        txtHari.setEnabled(true);
        txtHari.setText("");

        lblTotal.setText("Total: Rp 0");

        tabel.clearSelection();
    }

    private void pilihBaris() {
        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            return;
        }

        Penitipan p = daftarTampil.get(baris);

        txtId.setText(p.getHewan().getId());
        txtNama.setText(p.getHewan().getNama());
        txtPemilik.setText(p.getHewan().getPemilik());

        cbJenis.setSelectedItem(
            p.getHewan().getJenis()
        );

        cbLayanan.setSelectedItem(
            p.getLayanan().getNama()
        );

        txtHari.setText(
            String.valueOf(p.getHari())
        );

        cbStatus.setSelectedItem(
            p.getStatus()
        );

        lblTotal.setText(
            "Total: Rp " + (int) p.hitungTagihan()
        );
    }

    private void aturFieldHari() {

        if (cbLayanan.getSelectedItem().equals("Grooming")) {
            txtHari.setText("1");
            txtHari.setEnabled(false);
        } else {
            txtHari.setEnabled(true);
            txtHari.setText("");
        }
    }

    private int bacaHari() {

        if (cbLayanan.getSelectedItem().equals("Grooming")) {
            return 1;
        }

        String teks = txtHari.getText().trim();

        if (teks.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Lama penitipan wajib diisi."
            );
            return -1;
        }

        try {
            int hari = Integer.parseInt(teks);

            if (hari < 1) {
                JOptionPane.showMessageDialog(
                    this,
                    "Lama penitipan minimal 1 hari."
                );
                return -1;
            }
            return hari;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Lama penitipan harus berupa angka."
            );
            return -1;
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
            new Font("SansSerif", Font.BOLD, 13)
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
                // program dimulai dari halaman login admin
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            }
        });
    }
}