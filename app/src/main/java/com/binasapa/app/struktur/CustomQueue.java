package com.binasapa.app.struktur;

import com.binasapa.app.model.Klien;

public class CustomQueue {
    private static final int KAPASITAS_DEFAULT = 50;
    private Klien[] data;
    private int front;
    private int rear;
    private int size;
    private int kapasitas;

    public CustomQueue() {
        this(KAPASITAS_DEFAULT);
    }

    public CustomQueue(int kapasitas) {
        this.kapasitas = Math.max(1, kapasitas);
        this.data = new Klien[this.kapasitas];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }

    public boolean enqueue(Klien klien) {
        if (klien == null) {
            return false;
        }
        if (isFull()) {
            System.out.println("Antrean konseling penuh (overflow). Mohon tunggu giliran tersedia.");
            return false;
        }
        rear = (rear + 1) % kapasitas;
        data[rear] = klien;
        size++;
        return true;
    }

    public Klien dequeue() {
        if (isEmpty()) {
            System.out.println("Antrean konseling kosong (underflow). Belum ada klien yang menunggu.");
            return null;
        }
        Klien dipanggil = data[front];
        data[front] = null;
        front = (front + 1) % kapasitas;
        size--;
        return dipanggil;
    }

    public Klien peek() {
        if (isEmpty()) {
            return null;
        }
        return data[front];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == kapasitas;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % kapasitas;
            data[idx] = null;
        }
        front = 0;
        rear = -1;
        size = 0;
    }

    public void print() {
        if (isEmpty()) {
            System.out.println("Antrean layanan konseling saat ini kosong.");
            return;
        }
        System.out.println("=== Antrean Layanan Konseling (" + size + "/" + kapasitas + ") ===");
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % kapasitas;
            System.out.println("Antrean #" + (i + 1) + ": " + data[idx]);
        }
    }

    public int getSize() {
        return size;
    }
}