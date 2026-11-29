% =====================================================================
% Data contoh (selaras dengan DataContoh.java, tanggal 2026-11-23).
% Pada pemakaian nyata, file ini dapat diganti snapshot_java.pl.
% =====================================================================
:- dynamic status_peminjam/2, lulus_pelatihan/2, punya_tunggakan/1, alat/2, tersedia/1.

status_peminjam(m001, aktif).
status_peminjam(m002, aktif).
status_peminjam(m003, aktif).
status_peminjam(m004, nonaktif).
status_peminjam(d001, aktif).

lulus_pelatihan(m001, k3_dasar).
lulus_pelatihan(m001, listrik_dasar).
lulus_pelatihan(m002, k3_dasar).
lulus_pelatihan(m003, k3_dasar).
lulus_pelatihan(m003, listrik_dasar).
lulus_pelatihan(d001, k3_dasar).
lulus_pelatihan(d001, listrik_dasar).
lulus_pelatihan(d001, optik_dasar).

punya_tunggakan(m003).

alat(a001, osiloskop).
alat(a002, osiloskop).
alat(a003, multimeter).
alat(a004, probe).
alat(a005, kabel_bnc).
alat(a006, mikroskop_digital).
alat(a007, gelas_ukur).

% a002 tidak tersedia (stok 0).
tersedia(a001).
tersedia(a003).
tersedia(a004).
tersedia(a005).
tersedia(a006).
tersedia(a007).
