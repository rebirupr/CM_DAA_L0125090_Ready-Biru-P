"""
UAS Case Method - Desain dan Analisis Algoritma (DAA) 2026
Soal 1b: Perbaikan Kode Interpolation Search (Indeks Berbasis 0)

Nama : Ready Biru Prawira
NIM  : L0125090 (XY = 90 -> d1 = 0, d2 = 9, d3 = 9)
Kelas: Informatika B
"""


def interpolation_search(A, K):
    """
    Mencari nilai kunci K pada larik terurut menaik A menggunakan
    algoritma Interpolation Search (indeks berbasis 0).
    Mengembalikan indeks elemen jika ditemukan, atau -1 jika tidak ditemukan.
    """
    if not A:
        return -1

    i, j = 0, len(A) - 1

    # Perbaikan 1 (Baris 3): Pastikan K berada dalam rentang [A[i], A[j]]
    # agar rumus interpolasi tidak menghasilkan indeks di luar batas [i, j].
    while i <= j and A[i] <= K <= A[j]:
        # Perbaikan 2 (Baris 4): Tangani kasus A[i] == A[j] (termasuk saat i == j)
        # untuk mencegah ZeroDivisionError akibat pembagian dengan nol.
        if A[i] == A[j]:
            if A[i] == K:
                return i
            return -1

        mid = i + (j - i) * (K - A[i]) // (A[j] - A[i])

        if A[mid] == K:
            return mid
        elif A[mid] < K:
            # Perbaikan 3 (Baris 8): Geser batas bawah ke mid + 1
            # agar tidak terjadi infinite loop ketika mid == i.
            i = mid + 1
        else:
            j = mid - 1

    return -1


if __name__ == "__main__":
    # Data larik dari Soal 1 (varian NIM L0125090, d1 = 0 -> K_P = 19, K_Q = 11)
    P = [12, 19, 27, 33, 41, 48, 56, 62, 70, 77, 85, 93]
    Q = [2, 3, 5, 6, 8, 9, 11, 12, 14, 15, 17, 2048]

    K_P = 19
    K_Q = 11
    K_tidak_ada = 50  # Nilai yang tidak ada di P maupun Q

    print("=== Pengujian Interpolation Search (NIM L0125090, d1 = 0) ===")
    print(f"Larik P = {P}")
    print(f"Larik Q = {Q}\n")

    idx_P = interpolation_search(P, K_P)
    idx_Q = interpolation_search(Q, K_Q)
    idx_none_P = interpolation_search(P, K_tidak_ada)
    idx_none_Q = interpolation_search(Q, K_tidak_ada)

    print(f"Cari K_P = {K_P} di P -> Indeks (0-based): {idx_P} | Indeks (1-based): {idx_P + 1 if idx_P != -1 else -1}")
    print(f"Cari K_Q = {K_Q} di Q -> Indeks (0-based): {idx_Q} | Indeks (1-based): {idx_Q + 1 if idx_Q != -1 else -1}")
    print(f"Cari K   = {K_tidak_ada} di P -> Indeks: {idx_none_P} (Tidak ditemukan)")
    print(f"Cari K   = {K_tidak_ada} di Q -> Indeks: {idx_none_Q} (Tidak ditemukan)")

    # Pengujian tambahan kasus batas (edge cases pemicu bug pada kode asli)
    print("\n=== Pengujian Kasus Batas (Pemicu Bug Kode Asli) ===")
    uji_batas = [
        ([12, 19], 20, "Pemicu Bug 1 (infinite loop pada kode asli)"),
        ([12, 19, 27], 19, "Pemicu Bug 2 (ZeroDivisionError saat i == j)"),
        ([5, 5, 5], 5, "Pemicu Bug 2 (ZeroDivisionError elemen duplikat)"),
        ([12, 19, 27], 5, "Pemicu Bug 3 (K < A[i], indeks negatif pada kode asli)"),
        ([12, 19, 27], 100, "Pemicu Bug 3 (K > A[j], IndexError pada kode asli)"),
    ]
    for arr, key, ket in uji_batas:
        res = interpolation_search(arr, key)
        print(f"A={arr}, K={key:>3} -> hasil={res:>2}  ({ket})")
