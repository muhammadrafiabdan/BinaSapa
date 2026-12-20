package com.binasapa.app.struktur;

import com.binasapa.app.model.Klien;
import com.binasapa.app.model.ModulTerapi;

public class CustomLinkedList {
    public static class NodeModul {
        public ModulTerapi data;
        public NodeModul next;

        public NodeModul(ModulTerapi data) {
            this.data = data;
            this.next = null;
        }
    }

    public static class NodeKlien {
        public Klien data;
        public NodeKlien next;

        public NodeKlien(Klien data) {
            this.data = data;
            this.next = null;
        }
    }

    private NodeModul headModul;
    private NodeModul tailModul;
    private int sizeModul;

    private NodeKlien headKlien;
    private NodeKlien tailKlien;
    private int sizeKlien;

    public CustomLinkedList() {
        this.headModul = null;
        this.tailModul = null;
        this.sizeModul = 0;
        this.headKlien = null;
        this.tailKlien = null;
        this.sizeKlien = 0;
    }

    public void insertDepan(ModulTerapi modul) {
        if (modul == null) {
            return;
        }
        NodeModul baru = new NodeModul(modul);
        if (headModul == null) {
            headModul = tailModul = baru;
        } else {
            baru.next = headModul;
            headModul = baru;
        }
        sizeModul++;
    }

    public void insertDepan(Klien klien) {
        if (klien == null) {
            return;
        }
        NodeKlien baru = new NodeKlien(klien);
        if (headKlien == null) {
            headKlien = tailKlien = baru;
        } else {
            baru.next = headKlien;
            headKlien = baru;
        }
        sizeKlien++;
    }

    public void insertBelakang(ModulTerapi modul) {
        if (modul == null) {
            return;
        }
        NodeModul baru = new NodeModul(modul);
        if (headModul == null) {
            headModul = tailModul = baru;
        } else {
            tailModul.next = baru;
            tailModul = baru;
        }
        sizeModul++;
    }

    public void insertBelakang(Klien klien) {
        if (klien == null) {
            return;
        }
        NodeKlien baru = new NodeKlien(klien);
        if (headKlien == null) {
            headKlien = tailKlien = baru;
        } else {
            tailKlien.next = baru;
            tailKlien = baru;
        }
        sizeKlien++;
    }

    public boolean hapusModulByKode(String kodeModul) {
        if (headModul == null || kodeModul == null) {
            return false;
        }
        if (headModul.data.getKodeModul().equalsIgnoreCase(kodeModul)) {
            headModul = headModul.next;
            if (headModul == null) {
                tailModul = null;
            }
            sizeModul--;
            return true;
        }
        NodeModul prev = headModul;
        NodeModul curr = headModul.next;
        while (curr != null) {
            if (curr.data.getKodeModul().equalsIgnoreCase(kodeModul)) {
                prev.next = curr.next;
                if (curr == tailModul) {
                    tailModul = prev;
                }
                sizeModul--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public boolean hapusKlienByKode(String kodeKlien) {
        if (headKlien == null || kodeKlien == null) {
            return false;
        }
        if (headKlien.data.getKodeKlien().equalsIgnoreCase(kodeKlien)) {
            headKlien = headKlien.next;
            if (headKlien == null) {
                tailKlien = null;
            }
            sizeKlien--;
            return true;
        }
        NodeKlien prev = headKlien;
        NodeKlien curr = headKlien.next;
        while (curr != null) {
            if (curr.data.getKodeKlien().equalsIgnoreCase(kodeKlien)) {
                prev.next = curr.next;
                if (curr == tailKlien) {
                    tailKlien = prev;
                }
                sizeKlien--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public boolean hapusByKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            return false;
        }
        if (hapusModulByKode(kode)) {
            return true;
        }
        return hapusKlienByKode(kode);
    }

    public ModulTerapi cariModulByKode(String kodeModul) {
        if (kodeModul == null) {
            return null;
        }
        NodeModul curr = headModul;
        while (curr != null) {
            if (curr.data.getKodeModul().equalsIgnoreCase(kodeModul)) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    public Klien cariKlienByKode(String kodeKlien) {
        if (kodeKlien == null) {
            return null;
        }
        NodeKlien curr = headKlien;
        while (curr != null) {
            if (curr.data.getKodeKlien().equalsIgnoreCase(kodeKlien)) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    public Object cariByKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) {
            return null;
        }
        ModulTerapi modul = cariModulByKode(kode);
        if (modul != null) {
            return modul;
        }
        return cariKlienByKode(kode);
    }

    public void tampilkanSemua() {
        System.out.println("=== Daftar Modul Terapi (" + sizeModul + ") ===");
        if (headModul == null) {
            System.out.println("Belum ada modul terapi yang tersimpan.");
        } else {
            NodeModul currModul = headModul;
            int no = 1;
            while (currModul != null) {
                System.out.println(no + ". " + currModul.data);
                currModul = currModul.next;
                no++;
            }
        }

        System.out.println("\n=== Daftar Data Klien (" + sizeKlien + ") ===");
        if (headKlien == null) {
            System.out.println("Belum ada data klien yang tersimpan.");
        } else {
            NodeKlien currKlien = headKlien;
            int no = 1;
            while (currKlien != null) {
                System.out.println(no + ". " + currKlien.data);
                currKlien = currKlien.next;
                no++;
            }
        }
    }

    public int getSize() {
        return sizeModul + sizeKlien;
    }

    public int getSizeModul() {
        return sizeModul;
    }

    public int getSizeKlien() {
        return sizeKlien;
    }

    public NodeModul getHeadModul() {
        return headModul;
    }

    public NodeKlien getHeadKlien() {
        return headKlien;
    }

    public void clearModul() {
        headModul = null;
        tailModul = null;
        sizeModul = 0;
    }

    public void clearKlien() {
        headKlien = null;
        tailKlien = null;
        sizeKlien = 0;
    }
}