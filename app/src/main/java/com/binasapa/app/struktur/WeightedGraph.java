package com.binasapa.app.struktur;

import com.binasapa.app.model.HasilRute;
import com.binasapa.app.model.LokasiKampus;

import java.util.ArrayList;
import java.util.PriorityQueue;

public class WeightedGraph {

    private static final class Sisi {
        private final int indeksTujuan;
        private int jarakMeter;
        private boolean rawan;

        private Sisi(int indeksTujuan, int jarakMeter, boolean rawan) {
            this.indeksTujuan = indeksTujuan;
            this.jarakMeter = jarakMeter;
            this.rawan = rawan;
        }
    }

    private static final class Simpul {
        private final String kode;
        private boolean rawan;
        private final ArrayList<Sisi> daftarSisi;

        private Simpul(String kode) {
            this.kode = kode;
            this.rawan = false;
            this.daftarSisi = new ArrayList<>();
        }
    }

    private static final class KandidatJarak implements Comparable<KandidatJarak> {
        private final int indeksSimpul;
        private final int jarakSementara;

        private KandidatJarak(int indeksSimpul, int jarakSementara) {
            this.indeksSimpul = indeksSimpul;
            this.jarakSementara = jarakSementara;
        }

        @Override
        public int compareTo(KandidatJarak lain) {
            return Integer.compare(this.jarakSementara, lain.jarakSementara);
        }
    }

    private final ArrayList<Simpul> daftarSimpul;
    private int jumlahSisi;

    public WeightedGraph() {
        this.daftarSimpul = new ArrayList<>();
        this.jumlahSisi = 0;
    }

    public void muatPetaKampusDefault() {
        daftarSimpul.clear();
        jumlahSisi = 0;

        for (LokasiKampus lokasi : LokasiKampus.daftarSemua()) {
            tambahSimpul(lokasi.getKodeSimpul(), false);
        }

        tambahSisi("S1_Gerbang_Utama", "S2_Taman_Baca", 150, false);
        tambahSisi("S1_Gerbang_Utama", "S3_Koridor_Gedung_A", 200, false);
        tambahSisi("S2_Taman_Baca", "S4_Perpustakaan_Pusat", 180, false);
        tambahSisi("S2_Taman_Baca", "S5_Kantin_Belakang", 220, false);
        tambahSisi("S3_Koridor_Gedung_A", "S4_Perpustakaan_Pusat", 140, false);
        tambahSisi("S3_Koridor_Gedung_A", "S6_Area_Parkir_Barat", 250, false);
        tambahSisi("S4_Perpustakaan_Pusat", "S7_Pos_Keamanan_Kampus", 160, false);
        tambahSisi("S4_Perpustakaan_Pusat", "S8_Ruang_Konseling_BinaSapa", 280, false);
        tambahSisi("S5_Kantin_Belakang", "S8_Ruang_Konseling_BinaSapa", 190, false);
        tambahSisi("S6_Area_Parkir_Barat", "S7_Pos_Keamanan_Kampus", 170, false);
        tambahSisi("S7_Pos_Keamanan_Kampus", "S8_Ruang_Konseling_BinaSapa", 130, false);
        tambahSisi("S5_Kantin_Belakang", "S7_Pos_Keamanan_Kampus", 210, false);

        terapkanStatusRawanDefault();
    }

    public boolean tambahSimpul(String kodeSimpul) {
        return tambahSimpul(kodeSimpul, false);
    }

    public boolean tambahSimpul(String kodeSimpul, boolean statusRawan) {
        if (kodeSimpul == null || kodeSimpul.trim().isEmpty()) {
            return false;
        }
        String kodeBersih = kodeSimpul.trim();
        int indeksAda = cariIndeksSimpul(kodeBersih);
        if (indeksAda != -1) {
            if (!LokasiKampus.KODE_TUJUAN_KONSELING.equalsIgnoreCase(kodeBersih)) {
                daftarSimpul.get(indeksAda).rawan = statusRawan;
            }
            return false;
        }
        Simpul baru = new Simpul(kodeBersih);
        if (statusRawan && !LokasiKampus.KODE_TUJUAN_KONSELING.equalsIgnoreCase(kodeBersih)) {
            baru.rawan = true;
        }
        daftarSimpul.add(baru);
        return true;
    }

