package smartLab;

public class Mahasiswa extends Peminjam {
    public Mahasiswa(String id, String nama, boolean aktif) {
        super(id, nama, aktif);
    }

    @Override
    public int getBatasPinjam() {
        return 3;
    }
}
