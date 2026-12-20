# BinaSapa

BinaSapa adalah aplikasi Android untuk pendampingan penyintas perundungan dan kecemasan sosial di lingkungan kampus melalui latihan kognitif bertahap, simulasi paparan sosial, panduan jalur tenang kampus, dan layanan konseling anonim. Proyek ini mendukung **SDGs 3 (Kehidupan Sehat dan Sejahtera)**, khususnya **Target 3.4** dalam upaya meningkatkan kesehatan mental dan kesejahteraan masyarakat.

* **Nama:** Muhammad Rafi Abdan

* **NIM:** 2511016310008

## Struktur Data (`com.binasapa.app.struktur`)

Struktur data ditulis sendiri tanpa menggunakan `java.util.LinkedList`, `Stack`, `ArrayDeque`, atau `TreeMap`. `ArrayList` hanya dipakai untuk *adjacency list* graf dan `PriorityQueue` hanya dipakai di dalam algoritma Dijkstra.

* `RekursiHelper`: menghitung rata-rata skor pemulihan dari BST secara rekursif serta menjalankan *flood fill* pada denah 4x4 untuk menandai area ramai di sekitar titik yang dipilih.

* `CustomLinkedList`: menyimpan daftar modul terapi dan data master profil.

* `CustomCircularList`: memutar jadwal jaga pendamping secara bergantian (*round-robin*).

* `CustomStack`: menyimpan sesi terakhir yang baru dicatat untuk fitur batalkan sesi (*undo*).

* `CustomQueue`: mengatur antrean konseling anonim secara FIFO dengan batas kapasitas maksimal 10 orang.

* `CustomBST`: mengindeks profil berdasarkan kode `KLN-XXX` untuk pencarian cepat, nilai minimum/maksimum, dan daftar terurut (*inorder*).

* `WeightedGraph`: memodelkan 8 lokasi kampus dan 12 jalur jalan (meter), lengkap dengan BFS, DFS, dan Dijkstra yang menghindari lokasi berstatus ramai/rawan.

## Antarmuka

* Mengadopsi gaya visual *Cream Watercolor* yang tenang dengan latar krem `#FFF9F0`, kartu putih `#FFFFFF` bersudut `40dp` tanpa garis tepi maupun bayangan, aksen terakota `#D4845A`, sage `#7A9E7E`, dan mauve `#B8A9C9`, serta tipografi ringan tanpa bobot tebal (*bold*).

## Susunan Folder Proyek (Android Studio)

```
app/src/main/
├── java/com/binasapa/app/
│   ├── database/
│   │   └── DatabaseHelper.java
│   ├── model/
│   │   ├── CatatanSesi.java
│   │   ├── Klien.java
│   │   ├── Konselor.java
│   │   ├── LatihanKognitif.java
│   │   ├── ModulTerapi.java
│   │   └── SimulasiPaparanSosial.java
│   └── struktur/
│       ├── CustomBST.java
│       ├── CustomCircularList.java
│       ├── CustomLinkedList.java
│       ├── CustomQueue.java
│       ├── CustomStack.java
│       ├── RekursiHelper.java
│       └── WeightedGraph.java
├── java/Main/
│   ├── KonselingActivity.java
│   ├── LatihanActivity.java
│   ├── MainActivity.java
│   ├── RiwayatActivity.java
│   ├── RuteAmanActivity.java
│   └── SesiKonselingManager.java
└── res/
    ├── drawable/
    ├── layout/
    │   ├── activity_konseling.xml
    │   ├── activity_latihan.xml
    │   ├── activity_main.xml
    │   ├── activity_riwayat.xml
    │   └── activity_rute.xml
    └── values/
        ├── arrays.xml
        ├── colors.xml
        ├── strings.xml
        └── themes.xml

```

## Layar Utama Aplikasi

* `MainActivity`: sapaan profil aktif, ringkasan perkembangan pemulihan, akses **Mode Pendamping** untuk beralih profil anonim lewat BST, dan navigasi layanan.

* `LatihanActivity`: pilihan *Latihan Tenang* atau *Langkah Interaksi*, timer pernapasan 15 detik, refleksi perasaan, simpan sesi ke SQLite, dan tombol *Batalkan Sesi Terakhir* (Stack Undo).

* `RuteAmanActivity`: denah area kampus dengan nama lokasi nyata (*Gerbang*, *Lobby A*, *Parkir*, *Taman*, *Kantin*, *Perpus*, *Pos Jaga*, *Konseling*) tanpa kotak kosong; ketuk area ramai untuk memicu *flood fill* dan melihat jalur paling nyaman menuju Ruang Konseling via Dijkstra.

* `KonselingActivity`: pendaftaran antrean sesi *Teman Bicara* dengan kode profil aktif yang terisi otomatis, daftar antrean FIFO, dan rotasi pendamping bertugas.

* `RiwayatActivity`: daftar catatan perjalanan tersimpan di SQLite beserta *Ringkasan Pendamping* (rata-rata rekursif, profil yang perlu pendampingan awal, perkembangan tertinggi, dan daftar profil terurut).

## Cara Menjalankan

1. Buka folder proyek ini menggunakan Android Studio.

2. Tunggu proses Gradle Sync selesai.

3. Jalankan aplikasi pada emulator Android atau perangkat fisik.