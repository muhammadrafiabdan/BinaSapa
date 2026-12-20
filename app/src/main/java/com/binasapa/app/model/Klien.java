package com.binasapa.app.model;

public class Klien {
    private String kodeKlien;
    private String inisial;
    private int usia;
    private String kategoriTrauma;
    private int skorTraumaAwal;
    private double skorPemulihan;
    private int levelTerapi;
    private String statusSesi;

    public Klien(String kodeKlien, String inisial, int usia, String kategoriTrauma,
                 int skorTraumaAwal, double skorPemulihan, int levelTerapi, String statusSesi) {
        this.kodeKlien = kodeKlien;
        this.inisial = inisial;
        this.usia = usia;
        this.kategoriTrauma = kategoriTrauma;
        this.skorTraumaAwal = skorTraumaAwal;
        setSkorPemulihan(skorPemulihan);
        this.levelTerapi = levelTerapi;
        this.statusSesi = statusSesi;
    }

    public String getKodeKlien() {
        return kodeKlien;
    }

    public void setKodeKlien(String kodeKlien) {
        this.kodeKlien = kodeKlien;
    }

    public String getInisial() {
        return inisial;
    }

    public void setInisial(String inisial) {
        this.inisial = inisial;
    }

    public int getUsia() {
        return usia;
    }

    public void setUsia(int usia) {
        this.usia = usia;
    }

    public String getKategoriTrauma() {
        return kategoriTrauma;
    }

    public void setKategoriTrauma(String kategoriTrauma) {
        this.kategoriTrauma = kategoriTrauma;
    }

    public int getSkorTraumaAwal() {
        return skorTraumaAwal;
    }

    public void setSkorTraumaAwal(int skorTraumaAwal) {
        this.skorTraumaAwal = skorTraumaAwal;
    }

    public double getSkorPemulihan() {
        return skorPemulihan;
    }

    public void setSkorPemulihan(double skorPemulihan) {
        if (skorPemulihan < 0.0) {
            this.skorPemulihan = 0.0;
        } else if (skorPemulihan > 100.0) {
            this.skorPemulihan = 100.0;
        } else {
            this.skorPemulihan = skorPemulihan;
        }
    }

    public int getLevelTerapi() {
        return levelTerapi;
    }

    public void setLevelTerapi(int levelTerapi) {
        this.levelTerapi = levelTerapi;
    }

    public String getStatusSesi() {
        return statusSesi;
    }

    public void setStatusSesi(String statusSesi) {
        this.statusSesi = statusSesi;
    }

    @Override
    public String toString() {
        return String.format("%s | %s (%d th) | Trauma: %s (Awal: %d) | Pemulihan: %.2f | Level: %d | Status: %s",
                kodeKlien, inisial, usia, kategoriTrauma, skorTraumaAwal, skorPemulihan, levelTerapi, statusSesi);
    }
}