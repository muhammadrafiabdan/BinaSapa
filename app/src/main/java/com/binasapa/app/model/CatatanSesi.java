package com.binasapa.app.model;

import java.util.Locale;

public class CatatanSesi {
    private String idLog;
    private String kodeKlien;
    private String kodeModul;
    private double skorDidapat;
    private double skorPemulihanSebelumnya;
    private String keteranganAksi;

    public CatatanSesi(String idLog, String kodeKlien, String kodeModul,
                       double skorDidapat, double skorPemulihanSebelumnya, String keteranganAksi) {
        this.idLog = idLog;
        this.kodeKlien = kodeKlien;
        this.kodeModul = kodeModul;
        this.skorDidapat = skorDidapat;
        this.skorPemulihanSebelumnya = skorPemulihanSebelumnya;
        this.keteranganAksi = keteranganAksi;
    }

    public String getIdLog() {
        return idLog;
    }

    public void setIdLog(String idLog) {
        this.idLog = idLog;
    }

    public String getKodeKlien() {
        return kodeKlien;
    }

    public void setKodeKlien(String kodeKlien) {
        this.kodeKlien = kodeKlien;
    }

    public String getKodeModul() {
        return kodeModul;
    }

    public void setKodeModul(String kodeModul) {
        this.kodeModul = kodeModul;
    }

    public double getSkorDidapat() {
        return skorDidapat;
    }

    public void setSkorDidapat(double skorDidapat) {
        this.skorDidapat = skorDidapat;
    }

    public double getSkorPemulihanSebelumnya() {
        return skorPemulihanSebelumnya;
    }

    public void setSkorPemulihanSebelumnya(double skorPemulihanSebelumnya) {
        this.skorPemulihanSebelumnya = skorPemulihanSebelumnya;
    }

    public String getKeteranganAksi() {
        return keteranganAksi;
    }

    public void setKeteranganAksi(String keteranganAksi) {
        this.keteranganAksi = keteranganAksi;
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "[%s] Klien: %s | Modul: %s | Skor: %.1f (Sebelumnya: %.1f) | %s",
                idLog,
                kodeKlien,
                kodeModul,
                skorDidapat,
                skorPemulihanSebelumnya,
                keteranganAksi
        );
    }
}