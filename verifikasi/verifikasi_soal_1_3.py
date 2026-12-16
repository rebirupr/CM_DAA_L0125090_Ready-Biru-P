# -*- coding: utf-8 -*-
"""
Verifikasi Lengkap Soal 1, Soal 2 (Branch & Bound + Program Dinamis),
dan Soal 3 (UCS + A* + Admissibility) untuk NIM L0125090 (XY=90 -> d1=0, d2=9, d3=9).
"""
import heapq
from itertools import combinations, permutations

print("=" * 70)
print("SOAL 1: BINARY SEARCH & INTERPOLATION SEARCH (1-based indexing)")
print("=" * 70)

P = [None, 12, 19, 27, 33, 41, 48, 56, 62, 70, 77, 85, 93]
Q = [None, 2, 3, 5, 6, 8, 9, 11, 12, 14, 15, 17, 2048]


def trace_binary(A, K, name):
    print(f"\n--- Binary Search pada {name}, K = {K} ---")
    i, j = 1, len(A) - 1
    step = 0
    while i <= j:
        step += 1
        mid = (i + j) // 2
        val = A[mid]
        if val == K:
            print(f"Step {step}: i={i}, j={j}, mid={mid}, A(mid)={val} -> DITEMUKAN (idx <- {mid})")
            print(f"Total probe: {step}")
            return mid, step
        elif val < K:
            print(f"Step {step}: i={i}, j={j}, mid={mid}, A(mid)={val} -> {val} < {K}, lanjut ke ({mid+1}, {j})")
            i = mid + 1
        else:
            print(f"Step {step}: i={i}, j={j}, mid={mid}, A(mid)={val} -> {val} > {K}, lanjut ke ({i}, {mid-1})")
            j = mid - 1
    print(f"Tidak ditemukan, idx <- -1, Total probe: {step}")
    return -1, step


def trace_interp(A, K, name):
    print(f"\n--- Interpolation Search pada {name}, K = {K} ---")
    i, j = 1, len(A) - 1
    step = 0
    while i <= j:
        step += 1
        if A[j] == A[i]:
            mid = i
            num, den = 0, 0
        else:
            num = (j - i) * (K - A[i])
            den = A[j] - A[i]
            mid = i + num // den
        val = A[mid]
        if val == K:
            print(f"Step {step}: i={i}, j={j}, num={num}, den={den}, mid={mid}, A(mid)={val} -> DITEMUKAN (idx <- {mid})")
            print(f"Total probe: {step}")
            return mid, step
        elif val < K:
            print(f"Step {step}: i={i}, j={j}, num={num}, den={den}, mid={mid}, A(mid)={val} -> {val} < {K}, lanjut ke ({mid+1}, {j})")
            i = mid + 1
        else:
            print(f"Step {step}: i={i}, j={j}, num={num}, den={den}, mid={mid}, A(mid)={val} -> {val} > {K}, lanjut ke ({i}, {mid-1})")
            j = mid - 1
    print(f"Tidak ditemukan, idx <- -1, Total probe: {step}")
    return -1, step


trace_binary(P, 19, "P")
trace_interp(P, 19, "P")
trace_binary(Q, 11, "Q")
trace_interp(Q, 11, "Q")

print("\n" + "=" * 70)
print("SOAL 2a: BRANCH AND BOUND (MATRIKS TEREDUKSI), d2 = 9")
print("=" * 70)
INF = 10**9
C = [
    [11 - 9, 9, 13, 9],
    [12, 2, 14, 12],
    [10, 12, 9 + 2, 5],
    [12, 3, 12, 13],
]
assistants = ['a', 'b', 'c', 'd']


def reduce_matrix(M):
    n = len(M)
    R = [row[:] for row in M]
    row_mins = []
    r_total = 0
    for i in range(n):
        vals = [x for x in R[i] if x < INF]
        if vals:
            m = min(vals)
            row_mins.append(m)
            if m > 0:
                r_total += m
                for j in range(n):
                    if R[i][j] < INF:
                        R[i][j] -= m
        else:
            row_mins.append(0)
    col_mins = []
    for j in range(n):
        vals = [R[i][j] for i in range(n) if R[i][j] < INF]
        if vals:
            m = min(vals)
            col_mins.append(m)
            if m > 0:
                r_total += m
                for i in range(n):
                    if R[i][j] < INF:
                        R[i][j] -= m
        else:
            col_mins.append(0)
    return R, r_total, row_mins, col_mins


