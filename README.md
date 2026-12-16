# Repositori Pengumpulan UAS Case Method — Desain & Analisis Algoritma (DAA) 2026

- **Nama Lengkap:** Ready Biru Prawira
- **NIM:** L0125090
- **Kelas:** Informatika B — FATISDA, Universitas Sebelas Maret (UNS)
- **Parameter Varian NIM (`XY = 90`):** $d_1 = 0$, $d_2 = 9$, $d_3 = (0 + 9) \bmod 10 = 9$
- **Repositori Proyek Tim (Soal 4):** https://github.com/Ikkaru/DAA_final_project

## Struktur Direktori

```text
CM_DAA_L0125090_Ready-Biru-P/
├── README.md
├── soal1b_interpolation_search.py          # Perbaikan kode Interpolation Search (Soal 1b)
├── soal4_java/
│   └── src/
│       ├── Kontrak.java                    # Model data & tabel tarif dari proyek tim
│       ├── Validator.java                  # Validator kasus & hasil transfer proyek tim
│       ├── SolveDP.java                    # Algoritma utama proyek tim (Bitmask DP)
│       ├── GreedyBiasa.java                # Pembanding tim (kontribusi Anggota B)
│       ├── GreedySadarBiaya.java           # Pembanding tim (kontribusi Anggota B)
│       ├── BruteForce.java                 # Validator tim (kontribusi Anggota B)
│       ├── BacktrackingPatungan.java       # Paradigma Pembanding PB: Runut-Balik (d1 mod 4 = 0)
│       └── Soal4Perbandingan.java          # Driver uji & perbandingan pada instansi U2 (n = 6)
└── verifikasi/
    └── verifikasi_soal_1_3.py              # Skrip verifikasi perhitungan manual Soal 1, 2, dan 3
```

## Cara Menjalankan

### 1. Soal 1b (Python)
```bash
python soal1b_interpolation_search.py
```

### 2. Soal 4 (Java)
```bash
cd soal4_java
javac -d out src/*.java
java -cp out src.Soal4Perbandingan
```

### 3. Verifikasi Perhitungan Soal 1–3 (Opsional)
```bash
python verifikasi/verifikasi_soal_1_3.py
```