    public boolean tambahSisi(String kodeAsal, String kodeTujuan, int jarakMeter) {
        return tambahSisi(kodeAsal, kodeTujuan, jarakMeter, false);
    }

    public boolean tambahSisi(String kodeAsal, String kodeTujuan, int jarakMeter, boolean sisiRawan) {
        if (kodeAsal == null || kodeTujuan == null || jarakMeter < 0) {
            return false;
        }
        String asalBersih = kodeAsal.trim();
        String tujuanBersih = kodeTujuan.trim();
        if (asalBersih.isEmpty() || tujuanBersih.isEmpty() || asalBersih.equalsIgnoreCase(tujuanBersih)) {
            return false;
        }

        if (!adaSimpul(asalBersih)) {
            tambahSimpul(asalBersih, false);
        }
        if (!adaSimpul(tujuanBersih)) {
            tambahSimpul(tujuanBersih, false);
        }

        int idxAsal = cariIndeksSimpul(asalBersih);
        int idxTujuan = cariIndeksSimpul(tujuanBersih);

        Sisi sisiMaju = cariSisi(idxAsal, idxTujuan);
        if (sisiMaju != null) {
            sisiMaju.jarakMeter = jarakMeter;
            sisiMaju.rawan = sisiRawan;
            Sisi sisiBalik = cariSisi(idxTujuan, idxAsal);
            if (sisiBalik != null) {
                sisiBalik.jarakMeter = jarakMeter;
                sisiBalik.rawan = sisiRawan;
            }
            return true;
        }

        daftarSimpul.get(idxAsal).daftarSisi.add(new Sisi(idxTujuan, jarakMeter, sisiRawan));
        daftarSimpul.get(idxTujuan).daftarSisi.add(new Sisi(idxAsal, jarakMeter, sisiRawan));
        jumlahSisi++;
        return true;
    }

    public boolean setSimpulRawan(String kodeSimpul, boolean statusRawan) {
        int indeks = cariIndeksSimpul(kodeSimpul);
        if (indeks == -1) {
            return false;
        }
        Simpul target = daftarSimpul.get(indeks);
        if (statusRawan && LokasiKampus.KODE_TUJUAN_KONSELING.equalsIgnoreCase(target.kode)) {
            return false;
        }
        target.rawan = statusRawan;
        return true;
    }

    public void resetSemuaSimpulRawan() {
        for (Simpul simpul : daftarSimpul) {
            simpul.rawan = false;
        }
    }

    public void terapkanStatusRawanDefault() {
        resetSemuaSimpulRawan();
        for (LokasiKampus lokasi : LokasiKampus.daftarSemua()) {
            if (lokasi.isDefaultRawan()) {
                setSimpulRawan(lokasi.getKodeSimpul(), true);
            }
        }
    }

    public boolean isSimpulRawan(String kodeSimpul) {
        int indeks = cariIndeksSimpul(kodeSimpul);
        return indeks != -1 && daftarSimpul.get(indeks).rawan;
    }

    public boolean adaSimpul(String kodeSimpul) {
        return cariIndeksSimpul(kodeSimpul) != -1;
    }

    public int getJumlahSimpul() {
        return daftarSimpul.size();
    }

    public int getJumlahSisi() {
        return jumlahSisi;
    }

    public String[] getDaftarKodeSimpul() {
        String[] hasil = new String[daftarSimpul.size()];
        for (int i = 0; i < daftarSimpul.size(); i++) {
            hasil[i] = daftarSimpul.get(i).kode;
        }
        return hasil;
    }

    public String[] getDaftarSimpulRawan() {
        ArrayList<String> hasil = new ArrayList<>();
        for (Simpul simpul : daftarSimpul) {
            if (simpul.rawan) {
                hasil.add(simpul.kode);
            }
        }
        return hasil.toArray(new String[0]);
    }

    public String[] getTetanggaAman(String kodeSimpul) {
        int indeks = cariIndeksSimpul(kodeSimpul);
        if (indeks == -1) {
            return new String[0];
        }
        ArrayList<String> hasil = new ArrayList<>();
        for (Sisi sisi : daftarSimpul.get(indeks).daftarSisi) {
            Simpul tetangga = daftarSimpul.get(sisi.indeksTujuan);
            if (!sisi.rawan && !tetangga.rawan) {
                hasil.add(tetangga.kode);
            }
        }
        return hasil.toArray(new String[0]);
    }

