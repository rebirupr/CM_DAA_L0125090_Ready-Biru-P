package src;

import java.util.ArrayList;
import java.util.List;

/**
 * UAS Case Method - Desain dan Analisis Algoritma (DAA) 2026
 * Soal 4: Pengujian & Perbandingan Algoritma Utama Tim (SolveDP - Bitmask DP)
 * melawan Paradigma Pembanding (BacktrackingPatungan - Runut-Balik)
 * pada instansi kecil nyata n = 6 (Kasus Uji U2 / contoh bawaan proyek tim).
 *
 * Nama : Ready Biru Prawira
 * NIM  : L0125090 (d1 = 0 -> PB = Runut-Balik / Backtracking)
 */
public class Soal4Perbandingan {

    // Instansi kecil nyata (n = 6) yang identik dengan Kasus Uji U2 & Main.contohBawaan()
    private static Kontrak.Kasus instansiU2() {
        List<Kontrak.Anggota> anggota = new ArrayList<>();
        anggota.add(new Kontrak.Anggota("Andi",  0, -80000)); // BCA
        anggota.add(new Kontrak.Anggota("Budi",  1,  40000)); // Mandiri
        anggota.add(new Kontrak.Anggota("Citra", 1, -20000)); // Mandiri
        anggota.add(new Kontrak.Anggota("Dedi",  0, -55000)); // BCA
        anggota.add(new Kontrak.Anggota("Eka",   2,  40000)); // BRI
        anggota.add(new Kontrak.Anggota("Fajar", 3,  75000)); // GoPay
        return new Kontrak.Kasus(anggota, Kontrak.tarif());
    }

    // Hitung metrik eksak jumlah status & transisi SolveDP untuk k anggota aktif
    private static long[] hitungMetrikDP(int k) {
        int maxMask = 1 << k;
        long statusDihitung = 0;
        long transisiDievaluasi = 0;
        for (int S = 1; S < maxMask; S++) {
            int low = S & -S;
            for (int r = 0; r < k; r++) {
                if ((S & (1 << r)) != 0) continue;
                statusDihitung++;
                for (int T = S; T > 0; T = (T - 1) & S) {
                    if ((T & low) == 0) continue;
                    for (int v = 0; v < k; v++) {
                        if ((T & (1 << v)) == 0) continue;
                        transisiDievaluasi++;
                    }
                }
            }
        }
        return new long[]{statusDihitung, transisiDievaluasi};
    }

    private static String rupiah(long angka) {
        String teks = String.format("%,d", Math.abs(angka)).replace(',', '.');
        return angka < 0 ? "-Rp" + teks : "Rp" + teks;
    }

    private static void cetakTransfer(Kontrak.Kasus kasus, List<Kontrak.Transfer> daftar) {
        int no = 1;
        for (Kontrak.Transfer t : daftar) {
            Kontrak.Anggota d = kasus.anggota().get(t.dari());
            Kontrak.Anggota k = kasus.anggota().get(t.ke());
            long admin = kasus.biaya()[d.platform()][k.platform()];
            System.out.printf("  %d. %-16s -> %-16s | Nominal: %10s | Admin: %8s%n",
                    no++,
                    d.nama() + " (" + Kontrak.PLATFORM[d.platform()] + ")",
                    k.nama() + " (" + Kontrak.PLATFORM[k.platform()] + ")",
                    rupiah(t.nominal()),
                    rupiah(admin));
        }
    }

