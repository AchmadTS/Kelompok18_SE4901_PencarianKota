# [DRAFT] Analisis Kompleksitas Algoritma: Fitur Pencarian Kota

Studi kasus aplikasi logistik/pengiriman yang membandingkan **Linear Search (iteratif)** dengan **Binary Search (rekursif) + Manual Merge Sort** untuk memvalidasi kota tujuan pengiriman.

## User Story

> Sebagai pengembang aplikasi logistik, saya ingin mencari kota berdasarkan city dari ribuan kota dunia, sehingga saya bisa cepat memvalidasi kota tujuan pengiriman.

## Algoritma

| Komponen | Peran |
|---|---|
| `LinearSearchStrategy` | Pembanding dasar. Memeriksa array `City[]` mentah tanpa pengurutan |
| `BinarySearchStrategy` | Pencarian rekursif pada data terurut |
| `ManualMergeSort` | Mengurutkan data sebagai prasyarat Binary Search |
| `SearchStrategy` | Strategy Pattern, sehingga algoritma bisa diganti tanpa mengubah kode pemanggil |

## Kompleksitas Waktu

| Algoritma | Implementasi | Best | Average | Worst | Prasyarat Data |
|---|---|---|---|---|---|
| Linear Search | Iteratif | O(1) | Θ(n) | O(n) | Tidak harus terurut |
| Binary Search | Rekursif | O(1) | Θ(log n) | O(log n) | Wajib terurut |
| Merge Sort | Rekursif | Θ(n log n) | Θ(n log n) | Θ(n log n) | Tidak ada |

- **Linear Search:** rata-rata `(n + 1) / 2` perbandingan, dengan anggapan tiap kota berpeluang sama untuk dicari.
- **Binary Search:** `T(n) = T(n/2) + c`, paling banyak `⌊log2 n⌋ + 1` perbandingan.
- **Merge Sort:** `T(n) = 2T(n/2) + cn`.

## Dataset

[World Cities Database](https://www.kaggle.com/datasets/juanmah/world-cities) oleh Juanmah (Kaggle), file `worldcities.csv` berisi 50.250 baris yang awalnya belum terurut.

## Cara Menjalankan

Program memiliki dua titik masuk:

- `Main.java`: menu CLI untuk mencari kota dan memilih mode pencarian
- `BenchmarkRunner.java`: pengujian performa, hasilnya diekspor ke `results/benchmark_results.csv`

```bash
javac *.java
java Main
java BenchmarkRunner
```

## Skenario Pengujian

| Skenario | Target Linear (unsorted) | Target Binary (sorted) | Tujuan |
|---|---|---|---|
| Best | `unsorted[0]` | `sorted[(n - 1) / 2]` | Menguji batas bawah, 1 perbandingan |
| Average | Seluruh n kota | Seluruh n kota | Meniru validasi sehari-hari tanpa bias satu target |
| Worst | `ZZZ_TIDAK_ADA` | `ZZZ_TIDAK_ADA` | Penelusuran penuh, meniru salah ketik nama kota |

### Metodologi

- Ukuran sampel: n = 100, 200, 400, 600, 800, 1.000
- Pengambilan sampel deterministik dengan `Random(42 + n)`
- Pengukuran waktu dengan `System.nanoTime()`, tidak termasuk I/O CSV/CLI
- Pemanasan JVM: 5.000× search dan 200× sort
- Best dan Worst dirata-ratakan dari 1.000 percobaan, Average dan Sort dari 20 putaran

## Proyeksi Teoritis

Untuk k kali pencarian:

- Linear Search: `k × O(n)`
- Merge Sort + Binary Search: `O(n log n) + k × O(log n)`

| Ukuran data | Titik impas (Average Case) | Maks. perbandingan Binary Search |
|---|---|---|
| 1.000 | k > 20 | 10 |
| 50.250 | k > 31 | 16 |

Pada n = 1.000, titik impas untuk Worst Case adalah k > 10.

## Keputusan Desain (ADR-001)

1. **Merge Sort + Binary Search** menjadi mode utama validasi kota di produksi, karena pencarian berulang dilakukan pada data master yang jarang berubah. Pengurutan dijalankan sekali saat startup.
2. **Linear Search** tetap disediakan untuk pencarian sekali jalan, dataset kecil yang belum terurut, atau daftar sementara yang sering berubah.

**Konsekuensi:** pencarian cepat, konsisten, dan modular, tetapi ada jeda awal untuk sorting dan data harus diurutkan ulang jika daftar kota berubah. Mitigasinya, urutkan sekali saat memuat data dan jadwalkan pengurutan ulang secara berkala bila ada kota baru.

## Tim Penyusun

**Kelompok 18, kelas SE-49-01**

| Nama | NIM |
|---|---|
| Achmad Tirto Sudiro | 103022530029 |
| Satriya Galank Mulyadi | 103022500058 |
| Bagus Putra Diansyah | 103022500096 |

Dosen Pengampu: Fauzan Firdaus, S.Kom., M.T.
Program Studi S1 Rekayasa Perangkat Lunak, Fakultas Informatika, Universitas Telkom (2026/2027)

## Referensi

1. Juanmah. *World Cities Database* [Dataset]. Kaggle. https://www.kaggle.com/datasets/juanmah/world-cities
2. Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. (2022). *Introduction to Algorithms* (4th ed.). MIT Press.
