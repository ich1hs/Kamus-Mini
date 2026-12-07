![alt text](image.png)# Kamus Mini (Inggris -> Indonesia)

Aplikasi desktop GUI Java interaktif berbasis **Java Swing** untuk mencari terjemahan kosakata **Bahasa Inggris ke Bahasa Indonesia** menggunakan struktur data `java.util.HashMap`.

---

## Anggota Kelompok

| No | Nama Lengkap | NIM | Peran |
| :-: | :--- | :--- | :--- |
| 1 | `[Nama Anggota 1]` | `[NIM Anggota 1]` | `[Peran, misal: Logika HashMap & Exception]` |
| 2 | `[Nama Anggota 2]` | `[NIM Anggota 2]` | `[Peran, misal: Antarmuka GUI & Dokumentasi]` |

- **Mata Kuliah:** Struktur Data (`[Kelas / Kelompok]`)
- **Institusi:** Universitas Muhammadiyah Malang (UMM) — 2026

> **Catatan:** Silakan ganti placeholder di atas dengan data nama, NIM, kelas, dan peran kelompok Anda sebelum dikumpulkan.

---

## Pemenuhan Spesifikasi Tugas

| Kriteria Tugas | Implementasi pada `KamusMini.java` |
| :--- | :--- |
| Aplikasi GUI Java interaktif | Dibangun menggunakan `javax.swing.JFrame` dan komponen kustom (`RoundedPanel`, `RoundedButton`, `PlaceholderTextField`, `ModernScrollBarUI`) |
| Penggunaan `java.util.HashMap` | Menyimpan seluruh pasangan kata `(kataInggris, artiIndonesia)` dalam `HashMap<String, String> kamus` |
| Minimal 100 kosakata (Inggris -> Indonesia) | Memuat **140 kosakata** awal yang dikelompokkan dalam 7 kategori (Benda & Tempat, Makanan & Minuman, Orang & Keluarga, Hewan, Alam & Waktu, Kata Sifat, dan Kata Kerja & Sapaan) |
| Pencarian kata via input GUI | Input melalui `JTextField`, tombol **Terjemahkan** atau tombol `Enter`, serta klik langsung dari **Daftar Kosakata** |
| Penanganan Exception (`get(k) == null`) | Melempar `KataTidakDitemukanException("Kata tidak ada di kamus")` ketika `kamus.get(kunci)` mengembalikan `null`, dan menampilkannya lewat `JOptionPane.WARNING_MESSAGE` |

---

## Penjelasan Fitur

### 1. Pencarian & Terjemahan Kata (`HashMap.get`)
- Pengguna mengetikkan kata bahasa Inggris pada kolom **Kata (Bahasa Inggris)** lalu menekan `Enter` atau mengklik tombol **Terjemahkan**.
- Input dinormalisasi dengan `trim()` dan `toLowerCase(Locale.ROOT)` sehingga pencarian bersifat *case-insensitive* dan aman terhadap spasi berlebih (misalnya `"  CoMpUtEr "` tetap cocok dengan `"computer"`).
- Hasil terjemahan ditampilkan pada kolom **Terjemahan (Bahasa Indonesia)** dengan sorotan hijau beserta pesan status konfirmasi.

### 2. Penanganan Exception (`KataTidakDitemukanException` & Validasi Input)
- **Kata tidak ditemukan:** Jika `kamus.get(kunci)` bernilai `null`, method `cariTerjemahan(String kata)` melempar custom checked exception `KataTidakDitemukanException` dengan pesan `"Kata tidak ada di kamus"`.
- Exception ditangkap di `prosesTerjemah` untuk mengosongkan kolom hasil, mengubah indikator hasil menjadi merah, menampilkan pesan status error, serta memunculkan dialog peringatan `JOptionPane.WARNING_MESSAGE` bertuliskan `"Kata tidak ada di kamus"`.
- **Input kosong:** Jika pengguna menekan **Terjemahkan** saat kolom kata masih kosong, sistem melempar `IllegalArgumentException` dan menampilkan peringatan agar pengguna mengisi kata terlebih dahulu.

### 3. Daftar Kosakata Interaktif & Live Filter
- Panel **Daftar Kosakata** menampilkan seluruh kunci (`kamus.keySet()`) yang diurutkan secara alfabetis di dalam `JList`.
- Saat pengguna mengetik di kolom input, `DocumentListener` secara otomatis menyaring daftar kosakata secara *real-time* (tanpa memunculkan pop-up error selama mengetik) dan memperbarui label jumlah kecocokan (misalnya `Hasil Filter (1)`).
- Mengklik salah satu kata pada daftar langsung mengisi kolom input dan menampilkan terjemahannya.
- Jika filter tidak menemukan kata yang cocok, ditampilkan *empty state* yang informatif.