    public String[] getSemuaTetangga(String kodeSimpul) {
        int indeks = cariIndeksSimpul(kodeSimpul);
        if (indeks == -1) {
            return new String[0];
        }
        ArrayList<Sisi> daftarSisi = daftarSimpul.get(indeks).daftarSisi;
        String[] hasil = new String[daftarSisi.size()];
        for (int i = 0; i < daftarSisi.size(); i++) {
            hasil[i] = daftarSimpul.get(daftarSisi.get(i).indeksTujuan).kode;
        }
        return hasil;
    }

    public String[] bfs(String kodeAsal) {
        int idxAsal = cariIndeksSimpul(kodeAsal);
        if (idxAsal == -1) {
            return new String[0];
        }

        int jumlah = daftarSimpul.size();
        boolean[] dikunjungi = new boolean[jumlah];
        int[] antrean = new int[jumlah];
        int depan = 0;
        int belakang = 0;

        ArrayList<String> hasil = new ArrayList<>();
        dikunjungi[idxAsal] = true;
        antrean[belakang++] = idxAsal;

        while (depan < belakang) {
            int u = antrean[depan++];
            hasil.add(daftarSimpul.get(u).kode);

            for (Sisi sisi : daftarSimpul.get(u).daftarSisi) {
                int v = sisi.indeksTujuan;
                if (!dikunjungi[v]) {
                    dikunjungi[v] = true;
                    antrean[belakang++] = v;
                }
            }
        }
        return hasil.toArray(new String[0]);
    }

    public String[] dfs(String kodeAsal) {
        int idxAsal = cariIndeksSimpul(kodeAsal);
        if (idxAsal == -1) {
            return new String[0];
        }

        boolean[] dikunjungi = new boolean[daftarSimpul.size()];
        ArrayList<String> hasil = new ArrayList<>();
        dfsRekursif(idxAsal, dikunjungi, hasil);
        return hasil.toArray(new String[0]);
    }

