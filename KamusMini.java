import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Kamus Mini (Inggris -> Indonesia)
 * Aplikasi GUI Java (Swing) interaktif menggunakan java.util.HashMap.
 */
public class KamusMini extends JFrame {

    // Exception khusus jika hasil kamus.get(k) bernilai null
    static class KataTidakDitemukanException extends Exception {
        public KataTidakDitemukanException(String message) {
            super(message);
        }
    }

    // Palet warna terpadu (Slate & Royal Blue)
    private static final Color WARNA_HEADER = new Color(15, 23, 42);
    private static final Color WARNA_HEADER_BORDER = new Color(30, 41, 59);
    private static final Color WARNA_BADGE = new Color(30, 41, 59);
    private static final Color WARNA_LATAR = new Color(244, 246, 249);
    private static final Color WARNA_KARTU = Color.WHITE;
    private static final Color WARNA_BORDER = new Color(226, 232, 240);
    private static final Color WARNA_BORDER_INPUT = new Color(203, 213, 225);

    private static final Color WARNA_PRIMER = new Color(37, 99, 235);
    private static final Color WARNA_PRIMER_HOVER = new Color(29, 78, 216);
    private static final Color WARNA_PRIMER_TEKAN = new Color(30, 64, 175);

    private static final Color WARNA_SEKUNDER = new Color(248, 250, 252);
    private static final Color WARNA_SEKUNDER_HOVER = new Color(241, 245, 249);

    private static final Color WARNA_TEKS = new Color(15, 23, 42);
    private static final Color WARNA_TEKS_SEKUNDER = new Color(71, 85, 105);
    private static final Color WARNA_TEKS_REDUP = new Color(100, 116, 139);

    private static final Color WARNA_HASIL_LATAR = new Color(248, 250, 252);
    private static final Color WARNA_SUKSES = new Color(21, 128, 61);
    private static final Color WARNA_SUKSES_LATAR = new Color(240, 253, 244);
    private static final Color WARNA_SUKSES_BORDER = new Color(187, 247, 208);

    private static final Color WARNA_GALAT = new Color(185, 28, 28);
    private static final Color WARNA_GALAT_LATAR = new Color(254, 242, 242);
    private static final Color WARNA_GALAT_BORDER = new Color(254, 202, 202);

    private static final Color WARNA_PILIH_LIST = new Color(239, 246, 255);

    private final HashMap<String, String> kamus = new HashMap<>();

    private final PlaceholderTextField txtKata =
            new PlaceholderTextField("Ketik kata bahasa Inggris (misal: book, computer)...");
    private final PlaceholderTextField txtTerjemahan =
            new PlaceholderTextField("Arti bahasa Indonesia akan muncul di sini");

    private final RoundedButton btnTerjemahkan =
            new RoundedButton("Terjemahkan", WARNA_PRIMER, WARNA_PRIMER_HOVER, WARNA_PRIMER_TEKAN, Color.WHITE, null);
    private final RoundedButton btnBersihkan =
            new RoundedButton("Bersihkan", WARNA_SEKUNDER, WARNA_SEKUNDER_HOVER, WARNA_BORDER, WARNA_TEKS, WARNA_BORDER_INPUT);
    private final RoundedButton btnTambah =
            new RoundedButton("+ Tambah Kata", new Color(30, 41, 59), new Color(51, 65, 85), new Color(71, 85, 105), Color.WHITE, new Color(71, 85, 105));
    private final JButton btnHapusRiwayat = new JButton("Hapus");

    private final RoundedPanel wadahInput = new RoundedPanel(10, Color.WHITE, WARNA_BORDER_INPUT);
    private final RoundedPanel wadahHasil = new RoundedPanel(10, WARNA_HASIL_LATAR, WARNA_BORDER);

    private final JLabel lblJumlahKata = new JLabel();
    private final JLabel lblJudulKosakata = new JLabel("Daftar Kosakata");
    private final JLabel lblStatus = new JLabel("Tekan Enter atau klik Terjemahkan untuk mencari arti kata.");

    private final DefaultListModel<String> modelKosakata = new DefaultListModel<>();
    private final JList<String> listKosakata = new JList<>(modelKosakata);
    private final CardLayout cardKosakata = new CardLayout();
    private final JPanel panelIsiKosakata = new JPanel(cardKosakata);

    private final DefaultListModel<String> modelRiwayat = new DefaultListModel<>();
    private final JList<String> listRiwayat = new JList<>(modelRiwayat);
    private final CardLayout cardRiwayat = new CardLayout();
    private final JPanel panelIsiRiwayat = new JPanel(cardRiwayat);

