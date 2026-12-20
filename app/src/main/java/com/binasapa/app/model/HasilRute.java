package com.binasapa.app.model;

public class HasilRute {

    public static final class SegmenRute {
        private final String kodeAsal;
        private final String kodeTujuan;
        private final int jarakMeter;

        public SegmenRute(String kodeAsal, String kodeTujuan, int jarakMeter) {
            if (kodeAsal == null || kodeAsal.trim().isEmpty()) {
                throw new IllegalArgumentException("Kode simpul asal segmen tidak boleh kosong.");
            }
            if (kodeTujuan == null || kodeTujuan.trim().isEmpty()) {
                throw new IllegalArgumentException("Kode simpul tujuan segmen tidak boleh kosong.");
            }
            if (jarakMeter < 0) {
                throw new IllegalArgumentException("Jarak segmen tidak boleh negatif.");
            }
            this.kodeAsal = kodeAsal.trim();
            this.kodeTujuan = kodeTujuan.trim();
            this.jarakMeter = jarakMeter;
        }

        public String getKodeAsal() {
            return kodeAsal;
        }

        public String getKodeTujuan() {
            return kodeTujuan;
        }

        public String getNamaAsal() {
            return LokasiKampus.formatNamaTampil(kodeAsal);
        }

        public String getNamaTujuan() {
            return LokasiKampus.formatNamaTampil(kodeTujuan);
        }

        public int getJarakMeter() {
            return jarakMeter;
        }
    }

    private static final String PESAN_DEFAULT_TERBLOKIR =
            "Belum ada jalur aman yang tersambung menuju Ruang Konseling. "
                    + "Kurangi area yang dihindari atau buka menu Konseling untuk terhubung dengan pendamping.";

    private final boolean ditemukan;
    private final int totalJarakMeter;
    private final String[] jalurSimpul;
    private final SegmenRute[] daftarSegmen;
    private final String pesan;

    private HasilRute(
            boolean ditemukan,
            int totalJarakMeter,
            String[] jalurSimpul,
            SegmenRute[] daftarSegmen,
            String pesan
    ) {
        this.ditemukan = ditemukan;
        this.totalJarakMeter = totalJarakMeter;
        this.jalurSimpul = salinArrayString(jalurSimpul);
        this.daftarSegmen = salinArraySegmen(daftarSegmen);
        this.pesan = pesan;
    }

    public static HasilRute ruteDitemukan(
            String[] jalurSimpul,
            SegmenRute[] daftarSegmen,
            int totalJarakMeter
    ) {
        if (jalurSimpul == null || jalurSimpul.length == 0) {
            throw new IllegalArgumentException("Daftar simpul rute tidak boleh kosong.");
        }
        if (daftarSegmen == null) {
            throw new IllegalArgumentException("Daftar segmen rute tidak boleh null.");
        }
        if (totalJarakMeter < 0) {
            throw new IllegalArgumentException("Total jarak tidak boleh negatif.");
        }
        String tujuanTampil = LokasiKampus.formatNamaTampil(jalurSimpul[jalurSimpul.length - 1]);
        String pesanHasil = "Jalur aman menuju " + tujuanTampil + " ditemukan ("
                + totalJarakMeter + " meter, " + daftarSegmen.length + " tahap perjalanan).";
        return new HasilRute(true, totalJarakMeter, jalurSimpul, daftarSegmen, pesanHasil);
    }

    public static HasilRute sudahDiTujuan(String kodeSimpul) {
        if (kodeSimpul == null || kodeSimpul.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode simpul tujuan tidak boleh kosong.");
        }
        String bersih = kodeSimpul.trim();
        String namaTampil = LokasiKampus.formatNamaTampil(bersih);
        return new HasilRute(
                true,
                0,
                new String[]{bersih},
                new SegmenRute[0],
                "Kamu sudah berada di " + namaTampil + "."
        );
    }

    public static HasilRute ruteTidakDitemukan(String pesan) {
        String teksPesan = (pesan == null || pesan.trim().isEmpty())
                ? PESAN_DEFAULT_TERBLOKIR
                : pesan.trim();
        return new HasilRute(false, -1, new String[0], new SegmenRute[0], teksPesan);
    }

    public boolean isDitemukan() {
        return ditemukan;
    }

    public int getTotalJarakMeter() {
        return totalJarakMeter;
    }

    public String[] getJalurSimpul() {
        return salinArrayString(jalurSimpul);
    }

    public String[] getJalurNamaTampil() {
        String[] hasil = new String[jalurSimpul.length];
        for (int i = 0; i < jalurSimpul.length; i++) {
            hasil[i] = LokasiKampus.formatNamaTampil(jalurSimpul[i]);
        }
        return hasil;
    }

    public SegmenRute[] getDaftarSegmen() {
        return salinArraySegmen(daftarSegmen);
    }

    public int getJumlahLangkah() {
        return daftarSegmen.length;
    }

    public String getPesan() {
        return pesan;
    }

    public String formatRingkasJalur() {
        if (jalurSimpul.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < jalurSimpul.length; i++) {
            if (i > 0) {
                builder.append(" -> ");
            }
            builder.append(LokasiKampus.formatNamaTampil(jalurSimpul[i]));
        }
        return builder.toString();
    }

    private static String[] salinArrayString(String[] sumber) {
        if (sumber == null || sumber.length == 0) {
            return new String[0];
        }
        String[] salinan = new String[sumber.length];
        for (int i = 0; i < sumber.length; i++) {
            if (sumber[i] == null || sumber[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Elemen simpul tidak boleh kosong.");
            }
            salinan[i] = sumber[i].trim();
        }
        return salinan;
    }

    private static SegmenRute[] salinArraySegmen(SegmenRute[] sumber) {
        if (sumber == null || sumber.length == 0) {
            return new SegmenRute[0];
        }
        SegmenRute[] salinan = new SegmenRute[sumber.length];
        for (int i = 0; i < sumber.length; i++) {
            if (sumber[i] == null) {
                throw new IllegalArgumentException("Elemen segmen rute tidak boleh null.");
            }
            salinan[i] = sumber[i];
        }
        return salinan;
    }
}