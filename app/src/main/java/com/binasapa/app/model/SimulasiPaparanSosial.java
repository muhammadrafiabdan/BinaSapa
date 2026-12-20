package com.binasapa.app.model;

public class SimulasiPaparanSosial extends ModulTerapi {
    private String skenarioInteraksi;

    public SimulasiPaparanSosial(String kodeModul, String namaModul, int levelKesulitan,
                                 String deskripsi, String skenarioInteraksi) {
        super(kodeModul, namaModul, levelKesulitan, deskripsi);
        this.skenarioInteraksi = skenarioInteraksi;
    }

    public String getSkenarioInteraksi() {
        return skenarioInteraksi;
    }

    public void setSkenarioInteraksi(String skenarioInteraksi) {
        this.skenarioInteraksi = skenarioInteraksi;
    }

    @Override
    public double hitungSkorPemulihan(int skorInput) {
        int inputValid = Math.max(0, Math.min(100, skorInput));
        double pengaliKeberanian = 1.0 + ((getLevelKesulitan() - 1) * 0.1);
        double hasil = inputValid * pengaliKeberanian;
        return Math.min(100.0, Math.round(hasil * 100.0) / 100.0);
    }

    @Override
    public String getPanduanLangkah() {
        return "Misi Paparan Sosial Level " + getLevelKesulitan() + " - " + getNamaModul() + ":\n"
                + "1. Persiapan: Tarik napas dalam tiga kali sebelum memulai skenario \"" + skenarioInteraksi + "\".\n"
                + "2. Pelaksanaan: Lakukan interaksi sesuai batas nyamanmu; tidak perlu sempurna, cukup berani mencoba.\n"
                + "3. Evaluasi: Setelah selesai, catat reaksi yang sebenarnya terjadi dibanding kekhawatiran awalmu.\n"
                + "4. Apresiasi: Beri jeda istirahat singkat dan hargai langkah kecil yang baru saja kamu selesaikan.";
    }
}