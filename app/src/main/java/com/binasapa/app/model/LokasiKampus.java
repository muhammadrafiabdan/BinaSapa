package com.binasapa.app.model;

public class LokasiKampus {

    public static final String KODE_TUJUAN_KONSELING = "S8_Ruang_Konseling_BinaSapa";

    private static final LokasiKampus[] DAFTAR_STANDAR = new LokasiKampus[]{
            new LokasiKampus("S1_Gerbang_Utama", "Gerbang Utama", false, true),
            new LokasiKampus("S2_Taman_Baca", "Taman Baca", false, true),
            new LokasiKampus("S3_Koridor_Gedung_A", "Koridor Gedung A", false, true),
            new LokasiKampus("S4_Perpustakaan_Pusat", "Perpustakaan Pusat", false, true),
            new LokasiKampus("S5_Kantin_Belakang", "Kantin Belakang", true, true),
            new LokasiKampus("S6_Area_Parkir_Barat", "Area Parkir Barat", true, true),
            new LokasiKampus("S7_Pos_Keamanan_Kampus", "Pos Keamanan Kampus", false, true),
            new LokasiKampus(KODE_TUJUAN_KONSELING, "Ruang Konseling BinaSapa", false, false)
    };

    private final String kodeSimpul;
    private final String namaTampil;
    private final boolean defaultRawan;
    private final boolean dapatDitandaiRawan;

    public LokasiKampus(
            String kodeSimpul,
            String namaTampil,
            boolean defaultRawan,
            boolean dapatDitandaiRawan
    ) {
        if (kodeSimpul == null || kodeSimpul.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode simpul tidak boleh kosong.");
        }
        if (namaTampil == null || namaTampil.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tampil lokasi tidak boleh kosong.");
        }
        this.kodeSimpul = kodeSimpul.trim();
        this.namaTampil = namaTampil.trim();
        this.defaultRawan = defaultRawan;
        this.dapatDitandaiRawan = dapatDitandaiRawan;
    }

    public String getKodeSimpul() {
        return kodeSimpul;
    }

    public String getNamaTampil() {
        return namaTampil;
    }

    public boolean isDefaultRawan() {
        return defaultRawan;
    }

    public boolean isDapatDitandaiRawan() {
        return dapatDitandaiRawan;
    }

    public static LokasiKampus[] daftarSemua() {
        LokasiKampus[] salinan = new LokasiKampus[DAFTAR_STANDAR.length];
        System.arraycopy(DAFTAR_STANDAR, 0, salinan, 0, DAFTAR_STANDAR.length);
        return salinan;
    }

    public static LokasiKampus[] daftarTitikAwal() {
        int jumlah = 0;
        for (LokasiKampus lokasi : DAFTAR_STANDAR) {
            if (!lokasi.kodeSimpul.equals(KODE_TUJUAN_KONSELING)) {
                jumlah++;
            }
        }
        LokasiKampus[] hasil = new LokasiKampus[jumlah];
        int indeks = 0;
        for (LokasiKampus lokasi : DAFTAR_STANDAR) {
            if (!lokasi.kodeSimpul.equals(KODE_TUJUAN_KONSELING)) {
                hasil[indeks++] = lokasi;
            }
        }
        return hasil;
    }

    public static LokasiKampus[] daftarDapatDitandaiRawan() {
        int jumlah = 0;
        for (LokasiKampus lokasi : DAFTAR_STANDAR) {
            if (lokasi.dapatDitandaiRawan) {
                jumlah++;
            }
        }
        LokasiKampus[] hasil = new LokasiKampus[jumlah];
        int indeks = 0;
        for (LokasiKampus lokasi : DAFTAR_STANDAR) {
            if (lokasi.dapatDitandaiRawan) {
                hasil[indeks++] = lokasi;
            }
        }
        return hasil;
    }

    public static LokasiKampus cariByKode(String kodeSimpul) {
        if (kodeSimpul == null || kodeSimpul.trim().isEmpty()) {
            return null;
        }
        String target = kodeSimpul.trim();
        for (LokasiKampus lokasi : DAFTAR_STANDAR) {
            if (lokasi.kodeSimpul.equalsIgnoreCase(target)) {
                return lokasi;
            }
        }
        return null;
    }

    public static String formatNamaTampil(String kodeSimpul) {
        if (kodeSimpul == null || kodeSimpul.trim().isEmpty()) {
            return "";
        }
        LokasiKampus lokasi = cariByKode(kodeSimpul);
        if (lokasi != null) {
            return lokasi.getNamaTampil();
        }
        return kodeSimpul.trim().replace('_', ' ');
    }

    @Override
    public String toString() {
        return namaTampil;
    }
}