package smartLab;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public abstract class Peminjam {
    private final String id;
    private final String nama;
    private final boolean aktif;
    private int totalDenda;
    private final Set<String> pelatihanLulus = new TreeSet<>();

    protected Peminjam(String id, String nama, boolean aktif) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("ID peminjam tidak boleh kosong.");

        if (nama == null || nama.isBlank())
            throw new IllegalArgumentException("Nama peminjam tidak boleh kosong.");

        this.id = id
                .trim()
                .toUpperCase();

        this.nama = nama.trim();
        this.aktif = aktif;
    }

    public abstract int getBatasPinjam();

    public void tambahDenda(int jumlah) {
        if (jumlah < 0)
            throw new IllegalArgumentException("Denda tidak boleh negatif.");

        totalDenda += jumlah;
    }

    public void lunasiDenda() {
        totalDenda = 0;
    }

    public void tambahPelatihan(String pelatihan) {
        pelatihanLulus.add(Alat.normalisasiAtom(pelatihan, "Nama pelatihan"));
    }

    public boolean isAktif() {
        return aktif;
    }

    public boolean punyaTunggakan() {
        return totalDenda > 0;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getTotalDenda() {
        return totalDenda;
    }

    public Set<String> getPelatihanLulus() {
        return Collections.unmodifiableSet(pelatihanLulus);
    }

    @Override
    public String toString() {
        return id + " " + nama + " (" + getClass().getSimpleName() + ")";
    }
}
