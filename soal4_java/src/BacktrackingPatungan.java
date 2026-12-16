package src;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * UAS Case Method - Desain dan Analisis Algoritma (DAA) 2026
 * Soal 4: Implementasi Paradigma Pembanding (Runut-Balik / Backtracking)
 * untuk persoalan Optimasi Pelunasan Utang Patungan Lintas Platform.
 *
 * Parameter Varian NIM L0125090: d1 = 0 -> d1 mod 4 = 0 (Runut-Balik)
 *
 * Komponen Runut-Balik:
 * 1. Vektor Solusi      : X = (x_1, x_2, ..., x_{k-1}), dengan x_t = (u_t, v_t)
 *                         menyatakan pelunasan penuh sisa saldo anggota aktif u_t
 *                         terhadap anggota aktif lain v_t.
 * 2. Ruang Solusi       : Pohon ruang status setinggi (k - 1) yang ditelusuri
 *                         secara Depth-First Search (DFS).
 * 3. Fungsi Pembangkit  : T(t) membangkitkan kandidat pasangan (u, v) pada himpunan
 *                         anggota aktif dengan aturan kanonik (u > lastU atau u == lastV)
 *                         untuk menghindari permutasi berulang dari dua pelunasan
 *                         independen, diurutkan dari biaya transaksi terkecil.
 * 4. Fungsi Pembatas    : B(x_1, ..., x_t) bernilai false (simpul mati / pruned) jika
 *                         akumulasi biaya parsial melebihi biaya terbaik sementara,
 *                         atau sama dengan biaya terbaik sementara dengan jumlah
 *                         transfer >= jumlah transfer terbaik.
 */
public class BacktrackingPatungan implements Kontrak.Solver {

    private long biayaTerbaik;
    private int transferTerbaik;
    private List<Kontrak.Transfer> solusiTerbaik;

    // Statistik penelusuran untuk perbandingan dengan SolveDP
    private long simpulDiekspansi;
    private long cabangDipangkas;
    private long pembaruanSolusi;

    public long getSimpulDiekspansi() {
        return simpulDiekspansi;
    }

    public long getCabangDipangkas() {
        return cabangDipangkas;
    }

    public long getPembaruanSolusi() {
        return pembaruanSolusi;
    }

    private record Kandidat(long biaya, int u, int v, int dariAsli, int keAsli, long nominal) {}

