package smartLab;

import java.time.LocalDate;
import java.util.List;

public final class DataContoh {
    public static final LocalDate HARI_INI = LocalDate.of(2026, 11, 23);

    private DataContoh() {
    }

    public static InventarisLab buat() {
        InventarisLab inv = new InventarisLab();

        inv.tambahAlat(new AlatElektronik("A001", "Osiloskop", "osiloskop", 3, LocalDate.of(2026, 10, 1)));
        inv.tambahAlat(new AlatElektronik("A002", "Osiloskop (unit lain)", "osiloskop", 0, LocalDate.of(2026, 10, 1)));

        inv.tambahAlat(new AlatElektronik("A003", "Multimeter", "multimeter", 4, LocalDate.of(2026, 2, 1)));
        inv.tambahAlat(new AlatElektronik("A004", "Probe Osiloskop", "probe", 5, LocalDate.of(2026, 10, 1)));
        inv.tambahAlat(new AlatElektronik("A005", "Kabel BNC", "kabel_bnc", 5, LocalDate.of(2026, 10, 1)));
        inv.tambahAlat(new AlatOptik("A006", "Mikroskop Digital", "mikroskop_digital", 2, LocalDate.of(2026, 9, 1)));
        inv.tambahAlat(new AlatGelas("A007", "Gelas Ukur 500 ml", "gelas_ukur", 10));

        Peminjam budi = new Mahasiswa("M001", "Budi", true);
        budi.tambahPelatihan("k3_dasar");
        budi.tambahPelatihan("listrik_dasar");

        Peminjam sari = new Mahasiswa("M002", "Sari", true);
        sari.tambahPelatihan("k3_dasar");

        Peminjam dika = new Mahasiswa("M003", "Dika", true);
        dika.tambahPelatihan("k3_dasar");
        dika.tambahPelatihan("listrik_dasar");
        dika.tambahDenda(15000); // tunggakan denda

        Peminjam rani = new Mahasiswa("M004", "Rani", false);

        Peminjam hadi = new Dosen("D001", "Dr. Hadi", true);
        hadi.tambahPelatihan("k3_dasar");
        hadi.tambahPelatihan("listrik_dasar");
        hadi.tambahPelatihan("optik_dasar");

        for (Peminjam p : List.of(budi, sari, dika, rani, hadi))
            inv.tambahPeminjam(p);

        try {
            for (int i = 1; i <= 3; i++)
                inv.pinjamAwal(String.format("L%03d", i), "M002", "A007", List.of(), 5, LocalDate.of(2026, 11, 15));

        } catch (PeminjamanException e) {
            throw new IllegalStateException("Data contoh tidak konsisten: " + e.getMessage(), e);
        }

        return inv;
    }
}
