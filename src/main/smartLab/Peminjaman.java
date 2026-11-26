package smartLab;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class Peminjaman {
    private final String id;
    private final Peminjam peminjam;
    private final Alat alatUtama;
    private final List<Alat> aksesori;
    private final LocalDate tglPinjam;
    private final LocalDate jatuhTempo;
    private LocalDate tglKembali;
    private int dendaTercatat;

    public Peminjaman(
            String id,
            Peminjam peminjam,
            Alat alatUtama,
            List<Alat> aksesori,
            LocalDate tglPinjam,
            LocalDate jatuhTempo) {

        this.id = id;
        this.peminjam = peminjam;
        this.alatUtama = alatUtama;
        this.aksesori = new ArrayList<>(aksesori);
        this.tglPinjam = tglPinjam;
        this.jatuhTempo = jatuhTempo;
    }

    public boolean isAktif() {
        return tglKembali == null;
    }

    public Stream<Alat> semuaAlat() {
        return Stream.concat(Stream.of(alatUtama), aksesori.stream());
    }

    public int hariTerlambat(LocalDate acuan) {
        long hari = ChronoUnit.DAYS
                .between(jatuhTempo, acuan);

        return (int) Math.max(0, hari);
    }

    public int hitungDenda(LocalDate acuan) {
        int hari = hariTerlambat(acuan);

        return semuaAlat()
                .mapToInt(a -> a.hitungDenda(hari))
                .sum();
    }

    public int selesai(LocalDate tanggal) {
        if (!isAktif())
            throw new IllegalStateException("Peminjaman " + id + " sudah selesai.");

        if (tanggal.isBefore(tglPinjam))
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");

        dendaTercatat = hitungDenda(tanggal);
        tglKembali = tanggal;

        return dendaTercatat;
    }

    public String getId() {
        return id;
    }

    public Peminjam getPeminjam() {
        return peminjam;
    }

    public Alat getAlatUtama() {
        return alatUtama;
    }

    public List<Alat> getAksesori() {
        return Collections.unmodifiableList(aksesori);
    }

    public LocalDate getTglPinjam() {
        return tglPinjam;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public int getDendaTercatat() {
        return dendaTercatat;
    }
}
