package smartLab;

import java.time.LocalDate;

public class AlatOptik extends Alat implements Dikalibrasi {
    public static final int TARIF_PER_HARI = 10000;
    private final LocalDate kalibrasiTerakhir;

    public AlatOptik(
            String id,
            String nama,
            String jenis,
            int stokAwal,
            LocalDate kalibrasiTerakhir) {

        super(id, nama, jenis, stokAwal);

        if (kalibrasiTerakhir == null)
            throw new IllegalArgumentException("Tanggal kalibrasi terakhir wajib diisi untuk alat optik.");

        this.kalibrasiTerakhir = kalibrasiTerakhir;
    }

    @Override
    public int hitungDenda(int hari) {
        return Math.max(0, hari) * TARIF_PER_HARI;
    }

    @Override
    public LocalDate getKalibrasiTerakhir() {
        return kalibrasiTerakhir;
    }
}