    private boolean sedangSinkronisasiDaftar = false;
    private String fontUtama;

    public KamusMini() {
        fontUtama = pilihFontUtama();
        isiKamus();
        buatTampilan();
        perbaruiDaftarKosakata("");
        perbaruiLabelJumlahKata();
        perbaruiTampilanRiwayat();
    }

    private static String pilihFontUtama() {
        String[] kandidat = {"Segoe UI", "Inter", "SF Pro Text", "SansSerif"};
        String[] tersedia = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String nama : kandidat) {
            for (String f : tersedia) {
                if (f.equalsIgnoreCase(nama)) {
                    return f;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    private Font buatFont(int style, int size) {
        return new Font(fontUtama, style, size);
    }

    // ===================== DATA KAMUS (140 kosakata) =====================
    private void isiKamus() {
        // Benda & tempat (40)
        kamus.put("book", "buku");
        kamus.put("table", "meja");
        kamus.put("chair", "kursi");
        kamus.put("door", "pintu");
        kamus.put("window", "jendela");
        kamus.put("house", "rumah");
        kamus.put("school", "sekolah");
        kamus.put("room", "kamar");
        kamus.put("kitchen", "dapur");
        kamus.put("garden", "kebun");
        kamus.put("road", "jalan");
        kamus.put("city", "kota");
        kamus.put("village", "desa");
        kamus.put("market", "pasar");
        kamus.put("hospital", "rumah sakit");
        kamus.put("library", "perpustakaan");
        kamus.put("bridge", "jembatan");
        kamus.put("mountain", "gunung");
        kamus.put("river", "sungai");
        kamus.put("sea", "laut");
        kamus.put("beach", "pantai");
        kamus.put("forest", "hutan");
        kamus.put("island", "pulau");
        kamus.put("car", "mobil");
        kamus.put("bicycle", "sepeda");
        kamus.put("train", "kereta api");
        kamus.put("airplane", "pesawat");
        kamus.put("ship", "kapal");
        kamus.put("bag", "tas");
        kamus.put("pen", "pena");
        kamus.put("pencil", "pensil");
        kamus.put("paper", "kertas");
        kamus.put("computer", "komputer");
        kamus.put("phone", "telepon");
        kamus.put("key", "kunci");
        kamus.put("clock", "jam");
        kamus.put("lamp", "lampu");
        kamus.put("mirror", "cermin");
        kamus.put("bed", "tempat tidur");
        kamus.put("shoe", "sepatu");

        // Makanan & minuman (20)
        kamus.put("water", "air");
        kamus.put("rice", "nasi");
        kamus.put("bread", "roti");
        kamus.put("milk", "susu");
        kamus.put("egg", "telur");
        kamus.put("fish", "ikan");
        kamus.put("meat", "daging");
        kamus.put("chicken", "ayam");
        kamus.put("fruit", "buah");
        kamus.put("vegetable", "sayur");
        kamus.put("apple", "apel");
        kamus.put("banana", "pisang");
        kamus.put("orange", "jeruk");
        kamus.put("sugar", "gula");
        kamus.put("salt", "garam");
        kamus.put("coffee", "kopi");
        kamus.put("tea", "teh");
        kamus.put("food", "makanan");
        kamus.put("drink", "minuman");
        kamus.put("breakfast", "sarapan");

        // Orang & keluarga (15)
        kamus.put("man", "laki-laki");
        kamus.put("woman", "perempuan");
        kamus.put("child", "anak");
        kamus.put("father", "ayah");
        kamus.put("mother", "ibu");
        kamus.put("brother", "saudara laki-laki");
        kamus.put("sister", "saudara perempuan");
        kamus.put("friend", "teman");
        kamus.put("teacher", "guru");
        kamus.put("student", "siswa");
        kamus.put("doctor", "dokter");
        kamus.put("farmer", "petani");
        kamus.put("police", "polisi");
        kamus.put("people", "orang-orang");
        kamus.put("family", "keluarga");

        // Hewan (10)
        kamus.put("cat", "kucing");
        kamus.put("dog", "anjing");
        kamus.put("bird", "burung");
        kamus.put("horse", "kuda");
        kamus.put("cow", "sapi");
        kamus.put("goat", "kambing");
        kamus.put("duck", "bebek");
        kamus.put("mouse", "tikus");
        kamus.put("snake", "ular");
        kamus.put("elephant", "gajah");

        // Alam & waktu (15)
        kamus.put("sun", "matahari");
        kamus.put("moon", "bulan");
        kamus.put("star", "bintang");
        kamus.put("sky", "langit");
        kamus.put("rain", "hujan");
        kamus.put("wind", "angin");
        kamus.put("fire", "api");
        kamus.put("tree", "pohon");
        kamus.put("flower", "bunga");
        kamus.put("day", "hari");
        kamus.put("night", "malam");
        kamus.put("morning", "pagi");
        kamus.put("year", "tahun");
        kamus.put("time", "waktu");
        kamus.put("today", "hari ini");

        // Kata sifat (20)
        kamus.put("big", "besar");
        kamus.put("small", "kecil");
        kamus.put("good", "baik");
        kamus.put("bad", "buruk");
        kamus.put("new", "baru");
        kamus.put("old", "tua");
        kamus.put("beautiful", "cantik");
        kamus.put("hot", "panas");
        kamus.put("cold", "dingin");
        kamus.put("fast", "cepat");
        kamus.put("slow", "lambat");
        kamus.put("happy", "senang");
        kamus.put("sad", "sedih");
        kamus.put("clean", "bersih");
        kamus.put("dirty", "kotor");
        kamus.put("easy", "mudah");
        kamus.put("difficult", "sulit");
        kamus.put("red", "merah");
        kamus.put("blue", "biru");
        kamus.put("green", "hijau");

        // Kata kerja & sapaan (20)
        kamus.put("eat", "makan");
        kamus.put("sleep", "tidur");
        kamus.put("read", "membaca");
        kamus.put("write", "menulis");
        kamus.put("walk", "berjalan");
        kamus.put("run", "berlari");
        kamus.put("study", "belajar");
        kamus.put("work", "bekerja");
        kamus.put("play", "bermain");
        kamus.put("buy", "membeli");
        kamus.put("sell", "menjual");
        kamus.put("speak", "berbicara");
        kamus.put("listen", "mendengarkan");
        kamus.put("open", "membuka");
        kamus.put("close", "menutup");
        kamus.put("come", "datang");
        kamus.put("go", "pergi");
        kamus.put("love", "cinta");
        kamus.put("help", "membantu");
        kamus.put("hello", "halo");
    }

    // ===================== LOGIKA KAMUS + EXCEPTION =====================
    /**
     * Mencari terjemahan kata dari HashMap.
     * Melempar KataTidakDitemukanException jika kamus.get(k) mengembalikan null.
     */
    String cariTerjemahan(String kata) throws KataTidakDitemukanException {
        String kunci = normalisasiKata(kata);
        String hasil = kamus.get(kunci); // hasil get(k)
        if (hasil == null) {
            throw new KataTidakDitemukanException("Kata tidak ada di kamus");
        }
        return hasil;
    }

    /**
     * Menambahkan pasangan kosakata baru ke dalam HashMap.
     */
    void tambahKosakata(String inggris, String indonesia) {
        String kunci = normalisasiKata(inggris);
        String arti = indonesia == null ? "" : indonesia.trim();
        if (kunci.isEmpty() || arti.isEmpty()) {
            throw new IllegalArgumentException("Kata Inggris dan arti Indonesia tidak boleh kosong.");
        }
        kamus.put(kunci, arti);
    }

    int getJumlahKosakata() {
        return kamus.size();
    }

    private String normalisasiKata(String kata) {
        return kata == null ? "" : kata.trim().toLowerCase(Locale.ROOT);
    }

    private void prosesTerjemah(ActionEvent e) {
        String kata = normalisasiKata(txtKata.getText());
        try {
            if (kata.isEmpty()) {
                throw new IllegalArgumentException("Silakan masukkan kata bahasa Inggris terlebih dahulu.");
            }
            String arti = cariTerjemahan(kata);
            tampilkanHasilTerjemahan(kata, arti);
        } catch (IllegalArgumentException ex) {
            tampilkanKeadaanGalat(ex.getMessage(), ex.getMessage());
            txtKata.requestFocusInWindow();
        } catch (KataTidakDitemukanException ex) {
            tampilkanKeadaanGalat(ex.getMessage() + " (\"" + kata + "\")", ex.getMessage());
            txtKata.requestFocusInWindow();
            txtKata.selectAll();
        }
    }

    private void tampilkanHasilTerjemahan(String kata, String arti) {
        txtTerjemahan.setText(arti);
        txtTerjemahan.setForeground(WARNA_TEKS);
        wadahHasil.setWarna(WARNA_SUKSES_LATAR, WARNA_SUKSES_BORDER);
        aturStatus("Ditemukan: \"" + kata + "\" -> \"" + arti + "\"", WARNA_SUKSES);
        tambahkanKeRiwayat(kata, arti);
    }

    private void tampilkanKeadaanGalat(String statusTeks, String pesanDialog) {
        txtTerjemahan.setText("");
        wadahHasil.setWarna(WARNA_GALAT_LATAR, WARNA_GALAT_BORDER);
        aturStatus(statusTeks, WARNA_GALAT);
        JOptionPane.showMessageDialog(this, pesanDialog, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void tambahkanKeRiwayat(String kata, String arti) {
        String entri = kata + " -> " + arti;
        modelRiwayat.removeElement(entri);
        modelRiwayat.add(0, entri);
        if (modelRiwayat.size() > 25) {
            modelRiwayat.remove(modelRiwayat.size() - 1);
        }
        perbaruiTampilanRiwayat();
    }

    private void bersihkanInput(ActionEvent e) {
        sedangSinkronisasiDaftar = true;
        txtKata.setText("");
        txtTerjemahan.setText("");
        listKosakata.clearSelection();
        listRiwayat.clearSelection();
        sedangSinkronisasiDaftar = false;

        wadahHasil.setWarna(WARNA_HASIL_LATAR, WARNA_BORDER);
        perbaruiDaftarKosakata("");
        aturStatus("Tekan Enter atau klik Terjemahkan untuk mencari arti kata.", WARNA_TEKS_REDUP);
        txtKata.requestFocusInWindow();
    }

    private void dialogTambahKata(ActionEvent e) {
        JTextField inputInggris = new JTextField(18);
        JTextField inputIndonesia = new JTextField(18);
        inputInggris.setFont(buatFont(Font.PLAIN, 13));
        inputIndonesia.setFont(buatFont(Font.PLAIN, 13));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(4, 4, 4, 4));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblIng = new JLabel("Kata (Inggris)");
        lblIng.setFont(buatFont(Font.BOLD, 12));
        JLabel lblInd = new JLabel("Arti (Indonesia)");
        lblInd.setFont(buatFont(Font.BOLD, 12));

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(lblIng, gbc);
        gbc.gridx = 1;
        form.add(inputInggris, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(lblInd, gbc);
        gbc.gridx = 1;
        form.add(inputIndonesia, gbc);

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                form,
                "Tambah Kosakata Baru",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String kunci = normalisasiKata(inputInggris.getText());
            String arti = inputIndonesia.getText().trim();
            boolean sudahAda = kamus.containsKey(kunci);

            if (sudahAda) {
                int timpa = JOptionPane.showConfirmDialog(
                        this,
                        "Kata \"" + kunci + "\" sudah ada (arti: \"" + kamus.get(kunci) + "\"). Perbarui artinya?",
                        "Konfirmasi Pembaruan",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (timpa != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            tambahKosakata(kunci, arti);
            perbaruiLabelJumlahKata();
            perbaruiDaftarKosakata(normalisasiKata(txtKata.getText()));

            sedangSinkronisasiDaftar = true;
            txtKata.setText(kunci);
            sedangSinkronisasiDaftar = false;

            txtTerjemahan.setText(arti);
            wadahHasil.setWarna(WARNA_SUKSES_LATAR, WARNA_SUKSES_BORDER);
            aturStatus((sudahAda ? "Kosakata diperbarui: " : "Kosakata ditambahkan: ")
                    + "\"" + kunci + "\" -> \"" + arti + "\"", WARNA_SUKSES);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void perbaruiDaftarKosakata(String filter) {
        String kataFilter = normalisasiKata(filter);
        List<String> kunciTerurut = new ArrayList<>(kamus.keySet());
        Collections.sort(kunciTerurut);

        modelKosakata.clear();
        for (String kata : kunciTerurut) {
            if (kataFilter.isEmpty() || kata.contains(kataFilter)) {
                modelKosakata.addElement(kata);
            }
        }

        int jumlahCocok = modelKosakata.size();
        if (kataFilter.isEmpty()) {
            lblJudulKosakata.setText("Daftar Kosakata (" + jumlahCocok + ")");
        } else {
            lblJudulKosakata.setText("Hasil Filter (" + jumlahCocok + ")");
        }
        cardKosakata.show(panelIsiKosakata, jumlahCocok > 0 ? "LIST" : "KOSONG");
    }

    private void perbaruiLabelJumlahKata() {
        lblJumlahKata.setText(kamus.size() + " kosakata");
    }

    private void perbaruiTampilanRiwayat() {
        boolean adaRiwayat = !modelRiwayat.isEmpty();
        cardRiwayat.show(panelIsiRiwayat, adaRiwayat ? "LIST" : "KOSONG");
        btnHapusRiwayat.setVisible(adaRiwayat);
    }

    private void aturStatus(String pesan, Color warna) {
        lblStatus.setText(pesan);
        lblStatus.setForeground(warna);
    }

    // ===================== TAMPILAN GUI =====================
    private void buatTampilan() {
        setTitle("Kamus Mini - Inggris ke Indonesia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(680, 560));
        setIconImages(buatIkonAplikasi());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(WARNA_LATAR);

        root.add(buatHeaderPanel(), BorderLayout.NORTH);
        root.add(buatKontenPanel(), BorderLayout.CENTER);
        root.add(buatFooterPanel(), BorderLayout.SOUTH);

        setContentPane(root);
        setPreferredSize(new Dimension(740, 600));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buatHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(WARNA_HEADER);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_HEADER_BORDER),
                new EmptyBorder(16, 22, 16, 22)
        ));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Kamus Mini");
        judul.setFont(buatFont(Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subjudul = new JLabel("Kamus Terjemahan Inggris - Indonesia");
        subjudul.setFont(buatFont(Font.PLAIN, 12));
        subjudul.setForeground(new Color(148, 163, 184));
        subjudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(3));
        kiri.add(subjudul);

        RoundedPanel badgeJumlah = new RoundedPanel(8, WARNA_BADGE, new Color(51, 65, 85));
        badgeJumlah.setLayout(new GridBagLayout());
        badgeJumlah.setBorder(new EmptyBorder(6, 12, 6, 12));
        lblJumlahKata.setFont(buatFont(Font.BOLD, 12));
        lblJumlahKata.setForeground(new Color(226, 232, 240));
        badgeJumlah.add(lblJumlahKata);

        btnTambah.setFont(buatFont(Font.BOLD, 12));
        btnTambah.setBorder(new EmptyBorder(7, 13, 7, 13));
        btnTambah.addActionListener(this::dialogTambahKata);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        kanan.add(badgeJumlah);
        kanan.add(btnTambah);

        JPanel pembungkusKanan = new JPanel(new GridBagLayout());
        pembungkusKanan.setOpaque(false);
        pembungkusKanan.add(kanan);

        header.add(kiri, BorderLayout.CENTER);
        header.add(pembungkusKanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatKontenPanel() {
        JPanel konten = new JPanel(new BorderLayout(0, 14));
        konten.setBackground(WARNA_LATAR);
        konten.setBorder(new EmptyBorder(16, 20, 10, 20));

        konten.add(buatKartuPencarian(), BorderLayout.NORTH);
        konten.add(buatPanelDaftarDanRiwayat(), BorderLayout.CENTER);
        return konten;
    }

    private JPanel buatKartuPencarian() {
        RoundedPanel kartu = new RoundedPanel(12, WARNA_KARTU, WARNA_BORDER);
        kartu.setLayout(new GridBagLayout());
        kartu.setBorder(new EmptyBorder(16, 18, 14, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Label Input
        JLabel lblKata = new JLabel("Kata (Bahasa Inggris)");
        lblKata.setFont(buatFont(Font.BOLD, 12));
        lblKata.setForeground(WARNA_TEKS_SEKUNDER);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        kartu.add(lblKata, gbc);

        // Baris Input + Tombol Aksi
        txtKata.setFont(buatFont(Font.PLAIN, 14));
        txtKata.setForeground(WARNA_TEKS);
        txtKata.setCaretColor(WARNA_PRIMER);
        txtKata.setOpaque(false);
        txtKata.setBorder(new EmptyBorder(8, 12, 8, 12));
        txtKata.setToolTipText("Ketik kata bahasa Inggris lalu tekan Enter atau klik Terjemahkan");
        txtKata.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                wadahInput.setWarna(Color.WHITE, WARNA_PRIMER, 1.5f);
            }

            @Override
            public void focusLost(FocusEvent e) {
                wadahInput.setWarna(Color.WHITE, WARNA_BORDER_INPUT, 1f);
            }
        });

        wadahInput.setLayout(new BorderLayout());
        wadahInput.add(txtKata, BorderLayout.CENTER);

        btnTerjemahkan.setFont(buatFont(Font.BOLD, 13));
        btnTerjemahkan.setBorder(new EmptyBorder(10, 18, 10, 18));

        btnBersihkan.setFont(buatFont(Font.BOLD, 12));
        btnBersihkan.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setOpaque(false);
        panelTombol.add(btnTerjemahkan);
        panelTombol.add(btnBersihkan);

        JPanel pembungkusTombol = new JPanel(new GridBagLayout());
        pembungkusTombol.setOpaque(false);
        pembungkusTombol.add(panelTombol);

        JPanel barisCari = new JPanel(new BorderLayout(10, 0));
        barisCari.setOpaque(false);
        barisCari.add(wadahInput, BorderLayout.CENTER);
        barisCari.add(pembungkusTombol, BorderLayout.EAST);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        kartu.add(barisCari, gbc);

        // Label Terjemahan
        JLabel lblTerjemahan = new JLabel("Terjemahan (Bahasa Indonesia)");
        lblTerjemahan.setFont(buatFont(Font.BOLD, 12));
        lblTerjemahan.setForeground(WARNA_TEKS_SEKUNDER);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        kartu.add(lblTerjemahan, gbc);

        // Kotak Hasil Terjemahan
        txtTerjemahan.setFont(buatFont(Font.BOLD, 16));
        txtTerjemahan.setForeground(WARNA_TEKS);
        txtTerjemahan.setEditable(false);
        txtTerjemahan.setOpaque(false);
        txtTerjemahan.setBorder(new EmptyBorder(10, 12, 10, 12));

        wadahHasil.setLayout(new BorderLayout());
        wadahHasil.add(txtTerjemahan, BorderLayout.CENTER);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        kartu.add(wadahHasil, gbc);

        // Status pesan
        lblStatus.setFont(buatFont(Font.PLAIN, 12));
        lblStatus.setForeground(WARNA_TEKS_REDUP);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 2, 0, 0);
        kartu.add(lblStatus, gbc);

        // Event handlers
        btnTerjemahkan.addActionListener(this::prosesTerjemah);
        txtKata.addActionListener(this::prosesTerjemah);
        btnBersihkan.addActionListener(this::bersihkanInput);

        // Pintasan Escape untuk membersihkan input
        txtKata.registerKeyboardAction(
                this::bersihkanInput,
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_FOCUSED
        );

        // Filter daftar kosakata secara langsung saat mengetik
        txtKata.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!sedangSinkronisasiDaftar) {
                    perbaruiDaftarKosakata(txtKata.getText());
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!sedangSinkronisasiDaftar) {
                    perbaruiDaftarKosakata(txtKata.getText());
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!sedangSinkronisasiDaftar) {
                    perbaruiDaftarKosakata(txtKata.getText());
                }
            }
        });

        return kartu;
    }

    private JPanel buatPanelDaftarDanRiwayat() {
        JPanel wadah = new JPanel(new GridLayout(1, 2, 14, 0));
        wadah.setOpaque(false);

        wadah.add(buatKartuDaftarKosakata());
        wadah.add(buatKartuRiwayat());
        return wadah;
    }

    private JPanel buatKartuDaftarKosakata() {
        RoundedPanel kartu = new RoundedPanel(12, WARNA_KARTU, WARNA_BORDER);
        kartu.setLayout(new BorderLayout(0, 10));
        kartu.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel headerKartu = new JPanel(new BorderLayout(8, 0));
        headerKartu.setOpaque(false);
        lblJudulKosakata.setFont(buatFont(Font.BOLD, 13));
        lblJudulKosakata.setForeground(WARNA_TEKS);

        JLabel petunjuk = new JLabel("Klik kata");
        petunjuk.setFont(buatFont(Font.PLAIN, 11));
        petunjuk.setForeground(WARNA_TEKS_REDUP);
        petunjuk.setBorder(new EmptyBorder(0, 0, 0, 2));

        headerKartu.add(lblJudulKosakata, BorderLayout.WEST);
        headerKartu.add(petunjuk, BorderLayout.EAST);

        listKosakata.setFont(buatFont(Font.PLAIN, 13));
        listKosakata.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listKosakata.setBackground(Color.WHITE);
        listKosakata.setCellRenderer(new PaddingListRenderer(false));
        listKosakata.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || sedangSinkronisasiDaftar) {
                return;
            }
            String kataDipilih = listKosakata.getSelectedValue();
            if (kataDipilih != null) {
                pilihKataDariDaftar(kataDipilih);
            }
        });

        JScrollPane scroll = buatScrollPaneModern(listKosakata);
        JPanel kosong = buatPanelKosong("Tidak ada kata yang cocok.\nCoba kata lain atau klik Bersihkan.");

        panelIsiKosakata.setOpaque(false);
        panelIsiKosakata.add(scroll, "LIST");
        panelIsiKosakata.add(kosong, "KOSONG");

        kartu.add(headerKartu, BorderLayout.NORTH);
        kartu.add(panelIsiKosakata, BorderLayout.CENTER);
        return kartu;
    }

    private JPanel buatKartuRiwayat() {
        RoundedPanel kartu = new RoundedPanel(12, WARNA_KARTU, WARNA_BORDER);
        kartu.setLayout(new BorderLayout(0, 10));
        kartu.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel headerKartu = new JPanel(new BorderLayout(8, 0));
        headerKartu.setOpaque(false);

        JLabel judulRiwayat = new JLabel("Riwayat Pencarian");
        judulRiwayat.setFont(buatFont(Font.BOLD, 13));
        judulRiwayat.setForeground(WARNA_TEKS);

        btnHapusRiwayat.setFont(buatFont(Font.PLAIN, 12));
        btnHapusRiwayat.setForeground(WARNA_TEKS_REDUP);
        btnHapusRiwayat.setContentAreaFilled(false);
        btnHapusRiwayat.setBorderPainted(false);
        btnHapusRiwayat.setFocusPainted(false);
        btnHapusRiwayat.setMargin(new Insets(0, 6, 0, 6));
        btnHapusRiwayat.setBorder(new EmptyBorder(1, 6, 1, 6));
        btnHapusRiwayat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnHapusRiwayat.addActionListener(e -> {
            modelRiwayat.clear();
            perbaruiTampilanRiwayat();
        });

        headerKartu.add(judulRiwayat, BorderLayout.WEST);
        headerKartu.add(btnHapusRiwayat, BorderLayout.EAST);

        listRiwayat.setFont(buatFont(Font.PLAIN, 13));
        listRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listRiwayat.setBackground(Color.WHITE);
        listRiwayat.setCellRenderer(new PaddingListRenderer(true));
        listRiwayat.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || sedangSinkronisasiDaftar) {
                return;
            }
            String entri = listRiwayat.getSelectedValue();
            if (entri != null && entri.contains(" -> ")) {
                String kata = entri.substring(0, entri.indexOf(" -> "));
                pilihKataDariDaftar(kata);
            }
        });

        JScrollPane scroll = buatScrollPaneModern(listRiwayat);
        JPanel kosong = buatPanelKosong("Belum ada riwayat pencarian.\nCari kata atau klik kosakata di kiri.");

        panelIsiRiwayat.setOpaque(false);
        panelIsiRiwayat.add(scroll, "LIST");
        panelIsiRiwayat.add(kosong, "KOSONG");

        kartu.add(headerKartu, BorderLayout.NORTH);
        kartu.add(panelIsiRiwayat, BorderLayout.CENTER);
        return kartu;
    }

    private JScrollPane buatScrollPaneModern(JComponent view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(WARNA_BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        return scroll;
    }

    private JPanel buatPanelKosong(String pesan) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(WARNA_HASIL_LATAR);
        panel.setBorder(BorderFactory.createLineBorder(WARNA_BORDER));

        String html = "<html><div style='text-align:center;color:#64748B;'>"
                + pesan.replace("\n", "<br>") + "</div></html>";
        JLabel label = new JLabel(html);
        label.setFont(buatFont(Font.PLAIN, 12));
        panel.add(label);
        return panel;
    }

    private void pilihKataDariDaftar(String kata) {
        sedangSinkronisasiDaftar = true;
        txtKata.setText(kata);
        sedangSinkronisasiDaftar = false;

        try {
            String arti = cariTerjemahan(kata);
            tampilkanHasilTerjemahan(kata, arti);
        } catch (KataTidakDitemukanException ex) {
            tampilkanKeadaanGalat(ex.getMessage(), ex.getMessage());
        }
    }

    private JPanel buatFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout(16, 0));
        footerPanel.setBackground(WARNA_LATAR);
        footerPanel.setBorder(new EmptyBorder(4, 22, 12, 22));

        JLabel info = new JLabel("Struktur Data: java.util.HashMap");
        info.setFont(buatFont(Font.PLAIN, 11));
        info.setForeground(WARNA_TEKS_REDUP);

        JLabel copyright = new JLabel("Copyright by UMM 2026");
        copyright.setFont(buatFont(Font.PLAIN, 11));
        copyright.setForeground(WARNA_TEKS_REDUP);
        copyright.setBorder(new EmptyBorder(0, 0, 0, 4));

        footerPanel.add(info, BorderLayout.CENTER);
        footerPanel.add(copyright, BorderLayout.EAST);
        return footerPanel;
    }

    private static List<Image> buatIkonAplikasi() {
        int[] ukuran = {16, 24, 32, 48, 64};
        List<Image> ikon = new ArrayList<>();
        for (int s : ukuran) {
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            double arc = s * 0.28;
            g2.setColor(WARNA_PRIMER);
            g2.fill(new RoundRectangle2D.Double(0, 0, s, s, arc, arc));

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, Math.round(s * 0.58f)));
            FontMetrics fm = g2.getFontMetrics();
            String huruf = "K";
            int x = (s - fm.stringWidth(huruf)) / 2;
            int y = (s - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(huruf, x, y);
            g2.dispose();
            ikon.add(img);
        }
        return ikon;
    }

    // ===================== KOMPONEN KUSTOM SWING =====================
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private Color latar;
        private Color border;
        private float tebalBorder = 1f;

        RoundedPanel(int radius, Color latar, Color border) {
            this.radius = radius;
            this.latar = latar;
            this.border = border;
            setOpaque(false);
        }

        void setWarna(Color latar, Color border) {
            setWarna(latar, border, 1f);
        }

        void setWarna(Color latar, Color border, float tebalBorder) {
            this.latar = latar;
            this.border = border;
            this.tebalBorder = tebalBorder;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            double offset = tebalBorder / 2.0;
            double w = getWidth() - tebalBorder;
            double h = getHeight() - tebalBorder;
            RoundRectangle2D.Double shape = new RoundRectangle2D.Double(offset, offset, w, h, radius, radius);
            g2.setColor(latar);
            g2.fill(shape);
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(tebalBorder));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color normal;
        private final Color hover;
        private final Color tekan;
        private final Color border;
        private boolean sedangHover = false;
        private boolean sedangTekan = false;

        RoundedButton(String text, Color normal, Color hover, Color tekan, Color fg, Color border) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            this.tekan = tekan;
            this.border = border;
            setForeground(fg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    sedangHover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sedangHover = false;
                    sedangTekan = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    sedangTekan = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    sedangTekan = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            Color latar = sedangTekan ? tekan : (sedangHover ? hover : normal);
            RoundRectangle2D.Double shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, 8, 8);
            g2.setColor(latar);
            g2.fill(shape);
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                Object desktopHints = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
                if (desktopHints instanceof Map<?, ?>) {
                    g2.addRenderingHints((Map<?, ?>) desktopHints);
                } else {
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
                }
                g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
                g2.setColor(WARNA_TEKS_REDUP);
                g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
                Insets insets = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, insets.left + 2, y);
                g2.dispose();
            }
        }
    }

    private class PaddingListRenderer extends DefaultListCellRenderer {
        private final boolean adalahRiwayat;

        PaddingListRenderer(boolean adalahRiwayat) {
            this.adalahRiwayat = adalahRiwayat;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setBorder(new EmptyBorder(7, 12, 7, 12));
            label.setFont(buatFont(adalahRiwayat ? Font.PLAIN : Font.PLAIN, 13));
            if (isSelected) {
                label.setBackground(WARNA_PILIH_LIST);
                label.setForeground(WARNA_PRIMER_TEKAN);
            } else {
                label.setBackground(index % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                label.setForeground(WARNA_TEKS);
            }
            return label;
        }
    }

    private static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(203, 213, 225);
            thumbHighlightColor = new Color(148, 163, 184);
            trackColor = Color.WHITE;
        }

        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(8, 28);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return buatTombolKosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return buatTombolKosong();
        }

        private JButton buatTombolKosong() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(Color.WHITE);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (!c.isEnabled() || thumbBounds.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(isThumbRollover() ? thumbHighlightColor : thumbColor);
            g2.fill(new RoundRectangle2D.Double(thumbBounds.x + 1, thumbBounds.y + 2,
                    thumbBounds.width - 2.0, thumbBounds.height - 4.0, 6, 6));
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new KamusMini().setVisible(true));
    }
}
