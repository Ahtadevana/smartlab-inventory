package smartLab;

public abstract class Alat {
    private final String id;
    private final String nama;
    private final String jenis;
    private final int stokTotal;
    private int stokTersedia;

    protected Alat(String id, String nama, String jenis, int stokAwal) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("ID alat tidak boleh kosong.");

        if (nama == null || nama.isBlank())
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");

        if (stokAwal < 0)
            throw new IllegalArgumentException("Stok awal tidak boleh negatif.");

        this.id = id
                .trim()
                .toUpperCase();

        this.nama = nama.trim();
        this.jenis = normalisasiAtom(jenis, "Jenis alat");
        this.stokTotal = stokAwal;
        this.stokTersedia = stokAwal;
    }

    static String normalisasiAtom(String teks, String label) {
        if (teks == null || teks.isBlank())
            throw new IllegalArgumentException(label + " tidak boleh kosong.");

        String atom = teks
                .trim()
                .toLowerCase()
                .replaceAll("\\s+", "_");

        if (!atom.matches("[a-z][a-z0-9_]*"))
            throw new IllegalArgumentException(label + " hanya boleh berisi huruf, angka, dan garis bawah: " + teks);

        return atom;
    }

    public void kurangiStok() {
        if (stokTersedia <= 0)
            throw new IllegalStateException("Stok " + id + " sudah 0.");

        stokTersedia--;
    }

    public void tambahStok() {
        if (stokTersedia >= stokTotal)
            throw new IllegalStateException("Stok " + id + " tidak boleh melebihi stok total " + stokTotal + ".");

        stokTersedia++;
    }

    public boolean isTersedia() {
        return stokTersedia > 0;
    }

    public abstract int hitungDenda(int hari);

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getJenis() {
        return jenis;
    }

    public int getStokTotal() {
        return stokTotal;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    @Override
    public String toString() {
        return String.format(
                "%-5s %-22s %-18s stok %d/%d",
                id,
                nama,
                jenis,
                stokTersedia,
                stokTotal);
    }
}
