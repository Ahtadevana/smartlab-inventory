% Pengujian query Prolog (rancangan Q1-Q6 + tambahan).
% Jalankan dari folder prolog/:   swipl -q -g jalankan_uji -t halt test_lab.pl
:- consult(lab).
:- dynamic hasil/2.

uji(Nama, Goal) :-
    (   catch(Goal, _, fail)
    ->  format("[LULUS] ~w~n", [Nama]), assertz(hasil(Nama, lulus))
    ;   format("[GAGAL] ~w~n", [Nama]), assertz(hasil(Nama, gagal))
    ).

jalankan_uji :-
    uji('Q1  boleh_pinjam(m001, a001) -> true',
        boleh_pinjam(m001, a001)),
    uji('Q2  boleh_pinjam(m003, a001) -> false (punya_tunggakan)',
        \+ boleh_pinjam(m003, a001)),
    uji('Q2b boleh_pinjam(m002, a001) -> false (belum lulus listrik_dasar)',
        \+ boleh_pinjam(m002, a001)),
    uji('Q2c boleh_pinjam(m004, a001) -> false (akun nonaktif)',
        \+ boleh_pinjam(m004, a001)),
    uji('Q3  paket_siap(m001, a001) -> true',
        paket_siap(m001, a001)),
    uji('Q3b paket_siap(m001, a002) -> false (a002 tidak tersedia)',
        \+ paket_siap(m001, a002)),
    uji('Q4  boleh_pinjam(m001, A) -> multi solusi (backtracking)',
        ( findall(A, boleh_pinjam(m001, A), LA),
          LA == [a001, a002, a003, a004, a005, a007] )),
    uji('Q5  butuh_semua(osiloskop, X) -> probe ; kabel_bnc (rekursi)',
        ( findall(X, butuh_semua(osiloskop, X), LX),
          LX == [probe, kabel_bnc] )),
    uji('Q6  termasuk(mikroskop_digital, K) -> mikroskop ; alat_optik ; alat_lab',
        ( findall(K, termasuk(mikroskop_digital, K), LK),
          LK == [mikroskop, alat_optik, alat_lab] )),
    uji('P2  pelatihan_wajib(osiloskop, P) -> listrik_dasar ; k3_dasar',
        ( findall(P, pelatihan_wajib(osiloskop, P), LP),
          LP == [listrik_dasar, k3_dasar] )),
    uji('S1  butuh_semua berhenti pada data bersiklus (Visited)',
        setup_call_cleanup(
            ( assertz(butuh_aksesori(siklus_a, siklus_b)),
              assertz(butuh_aksesori(siklus_b, siklus_a)) ),
            ( findall(S, butuh_semua(siklus_a, S), LS),
              LS == [siklus_b] ),
            ( retract(butuh_aksesori(siklus_a, siklus_b)),
              retract(butuh_aksesori(siklus_b, siklus_a)) ))),
    aggregate_all(count, hasil(_, lulus), Lulus),
    aggregate_all(count, hasil(_, gagal), Gagal),
    format("~nTotal lulus: ~d, gagal: ~d~n", [Lulus, Gagal]),
    (   Gagal =:= 0 -> true ; halt(1)   ).
