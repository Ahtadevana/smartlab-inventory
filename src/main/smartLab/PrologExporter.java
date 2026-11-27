package smartLab;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public final class PrologExporter {
    private PrologExporter() {
    }

    public static String buatFakta(InventarisLab inv) {
        StringBuilder sb = new StringBuilder();
        sb.append("% Snapshot fakta dari aplikasi Java (dibuat otomatis, jangan diedit manual).\n");
        sb.append("% Muat bersama kebijakan:  swipl prolog/kebijakan.pl prolog/snapshot_java.pl\n\n");
        sb.append(":- dynamic status_peminjam/2, lulus_pelatihan/2, punya_tunggakan/1, alat/2, tersedia/1.\n\n");

        inv.semuaPeminjam()
                .stream()
                .sorted(Comparator.comparing(Peminjam::getId))
                .forEach(p -> sb.append("status_peminjam(")
                        .append(idProlog(p.getId()))
                        .append(", ")
                        .append(p.isAktif() ? "aktif" : "nonaktif")
                        .append(").\n"));

        sb.append('\n');
        inv.semuaPeminjam()
                .stream()
                .sorted(Comparator.comparing(Peminjam::getId))
                .forEach(p -> p.getPelatihanLulus().forEach(l -> sb.append("lulus_pelatihan(")
                        .append(idProlog(p.getId()))
                        .append(", ")
                        .append(l)
                        .append(").\n")));

        sb.append('\n');
        inv.semuaPeminjam()
                .stream()
                .filter(Peminjam::punyaTunggakan)
                .sorted(Comparator.comparing(Peminjam::getId))
                .forEach(p -> sb.append("punya_tunggakan(")
                        .append(idProlog(p.getId()))
                        .append(").\n"));

        sb.append('\n');
        inv.semuaAlat()
                .stream()
                .sorted(Comparator.comparing(Alat::getId))
                .forEach(a -> sb.append("alat(")
                        .append(idProlog(a.getId()))
                        .append(", ")
                        .append(a.getJenis())
                        .append(").\n"));

        sb.append('\n');
        inv.semuaAlat()
                .stream()
                .filter(Alat::isTersedia)
                .sorted(Comparator.comparing(Alat::getId))
                .forEach(a -> sb.append("tersedia(")
                        .append(idProlog(a.getId()))
                        .append(").\n"));

        return sb.toString();
    }

    public static void tulis(InventarisLab inv, Path tujuan) throws IOException {
        Path induk = tujuan
                .toAbsolutePath()
                .getParent();

        if (induk != null)
            Files.createDirectories(induk);

        Files.writeString(tujuan, buatFakta(inv), StandardCharsets.UTF_8);
    }

    static String idProlog(String idJava) {
        return idJava.toLowerCase();
    }
}
