package smartLab;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public interface Dikalibrasi {
    int BATAS_HARI_KALIBRASI = 180;

    LocalDate getKalibrasiTerakhir();

    default boolean perluKalibrasi(LocalDate hariIni) {
        return ChronoUnit.DAYS
                .between(getKalibrasiTerakhir(), hariIni) > BATAS_HARI_KALIBRASI;
    }
}
