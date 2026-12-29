# Analisis Kompleksitas Algoritma: Fitur Pencarian Kota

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
| Binary Search | Rekursif | Θ(1) | Θ(log n) | O(log n) | Wajib terurut |
| Merge Sort | Rekursif | Θ(n log n) | Θ(n log n) | Θ(n log n) | Tidak ada |

- **Linear Search:** rata-rata `(n + 1) / 2` perbandingan, dengan anggapan tiap kota berpeluang sama untuk dicari.
- **Binary Search:** `C(n) = C(n/2) + 1`, dengan hasil `1 + log2 n`, paling banyak `⌊log2 n⌋ + 1` perbandingan.
- **Merge Sort:** `T(n) = 2T(n/2) + n - 1`, dengan hasil `n log2 n - n + 1`.

## Dataset

[World Cities Database](https://www.kaggle.com/datasets/juanmah/world-cities) oleh Juanmah (Kaggle), disimpan di `data/worldcities.csv`. Berisi 50.250 baris yang awalnya belum terurut.

## Struktur Proyek

```
.
├── data/
│   └── worldcities.csv
├── results/
│   └── benchmark_results.csv
├── screenshots/
├── src/
│   ├── model/
│   │   └── City.java
│   ├── strategy/
│   │   ├── BinarySearchStrategy.java
│   │   ├── LinearSearchStrategy.java
│   │   ├── SearchResult.java
│   │   └── SearchStrategy.java
│   ├── util/
│   │   ├── BenchmarkRunner.java
│   │   ├── CsvLoader.java
│   │   └── ManualMergeSort.java
│   └── Main.java
├── .gitignore
└── README.md
```

## Cara Menjalankan

Jalankan dari folder utama proyek.

```bash
# Kompilasi
javac -d out src/Main.java src/model/*.java src/strategy/*.java src/util/*.java

# Jalankan menu CLI
java -cp out Main
```

Pilihan di menu:

| Menu | Fungsi |
|---|---|
| 1 | Mencari kota dengan Linear Search |
| 2 | Mencari kota dengan Binary Search |
| 3 | Menjalankan benchmark, hasilnya disimpan ke `results/benchmark_results.csv` |
| 0 | Keluar |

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

## Hasil Pengujian Empiris

| n | Kasus | Langkah Linear | Waktu Linear (ns) | Langkah Binary | Waktu Binary (ns) | Waktu Sort (ns) | Speedup |
|---|---|---|---|---|---|---|---|
| 100 | Best | 1.0 | 25.4 | 1.0 | 29.1 | 10975 | 0.87× |
| 100 | Average | 50.5 | 768.5 | 5.8 | 121.8 | 10975 | 6.31× |
| 100 | Worst | 100.0 | 465.3 | 7.0 | 111.9 | 10975 | 4.16× |
| 200 | Best | 1.0 | 24.9 | 1.0 | 36.1 | 39735 | 0.69× |
| 200 | Average | 100.5 | 680.3 | 6.8 | 133.9 | 39735 | 5.08× |
| 200 | Worst | 200.0 | 673.1 | 8.0 | 93.2 | 39735 | 7.22× |
| 400 | Best | 1.0 | 24.9 | 1.0 | 29.2 | 160695 | 0.85× |
| 400 | Average | 200.2 | 1357.6 | 7.7 | 164.3 | 160695 | 8.26× |
| 400 | Worst | 400.0 | 1539.0 | 9.0 | 119.4 | 160695 | 12.89× |
| 600 | Best | 1.0 | 25.2 | 1.0 | 29.6 | 122960 | 0.85× |
| 600 | Average | 298.3 | 1068.2 | 8.3 | 141.1 | 122960 | 7.57× |
| 600 | Worst | 600.0 | 1736.1 | 9.0 | 113.1 | 122960 | 15.35× |
| 800 | Best | 1.0 | 27.4 | 1.0 | 39.9 | 297360 | 0.69× |
| 800 | Average | 398.4 | 1797.3 | 8.7 | 215.3 | 297360 | 8.35× |
| 800 | Worst | 800.0 | 3177.7 | 10.0 | 115.8 | 297360 | 27.44× |
| 1000 | Best | 1.0 | 25.7 | 1.0 | 32.0 | 296250 | 0.80× |
| 1000 | Average | 494.5 | 2163.9 | 9.0 | 179.9 | 296250 | 12.03× |
| 1000 | Worst | 1000.0 | 2772.6 | 10.0 | 134.2 | 296250 | 20.66× |

![Perbandingan running time Linear Search dan Binary Search](screenshots/grafik-running-time.png)

![Perbandingan jumlah operasi dan titik impas waktu kumulatif](screenshots/grafik-operasi-titik-impas.png)

### Analisis Teori vs Empiris

- **Best Case:** keduanya selalu 1 perbandingan. Binary Search sedikit lebih lambat (29,1–39,9 ns dibanding 24,9–27,4 ns) karena overhead rekursi dan `compareToIgnoreCase`.
- **Worst Case:** langkah Linear Search naik mengikuti n, sedangkan Binary Search hanya 7–10 langkah. Pada n = 1.000, Binary Search 20,66× lebih cepat.
- **Average Case:** pada n = 1.000, Linear Search mencatat 494,5 langkah (teori 500,5) karena sampling acak dan adanya nama kota kembar. Binary Search 12,03× lebih cepat.
- **Titik impas waktu nyata (n = 1.000):** k ≥ 150 pencarian (Average) atau k ≥ 113 (Worst), lebih tinggi dari hitungan operasi karena `ManualMergeSort` mengalokasikan array sementara.

## Keputusan Desain (ADR-001)

1. **Merge Sort + Binary Search** menjadi mode utama validasi kota di produksi, karena pencarian berulang dilakukan pada data master yang jarang berubah. Pengurutan dijalankan sekali saat startup.
2. **Linear Search** tetap disediakan untuk pencarian sekali jalan, dataset kecil yang belum terurut, atau daftar sementara yang sering berubah.

Secara jumlah operasi, titik impasnya k > 20 (n = 1.000) dan k > 31 (N = 50.250). Secara waktu nyata di JVM, k ≥ 150 pada n = 1.000.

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
3. Neapolitan, R., & Naimipour, K. (2014). *Foundations of Algorithms* (5th ed.). Jones & Bartlett Learning.
