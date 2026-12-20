package com.binasapa.app.model;

public class LatihanKognitif extends ModulTerapi {
    private String teknikRelaksasi;

    public LatihanKognitif(String kodeModul, String namaModul, int levelKesulitan,
                           String deskripsi, String teknikRelaksasi) {
        super(kodeModul, namaModul, levelKesulitan, deskripsi);
        this.teknikRelaksasi = teknikRelaksasi;
    }

    public String getTeknikRelaksasi() {
        return teknikRelaksasi;
    }

    public void setTeknikRelaksasi(String teknikRelaksasi) {
        this.teknikRelaksasi = teknikRelaksasi;
    }

    @Override
    public double hitungSkorPemulihan(int skorInput) {
        int inputValid = Math.max(0, Math.min(100, skorInput));
        double bobotStabilitas = 0.85 + (getLevelKesulitan() * 0.03);
        double hasil = inputValid * bobotStabilitas;
        return Math.min(100.0, Math.round(hasil * 100.0) / 100.0);
    }

    @Override
    public String getPanduanLangkah() {
        return "Panduan " + getNamaModul() + " (" + teknikRelaksasi + "):\n"
                + "1. Cari tempat duduk yang nyaman dan jauhkan sejenak gangguan di sekitar.\n"
                + "2. Mulai teknik " + teknikRelaksasi + " secara perlahan tanpa terburu-buru.\n"
                + "3. Kenali pikiran negatif yang muncul, lalu tuliskan satu fakta netral untuk menyeimbangkannya.\n"
                + "4. Tutup sesi dengan menarik napas pelan dan ukur kembali tingkat ketenanganmu saat ini.";
    }
}