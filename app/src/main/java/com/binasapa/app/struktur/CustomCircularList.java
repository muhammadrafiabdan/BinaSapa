package com.binasapa.app.struktur;

import com.binasapa.app.model.Konselor;

public class CustomCircularList {
    public static class NodeKonselor {
        public Konselor data;
        public NodeKonselor next;

        public NodeKonselor(Konselor data) {
            this.data = data;
            this.next = null;
        }
    }

    private NodeKonselor head;
    private NodeKonselor tail;
    private NodeKonselor current;
    private int size;

    public CustomCircularList() {
        this.head = null;
        this.tail = null;
        this.current = null;
        this.size = 0;
    }

    public void insertKonselor(Konselor k) {
        if (k == null) {
            return;
        }
        NodeKonselor baru = new NodeKonselor(k);
        if (head == null) {
            head = tail = current = baru;
            baru.next = head;
        } else {
            tail.next = baru;
            baru.next = head;
            tail = baru;
        }
        size++;
    }

    public boolean hapusKonselor(String idKonselor) {
        if (head == null || idKonselor == null || idKonselor.trim().isEmpty()) {
            return false;
        }

        if (size == 1) {
            if (head.data.getIdKonselor().equalsIgnoreCase(idKonselor)) {
                head = tail = current = null;
                size = 0;
                return true;
            }
            return false;
        }

        NodeKonselor prev = tail;
        NodeKonselor curr = head;
        for (int i = 0; i < size; i++) {
            if (curr.data.getIdKonselor().equalsIgnoreCase(idKonselor)) {
                prev.next = curr.next;
                if (curr == head) {
                    head = curr.next;
                }
                if (curr == tail) {
                    tail = prev;
                }
                if (curr == current) {
                    current = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public Konselor putarGiliranBerikutnya() {
        if (current == null) {
            System.out.println("Daftar konselor kosong. Tidak ada konselor yang dapat ditugaskan.");
            return null;
        }
        Konselor bertugas = current.data;
        bertugas.tambahJumlahDitangani();
        current = current.next;
        return bertugas;
    }

    public Konselor getKonselorAktif() {
        if (current == null) {
            return null;
        }
        return current.data;
    }

    public void tampilkanSemua() {
        if (head == null) {
            System.out.println("Belum ada konselor yang terdaftar dalam jadwal rotasi.");
            return;
        }
        System.out.println("=== Jadwal Rotasi Konselor (" + size + ") ===");
        NodeKonselor curr = head;
        for (int i = 0; i < size; i++) {
            String penanda = (curr == current) ? " <-- Giliran Berikutnya" : "";
            System.out.println((i + 1) + ". " + curr.data + penanda);
            curr = curr.next;
        }
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int getSize() {
        return size;
    }
}