### 4. Riwayat Pencarian
- Panel **Riwayat Pencarian** mencatat hingga **25 pencarian berhasil terakhir** dalam format `inggris -> indonesia`, dengan pencarian terbaru berada di paling atas dan tanpa entri duplikat.
- Mengklik item di riwayat akan menampilkan kembali terjemahan kata tersebut.
- Tersedia tombol **Hapus** untuk mengosongkan seluruh riwayat pencarian.

### 5. Tambah & Perbarui Kosakata (`+ Tambah Kata`)
- Tombol **+ Tambah Kata** di header membuka form dialog untuk menambahkan pasangan kata baru (`Inggris` dan `Indonesia`) ke dalam `HashMap` saat aplikasi berjalan.
- Jika kata yang dimasukkan sudah ada di kamus, aplikasi akan menampilkan dialog konfirmasi untuk memperbarui artinya.
- Penghitung kosakata di header (`140 kosakata` -> `141 kosakata`) serta daftar kosakata langsung diperbarui otomatis.

### 6. Bersihkan Input & Pintasan Keyboard
- Tombol **Bersihkan** (atau menekan tombol `Escape` saat fokus di kolom input) mengosongkan teks pencarian, mengosongkan kolom hasil, mereset filter daftar kosakata, dan mengembalikan status ke kondisi awal.

---

## Screenshot Aplikasi

### 1. Tampilan Awal Aplikasi
Menampilkan header aplikasi, penghitung 140 kosakata, area pencarian, daftar kosakata terurut, dan *empty state* riwayat pencarian.

![Tampilan Awal Kamus Mini](screenshots/01-tampilan-awal.png)

### 2. Pencarian Kata, Live Filter, & Riwayat Pencarian
Menampilkan hasil terjemahan `"computer"` -> `"komputer"` pada kotak hasil berwarna hijau, daftar kosakata yang terfilter otomatis, dan catatan riwayat pencarian.

![Hasil Terjemahan dan Riwayat Pencarian](screenshots/02-hasil-terjemahan.png)

### 3. Penanganan Exception (`Kata tidak ada di kamus`)
Saat mencari kata yang tidak ada di `HashMap` (misalnya `"galaxy"`), `kamus.get("galaxy")` mengembalikan `null` sehingga memicu `KataTidakDitemukanException` dan menampilkan dialog peringatan `"Kata tidak ada di kamus"`.

![Peringatan Exception Kata Tidak Ada di Kamus](screenshots/03-exception-peringatan.png)

### 4. Penambahan Kosakata Baru (`+ Tambah Kata`)
Menambahkan kosakata baru (`"cloud"` -> `"awan"`) secara dinamis ke `HashMap` sehingga badge jumlah kosakata di header bertambah menjadi `141 kosakata`.

![Tambah Kosakata Baru](screenshots/04-tambah-kosakata.png)

---

## Kategori Kosakata Awal (140 Entri)

| Kategori | Jumlah | Contoh Kosakata |
| :--- | :---: | :--- |
| Benda & Tempat | 40 | `book` -> `buku`, `computer` -> `komputer`, `library` -> `perpustakaan` |
| Makanan & Minuman | 20 | `water` -> `air`, `rice` -> `nasi`, `breakfast` -> `sarapan` |
| Orang & Keluarga | 15 | `father` -> `ayah`, `teacher` -> `guru`, `family` -> `keluarga` |
| Hewan | 10 | `cat` -> `kucing`, `bird` -> `burung`, `elephant` -> `gajah` |
| Alam & Waktu | 15 | `sun` -> `matahari`, `rain` -> `hujan`, `today` -> `hari ini` |
| Kata Sifat | 20 | `big` -> `besar`, `happy` -> `senang`, `difficult` -> `sulit` |
| Kata Kerja & Sapaan | 20 | `eat` -> `makan`, `study` -> `belajar`, `hello` -> `halo` |
| **Total** | **140** | — |

---

## Struktur Folder

```text
TUGAS/
├── KamusMini.java
├── README.md
└── screenshots/
    ├── 01-tampilan-awal.png
    ├── 02-hasil-terjemahan.png
    ├── 03-exception-peringatan.png
    └── 04-tambah-kosakata.png
```

---

## Cara Menjalankan Program

### Prasyarat
- **Java Development Kit (JDK)** versi 8 atau lebih baru (diuji pada OpenJDK 27).

### Melalui Terminal / Command Prompt
1. Masuk ke folder `TUGAS`:
   ```bash
   cd TUGAS
   ```
2. Kompilasi file Java:
   ```bash
   javac KamusMini.java
   ```
3. Jalankan aplikasi:
   ```bash
   java KamusMini
   ```

### Melalui IntelliJ IDEA
1. Buka proyek di IntelliJ IDEA.
2. Buka file `TUGAS/KamusMini.java`.
3. Klik ikon **Run** (`▶`) di samping method `main`.
