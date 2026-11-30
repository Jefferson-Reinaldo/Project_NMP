# Project Native Mobile Programming (1604C052) - Gasal 2026/2027

## Identitas Kelompok
- Nama Kelompok: Karhutla
- Nama Anggota Kelompok:
  1. 160424137 - Randy Ang Jaya (KP D)
  2. 160424136 - Jefferson Reinaldo Pelealu (KP D)
  3. 160424079 - Noah G Rohi Harisabed (KP D)

## Tentang Aplikasi (Examin)
Examin adalah aplikasi ujian pilihan ganda berbasis Android yang dibuat menggunakan Kotlin dan XML layout dengan tema Material Design 3 (mendukung mode terang dan mode gelap). Aplikasi ini terhubung ke web service PHP Native dan database MySQL menggunakan library Volley.

### Fitur Aplikasi

1. Autentikasi (Login & Register)
- LoginActivity: Login untuk peserta (user) dan pembuat soal (admin) melalui API login.php, serta menyimpan sesi login menggunakan SharedPreferences.
- RegisterActivity: Pendaftaran akun baru dengan pilihan role menggunakan RadioGroup dan RadioButton.

2. Halaman Peserta Ujian (User)
- MainActivity, HomeFragment, LeaderboardFragment, ProfileFragment: Menggunakan BottomNavigationView dan ViewPager2 (FragmentStateAdapter) untuk berpindah antar tab.
- Daftar Kategori (HomeFragment): Menampilkan daftar kategori ujian dari API menggunakan RecyclerView, CardView, dan Picasso.
- Pengerjaan Ujian (ExamActivity): Menampilkan soal pilihan ganda beserta gambar soal (jika ada), indikator progres soal, opsi jawaban menggunakan RadioGroup/RadioButton, tombol navigasi Sebelumnya/Selanjutnya, dan konfirmasi selesai menggunakan AlertDialog.
- Hasil Ujian (ResultActivity): Menampilkan nilai akhir, menyimpan skor ke database (submit_score.php), menyimpan high score di SharedPreferences, dan membagikan hasil ujian ke aplikasi lain menggunakan Implicit Intent (Intent.ACTION_SEND dan Intent.createChooser).
- Riwayat & Peringkat (LeaderboardFragment): Menampilkan daftar skor peserta ujian dari get_leaderboard.php.
- Profil (ProfileFragment): Menampilkan data user yang sedang login, skor tertinggi (sinkronisasi SharedPreferences dan database), serta tombol logout.

3. Halaman Pembuat Soal (Admin)
- AdminActivity: Menampilkan daftar bank soal dengan RecyclerView, memperbarui data secara otomatis pada onResume(), tombol tambah soal (FloatingActionButton), serta aksi edit dan hapus soal dengan konfirmasi AlertDialog.
- AddEditQuestionActivity: Form tambah dan edit soal menggunakan Spinner (ArrayAdapter) untuk memilih kategori, TextInputLayout OutlinedBox, RadioGroup untuk kunci jawaban, dan CheckBox untuk status aktif soal.
- ManageCategoryActivity: Halaman untuk menambah dan menghapus kategori ujian.

## Teknologi yang Digunakan
- Bahasa & UI: Kotlin, XML Layout (ConstraintLayout, CoordinatorLayout, LinearLayout, ScrollView, NestedScrollView), ViewBinding.
- Komponen Material Design 3: MaterialCardView, TextInputLayout OutlinedBox, MaterialButton, MaterialToolbar, FloatingActionButton, LinearProgressIndicator.
- Navigasi & Penyimpanan Lokal: Multi-Activity, Explicit Intent (putExtra & Parcelize/Parcelable), Implicit Intent (ACTION_SEND), BottomNavigationView, ViewPager2, SharedPreferences, dan object GlobalData.
- Networking & Gambar: Volley (StringRequest GET dan POST), JSONObject/JSONArray, Picasso.
- Backend: PHP Native dengan MySQLi prepared statement dan database MySQL/MariaDB.

## Cara Menjalankan Backend (XAMPP / MySQL)
1. Buka XAMPP dan jalankan service Apache serta MySQL.
2. Buka phpMyAdmin (http://localhost/phpmyadmin), lalu buat database dan import file `backend/examin.sql`.
3. Salin seluruh file PHP dari folder `backend/` ke dalam folder:
   `C:\xampp\htdocs\nmp-karhutla\`
4. Pastikan konfigurasi koneksi pada `koneksi.php` sesuai dengan pengaturan MySQL lokal (default host `localhost`, user `root`, password kosong, database `examin_db`).
5. Jalankan aplikasi di Emulator Android Studio. Aplikasi mengakses server lokal melalui alamat `http://10.0.2.2/nmp-karhutla/`.

### Akun Uji Coba (Data Awal)
- Admin: username `admin`, password `admin123`
- Peserta: username `budi`, password `budi123`

## Deklarasi Penggunaan AI
Selama pengerjaan proyek ini, kelompok kami menggunakan bantuan AI sebagai alat bantu belajar dan debugging pada beberapa bagian berikut:

1. Tools AI yang Digunakan:
   Gemini

2. Bagian yang Dibantu:
   - Membantu mencari referensi palet warna Material Design 3 pada `colors.xml` serta kerangka dasar layout XML seperti `TextInputLayout` OutlinedBox dan `MaterialCardView`.
   - Meminta penjelasan mengenai penggunaan `FragmentStateAdapter` pada `ViewPager2`, implementasi `Parcelable` (`@Parcelize`), dan struktur dasar `RecyclerView.Adapter`.
   - Membantu proses debugging saat mengalami kendala pada request `Volley` (`StringRequest` GET/POST), penanganan padding status bar (`WindowInsetsCompat`), serta sinkronisasi penyimpanan high score pada `SharedPreferences`.

Seluruh kode yang digunakan dalam aplikasi telah disesuaikan dengan materi perkuliahan Native Mobile Programming (Kotlin, XML klasik, Volley, Picasso) serta dipahami dan diuji bersama oleh seluruh anggota kelompok.
