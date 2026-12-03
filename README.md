# CLI SmartLab Inventory Management

Aplikasi CLI untuk mengelola peminjaman barang dan pengelolaan stok laboratorium. Aplikasi hanya berjalan di memori, tanpa adanya database untuk satu laboratorium. Peminjaman dilakukan sebagai satu paket, berlaku dengan satu alat, atau dependensi yang bersangkutan dengannya.

---
### Peran
Peran kedua bahasa pemrogramannya:
- Java, mengelola data (Peminjam, dosen, mahasiswa, alat, dependencies, dll.). Logika sistem seperti peminjaman, pengembalian, data, dan laporan.
- Prolog, menerapkan kebijakan query/fakta dari sistem java, seperti siapa yang boleh meminjam, pelatihan apa yang wajib, alat dependencies dipaketkan dengan yang mana, dll.

### Syarat Build
- Versi JDK: 17+, kedua javac dan java sebaiknya satu versi saja
- SWI-prolog: 9.x+, hanya untuk meng run REPL prolog.

### Cara Compile dan Run
Compile:
```
> # Menganggap direktori terminal ada di parent, dan direktori out/ belum dibuat.
> javac --release 17 -encoding UTF-8 -d out src/main/smartLab/*.java
```
Run di `out/`:
```
> java smartLab/MenuApp
```

### Direktori Projek
```
.
├── docs
│   ├── hasil_uji_java.txt
│   └── hasil_uji_prolog.txt
├── out
│   ├── prolog
│   │   ├── data_contoh.pl
│   │   ├── kebijakan.pl
│   │   ├── lab.pl
│   │   └── snapshot_java.pl
│   └── smartLab
│       ├── Alat.class
│       ├── AlatElektronik.class
│       ├── AlatGelas.class
│       ├── AlatOptik.class
│       ├── AlatPerluKalibrasiException.class
│       ├── BatasPinjamException.class
│       ├── DataContoh.class
│       ├── Dikalibrasi.class
│       ├── Dosen.class
│       ├── InventarisLab.class
│       ├── Mahasiswa.class
│       ├── MenuApp$InputHabis.class
│       ├── MenuApp.class
│       ├── Peminjaman.class
│       ├── PeminjamanException.class
│       ├── Peminjam.class
│       ├── PrologExporter.class
│       └── StokHabisException.class
├── prolog
│   ├── data_contoh.pl
│   ├── kebijakan.pl
│   └── lab.pl
├── README.md
└── src
    └── main
        └── smartLab
            ├── AlatElektronik.java
            ├── AlatGelas.java
            ├── Alat.java
            ├── AlatOptik.java
            ├── AlatPerluKalibrasiException.java
            ├── BatasPinjamException.java
            ├── DataContoh.java
            ├── Dikalibrasi.java
            ├── Dosen.java
            ├── InventarisLab.java
            ├── Mahasiswa.java
            ├── MenuApp.java
            ├── PeminjamanException.java
            ├── Peminjaman.java
            ├── Peminjam.java
            ├── PrologExporter.java
            └── StokHabisException.java
```

### Feature
Fitur-fitur aplikasi CLI ini meliputi:
- Kelola alat baru dan lihat daftar alat,
- Pinjam satu paket (Alat + alat dependensi), 1 sampai 7 hari,
- Kembalikan paket dan hitung denda peminjaman yang terlewat,
- Laporan, alat tersedia per jenis, peminjaman terlambat, total denda, atau cari alat,
- Tutup Aplikasi

### Aturan Sistem
1. Satu mahasiswa hanya bisa meminjam sampai 3 paket, sedangkan dosen bisa meminjam sampai 5 paket,
2. Peminjam harus aktif, tidak punya tunggakan, dan lulus pelatihan yang diwajibkan,
3. Stok >0,
4. Alat elektronik dan optik tidak boleh dipinjam bila kalibrasi terakhir lebih dari 180 hari,
5. Lama pinjam 1 sampai 7 hari,
6. Denda = hari terlambat x tarif setiap alat dalam paket,
7. Alat tertentu mewajibkan aksesori (osiloskop butuh probe, probe butuh kabel BNC).

### Tarif Denda per-hari
- Elektronik: Rp. 5000
- Optik: Rp. 10000
- Gelas: Rp. 2000

