package com.binasapa.app.model;

public class Konselor {
    private String idKonselor;
    private String nama;
    private String peran;
    private int jumlahDitangani;

    public Konselor(String idKonselor, String nama, String peran, int jumlahDitangani) {
        this.idKonselor = idKonselor;
        this.nama = nama;
        this.peran = peran;
        this.jumlahDitangani = Math.max(0, jumlahDitangani);
    }

    public String getIdKonselor() {
        return idKonselor;
    }

    public void setIdKonselor(String idKonselor) {
        this.idKonselor = idKonselor;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getPeran() {
        return peran;
    }

    public void setPeran(String peran) {
        this.peran = peran;
    }

    public int getJumlahDitangani() {
        return jumlahDitangani;
    }

    public void setJumlahDitangani(int jumlahDitangani) {
        this.jumlahDitangani = Math.max(0, jumlahDitangani);
    }

    public void tambahJumlahDitangani() {
        this.jumlahDitangani++;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Ditangani: %d sesi",
                idKonselor, nama, peran, jumlahDitangani);
    }
}