R1, r1, rmins1, cmins1 = reduce_matrix(C)
print(f"Simpul 1 (Akar): row_mins={rmins1}, col_mins={cmins1}, r={r1}, c_hat(1)={r1}")

node_counter = 1
pq = [(r1, 1, 0, [], R1)]
simpul_e_count = 0

while pq:
    c_hat, nid, level, assigned, R = heapq.heappop(pq)
    simpul_e_count += 1
    print(f"Simpul-E #{simpul_e_count}: Simpul {nid}, c_hat={c_hat}, assigned={assigned}")
    if level == 4:
        total_real = sum(C[i][assigned[i]] for i in range(4))
        print("Penugasan optimum:", [(assistants[i], assigned[i] + 1, C[i][assigned[i]]) for i in range(4)])
        print(f"Total ongkos = {total_real}, Total simpul dibangkitkan = {node_counter}")
        break
    i = level
    for j in range(4):
        if j in assigned:
            continue
        node_counter += 1
        A_ij = R[i][j]
        M_child = [row[:] for row in R]
        for col in range(4):
            M_child[i][col] = INF
        for row in range(4):
            M_child[row][j] = INF
        R_child, r_child, rm, cm = reduce_matrix(M_child)
        c_child = c_hat + A_ij + r_child
        print(f"  Anak Simpul {node_counter} ({assistants[i]}->K{j+1}): c_hat = {c_hat}+{A_ij}+{r_child} = {c_child}")
        heapq.heappush(pq, (c_child, node_counter, level + 1, assigned + [j], R_child))

print("\n" + "=" * 70)
print("SOAL 2b: PROGRAM DINAMIS f(k, S), d2 = 9")
print("=" * 70)
f = {(5, frozenset()): 0}
j_star = {}
for k in [4, 3, 2, 1]:
    size = 5 - k
    for comb in combinations([1, 2, 3, 4], size):
        S = frozenset(comb)
        best_val, best_j = INF, None
        for j in comb:
            val = C[k - 1][j - 1] + f[(k + 1, S - {j})]
            if val < best_val:
                best_val, best_j = val, j
        f[(k, S)] = best_val
        j_star[(k, S)] = best_j
        print(f"f({k}, {set(comb)}) = {best_val}, j* = {best_j}")

print("\n" + "=" * 70)
print("SOAL 3: ROUTE PLANNING (UCS dan A*), d3 = 9 -> tol B-T = 22")
print("=" * 70)
graph = {
    'S': [('A', 5), ('B', 9)],
    'A': [('C', 3), ('D', 11), ('S', 5)],
    'B': [('D', 10), ('S', 9), ('T', 22)],
    'C': [('A', 3), ('E', 4), ('T', 11)],
    'D': [('A', 11), ('B', 10), ('E', 11)],
    'E': [('C', 4), ('D', 11), ('T', 6)],
    'T': [('B', 22), ('C', 11), ('E', 6)],
}
h = {'S': 12, 'A': 10, 'B': 15, 'C': 8, 'D': 14, 'E': 5, 'T': 0}


def run_search(use_astar=False):
    name = "A*" if use_astar else "UCS"
    print(f"\n--- {name} ---")
    seq = 0
    agenda = [(h['S'] if use_astar else 0, seq, 'S', ['S'], 0)]
    step = 0
    expanded = 0
    while agenda:
        agenda.sort(key=lambda x: (x[0], x[1]))
        prio, _, node, path, g = agenda.pop(0)
        step += 1
        if node == 'T':
            print(f"Step {step}: GOAL T via {'->'.join(path)}, g={g}, expanded={expanded}")
            break
        expanded += 1
        for nbr, w in sorted(graph[node], key=lambda x: x[0]):
            if nbr in path:
                continue
            seq += 1
            ng = g + w
            agenda.append((ng + (h[nbr] if use_astar else 0), seq, nbr, path + [nbr], ng))


run_search(False)
run_search(True)
