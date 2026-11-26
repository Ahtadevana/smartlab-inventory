package smartLab;

public class AlatGelas extends Alat {
    public static final int TARIF_PER_HARI = 2000;

    public AlatGelas(String id, String nama, String jenis, int stokAwal) {
        super(id, nama, jenis, stokAwal);
    }

    @Override
    public int hitungDenda(int hari) {
        return Math.max(0, hari) * TARIF_PER_HARI;
    }
}