    public String dijkstraRuteAman(String kodeAsal, String kodeTujuan) {
        int idxAsal = cariIndeksSimpul(kodeAsal);
        int idxTujuan = cariIndeksSimpul(kodeTujuan);

        if (idxAsal == -1 || idxTujuan == -1) {
            return "Tidak ditemukan rute aman karena lokasi awal atau tujuan belum terdaftar di peta kampus.";
        }

        Simpul simpulAsal = daftarSimpul.get(idxAsal);
        Simpul simpulTujuan = daftarSimpul.get(idxTujuan);

        if (simpulAsal.rawan) {
            return "Lokasi awal " + simpulAsal.kode + " sedang berstatus RAWAN. Pilih titik aman terdekat atau hubungi pos keamanan kampus.";
        }
        if (simpulTujuan.rawan) {
            return "Lokasi tujuan " + simpulTujuan.kode + " sedang berstatus RAWAN.";
        }
        if (idxAsal == idxTujuan) {
            return "Anda sudah berada di lokasi tujuan (" + simpulTujuan.kode + ").";
        }

        HasilRute detail = dijkstraRuteAmanDetail(simpulAsal.kode, simpulTujuan.kode);
        if (!detail.isDitemukan()) {
            return "Tidak ditemukan rute aman dari " + simpulAsal.kode + " menuju " + simpulTujuan.kode + " karena semua jalur sedang terblokir zona rawan.";
        }

        String[] jalur = detail.getJalurSimpul();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < jalur.length; i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(jalur[i]);
        }
        sb.append("\nTotal Jarak Tempuh: ").append(detail.getTotalJarakMeter()).append(" meter");
        return sb.toString();
    }

    public HasilRute dijkstraRuteAmanDetail(String kodeAsal, String kodeTujuan) {
        int idxAsal = cariIndeksSimpul(kodeAsal);
        int idxTujuan = cariIndeksSimpul(kodeTujuan);

        if (idxAsal == -1 || idxTujuan == -1) {
            return HasilRute.ruteTidakDitemukan(
                    "Lokasi asal atau tujuan tidak ditemukan di peta kampus."
            );
        }

        if (idxAsal == idxTujuan) {
            return HasilRute.sudahDiTujuan(daftarSimpul.get(idxTujuan).kode);
        }

        if (daftarSimpul.get(idxTujuan).rawan) {
            return HasilRute.ruteTidakDitemukan(
                    "Lokasi tujuan sedang ditandai rawan sehingga jalur tidak dapat diarahkan ke sana."
            );
        }

        int jumlah = daftarSimpul.size();
        int[] jarak = new int[jumlah];
        int[] sebelumnya = new int[jumlah];
        int[] jarakSegmen = new int[jumlah];
        boolean[] selesai = new boolean[jumlah];

        for (int i = 0; i < jumlah; i++) {
            jarak[i] = Integer.MAX_VALUE;
            sebelumnya[i] = -1;
            jarakSegmen[i] = 0;
        }

        jarak[idxAsal] = 0;
        PriorityQueue<KandidatJarak> antreanPrioritas = new PriorityQueue<>();
        antreanPrioritas.offer(new KandidatJarak(idxAsal, 0));

        while (!antreanPrioritas.isEmpty()) {
            KandidatJarak saatIni = antreanPrioritas.poll();
            int u = saatIni.indeksSimpul;

            if (selesai[u]) {
                continue;
            }
            selesai[u] = true;

            if (u == idxTujuan) {
                break;
            }

            for (Sisi sisi : daftarSimpul.get(u).daftarSisi) {
                int v = sisi.indeksTujuan;
                if (selesai[v] || sisi.rawan || daftarSimpul.get(v).rawan) {
                    continue;
                }
                if (jarak[u] == Integer.MAX_VALUE) {
                    continue;
                }

                int jarakBaru = jarak[u] + sisi.jarakMeter;
                if (jarakBaru < jarak[v]) {
                    jarak[v] = jarakBaru;
                    sebelumnya[v] = u;
                    jarakSegmen[v] = sisi.jarakMeter;
                    antreanPrioritas.offer(new KandidatJarak(v, jarakBaru));
                }
            }
        }

        if (jarak[idxTujuan] == Integer.MAX_VALUE) {
            return HasilRute.ruteTidakDitemukan(null);
        }

        int[] urutanTerbalik = new int[jumlah];
        int panjang = 0;
        int kursor = idxTujuan;
        while (kursor != -1) {
            urutanTerbalik[panjang++] = kursor;
            kursor = sebelumnya[kursor];
        }

        String[] jalurSimpul = new String[panjang];
        for (int i = 0; i < panjang; i++) {
            jalurSimpul[i] = daftarSimpul.get(urutanTerbalik[panjang - 1 - i]).kode;
        }

        HasilRute.SegmenRute[] daftarSegmen = new HasilRute.SegmenRute[panjang - 1];
        for (int i = 0; i < panjang - 1; i++) {
            int idxDari = urutanTerbalik[panjang - 1 - i];
            int idxKe = urutanTerbalik[panjang - 2 - i];
            daftarSegmen[i] = new HasilRute.SegmenRute(
                    daftarSimpul.get(idxDari).kode,
                    daftarSimpul.get(idxKe).kode,
                    jarakSegmen[idxKe]
            );
        }

        return HasilRute.ruteDitemukan(jalurSimpul, daftarSegmen, jarak[idxTujuan]);
    }

    private void dfsRekursif(int indeks, boolean[] dikunjungi, ArrayList<String> hasil) {
        dikunjungi[indeks] = true;
        hasil.add(daftarSimpul.get(indeks).kode);

        for (Sisi sisi : daftarSimpul.get(indeks).daftarSisi) {
            if (!dikunjungi[sisi.indeksTujuan]) {
                dfsRekursif(sisi.indeksTujuan, dikunjungi, hasil);
            }
        }
    }

    private int cariIndeksSimpul(String kodeSimpul) {
        if (kodeSimpul == null || kodeSimpul.trim().isEmpty()) {
            return -1;
        }
        String target = kodeSimpul.trim();
        for (int i = 0; i < daftarSimpul.size(); i++) {
            if (daftarSimpul.get(i).kode.equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }

    private Sisi cariSisi(int idxAsal, int idxTujuan) {
        for (Sisi sisi : daftarSimpul.get(idxAsal).daftarSisi) {
            if (sisi.indeksTujuan == idxTujuan) {
                return sisi;
            }
        }
        return null;
    }
}