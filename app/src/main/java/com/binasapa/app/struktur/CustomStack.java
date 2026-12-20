package com.binasapa.app.struktur;

import com.binasapa.app.model.CatatanSesi;

public class CustomStack {
    private static final int KAPASITAS_DEFAULT = 50;
    private CatatanSesi[] data;
    private int top;
    private int kapasitas;

    public CustomStack() {
        this(KAPASITAS_DEFAULT);
    }

    public CustomStack(int kapasitas) {
        this.kapasitas = Math.max(1, kapasitas);
        this.data = new CatatanSesi[this.kapasitas];
        this.top = -1;
    }

    public boolean push(CatatanSesi catatan) {
        if (catatan == null) {
            return false;
        }
        if (isFull()) {
            System.out.println("Riwayat penuh (overflow). Tidak dapat menambah catatan sesi baru.");
            return false;
        }
        data[++top] = catatan;
        return true;
    }

    public CatatanSesi pop() {
        if (isEmpty()) {
            System.out.println("Riwayat kosong (underflow). Tidak ada aksi yang dapat dibatalkan.");
            return null;
        }
        CatatanSesi keluar = data[top];
        data[top] = null;
        top--;
        return keluar;
    }

    public CatatanSesi peek() {
        if (isEmpty()) {
            return null;
        }
        return data[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == kapasitas - 1;
    }

    public void clear() {
        for (int i = 0; i <= top; i++) {
            data[i] = null;
        }
        top = -1;
    }

    public int getSize() {
        return top + 1;
    }

    public void tampilkanRiwayat() {
        if (isEmpty()) {
            System.out.println("Belum ada riwayat sesi di dalam stack.");
            return;
        }
        System.out.println("=== Riwayat Sesi (Terbaru ke Terlama) ===");
        for (int i = top; i >= 0; i--) {
            System.out.println((top - i + 1) + ". " + data[i]);
        }
    }
}