    @Override
    public List<Kontrak.Transfer> solve(Kontrak.Kasus kasus) {
        Validator.periksaKasus(kasus);

        List<Kontrak.Anggota> daftar = kasus.anggota();
        List<Integer> aktif = new ArrayList<>();
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).saldo() != 0) {
                aktif.add(i);
            }
        }

        int k = aktif.size();
        simpulDiekspansi = 0;
        cabangDipangkas = 0;
        pembaruanSolusi = 0;

        if (k == 0) {
            return List.of();
        }

        int[] idxAsli = new int[k];
        int[] platform = new int[k];
        long[] saldo = new long[k];
        for (int i = 0; i < k; i++) {
            int asli = aktif.get(i);
            idxAsli[i] = asli;
            platform[i] = daftar.get(asli).platform();
            saldo[i] = daftar.get(asli).saldo();
        }

        long[][] tarif = kasus.biaya();
        biayaTerbaik = Long.MAX_VALUE;
        transferTerbaik = Integer.MAX_VALUE;
        solusiTerbaik = new ArrayList<>();

        int maskAwal = (1 << k) - 1;
        List<Kontrak.Transfer> jalurSaatIni = new ArrayList<>();

        runutBalik(maskAwal, k, saldo, platform, idxAsli, tarif,
                0L, 0, jalurSaatIni, -1, -1);

        return urutkanTransfer(solusiTerbaik, daftar.size());
    }

    private void runutBalik(
            int activeMask,
            int k,
            long[] saldo,
            int[] platform,
            int[] idxAsli,
            long[][] tarif,
            long biayaSaatIni,
            int transferSaatIni,
            List<Kontrak.Transfer> jalur,
            int lastU,
            int lastV
    ) {
        simpulDiekspansi++;

        // Kumpulkan anggota yang masih aktif pada aras ini
        int[] act = new int[k];
        int cnt = 0;
        for (int i = 0; i < k; i++) {
            if ((activeMask & (1 << i)) != 0) {
                act[cnt++] = i;
            }
        }

        // Basis: tinggal 1 (atau 0) anggota aktif -> seluruh saldo pasti sudah 0 (daun/goal)
        if (cnt <= 1) {
            if (biayaSaatIni < biayaTerbaik
                    || (biayaSaatIni == biayaTerbaik && transferSaatIni < transferTerbaik)) {
                biayaTerbaik = biayaSaatIni;
                transferTerbaik = transferSaatIni;
                solusiTerbaik = new ArrayList<>(jalur);
                pembaruanSolusi++;
            }
            return;
        }

        // Jika ada anggota aktif yang saldonya sudah 0 (subkelompok impas),
        // langsung keluarkan tanpa transfer dan tanpa biaya.
        for (int idx = 0; idx < cnt; idx++) {
            int u = act[idx];
            if (saldo[u] == 0) {
                runutBalik(activeMask ^ (1 << u), k, saldo, platform, idxAsli, tarif,
                        biayaSaatIni, transferSaatIni, jalur, -1, -1);
                return;
            }
        }

        // Fungsi Pembangkit T(t): bangkitkan kandidat pasangan (u, v) dengan urutan kanonik
        List<Kandidat> kandidat = new ArrayList<>();
        for (int iu = 0; iu < cnt; iu++) {
            int u = act[iu];
            if (lastU != -1 && u < lastU && u != lastV) {
                continue;
            }
            long su = saldo[u];
            for (int iv = 0; iv < cnt; iv++) {
                int v = act[iv];
                if (u == v) {
                    continue;
                }
                long fee;
                int dari, ke;
                long nominal;
                if (su < 0) {
                    fee = tarif[platform[u]][platform[v]];
                    dari = idxAsli[u];
                    ke = idxAsli[v];
                    nominal = -su;
                } else {
                    fee = tarif[platform[v]][platform[u]];
                    dari = idxAsli[v];
                    ke = idxAsli[u];
                    nominal = su;
                }
                kandidat.add(new Kandidat(fee, u, v, dari, ke, nominal));
            }
        }

        // Urutkan kandidat dari biaya transaksi terkecil (pemecah seri: u, lalu v)
        kandidat.sort(Comparator.comparingLong(Kandidat::biaya)
                .thenComparingInt(Kandidat::u)
                .thenComparingInt(Kandidat::v));

        for (Kandidat cand : kandidat) {
            long biayaBaru = biayaSaatIni + cand.biaya();
            int transferBaru = transferSaatIni + 1;

            // Fungsi Pembatas B(x_1, ..., x_t): pangkas jika tidak mungkin lebih baik
            if (biayaBaru > biayaTerbaik
                    || (biayaBaru == biayaTerbaik && transferBaru >= transferTerbaik)) {
                cabangDipangkas++;
                continue;
            }

            long oldSu = saldo[cand.u()];
            long oldSv = saldo[cand.v()];
            saldo[cand.v()] = oldSv + oldSu;
            saldo[cand.u()] = 0;
            jalur.add(new Kontrak.Transfer(cand.dariAsli(), cand.keAsli(), cand.nominal()));

            runutBalik(activeMask ^ (1 << cand.u()), k, saldo, platform, idxAsli, tarif,
                    biayaBaru, transferBaru, jalur, cand.u(), cand.v());

            // Backtrack: kembalikan status saldo dan daftar transaksi
            jalur.remove(jalur.size() - 1);
            saldo[cand.u()] = oldSu;
            saldo[cand.v()] = oldSv;
        }
    }

    // Urutkan transaksi secara topologis agar perantara menerima dana sebelum mengirim
    private List<Kontrak.Transfer> urutkanTransfer(List<Kontrak.Transfer> daftar, int jumlahOrang) {
        List<Kontrak.Transfer> sisa = new ArrayList<>(daftar);
        List<Kontrak.Transfer> terurut = new ArrayList<>(daftar.size());

        while (!sisa.isEmpty()) {
            int[] masuk = new int[jumlahOrang];
            for (Kontrak.Transfer t : sisa) {
                masuk[t.ke()]++;
            }

            int pilih = -1;
            for (int i = 0; i < sisa.size(); i++) {
                if (masuk[sisa.get(i).dari()] == 0) {
                    pilih = i;
                    break;
                }
            }
            if (pilih == -1) {
                pilih = 0;
            }
            terurut.add(sisa.remove(pilih));
        }

        return terurut;
    }
}
