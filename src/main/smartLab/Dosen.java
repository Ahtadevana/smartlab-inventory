package smartLab;

public class Dosen extends Peminjam {
    public Dosen(String id, String nama, boolean aktif) {
        super(id, nama, aktif);
    }

    @Override
    public int getBatasPinjam() {
        return 5;
    }
}
