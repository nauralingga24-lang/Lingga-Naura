import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

// EXCEPTION HANDLING
// Digunakan saat jumlah beli <= 0 atau input tidak valid
class InputTidakValidException extends Exception {}

// ENCAPSULATION
// Atribut dibuat private dan diakses melalui method
class Diskon {
    private double total; 
    public void setTotal(double total) { this.total = total; }
    public double getDiskon() {
        return (total > 300000) ? total * 0.20 : 0;
    }
}
// GUI + EVENT HANDLING + DATABASE
// Class utama GUI, mewarisi JFrame (Inheritance)
public class StoreHijabNaraariGUI extends JFrame {

    // Komponen GUI utama
    private JComboBox<String> cbProduk; 
    private JTextField tfJumlah, tfPotongan, tfTotalBayar; 
    private JTextArea taStruk; 
    private JButton btnProses, btnReset; 

    // KONFIGURASI DATABASE (JDBC)
    private final String DB_URL = "jdbc:postgresql://localhost:5432/hijab_naraari";
    private final String DB_USER = "postgres";
    private final String DB_PASS = "arlana"; 

     // CONSTRUCTOR
    // Dipanggil saat object StoreHijabNaraariGUI dibuat
    public StoreHijabNaraariGUI() {
        // Mengatur tampilan GUI mengikuti sistem operasi
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Properti utama JFrame
        setTitle("Store Hijab Naraari - Payment System");
        setSize(500, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Window di tengah layar
        setLayout(new BorderLayout()); // Layout utama

        // PANEL HEADER-Judul Aplikasi 
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219)); 
        headerPanel.setPreferredSize(new Dimension(0, 70));
        headerPanel.setLayout(new GridBagLayout()); // Biar teks pas di tengah
        
