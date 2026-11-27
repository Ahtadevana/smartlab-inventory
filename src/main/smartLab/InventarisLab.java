package smartLab;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class InventarisLab {
    public static final int LAMA_PINJAM_MIN = 1;
    public static final int LAMA_PINJAM_MAX = 7;

    private final Map<String, Alat> daftarAlat = new TreeMap<>();
    private final Map<String, Peminjam> daftarPeminjam = new TreeMap<>();
    private final List<Peminjaman> riwayat = new ArrayList<>();
    private int nomorBerikut = 1;

    public void tambahAlat(Alat alat) {
        if (daftarAlat.containsKey(alat.getId()))
            throw new IllegalArgumentException("ID alat " + alat.getId() + " sudah terdaftar.");

        daftarAlat.put(alat.getId(), alat);
    }

    public void tambahPeminjam(Peminjam peminjam) {
        if (daftarPeminjam.containsKey(peminjam.getId()))
            throw new IllegalArgumentException("ID peminjam " + peminjam.getId() + " sudah terdaftar.");

        daftarPeminjam.put(peminjam.getId(), peminjam);
    }

    public Peminjaman pinjam(
            String idPeminjam,
            String idUtama,
            List<String> idAksesori,
            int lamaHari,
            LocalDate hariIni)
            throws PeminjamanException {

        return prosesPinjam(null, idPeminjam, idUtama, idAksesori, lamaHari, hariIni);
    }

    public Peminjaman pinjamAwal(
            String idTransaksi,
            String idPeminjam,
            String idUtama,
            List<String> idAksesori,
            int lamaHari,
            LocalDate tglPinjam)
            throws PeminjamanException {

        return prosesPinjam(idTransaksi, idPeminjam, idUtama, idAksesori, lamaHari, tglPinjam);
    }

    private Peminjaman prosesPinjam(
            String idTransaksi,
            String idPeminjam,
            String idUtama,
            List<String> idAksesori,
            int lamaHari,
            LocalDate hariIni)
            throws PeminjamanException {

        if (lamaHari < LAMA_PINJAM_MIN || lamaHari > LAMA_PINJAM_MAX) {
            throw new PeminjamanException(
                    "Lama pinjam harus antara " + LAMA_PINJAM_MIN + " dan " + LAMA_PINJAM_MAX + " hari.");
        }

        Peminjam peminjam = cariPeminjam(idPeminjam);
        Alat utama = cariAlat(idUtama);

        List<Alat> aksesori = new ArrayList<>();
        Set<String> sudahDipilih = new HashSet<>();

        sudahDipilih.add(utama.getId());

        for (String id : idAksesori) {
            if (id == null || id.isBlank())
                continue;

            Alat a = cariAlat(id);
            if (!sudahDipilih.add(a.getId()))
                throw new PeminjamanException("Alat " + a.getId() + " dipilih lebih dari satu kali dalam satu paket.");

            aksesori.add(a);
        }

        long aktif = jumlahPinjamanAktif(peminjam);
        if (aktif >= peminjam.getBatasPinjam())
            throw new BatasPinjamException(
                    peminjam.getId() + " sudah mencapai batas " + peminjam.getBatasPinjam() + " pinjaman aktif");

        List<Alat> paket = new ArrayList<>();
        paket.add(utama);
        paket.addAll(aksesori);

        for (Alat a : paket) {
            if (!a.isTersedia())
                throw new StokHabisException("Stok " + a.getId() + " (" + a.getNama() + ") habis");
        }

        for (Alat a : paket) {
            if (a instanceof Dikalibrasi k && k.perluKalibrasi(hariIni))
                throw new AlatPerluKalibrasiException(
                        a.getId() + " (" + a.getNama() + ") perlu kalibrasi, terakhir " + k.getKalibrasiTerakhir());
        }

        paket.forEach(Alat::kurangiStok);
        String id = (idTransaksi != null) ? idTransaksi : String.format("P%03d", nomorBerikut++);

        Peminjaman p = new Peminjaman(id, peminjam, utama, aksesori, hariIni, hariIni.plusDays(lamaHari));

        riwayat.add(p);

        return p;
    }

    public int kembalikan(
            String idPeminjaman,
            LocalDate tanggalKembali)
            throws PeminjamanException {

        String kunci = idPeminjaman == null ? "" : idPeminjaman.trim().toUpperCase();
        Peminjaman p = riwayat
                .stream()
                .filter(x -> x.getId().equalsIgnoreCase(kunci))
                .findFirst()
                .orElseThrow(() -> new PeminjamanException("Peminjaman " + kunci + " tidak ditemukan."));

        if (!p.isAktif())
            throw new PeminjamanException("Peminjaman " + p.getId() + " sudah dikembalikan.");

        if (tanggalKembali.isBefore(p.getTglPinjam()))
            throw new PeminjamanException(
                    "Tanggal kembali tidak boleh sebelum tanggal pinjam (" + p.getTglPinjam() + ").");

        int denda = p.selesai(tanggalKembali);

        p.semuaAlat()
                .forEach(Alat::tambahStok);

        p.getPeminjam()
                .tambahDenda(denda);

        return denda;
    }

    public Map<String, List<Alat>> laporanTersedia() {
        return daftarAlat
                .values()
                .stream()
                .filter(Alat::isTersedia)
                .collect(Collectors.groupingBy(Alat::getJenis, TreeMap::new, Collectors.toList()));
    }

    public List<Peminjaman> laporanTerlambat(LocalDate hariIni) {
        return riwayat
                .stream()
                .filter(p -> p.isAktif() && p.hariTerlambat(hariIni) > 0)
                .sorted((a, b) -> b.hariTerlambat(hariIni) - a.hariTerlambat(hariIni))
                .collect(Collectors.toList());
    }

    public Map<String, Integer> totalDendaPerPeminjam() {
        return riwayat
                .stream()
                .filter(p -> !p.isAktif())
                .collect(Collectors.groupingBy(
                        p -> p.getPeminjam().getId(),
                        TreeMap::new,
                        Collectors.summingInt(Peminjaman::getDendaTercatat)));
    }

    public List<Alat> cariAlatByKataKunci(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim().toLowerCase();

        return daftarAlat
                .values()
                .stream()
                .filter(a -> a.getNama().toLowerCase().contains(k) || a.getJenis().contains(k))
                .sorted(Comparator.comparing(Alat::getId))
                .collect(Collectors.toList());
    }

    public long jumlahPinjamanAktif(Peminjam peminjam) {
        return riwayat
                .stream()
                .filter(p -> p.isAktif() && p.getPeminjam() == peminjam)
                .count();
    }

    public Alat cariAlat(String id) throws PeminjamanException {
        String kunci = id == null ? "" : id.trim().toUpperCase();
        return Optional
                .ofNullable(daftarAlat.get(kunci))
                .orElseThrow(() -> new PeminjamanException("Alat dengan ID " + kunci + " tidak ditemukan."));
    }

    public Peminjam cariPeminjam(String id) throws PeminjamanException {
        String kunci = id == null ? "" : id.trim().toUpperCase();
        return Optional
                .ofNullable(daftarPeminjam.get(kunci))
                .orElseThrow(() -> new PeminjamanException("Peminjam dengan ID " + kunci + " tidak ditemukan."));
    }

    public Collection<Alat> semuaAlat() {
        return Collections
                .unmodifiableCollection(daftarAlat.values());
    }

    public Collection<Peminjam> semuaPeminjam() {
        return Collections
                .unmodifiableCollection(daftarPeminjam.values());
    }

    public List<Peminjaman> getRiwayat() {
        return Collections
                .unmodifiableList(riwayat);
    }
}
