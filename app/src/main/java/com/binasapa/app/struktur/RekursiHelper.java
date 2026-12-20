package com.binasapa.app.struktur;

import com.binasapa.app.model.Klien;
import com.binasapa.app.model.LokasiKampus;
import com.binasapa.app.struktur.CustomBST.NodeBST;

import java.util.ArrayList;

public final class RekursiHelper {

    private RekursiHelper() {
    }

    public static double hitungRataRataSkorBST(NodeBST root) {
        if (root == null) {
            return 0.0;
        }
        double[] akumulasi = new double[2];
        akumulasiSkorBST(root, akumulasi);
        if (akumulasi[1] == 0.0) {
            return 0.0;
        }
        return akumulasi[0] / akumulasi[1];
    }

    public static int floodFillZonaRawan(int[][] grid, int r, int c) {
        if (grid == null || grid.length == 0) {
            return 0;
        }
        if (r < 0 || r >= grid.length) {
            return 0;
        }
        if (grid[r] == null || c < 0 || c >= grid[r].length) {
            return 0;
        }
        if (grid[r][c] != 1) {
            return 0;
        }

        grid[r][c] = 2;

        int atas = floodFillZonaRawan(grid, r - 1, c);
        int bawah = floodFillZonaRawan(grid, r + 1, c);
        int kiri = floodFillZonaRawan(grid, r, c - 1);
        int kanan = floodFillZonaRawan(grid, r, c + 1);

        return 1 + atas + bawah + kiri + kanan;
    }

    public static double hitungTotalSkorRekursif(double[] daftarSkor) {
        if (daftarSkor == null || daftarSkor.length == 0) {
            return 0.0;
        }
        return jumlahkanSkor(daftarSkor, 0);
    }

    public static double hitungRataRataSkor(double[] daftarSkor) {
        if (daftarSkor == null || daftarSkor.length == 0) {
            return 0.0;
        }
        return hitungTotalSkorRekursif(daftarSkor) / daftarSkor.length;
    }

    public static int hitungJumlahPrioritasRekursif(double[] daftarSkor, double batasMaksimalSkor) {
        if (daftarSkor == null || daftarSkor.length == 0) {
            return 0;
        }
        return hitungPrioritas(daftarSkor, 0, batasMaksimalSkor);
    }

    public static String[] telusuriSimpulAmanTerjangkau(WeightedGraph graph, String kodeAsal) {
        if (graph == null || kodeAsal == null || kodeAsal.trim().isEmpty()) {
            return new String[0];
        }
        String asalBersih = kodeAsal.trim();
        if (!graph.adaSimpul(asalBersih)) {
            return new String[0];
        }

        ArrayList<String> sudahDikunjungi = new ArrayList<>();
        ArrayList<String> hasilAman = new ArrayList<>();
        dfsSimpulAman(graph, asalBersih, sudahDikunjungi, hasilAman);
        return hasilAman.toArray(new String[0]);
    }

    public static int hitungSimpulAmanTerjangkau(WeightedGraph graph, String kodeAsal) {
        return telusuriSimpulAmanTerjangkau(graph, kodeAsal).length;
    }

    public static boolean apakahKonselingTerjangkau(WeightedGraph graph, String kodeAsal) {
        if (graph == null || kodeAsal == null || kodeAsal.trim().isEmpty()) {
            return false;
        }
        String asalBersih = kodeAsal.trim();
        String kodeTujuan = LokasiKampus.KODE_TUJUAN_KONSELING;
        if (!graph.adaSimpul(asalBersih) || !graph.adaSimpul(kodeTujuan)) {
            return false;
        }
        if (graph.isSimpulRawan(kodeTujuan)) {
            return false;
        }

        ArrayList<String> sudahDikunjungi = new ArrayList<>();
        return cariTujuanRekursif(graph, asalBersih, kodeTujuan, sudahDikunjungi);
    }

    private static void akumulasiSkorBST(NodeBST node, double[] akumulasi) {
        if (node == null) {
            return;
        }
        Klien klien = node.data;
        if (klien != null) {
            akumulasi[0] += klien.getSkorPemulihan();
            akumulasi[1] += 1.0;
        }
        akumulasiSkorBST(node.left, akumulasi);
        akumulasiSkorBST(node.right, akumulasi);
    }

    private static double jumlahkanSkor(double[] daftarSkor, int indeks) {
        if (indeks >= daftarSkor.length) {
            return 0.0;
        }
        return daftarSkor[indeks] + jumlahkanSkor(daftarSkor, indeks + 1);
    }

    private static int hitungPrioritas(double[] daftarSkor, int indeks, double batasMaksimalSkor) {
        if (indeks >= daftarSkor.length) {
            return 0;
        }
        int kontribusi = daftarSkor[indeks] <= batasMaksimalSkor ? 1 : 0;
        return kontribusi + hitungPrioritas(daftarSkor, indeks + 1, batasMaksimalSkor);
    }

    private static void dfsSimpulAman(
            WeightedGraph graph,
            String kodeSaatIni,
            ArrayList<String> sudahDikunjungi,
            ArrayList<String> hasilAman
    ) {
        sudahDikunjungi.add(kodeSaatIni);
        if (!graph.isSimpulRawan(kodeSaatIni)) {
            hasilAman.add(kodeSaatIni);
        }

        String[] tetanggaAman = graph.getTetanggaAman(kodeSaatIni);
        for (String tetangga : tetanggaAman) {
            if (belumDikunjungi(sudahDikunjungi, tetangga)) {
                dfsSimpulAman(graph, tetangga, sudahDikunjungi, hasilAman);
            }
        }
    }

    private static boolean cariTujuanRekursif(
            WeightedGraph graph,
            String kodeSaatIni,
            String kodeTujuan,
            ArrayList<String> sudahDikunjungi
    ) {
        if (kodeSaatIni.equalsIgnoreCase(kodeTujuan)) {
            return true;
        }
        sudahDikunjungi.add(kodeSaatIni);

        String[] tetanggaAman = graph.getTetanggaAman(kodeSaatIni);
        for (String tetangga : tetanggaAman) {
            if (belumDikunjungi(sudahDikunjungi, tetangga)) {
                if (cariTujuanRekursif(graph, tetangga, kodeTujuan, sudahDikunjungi)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean belumDikunjungi(ArrayList<String> daftar, String kode) {
        for (String item : daftar) {
            if (item.equalsIgnoreCase(kode)) {
                return false;
            }
        }
        return true;
    }
}