        JLabel lblTitle = new JLabel("STORE HIJAB NARAARI");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH); 

        // --- PANEL FORM INPUT---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(25, 30, 25, 30)); // Padding
        GridBagConstraints gbc = new GridBagConstraints(); // Pengatur posisi
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5); // Spasi antar komponen

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Baris 1: Produk
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lbl1 = new JLabel("Pilih Produk :");
        lbl1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(lbl1, gbc);
        
        gbc.gridx = 1;
        cbProduk = new JComboBox<>(new String[]{
            "Pashmina (Rp 30.000)", 
            "Segi Empat (Rp 45.000)", 
            "Bergo Instan (Rp 50.000)"
        });
        cbProduk.setBackground(new Color(0, 102, 204));
        cbProduk.setForeground(Color.BLUE);
        cbProduk.setFont(new Font("Consolas", Font.BOLD, 14));
        cbProduk.setFocusable(false); // Tidak bisa diketik manual

        formPanel.add(cbProduk, gbc);

        // Baris 2: Jumlah
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lbl2 = new JLabel("Jumlah Beli :");
        lbl2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(lbl2, gbc);
        
        gbc.gridx = 1;
        tfJumlah = new JTextField(); // Input jumlah beli
        tfJumlah.setFont(inputFont);
        tfJumlah.setPreferredSize(new Dimension(0, 30));
        formPanel.add(tfJumlah, gbc);

        // Baris 3: Potongan
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lbl3 = new JLabel("Potongan (Otomatis) :");
        lbl3.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(lbl3, gbc);
        
        gbc.gridx = 1;
        tfPotongan = new JTextField("0");
        tfPotongan.setEditable(false); // Tidak bisa diubah user
        tfPotongan.setFont(inputFont);
        tfPotongan.setBackground(new Color(245, 245, 245));
        formPanel.add(tfPotongan, gbc);

        // Baris 4: Total Bayar
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lbl4 = new JLabel("Total Bayar :");
        lbl4.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(lbl4, gbc);
        
        gbc.gridx = 1;
        tfTotalBayar = new JTextField("0");
        tfTotalBayar.setEditable(false); // Output saja
        tfTotalBayar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tfTotalBayar.setForeground(Color.BLACK);
        tfTotalBayar.setBackground(new Color(245, 245, 245));
        formPanel.add(tfTotalBayar, gbc);

        // Baris 5: Tombol (Warna Modern)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(Color.WHITE);
        
        btnReset = new JButton("Reset Form"); // Tombol reset input
        btnReset.setBackground(new Color(176, 196, 222));
        btnReset.setForeground(Color.BLACK);
        btnReset.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnReset.setFocusPainted(false);
        
        btnProses = new JButton("Proses & Simpan"); // Tombol proses transaksi
        btnProses.setBackground(new Color(176, 196, 222)); // Hijau Modern
        btnProses.setForeground(Color.BLACK);
        btnProses.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnProses.setFocusPainted(false);
        
        btnPanel.add(btnReset);
        btnPanel.add(btnProses);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.CENTER);

        // PANEL STRUK BELANJA
        // Menampilkan struk belanja secara digital
        taStruk = new JTextArea(15, 30);
        taStruk.setEditable(false);
        taStruk.setFont(new Font("Consolas", Font.PLAIN, 12));
        taStruk.setBackground(new Color(255, 255, 240)); // Ivory / Paper color
        taStruk.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(taStruk);
        TitledBorder border = BorderFactory.createTitledBorder("Struk Digital");
        border.setTitleFont(new Font("Segoe UI", Font.ITALIC, 12));
        scrollPane.setBorder(border);
        add(scrollPane, BorderLayout.SOUTH);

        // --- EVENT HANDLING ---
        // Event saat produk diganti
        cbProduk.addActionListener(e -> hitungOtomatis());
        tfJumlah.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitungOtomatis(); }
            public void removeUpdate(DocumentEvent e) { hitungOtomatis(); }
            public void changedUpdate(DocumentEvent e) { hitungOtomatis(); }
        });
        // Event tombol
        btnProses.addActionListener(e -> jalankanTransaksi());
        btnReset.addActionListener(e -> resetForm());
    }
    // Method untuk menentukan harga berdasarkan produk
    // Menggunakan control statement (switch-case)
    private double getHargaTerpilih() {
        switch (cbProduk.getSelectedIndex()) {
            case 0: return 30000;
            case 1: return 45000;
            case 2: return 50000;
            default: return 0;
        }
    }
    // Method perhitungan otomatis
    // Menggunakan try-catch + custom exception
    private void hitungOtomatis() {
        try {
            if (tfJumlah.getText().isEmpty()) {
                tfPotongan.setText("0"); tfTotalBayar.setText("0");
                return;
            }
            int jumlah = Integer.parseInt(tfJumlah.getText());
            if (jumlah <= 0) throw new InputTidakValidException();

            double harga = getHargaTerpilih();
            double subtotal = harga * jumlah;
            
            Diskon dObj = new Diskon();
            dObj.setTotal(subtotal);
            double diskon = dObj.getDiskon();
            
            tfPotongan.setText(String.valueOf((int)diskon));
            tfTotalBayar.setText(String.valueOf((int)(subtotal - diskon)));
        } catch (Exception e) {
            tfPotongan.setText("0"); tfTotalBayar.setText("0");
        }
    }
    // Method untuk menjalankan transaksi + cetak struk
    private void jalankanTransaksi() {
        if (tfTotalBayar.getText().equals("0") || tfJumlah.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Input tidak valid! Periksa jumlah beli.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        simpanKeDatabase();
        
        taStruk.setText(
            "==========================================\n" +
            "            STORE HIJAB NARAARI           \n" +
            "    Jl. Nakula Sadewa No.101, Indonesia      \n" +
            "==========================================\n" +
            " Produk       : " + cbProduk.getSelectedItem() + "\n" +
            " Jumlah       : " + tfJumlah.getText() + " pcs\n" +
            " Potongan     : Rp " + tfPotongan.getText() + "\n" +
            "------------------------------------------\n" +
            " TOTAL BAYAR  : Rp " + tfTotalBayar.getText() + "\n" +
            "==========================================\n" +
            " Status       : LUNAS (Data Tersimpan)    \n" +
            " Tanggal      : " + new java.util.Date() + "\n" +
            "==========================================\n" +
            " Terima Kasih Telah Berbelanja Di Store Hijab Naraari'-' \n"
        );
    }
    // Method untuk menyimpan data transaksi ke database
    // Menggunakan JDBC + PreparedStatement
    private void simpanKeDatabase() {
        String sql = "INSERT INTO transaksi (nama_produk, harga, jumlah, total, diskon, bayar) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            double harga = getHargaTerpilih();
            int jumlah = Integer.parseInt(tfJumlah.getText());
            double totalTanpaDiskon = harga * jumlah;
            double diskon = Double.parseDouble(tfPotongan.getText());
            double totalBayar = Double.parseDouble(tfTotalBayar.getText());

            ps.setString(1, cbProduk.getSelectedItem().toString());
            ps.setDouble(2, harga);
            ps.setInt(3, jumlah);
            ps.setDouble(4, totalTanpaDiskon);
            ps.setDouble(5, diskon);
            ps.setDouble(6, totalBayar);
            
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data Berhasil Terkirim ke Database!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    // Method reset form ke kondisi awal
    private void resetForm() {
        tfJumlah.setText("");
        taStruk.setText("");
        cbProduk.setSelectedIndex(0);
        hitungOtomatis();
    }
    // MAIN METHOD
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StoreHijabNaraariGUI().setVisible(true));
    }
}