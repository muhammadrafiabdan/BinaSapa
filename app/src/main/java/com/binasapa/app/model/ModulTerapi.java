package com.binasapa.app.model;

public abstract class ModulTerapi {
    private String kodeModul;
    private String namaModul;
    private int levelKesulitan;
    private String deskripsi;

    public ModulTerapi(String kodeModul, String namaModul, int levelKesulitan, String deskripsi) {
        this.kodeModul = kodeModul;
        this.namaModul = namaModul;
        setLevelKesulitan(levelKesulitan);
        this.deskripsi = deskripsi;
    }

    public String getKodeModul() {
        return kodeModul;
    }

    public void setKodeModul(String kodeModul) {
        this.kodeModul = kodeModul;
    }

    public String getNamaModul() {
        return namaModul;
    }

    public void setNamaModul(String namaModul) {
        this.namaModul = namaModul;
    }

    public int getLevelKesulitan() {
        return levelKesulitan;
    }

    public void setLevelKesulitan(int levelKesulitan) {
        if (levelKesulitan < 1) {
            this.levelKesulitan = 1;
        } else if (levelKesulitan > 5) {
            this.levelKesulitan = 5;
        } else {
            this.levelKesulitan = levelKesulitan;
        }
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public abstract double hitungSkorPemulihan(int skorInput);

    public abstract String getPanduanLangkah();

    @Override
    public String toString() {
        return String.format("[%s] %s (Level %d) - %s", kodeModul, namaModul, levelKesulitan, deskripsi);
    }
}