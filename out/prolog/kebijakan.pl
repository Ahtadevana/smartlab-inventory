% =====================================================================
% SmartLab Inventory - Knowledge base KEBIJAKAN (hanya ada di Prolog)
% Mengubah kebijakan = mengubah fakta di file ini, tanpa kompilasi ulang Java.
% Fakta data (peminjam, alat, ketersediaan) ada di data_contoh.pl atau
% snapshot_java.pl yang diekspor oleh Java.
% =====================================================================

% butuh_aksesori dibuat dynamic hanya agar uji siklus dapat menambah fakta sementara.
:- dynamic butuh_aksesori/2.

% --- Fakta kebijakan ------------------------------------------------

% butuh_pelatihan(KategoriAtauJenis, Pelatihan)
butuh_pelatihan(alat_lab, k3_dasar).
butuh_pelatihan(alat_elektronik, listrik_dasar).
butuh_pelatihan(mikroskop, optik_dasar).

% butuh_aksesori(Jenis, AksesoriWajib)
butuh_aksesori(osiloskop, probe).
butuh_aksesori(probe, kabel_bnc).

% is_a(JenisAtauKategori, KategoriInduk) -- berbentuk pohon (tidak bersiklus)
is_a(osiloskop, alat_elektronik).
is_a(multimeter, alat_elektronik).
is_a(probe, alat_elektronik).
is_a(kabel_bnc, alat_elektronik).
is_a(alat_elektronik, alat_lab).
is_a(mikroskop_digital, mikroskop).
is_a(mikroskop, alat_optik).
is_a(alat_optik, alat_lab).
is_a(gelas_ukur, alat_gelas).
is_a(alat_gelas, alat_lab).

% --- R4: hirarki kategori (rekursif) --------------------------------

% termasuk(J, K): J termasuk dalam kategori K (langsung atau bertingkat).
termasuk(J, K) :- is_a(J, K).
termasuk(J, K) :- is_a(J, X), termasuk(X, K).

% pelatihan_wajib(J, P): pelatihan langsung milik J atau diwarisi dari kategori induk.
pelatihan_wajib(J, P) :- butuh_pelatihan(J, P).
pelatihan_wajib(J, P) :- termasuk(J, K), butuh_pelatihan(K, P).

% --- R3: aksesori wajib langsung dan tidak langsung (rekursif) -------
% Daftar Visited mencegah putaran tak hingga jika data aksesori bersiklus.

butuh_semua(A, X) :-
    butuh_semua(A, [A], X).

% base case: aksesori langsung yang belum dikunjungi
butuh_semua(A, Visited, X) :-
    butuh_aksesori(A, X),
    \+ memberchk(X, Visited).
% recursive case: turun ke salah satu aksesori Y (rantai lebih pendek satu tingkat)
butuh_semua(A, Visited, X) :-
    butuh_aksesori(A, Y),
    \+ memberchk(Y, Visited),
    butuh_semua(Y, [Y|Visited], X).

% --- R1: kelayakan peminjam (multi-kondisi) -------------------------
% Catatan: boleh_pinjam TIDAK memeriksa stok; itu tugas paket_siap dan Java.

boleh_pinjam(M, A) :-
    status_peminjam(M, aktif),
    \+ punya_tunggakan(M),
    alat(A, Jenis),
    forall(pelatihan_wajib(Jenis, P),
           lulus_pelatihan(M, P)).

% --- R2: paket (alat utama + semua aksesori) siap dipinjam -----------

paket_siap(M, A) :-
    boleh_pinjam(M, A),
    tersedia(A),
    alat(A, Jenis),
    forall(butuh_semua(Jenis, Ak),
           ada_unit_tersedia(Ak)).

ada_unit_tersedia(Jenis) :-
    alat(Id, Jenis),
    tersedia(Id),
    !.
