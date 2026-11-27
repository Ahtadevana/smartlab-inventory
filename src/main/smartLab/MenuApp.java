package smartLab;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Scanner;
import java.util.stream.Collectors;

public class MenuApp {
    private static class InputHabis extends RuntimeException {
    }

    private final Scanner in;
    private final PrintStream out;
    private final InventarisLab inv;
    private final LocalDate hariIni;
    private final Path snapshotProlog;

    public MenuApp(
            Scanner in,
            PrintStream out,
            InventarisLab inv,
            LocalDate hariIni,
            Path snapshotProlog) {

        this.in = in;
        this.out = out;
        this.inv = inv;
        this.hariIni = hariIni;
        this.snapshotProlog = snapshotProlog;
    }

    public static void main(String[] args) {
        LocalDate hari = DataContoh.HARI_INI;
        if (args.length > 0) {
            try {
                hari = LocalDate.parse(args[0]);

            } catch (DateTimeParseException e) {
                System.out.println("Tanggal tidak valid (format yyyy-MM-dd), memakai " + hari);
            }
        }

        MenuApp app = new MenuApp(new Scanner(System.in),
                System.out,
                DataContoh.buat(),
                hari,
                Path.of("prolog", "snapshot_java.pl"));

        app.jalankan();
    }

    public static OptionalInt parseAngka(String teks, int min, int max) {
        try {
            int n = Integer.parseInt(teks.trim());
            return (n >= min && n <= max) ? OptionalInt.of(n) : OptionalInt.empty();

        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    private String baca(String prompt) {
        out.print(prompt);
        out.flush();

        if (!in.hasNextLine())
            throw new InputHabis();

        return in
                .nextLine()
                .trim();
    }

    private OptionalInt bacaAngka(String prompt, int min, int max) {
        OptionalInt n = parseAngka(baca(prompt), min, max);
        if (n.isEmpty())
            out.println("Input harus berupa angka " + min + "-" + max + ", silakan coba lagi.");

        return n;
    }

    private LocalDate bacaTanggal(String prompt, LocalDate bawaan) {
        String teks = baca(prompt);
        if (teks.isEmpty())
            return bawaan;

        try {
            return LocalDate.parse(teks);

        } catch (DateTimeParseException e) {
            out.println("Format tanggal harus yyyy-MM-dd.");
            return null;
        }
    }

    public void jalankan() {
        out.println("=== SmartLab Inventory === (tanggal sistem: " + hariIni + ")");
        try {
            boolean lanjut = true;
            while (lanjut) {
                out.println();
                out.println("1. Kelola Alat");
                out.println("2. Pinjam");
                out.println("3. Kembalikan");
                out.println("4. Laporan");
                out.println("0. Keluar");

                OptionalInt pilih = bacaAngka("Pilih menu: ", 0, 4);
                if (pilih.isEmpty())
                    continue; // peringatan udh di tampilkan API

                switch (pilih.getAsInt()) {
                    case 1 -> menuKelolaAlat();
                    case 2 -> menuPinjam();
                    case 3 -> menuKembalikan();
                    case 4 -> menuLaporan();
                    default -> lanjut = false;
                }
            }
        } catch (InputHabis e) {
            out.println();
        }
        out.println("Terima kasih.");
    }

    private void menuKelolaAlat() {
        out.println("-- Kelola Alat: 1 Tambah alat, 2 Daftar alat, 0 Kembali");

        OptionalInt pilih = bacaAngka("Pilih: ", 0, 2);
        if (pilih.isEmpty())
            return;

        if (pilih.getAsInt() == 2) {
            inv.semuaAlat()
                    .forEach(a -> out.println("  " + a));

        } else if (pilih.getAsInt() == 1) {
            tambahAlat();
        }
    }

    private void tambahAlat() {
        String id = baca("ID alat (mis. A008): ");
        String nama = baca("Nama alat: ");
        String jenis = baca("Jenis alat (mis. osiloskop, gelas_ukur): ");

        OptionalInt kategori = bacaAngka("Kategori (1 Elektronik, 2 Optik, 3 Gelas): ", 1, 3);
        if (kategori.isEmpty())
            return;

        OptionalInt stok = bacaAngka("Stok awal: ", 0, 100000);
        if (stok.isEmpty())
            return;

        try {
            Alat alat;
            if (kategori.getAsInt() == 3) {
                alat = new AlatGelas(id, nama, jenis, stok.getAsInt());

            } else {
                LocalDate kal = bacaTanggal("Tanggal kalibrasi terakhir (yyyy-MM-dd, kosong = hari ini): ", hariIni);
                if (kal == null)
                    return;

                alat = (kategori.getAsInt() == 1)
                        ? new AlatElektronik(id, nama, jenis, stok.getAsInt(), kal)
                        : new AlatOptik(id, nama, jenis, stok.getAsInt(), kal);
            }
            inv.tambahAlat(alat);
            out.println("Alat " + alat.getId() + " berhasil ditambahkan.");

            perbaruiSnapshot();

        } catch (IllegalArgumentException e) {
            out.println("Gagal: " + e.getMessage());
        }
    }

    private void menuPinjam() {
        String idPeminjam = baca("ID peminjam: ");
        String idUtama = baca("ID alat utama: ");
        String aksesoriMentah = baca("ID aksesori (pisahkan koma, kosong jika tidak ada): ");

        OptionalInt lama = bacaAngka("Lama pinjam (1-7 hari): ", 1, 7);
        if (lama.isEmpty())
            return;

        List<String> aksesori = Arrays
                .stream(aksesoriMentah.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        try {
            Peminjaman p = inv.pinjam(
                    idPeminjam,
                    idUtama,
                    aksesori,
                    lama.getAsInt(),
                    hariIni);

            out.println("Peminjaman " + p.getId() + " berhasil. Jatuh tempo " + p.getJatuhTempo() + ".");

            perbaruiSnapshot();

        } catch (PeminjamanException | IllegalArgumentException e) {
            out.println("Gagal: " + e.getMessage());
        }
    }

    private void menuKembalikan() {
        String id = baca("ID peminjaman (mis. P001): ");

        LocalDate tgl = bacaTanggal("Tanggal kembali (yyyy-MM-dd, kosong = " + hariIni + "): ", hariIni);
        if (tgl == null)
            return;

        try {
            int denda = inv.kembalikan(id, tgl);
            out.println("Pengembalian berhasil. Denda: " + rupiah(denda));

            perbaruiSnapshot();

        } catch (PeminjamanException | IllegalArgumentException e) {
            out.println("Gagal: " + e.getMessage());
        }
    }

    private void menuLaporan() {
        out.println("-- Laporan: 1 Alat tersedia per jenis, 2 Peminjaman terlambat, "
                + "3 Total denda per peminjam, 4 Cari alat, 0 Kembali");

        OptionalInt pilih = bacaAngka("Pilih: ", 0, 4);
        if (pilih.isEmpty())
            return;

        switch (pilih.getAsInt()) {
            case 1 -> inv
                    .laporanTersedia()
                    .forEach((jenis, daftar) -> {
                        out.println("  [" + jenis + "]");
                        daftar.forEach(a -> out.println("    " + a));
                    });

            case 2 -> {
                List<Peminjaman> terlambat = inv.laporanTerlambat(hariIni);
                if (terlambat.isEmpty())
                    out.println("  Tidak ada peminjaman terlambat.");

                terlambat
                        .forEach(p -> out.printf(
                                "  %s | %s | %s (+%d aksesori) | jatuh tempo %s | terlambat %d hari | denda berjalan %s%n",
                                p.getId(),
                                p.getPeminjam(),
                                p.getAlatUtama().getNama(),
                                p.getAksesori().size(),
                                p.getJatuhTempo(),
                                p.hariTerlambat(hariIni),
                                rupiah(p.hitungDenda(hariIni))));
            }

            case 3 -> {
                Map<String, Integer> total = inv.totalDendaPerPeminjam();
                if (total.isEmpty())
                    out.println("  Belum ada denda dari transaksi selesai.");

                total.forEach((id, jumlah) -> out.println("  " + id + ": " + rupiah(jumlah)));
            }

            case 4 -> {
                String kata = baca("Kata kunci: ");

                List<Alat> hasil = inv.cariAlatByKataKunci(kata);
                if (hasil.isEmpty())
                    out.println("  Tidak ada alat yang cocok.");

                hasil.forEach(a -> out.println("  " + a));
            }

            default -> {
            }
        }
    }

    private void perbaruiSnapshot() {
        try {
            PrologExporter.tulis(inv, snapshotProlog);

        } catch (IOException e) {
            out.println("(Peringatan: snapshot Prolog gagal ditulis: " + e.getMessage() + ")");
        }
    }

    static String rupiah(int nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }
}