    public static void main(String[] args) {
        Kontrak.Kasus kasus = instansiU2();

        System.out.println("==========================================================================");
        System.out.println("  SOAL 4 UAS DAA 2026 - PERBANDINGAN ALGORITMA PROYEK TIM VS RUNUT-BALIK  ");
        System.out.println("  Nama: Ready Biru Prawira | NIM: L0125090 | Instansi: U2 (n = 6)         ");
        System.out.println("==========================================================================");

        System.out.println("\nData Instansi Kecil (n = 6, Kasus Uji U2 / Contoh Bawaan Proyek):");
        for (int i = 0; i < kasus.anggota().size(); i++) {
            Kontrak.Anggota a = kasus.anggota().get(i);
            System.out.printf("  [%d] %-6s | %-7s | Saldo: %10s%n",
                    i, a.nama(), Kontrak.PLATFORM[a.platform()], rupiah(a.saldo()));
        }

        // 1. Algoritma Utama Proyek Tim: SolveDP (Bitmask Dynamic Programming)
        SolveDP dpSolver = new SolveDP();
        long t0 = System.nanoTime();
        List<Kontrak.Transfer> hasilDP = dpSolver.solve(kasus);
        long t1 = System.nanoTime();
        Validator.Hasil cekDP = Validator.periksa(kasus, hasilDP);
        long[] metrikDP = hitungMetrikDP(6);

        System.out.println("\n--- 1. Algoritma Utama Proyek Tim: Dynamic Programming (SolveDP) ---");
        cetakTransfer(kasus, hasilDP);
        System.out.printf("  Total Admin        : %s%n", rupiah(cekDP.totalBiaya()));
        System.out.printf("  Jumlah Transfer    : %d%n", cekDP.jumlahTransfer());
        System.out.printf("  Status g(r,S)      : %d status%n", metrikDP[0]);
        System.out.printf("  Transisi (T,v)     : %d evaluasi%n", metrikDP[1]);
        System.out.printf("  Waktu Eksekusi     : %.4f ms%n", (t1 - t0) / 1e6);

        // 2. Paradigma Pembanding (d1 mod 4 = 0): Runut-Balik (BacktrackingPatungan)
        BacktrackingPatungan btSolver = new BacktrackingPatungan();
        long t2 = System.nanoTime();
        List<Kontrak.Transfer> hasilBT = btSolver.solve(kasus);
        long t3 = System.nanoTime();
        Validator.Hasil cekBT = Validator.periksa(kasus, hasilBT);

        System.out.println("\n--- 2. Paradigma Pembanding (PB): Runut-Balik (BacktrackingPatungan) ---");
        cetakTransfer(kasus, hasilBT);
        System.out.printf("  Total Admin        : %s%n", rupiah(cekBT.totalBiaya()));
        System.out.printf("  Jumlah Transfer    : %d%n", cekBT.jumlahTransfer());
        System.out.printf("  Simpul Diekspansi  : %d simpul%n", btSolver.getSimpulDiekspansi());
        System.out.printf("  Cabang Dipangkas   : %d cabang (pruned oleh fungsi pembatas B)%n", btSolver.getCabangDipangkas());
        System.out.printf("  Pembaruan Solusi   : %d kali%n", btSolver.getPembaruanSolusi());
        System.out.printf("  Waktu Eksekusi     : %.4f ms%n", (t3 - t2) / 1e6);

        // 3. Pembanding Tambahan dari Modul Anggota B (Greedy & BruteForce)
        GreedyBiasa gb = new GreedyBiasa();
        GreedySadarBiaya gsb = new GreedySadarBiaya();
        BruteForce bf = new BruteForce();
        Validator.Hasil cekGB = Validator.periksa(kasus, gb.solve(kasus));
        Validator.Hasil cekGSB = Validator.periksa(kasus, gsb.solve(kasus));
        Validator.Hasil cekBF = Validator.periksa(kasus, bf.solve(kasus));

        System.out.println("\n--- Ringkasan Perbandingan (Instansi U2, n = 6) ---");
        System.out.println("+-----------------------------+-------------+----------+-----------------------------------+");
        System.out.println("| Algoritma                   | Total Admin | Transfer | Langkah / Simpul Diperiksa        |");
        System.out.println("+-----------------------------+-------------+----------+-----------------------------------+");
        System.out.printf("| %-27s | %11s | %8d | %-33s |%n",
                "SolveDP (Utama Tim - DP)", rupiah(cekDP.totalBiaya()), cekDP.jumlahTransfer(),
                metrikDP[0] + " status, " + metrikDP[1] + " transisi");
        System.out.printf("| %-27s | %11s | %8d | %-33s |%n",
                "BacktrackingPatungan (PB)", rupiah(cekBT.totalBiaya()), cekBT.jumlahTransfer(),
                btSolver.getSimpulDiekspansi() + " simpul (" + btSolver.getCabangDipangkas() + " dipangkas)");
        System.out.printf("| %-27s | %11s | %8d | %-33s |%n",
                "BruteForce (Validator Tim)", rupiah(cekBF.totalBiaya()), cekBF.jumlahTransfer(),
                "1.296 pohon (6^(6-2) penuh)");
        System.out.printf("| %-27s | %11s | %8d | %-33s |%n",
                "GreedyBiasa (Pembanding)", rupiah(cekGB.totalBiaya()), cekGB.jumlahTransfer(),
                "5 iterasi greedy");
        System.out.printf("| %-27s | %11s | %8d | %-33s |%n",
                "GreedySadarBiaya (Pemband.)", rupiah(cekGSB.totalBiaya()), cekGSB.jumlahTransfer(),
                "5 iterasi greedy");
        System.out.println("+-----------------------------+-------------+----------+-----------------------------------+");
    }
}
